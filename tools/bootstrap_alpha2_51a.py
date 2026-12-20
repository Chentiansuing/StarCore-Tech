#!/usr/bin/env python3
"""Alpha2 build51a: Computer & Data Processing. 10 block entities.
Hardened generator v3: bool gets get/is/SET, all IDs pre-checked unique.
"""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha2b"
os.makedirs(base + "/entity", exist_ok=True)

HEAD = '''package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

'''

def gen(cls, be, desc, fields, tick, inv=False):
    fdecl = "\n".join(f"    private {t} {n} = {d};" for n,t,d in fields)
    inv_field = "    public final SimpleInventory inventory = new SimpleInventory(9);\n" if inv else ""
    acc=[]
    for n,t,d in fields:
        cap=n[0].upper()+n[1:]
        acc.append(f"    public {t} get{cap}() {{ return {n}; }}")
        if t=="boolean":
            acc.append(f"    public boolean is{cap}() {{ return {n}; }}")
            acc.append(f"    public void set{cap}(boolean v) {{ this.{n} = v; markDirty(); }}")  # FIX: bool setter
        else:
            acc.append(f"    public void set{cap}({t} v) {{ this.{n} = v; markDirty(); }}")
    accessors="\n".join(acc)
    reads="\n".join(f'        this.{n} = nbt.{"getBoolean" if t=="boolean" else "getInt"}("{n}");' for n,t,d in fields)
    writes="\n".join(f'        nbt.put{"Boolean" if t=="boolean" else "Int"}("{n}", {n});' for n,t,d in fields)
    inv_r='        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));\n' if inv else ""
    inv_w='        nbt.put("Inventory", inventory.toNbtList());\n' if inv else ""
    return HEAD + f'''/** Alpha2 build51a: {desc} */
public class {cls} extends BlockEntity {{
{inv_field}{fdecl}
    public {cls}(BlockPos pos, BlockState state) {{ super({be}, pos, state); }}
{accessors}
    public static void tick(World world, BlockPos pos, BlockState state, {cls} be) {{
        if (world.isClient) return;
{tick}
    }}

    @Override protected void writeNbt(NbtCompound nbt) {{
        super.writeNbt(nbt);
{inv_w}{writes}
    }}
    @Override public void readNbt(NbtCompound nbt) {{
        super.readNbt(nbt);
{inv_r}{reads}
    }}
}}
'''

def write(name, content):
    open(os.path.join(base,"entity",name),"w",encoding="utf-8",newline="\n").write(content)
    print("  wrote", name)

# 1 计算核心：主频/负载/周期
write("ComputeCoreBlockEntity.java", gen(
 "ComputeCoreBlockEntity","Alpha2bBlockEntities.COMPUTE_CORE",
 "计算核心 - 主处理器，统计算力与负载",
 [("frequency","int","1000"),("load","int","0"),("cycles","int","0"),("online","boolean","false")],
 '''        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-5;dx<=5;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-5;dz<=5;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha2b")) n++;
        }
        be.load = n * 5; be.cycles += be.frequency / 20; be.online = n > 0;
        be.markDirty();'''))

# 2 CPU：执行指令
write("ComputeCpuBlockEntity.java", gen(
 "ComputeCpuBlockEntity","Alpha2bBlockEntities.COMPUTE_CPU",
 "处理器CPU - 执行指令计数与温度",
 [("instructions","int","0"),("temperature","int","20"),("cores","int","4"),("throttled","boolean","false")],
 '''        if (world.getTime() % 10 != 0) return;
        be.instructions += be.cores * 100;
        be.temperature = Math.min(100, be.temperature + 1);
        be.throttled = be.temperature >= 90;
        be.markDirty();'''))

# 3 GPU：并行计算
write("ComputeGpuBlockEntity.java", gen(
 "ComputeGpuBlockEntity","Alpha2bBlockEntities.COMPUTE_GPU",
 "图形处理器GPU - 并行计算单元",
 [("shaders","int","0"),("vram","int","4096"),("rendered","int","0"),("active","boolean","true")],
 '''        if (world.getTime() % 10 != 0) return;
        if (be.active) { be.shaders += 8; be.rendered += 16; be.markDirty(); }'''))

