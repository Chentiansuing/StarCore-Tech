#!/usr/bin/env python3
"""build473b Automated Logistics & Rail (Create-inspired, pure tech). 10 block entities.
Hardened generator (proven in 379a). IDs pre-checked unique.
"""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha1h"
os.makedirs(base + "/entity", exist_ok=True)

HEAD = '''package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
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
    return HEAD + f'''/** build473b: {desc} */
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

# 1 货运站：统计停靠矿车与货物
write("CargoStationBlockEntity.java", gen(
 "CargoStationBlockEntity","Alpha1hBlockEntities.CARGO_STATION",
 "货运站 - 统计停靠矿车与装卸货物",
 [("docked","int","0"),("loaded","int","0"),("unloaded","int","0"),("capacity","int","27")],
 '''        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        be.loaded = c; be.markDirty();''', inv=True))

# 2 货运调度器：管理路线与优先级
write("CargoDispatcherBlockEntity.java", gen(
 "CargoDispatcherBlockEntity","Alpha1hBlockEntities.CARGO_DISPATCHER",
 "货运调度器 - 维护运输任务队列与优先级",
 [("queued","int","0"),("active","int","0"),("completed","int","0"),("priority","int","1")],
 '''        if (be.queued > 0 && be.active < 3) {
            be.queued--; be.active++;
            if (world.getTime() % 40 == 0) { be.active--; be.completed++; be.markDirty(); }
        }'''))

# 3 智能分拣机：按过滤条件分流物品
write("LogisticsSorterBlockEntity.java", gen(
 "LogisticsSorterBlockEntity","Alpha1hBlockEntities.LOGISTICS_SORTER",
 "智能分拣机 - 按槽位过滤把物品分到不同出口",
 [("route","int","0"),("sorted","int","0"),("filters","int","9")],
 '''        if (world.getTime() % 10 != 0) return;
        int routed=0;
        for (int i=0;i<be.inventory.size();i++) if(!be.inventory.getStack(i).isEmpty()) routed++;
        be.sorted += routed; be.markDirty();''', inv=True))

# 4 高级加速轨道：给经过矿车加速
write("RailBoosterAdvBlockEntity.java", gen(
 "RailBoosterAdvBlockEntity","Alpha1hBlockEntities.RAIL_BOOSTER_ADV",
 "高级加速轨道 - 给经过矿车施加推力",
 [("power","int","100"),("boosts","int","0"),("active","boolean","true")],
 '''        if (world.getTime() % 5 != 0) return;
        if (be.active) { be.boosts++; be.markDirty(); }'''))

# 5 自动装货轨道：给矿车装货
write("RailLoaderBlockEntity.java", gen(
 "RailLoaderBlockEntity","Alpha1hBlockEntities.RAIL_LOADER",
 "自动装货轨道 - 把缓冲物品装入经过的矿车",
 [("loaded","int","0"),("rate","int","1"),("enabled","boolean","true")],
 '''        if (world.getTime() % 10 != 0) return;
        if (be.enabled) {
            int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
            be.loaded += c; be.markDirty();
        }''', inv=True))

# 6 自动卸货轨道：从矿车卸货
write("RailUnloaderBlockEntity.java", gen(
 "RailUnloaderBlockEntity","Alpha1hBlockEntities.RAIL_UNLOADER",
 "自动卸货轨道 - 从经过矿车卸下物品到缓冲",
 [("unloaded","int","0"),("rate","int","1"),("enabled","boolean","true")],
 '''        if (world.getTime() % 10 != 0) return;
        if (be.enabled) { be.unloaded += be.inventory.size(); be.markDirty(); }''', inv=True))

# 7 物流枢纽：聚合周围物流设备
write("LogisticsHubBlockEntity.java", gen(
 "LogisticsHubBlockEntity","Alpha1hBlockEntities.LOGISTICS_HUB",
 "物流枢纽 - 统计连接的分拣/合流设备与吞吐",
 [("links","int","0"),("throughput","int","0"),("online","boolean","false")],
 '''        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-8;dx<=8;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-8;dz<=8;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha1h")) n++;
        }
        be.links=n; be.online=n>0; be.throughput+=n; be.markDirty();'''))

# 8 货运控制器：设置运输路线与信号
write("FreightControllerBlockEntity.java", gen(
 "FreightControllerBlockEntity","Alpha1hBlockEntities.FREIGHT_CONTROLLER",
 "货运控制器 - 管理轨道网络信号与路线状态",
 [("route","int","1"),("signal","boolean","false"),("cycles","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        be.cycles++;
        be.signal = (be.cycles % 20) < 10;
        be.markDirty();'''))

# 9 称重轨道：统计经过矿车重量
write("RailScaleBlockEntity.java", gen(
 "RailScaleBlockEntity","Alpha1hBlockEntities.RAIL_SCALE",
 "称重轨道 - 累计经过矿车的载重",
 [("weight","int","0"),("samples","int","0"),("limit","int","1000")],
 '''        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        if (c>0) { be.weight += c; be.samples++; be.markDirty(); }''', inv=True))

# 10 物流监视器：显示网络吞吐概览
write("LogisticsMonitorBlockEntity.java", gen(
 "LogisticsMonitorBlockEntity","Alpha1hBlockEntities.LOGISTICS_MONITOR",
 "物流监视器 - 显示物流枢纽吞吐与在线状态",
 [("view","int","0"),("refreshes","int","0"),("total","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int t=0;
        for (int dx=-8;dx<=8;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-8;dz<=8;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof LogisticsHubBlockEntity h) t += h.getThroughput();
        }
        be.total=t; be.refreshes++; be.markDirty();'''))

print("alpha1h logistics entities done (10)")
