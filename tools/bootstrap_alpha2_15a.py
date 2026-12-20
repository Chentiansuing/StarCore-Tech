#!/usr/bin/env python3
"""Alpha2 build15a: Advanced Power & Smart Grid. 10 block entities.
Hardened generator (proven 379a/473b). IDs pre-checked unique.
"""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha2a"
os.makedirs(base + "/entity", exist_ok=True)

HEAD = '''package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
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
        if t=="boolean": acc.append(f"    public boolean is{cap}() {{ return {n}; }}")
        else: acc.append(f"    public void set{cap}({t} v) {{ this.{n} = v; markDirty(); }}")
    accessors="\n".join(acc)
    reads="\n".join(f'        this.{n} = nbt.{"getBoolean" if t=="boolean" else "getInt"}("{n}");' for n,t,d in fields)
    writes="\n".join(f'        nbt.put{"Boolean" if t=="boolean" else "Int"}("{n}", {n});' for n,t,d in fields)
    inv_r='        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));\n' if inv else ""
    inv_w='        nbt.put("Inventory", inventory.toNbtList());\n' if inv else ""
    return HEAD + f'''/** Alpha2 build15a: {desc} */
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

# 1 燃气轮机MK2：烧燃料发电
write("GasTurbineGen2BlockEntity.java", gen(
 "GasTurbineGen2BlockEntity","Alpha2aBlockEntities.GAS_TURBINE_GEN2",
 "燃气轮机MK2 - 消耗燃料产出大量电力",
 [("fuel","int","0"),("output","int","0"),("maxFuel","int","1000"),("burning","boolean","false")],
 '''        if (world.getTime() % 10 != 0) return;
        if (be.fuel > 0) { be.fuel -= 1; be.output = 240; be.burning = true; }
        else { be.output = 0; be.burning = false; }
        world.updateComparators(pos, state.getBlock());
        be.markDirty();''', inv=True))