# 4 内存模块：读写统计
write("ComputeMemoryBlockEntity.java", gen(
 "ComputeMemoryBlockEntity","Alpha2bBlockEntities.COMPUTE_MEMORY",
 "内存模块 - 容量与读写统计",
 [("capacity","int","8192"),("used","int","0"),("reads","int","0"),("writes","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        be.reads += 32; be.writes += 16;
        be.used = Math.min(be.capacity, be.used + 8);
        if (be.used >= be.capacity) be.used = 0;
        be.markDirty();'''))

# 5 程序编码器：存储程序
write("ProgramEncoderBlockEntity.java", gen(
 "ProgramEncoderBlockEntity","Alpha2bBlockEntities.PROGRAM_ENCODER",
 "程序编码器 - 把配方/指令写入程序卡",
 [("programs","int","0"),("encoded","int","0"),("slots","int","9")],
 '''        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++) if(!be.inventory.getStack(i).isEmpty()) c++;
        be.programs = c; be.encoded = c; be.markDirty();''', inv=True))

# 6 数据处理器：数据转换
write("DataProcessorBlockEntity.java", gen(
 "DataProcessorBlockEntity","Alpha2bBlockEntities.DATA_PROCESSOR",
 "数据处理器 - 处理数据包统计吞吐",
 [("processed","int","0"),("rate","int","64"),("queued","int","0")],
 '''        if (world.getTime() % 10 != 0) return;
        be.processed += be.rate;
        if (be.queued > 0) be.queued--;
        be.markDirty();'''))

# 7 数据分析仪：扫描统计
write("DataAnalyzerBlockEntity.java", gen(
 "DataAnalyzerBlockEntity","Alpha2bBlockEntities.DATA_ANALYZER",
 "数据分析仪 - 扫描周围方块类型计数",
 [("scanned","int","0"),("unique","int","0"),("cycles","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int c=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {
            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) c++;
        }
        be.scanned = c; be.unique = c/4; be.cycles++; be.markDirty();'''))

# 8 自动机核心：执行自动化任务
write("AutomataCoreBlockEntity.java", gen(
 "AutomataCoreBlockEntity","Alpha2bBlockEntities.AUTOMATA_CORE",
 "自动机核心 - 执行已编程的自动化任务",
 [("tasks","int","0"),("completed","int","0"),("active","boolean","false"),("efficiency","int","100")],
 '''        if (world.getTime() % 20 != 0) return;
        if (be.tasks > 0) { be.tasks--; be.completed++; be.active = true; }
        else be.active = false;
        be.markDirty();'''))

# 9 机器人大脑：AI 决策
write("RobotBrainBlockEntity.java", gen(
 "RobotBrainBlockEntity","Alpha2bBlockEntities.ROBOT_BRAIN",
 "机器人大脑 - AI 决策与学习计数",
 [("decisions","int","0"),("learning","int","0"),("iq","int","100"),("awake","boolean","true")],
 '''        if (world.getTime() % 20 != 0) return;
        if (be.awake) { be.decisions += 2; be.learning++; be.markDirty(); }'''))

# 10 量子处理器：超越经典计算
write("QuantumProcessorBlockEntity.java", gen(
 "QuantumProcessorBlockEntity","Alpha2bBlockEntities.QUANTUM_PROCESSOR",
 "量子处理器 - 量子比特叠加计算",
 [("qubits","int","16"),("operations","int","0"),("coherence","int","100"),("stable","boolean","true")],
 '''        if (world.getTime() % 10 != 0) return;
        if (be.stable) { be.operations += be.qubits * be.qubits; be.coherence = Math.max(0, be.coherence - 1); }
        if (be.coherence <= 0) { be.coherence = 100; be.stable = true; }
        be.markDirty();'''))

print("alpha2b compute entities done (10)")
