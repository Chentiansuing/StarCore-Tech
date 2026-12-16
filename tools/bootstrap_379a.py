#!/usr/bin/env python3
"""build379a Smart Storage Network (AE2-inspired, pure tech). 10 block entities.
Hardened generator: getters+setters+is-variants generated from field spec, no
template拼接 bugs. IDs pre-checked unique.
"""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha1g"
os.makedirs(base + "/entity", exist_ok=True)

HEAD = '''package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

'''

def gen(cls, be, desc, fields, tick, inv=False):
    """fields: list of (name, type, default). Generates get/set + is for bool."""
    parts = []
    for n, t, d in fields:
        parts.append(f"    private {t} {n} = {d};")
    fdecl = "\n".join(parts)
    inv_field = "    public final SimpleInventory inventory = new SimpleInventory(9);\n" if inv else ""
    acc = []
    for n, t, d in fields:
        cap = n[0].upper() + n[1:]
        acc.append(f"    public {t} get{cap}() {{ return {n}; }}")
        if t == "boolean":
            acc.append(f"    public boolean is{cap}() {{ return {n}; }}")
        else:
            acc.append(f"    public void set{cap}({t} v) {{ this.{n} = v; markDirty(); }}")
    accessors = "\n".join(acc)
    reads = "\n".join(f'        this.{n} = nbt.{"getBoolean" if t=="boolean" else "getInt"}("{n}");' for n,t,d in fields)
    writes = "\n".join(f'        nbt.put{"Boolean" if t=="boolean" else "Int"}("{n}", {n});' for n,t,d in fields)
    inv_r = '        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));\n' if inv else ""
    inv_w = '        nbt.put("Inventory", inventory.toNbtList());\n' if inv else ""
    return HEAD + f'''/** build379a: {desc} */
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
    open(os.path.join(base, "entity", name), "w", encoding="utf-8", newline="\n").write(content)
    print("  wrote", name)

# 1 存储核心：累计存储条目数（模拟 AE2 网络存储）
write("NetStorageCoreBlockEntity.java", gen(
 "NetStorageCoreBlockEntity", "Alpha1gBlockEntities.NET_STORAGE_CORE",
 "网络存储核心 - 统计连接的总线存储条目与占用",
 [("channels","int","8"),("used","int","0"),("capacity","int","1024"),("drives","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int used = 0; int drives = 0;
        for (int dx=-8; dx<=8; dx++) for (int dy=-4; dy<=4; dy++) for (int dz=-8; dz<=8; dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof StorageDriveBlockEntity d) { used += d.getUsed(); drives++; }
        }
        be.used = used; be.drives = drives;
        be.markDirty();'''))

# 2 存储驱动器：存 9 格物品，统计占用
write("StorageDriveBlockEntity.java", gen(
 "StorageDriveBlockEntity", "Alpha1gBlockEntities.STORAGE_DRIVE",
 "存储驱动器 - 9 格物品存储，统计占用字节",
 [("tier","int","4"),("formatting","boolean","false"),("formatted","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int c = 0;
        for (int i=0;i<be.inventory.size();i++){ ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount(); }
        be.formatted = c;
        be.markDirty();''', inv=True))

# 3 网络控制器：供电与频道数
write("NetControllerBlockEntity.java", gen(
 "NetControllerBlockEntity", "Alpha1gBlockEntities.NET_CONTROLLER",
 "网络控制器 - 提供频道与能量，统计在线设备",
 [("channels","int","32"),("power","int","0"),("online","boolean","false"),("devices","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        be.power = Math.min(100000, be.power + 100);
        int cnt = 0;
        for (int dx=-6;dx<=6;dx++) for (int dy=-3;dy<=3;dy++) for (int dz=-6;dz<=6;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha1g")) cnt++;
        }
        be.devices = cnt; be.online = be.power > 0 && cnt > 0;
        be.markDirty();'''))

# 4 自动合成核心：处理合成任务队列
write("NetCraftCoreBlockEntity.java", gen(
 "NetCraftCoreBlockEntity", "Alpha1gBlockEntities.NET_CRAFT_CORE",
 "自动合成核心 - 维护任务队列，逐步完成合成",
 [("queued","int","0"),("progress","int","0"),("completed","int","0"),("speed","int","1")],
 '''        if (be.queued > 0) {
            be.progress += be.speed;
            if (be.progress >= 100) { be.progress = 0; be.queued--; be.completed++; be.markDirty(); }
        }'''))

# 5 合成处理器：加速合成核心
write("CraftingProcessorBlockEntity.java", gen(
 "CraftingProcessorBlockEntity", "Alpha1gBlockEntities.CRAFTING_PROCESSOR",
 "合成处理器 - 为邻近合成核心提供加速",
 [("boost","int","1"),("linked","boolean","false"),("cycles","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        boolean linked = false;
        for (int dx=-3;dx<=3;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-3;dz<=3;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof NetCraftCoreBlockEntity) linked = true;
        }
        be.linked = linked; if (linked) be.cycles++;
        be.markDirty();'''))

# 6 物品接口：缓冲输入输出
write("NetItemInterfaceBlockEntity.java", gen(
 "NetItemInterfaceBlockEntity", "Alpha1gBlockEntities.NET_ITEM_INTERFACE",
 "网络物品接口 - 9 格缓冲，统计吞吐",
 [("transferred","int","0"),("mode","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        be.transferred = c; be.markDirty();''', inv=True))

# 7 模式编码器：保存合成模式 ID
write("NetPatternEncoderBlockEntity.java", gen(
 "NetPatternEncoderBlockEntity", "Alpha1gBlockEntities.NET_PATTERN_ENCODER",
 "模式编码器 - 存储合成模式槽位与结果计数",
 [("patterns","int","0"),("encoded","int","0"),("slots","int","9")],
 '''        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++) if(!be.inventory.getStack(i).isEmpty()) c++;
        be.patterns = c; be.encoded = c; be.markDirty();''', inv=True))

# 8 频道路由器：分配频道
write("NetChannelRouterBlockEntity.java", gen(
 "NetChannelRouterBlockEntity", "Alpha1gBlockEntities.NET_CHANNEL_ROUTER",
 "频道路由器 - 分配网络频道，统计负载",
 [("channel","int","1"),("capacity","int","8"),("load","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha1g")) n++;
        }
        be.load = Math.min(be.capacity, n); be.markDirty();'''))

# 9 网络终端：显示状态
write("NetTerminalBlockEntity.java", gen(
 "NetTerminalBlockEntity", "Alpha1gBlockEntities.NET_TERMINAL",
 "网络终端 - 显示存储/合成/频道概览",
 [("view","int","0"),("refreshes","int","0"),("online","boolean","false")],
 '''        if (world.getTime() % 20 != 0) return;
        boolean any = false; int total = 0;
        for (int dx=-8;dx<=8;dx++) for (int dy=-4;dy<=4;dy++) for (int dz=-8;dz<=8;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof NetStorageCoreBlockEntity s) { total += s.getUsed(); any = true; }
        }
        be.online = any; be.refreshes++; be.markDirty();'''))

# 10 网络能量单元：储能供网络
write("NetEnergyCellBlockEntity.java", gen(
 "NetEnergyCellBlockEntity", "Alpha1gBlockEntities.NET_ENERGY_CELL",
 "网络能量单元 - 为网络设备储能供电",
 [("energy","int","0"),("capacity","int","100000"),("rate","int","100"),("discharged","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        be.energy = Math.min(be.capacity, be.energy + be.rate);
        if (be.energy >= be.capacity) be.discharged++;
        be.markDirty();'''))

print("alpha1g network entities done (10)")
