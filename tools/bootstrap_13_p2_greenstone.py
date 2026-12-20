#!/usr/bin/env python3
"""1.3 Prototype 2 — extend greenstone with 6 logic components.
Each implements IGreenstoneOutput with real directional logic.
"""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/greenstone"
os.makedirs(base + "/entity", exist_ok=True)

# (id, cls, BEconst, hard, lum, color, desc, extra_fields, logic_body)
# logic_body 计算 be.output（int 0-15）
COMPS = [
    ("greenstone_diode", "GreenstoneDiode", "GREENSTONE_DIODE", 3.0, 7, "GREEN",
     "绿石二极管 - 单向导通，只从 NORTH 输入向 SOUTH 输出，阻止信号回流",
     [],
     "        int in = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.NORTH);\n        be.setOutput(in); be.markDirty();"),
    ("greenstone_latch", "GreenstoneLatch", "GREENSTONE_LATCH", 3.0, 7, "DARK_GREEN",
     "绿石锁存器 - 输入激活时锁定满信号，断开后保持直到复位",
     [("latched","boolean","false")],
     "        int in = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.NORTH);\n        if (in > 0) be.setLatched(true);\n        int rst = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.SOUTH);\n        if (rst > 0) be.setLatched(false);\n        be.setOutput(be.isLatched() ? 15 : 0); be.markDirty();"),
    ("greenstone_splitter", "GreenstoneSplitter", "GREENSTONE_SPLITTER", 3.0, 7, "LIME",
     "绿石信号分配器 - 一路输入，五路输出相同信号（一进多出）",
     [("channels","int","5")],
     "        int in = 0;\n        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {\n            if (d == net.minecraft.util.math.Direction.UP) continue;\n            in = Math.max(in, com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, d));\n        }\n        be.setOutput(in); be.markDirty();"),
    ("greenstone_relay_array", "GreenstoneRelayArray", "GREENSTONE_RELAY_ARRAY", 4.0, 8, "GREEN",
     "绿石中继阵列 - 多通道满强度重生，统计已中继次数",
     [("relayed","int","0")],
     "        int in = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.DOWN);\n        be.setOutput(in > 0 ? 15 : 0);\n        if (in > 0) be.setRelayed(be.getRelayed()+1);\n        be.markDirty();"),
    ("greenstone_and_gate", "GreenstoneAndGate", "GREENSTONE_AND_GATE", 3.0, 7, "GREEN",
     "绿石与门 - 东西两路输入，取较弱信号（双输入AND）",
     [],
     "        int a = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.EAST);\n        int b = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.WEST);\n        be.setOutput(Math.min(a,b)); be.markDirty();"),
    ("greenstone_or_gate", "GreenstoneOrGate", "GREENSTONE_OR_GATE", 3.0, 7, "LIME",
     "绿石或门 - 东西两路输入，取较强信号（双输入OR）",
     [],
     "        int a = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.EAST);\n        int b = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.WEST);\n        be.setOutput(Math.max(a,b)); be.markDirty();"),
]

def gen_entity(cls, be, desc, extra, logic):
    fields = [("output","int","0")] + extra
    fs="\n".join(f"    private {t} {n} = {d};" for n,t,d in fields)
    acc=[]
    for n,t,d in fields:
        cap=n[0].upper()+n[1:]
        acc.append(f"    @Override public int getOutput() {{ return output; }}" if n=="output" else f"    public {t} get{cap}() {{ return {n}; }}")
        if t=="boolean":
            acc.append(f"    public boolean is{cap}() {{ return {n}; }}")
            acc.append(f"    public void set{cap}(boolean v) {{ this.{n} = v; markDirty(); }}")
        else: acc.append(f"    public void set{cap}({t} v) {{ this.{n} = v; markDirty(); }}")
    reads="\n".join(f'        this.{n} = nbt.{"getBoolean" if t=="boolean" else "getInt"}("{n}");' for n,t,d in fields)
    writes="\n".join(f'        nbt.put{"Boolean" if t=="boolean" else "Int"}("{n}", {n});' for n,t,d in fields)
    return f'''package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.IGreenstoneOutput;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: {desc} */
public class {cls}BlockEntity extends BlockEntity implements IGreenstoneOutput {{
{fs}
    public {cls}BlockEntity(BlockPos pos, BlockState state) {{ super(GreenstoneBlockEntities.{be}, pos, state); }}
{chr(10).join(acc)}
    public static void tick(World world, BlockPos pos, BlockState state, {cls}BlockEntity be) {{
        if (world.isClient) return;
{logic}
    }}
    @Override protected void writeNbt(NbtCompound nbt) {{ super.writeNbt(nbt); {writes} }}
    @Override public void readNbt(NbtCompound nbt) {{ super.readNbt(nbt); {reads} }}
}}
'''