# 2 太阳能阵列MK2：白天发电
write("SolarArrayGen2BlockEntity.java", gen(
 "SolarArrayGen2BlockEntity","Alpha2aBlockEntities.SOLAR_ARRAY_GEN2",
 "太阳能阵列MK2 - 按光照产出电力",
 [("output","int","0"),("skyVisible","boolean","true"),("peak","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        boolean sky = world.getDimension().hasSkyLight() && world.isDay() && !world.isRaining() && world.getLightLevel(pos.up()) > 7;
        be.skyVisible = sky;
        be.output = sky ? 120 : 0;
        if (be.output > be.peak) be.peak = be.output;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();'''))

# 3 电网变压器：变换电压
write("GridTransformerBlockEntity.java", gen(
 "GridTransformerBlockEntity","Alpha2aBlockEntities.GRID_TRANSFORMER",
 "电网变压器 - 在高压/低压间变换，带损耗",
 [("input","int","0"),("output","int","0"),("ratio","int","4"),("losses","int","0")],
 '''        if (world.getTime() % 10 != 0) return;
        be.input = world.getReceivedRedstonePower(pos) * 16;
        be.output = Math.max(0, be.input / Math.max(1, be.ratio) - 2);
        be.losses += 2;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();'''))

# 4 电网分配器：分配电力到多线路
write("GridDistributorBlockEntity.java", gen(
 "GridDistributorBlockEntity","Alpha2aBlockEntities.GRID_DISTRIBUTOR",
 "电网分配器 - 把输入电力均分到多条输出",
 [("input","int","0"),("channels","int","4"),("perChannel","int","0"),("distributed","int","0")],
 '''        if (world.getTime() % 10 != 0) return;
        be.input = world.getReceivedRedstonePower(pos) * 16;
        be.perChannel = be.input / Math.max(1, be.channels);
        be.distributed += be.perChannel;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();'''))

# 5 智能电表：统计发电/用电
write("GridMeterBlockEntity.java", gen(
 "GridMeterBlockEntity","Alpha2aBlockEntities.GRID_METER",
 "智能电表 - 累计通过电量与峰值",
 [("total","int","0"),("current","int","0"),("peak","int","0"),("resettable","boolean","true")],
 '''        if (world.getTime() % 20 != 0) return;
        be.current = world.getReceivedRedstonePower(pos) * 16;
        be.total += be.current;
        if (be.current > be.peak) be.peak = be.current;
        be.markDirty();'''))

# 6 断路器：过载自动断开
write("GridBreakerBlockEntity.java", gen(
 "GridBreakerBlockEntity","Alpha2aBlockEntities.GRID_BREAKER",
 "断路器 - 电流超阈值自动跳闸，可复位",
 [("limit","int","240"),("current","int","0"),("tripped","boolean","false"),("trips","int","0")],
 '''        if (world.getTime() % 10 != 0) return;
        be.current = world.getReceivedRedstonePower(pos) * 16;
        if (be.current > be.limit && !be.tripped) { be.tripped = true; be.trips++; }
        be.markDirty();'''))

# 7 电池组：大容量储能
write("GridBatteryBankBlockEntity.java", gen(
 "GridBatteryBankBlockEntity","Alpha2aBlockEntities.GRID_BATTERY_BANK",
 "电池组 - 大容量储能，充放电统计",
 [("charge","int","0"),("capacity","int","1000000"),("rate","int","1000"),("cycles","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        if (world.isReceivingRedstonePower(pos)) be.charge = Math.min(be.capacity, be.charge + be.rate);
        else be.charge = Math.max(0, be.charge - be.rate/2);
        if (be.charge >= be.capacity) be.cycles++;
        be.markDirty();'''))

# 8 电网控制器：协调整个电网
write("GridControllerBlockEntity.java", gen(
 "GridControllerBlockEntity","Alpha2aBlockEntities.GRID_CONTROLLER",
 "电网控制器 - 协调发电/储能/负载，平衡电网",
 [("generation","int","0"),("load","int","0"),("balanced","boolean","false"),("ticks","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int gen=0, load=0;
        for (int dx=-10;dx<=10;dx++) for (int dy=-4;dy<=4;dy++) for (int dz=-10;dz<=10;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof GasTurbineGen2BlockEntity g) gen += g.getOutput();
            if (e instanceof SolarArrayGen2BlockEntity s) gen += s.getOutput();
            if (e instanceof GridBatteryBankBlockEntity b) gen += b.getCharge()>0 ? b.getRate()/2 : 0;
        }
        be.setGeneration(gen); be.load = load; be.balanced = gen > 0; be.ticks++;
        be.markDirty();'''))

# 9 能源存储核心：终极储能
write("EnergyStorageCoreBlockEntity.java", gen(
 "EnergyStorageCoreBlockEntity","Alpha2aBlockEntities.ENERGY_STORAGE_CORE",
 "能源存储核心 - 超大规模能源缓存",
 [("energy","int","0"),("capacity","int","10000000"),("input","int","5000"),("output","int","5000")],
 '''        if (world.getTime() % 20 != 0) return;
        be.energy = Math.min(be.capacity, be.energy + be.input);
        world.updateComparators(pos, state.getBlock());
        be.markDirty();'''))

# 10 电网监视器：显示电网状态
write("GridMonitorBlockEntity.java", gen(
 "GridMonitorBlockEntity","Alpha2aBlockEntities.GRID_MONITOR",
 "电网监视器 - 显示全网发电/负载/储能概览",
 [("view","int","0"),("refreshes","int","0"),("online","boolean","false")],
 '''        if (world.getTime() % 20 != 0) return;
        boolean any=false;
        for (int dx=-10;dx<=10;dx++) for (int dy=-4;dy<=4;dy++) for (int dz=-10;dz<=10;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof GridControllerBlockEntity) any = true;
        }
        be.online = any; be.refreshes++; be.markDirty();'''))

print("alpha2a grid entities done (10)")