def patch(path, old, new):
    p=f"{root}/{path}"; s=open(p,encoding='utf-8').read()
    if old in s:
        open(p,'w',encoding='utf-8',newline='\n').write(s.replace(old,new,1)); print('  patched',path)
    else: print('  skip',path)

def main():
    for ident,cls,be,hard,lum,color,desc,extra,logic in COMPS:
        p=f"{base}/entity/{cls}BlockEntity.java"
        open(p,'w',encoding='utf-8',newline='\n').write(gen_entity(cls,be,desc,extra,logic))
        print('  wrote',os.path.basename(p))

    # 追加注册到现有 GreenstoneBlocks / GreenstoneBlockEntities
    bp=f"{base}/GreenstoneBlocks.java"; s=open(bp,encoding='utf-8').read()
    decls="".join(f"    public static final Block {be} = new {cls}Block();\n" for ident,cls,be,*_ in COMPS)
    regs="".join(f'        reg("{ident}", {be});\n' for ident,cls,be,*_ in COMPS)
    inner="".join(f'''
    public static final class {cls}Block extends MachineBlock<{cls}BlockEntity> {{
        public {cls}Block() {{ super(FabricBlockSettings.create().hardness({hard}F).luminance({lum}).mapColor(MapColor.{color})); }}
        @Nullable @Override public BlockEntity createBlockEntity(BlockPos p, BlockState st) {{ return new {cls}BlockEntity(p,st); }}
        @Override protected BlockEntityType<{cls}BlockEntity> getBlockEntityType() {{ return GreenstoneBlockEntities.{be}; }}
        @Nullable @Override protected BlockEntityTicker<{cls}BlockEntity> getServerTicker() {{ return {cls}BlockEntity::tick; }}
    }}
''' for ident,cls,be,hard,lum,color,*_ in COMPS)
    s=s.replace("    private static Block simple(float h, MapColor c)", decls+"\n    private static Block simple(float h, MapColor c)")
    s=s.replace("    }\n    private static void reg(String id, Block block)", regs+"    }\n    private static void reg(String id, Block block)")
    s=s.replace("    private GreenstoneBlocks() {}", inner+"    private GreenstoneBlocks() {}")
    open(bp,'w',encoding='utf-8',newline='\n').write(s); print('  updated GreenstoneBlocks.java')

    ep=f"{base}/GreenstoneBlockEntities.java"; e=open(ep,encoding='utf-8').read()
    edefs="".join(f"    public static final BlockEntityType<{cls}BlockEntity> {be} =\n        BlockEntityType.Builder.create({cls}BlockEntity::new, GreenstoneBlocks.{be}).build(null);\n" for ident,cls,be,*_ in COMPS)
    ereg="".join(f'        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id("{ident}"), {be});\n' for ident,cls,be,*_ in COMPS)
    e=e.replace("    public static void register() {", edefs+"\n    public static void register() {")
    e=e.replace("    }\n    private GreenstoneBlockEntities() {}", ereg+"    }\n    private GreenstoneBlockEntities() {}")
    open(ep,'w',encoding='utf-8',newline='\n').write(e); print('  updated GreenstoneBlockEntities.java')
    print("greenstone p2 bootstrap done")

if __name__ == "__main__": main()
