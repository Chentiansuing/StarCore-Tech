#!/usr/bin/env python3
"""build203a Precision Control & Logistics Timing (Create-inspired, pure tech).
9 block entities with real logic. Single version 1.20.1. IDs pre-checked unique.
"""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha1e"
os.makedirs(base + "/entity", exist_ok=True)

def w(rel, content):
    open(os.path.join(base, rel), "w", encoding="utf-8", newline="\n").write(content)
    print("  wrote", rel)

HEAD = '''package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

'''

def entity(cls, be, desc, fields, tick, methods="", extra=""):
    fdecl = "\n".join(f"    private {t} {n} = {d};" for n,t,d in fields)
    reads = "\n".join(f"        this.{n} = nbt.{m}(\"{n}\");" for n,m in [(n, 'getBoolean' if t=='boolean' else 'getInt') for n,t,d in fields])
    writes = "\n".join(f"        nbt.put{m}(\"{n}\", {n});" for n,m in [(n, 'Boolean' if t=='boolean' else 'Int') for n,t,d in fields])
    inv = "    public final SimpleInventory inventory = new SimpleInventory(9);\n" if 'INV' in extra else ""
    inv_r = "        if (nbt.contains(\"Inventory\", 9)) inventory.readNbtList(nbt.getList(\"Inventory\", 10));\n" if 'INV' in extra else ""
    inv_w = "        nbt.put(\"Inventory\", inventory.toNbtList());\n" if 'INV' in extra else ""
    return HEAD + f'''/** build203a: {desc} */
public class {cls} extends BlockEntity {{
{inv}{fdecl}{extra}
    public {cls}(BlockPos pos, BlockState state) {{ super({be}, pos, state); }}
{methods}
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

# 1 物品阈值开关：数容器内物品，达到阈值输出红石
w("entity/ItemThresholdSwitchBlockEntity.java", entity(
 "ItemThresholdSwitchBlockEntity","Alpha1eBlockEntities.ITEM_THRESHOLD_SWITCH",
 "物品阈值开关 - 数上方容器物品，达阈值输出红石",
 [("threshold","int","32"),("count","int","0"),("output","int","0")],
 '''        if (world.getTime() % 10 != 0) return;
        Inventory inv = net.minecraft.inventory.InventoryHelper.getInventory(world, pos.up());
        int c = 0;
        if (inv != null) for (int i = 0; i < inv.size(); i++) { ItemStack s = inv.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        be.count = c;
        be.output = c >= be.threshold ? 15 : 0;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();''',
 '''    public int getThreshold() { return threshold; }
    public void setThreshold(int v) { this.threshold = v; markDirty(); }
    public int getCount() { return count; }
    public int getOutput() { return output; }''', extra="INV"))

# 2 序列器：按步长循环输出 0/15 的 16 步序列
w("entity/SequencerBlockEntity.java", entity(
 "SequencerBlockEntity","Alpha1eBlockEntities.SEQUENCER",
 "红石序列器 - 16 步时序，每 stepTicks 推进一步，按位图输出",
 [("stepTicks","int","10"),("step","int","0"),("pattern","int","0xAAAA"),("cycles","int","0")],
 '''        if (world.getTime() % be.stepTicks != 0) return;
        be.step = (be.step + 1) % 16;
        if (be.step == 0) be.cycles++;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();''',
 '''    public int getStepTicks() { return stepTicks; }
    public void setStepTicks(int v) { this.stepTicks = Math.max(1, v); markDirty(); }
    public int getStep() { return step; }
    public void setPattern(int v) { this.pattern = v; markDirty(); }
    public int getPattern() { return pattern; }
    public int getCycles() { return cycles; }
    public boolean isStepOn() { return ((pattern >> step) & 1) == 1; }'''))

# 3 物品计数器：统计经过的物品件数
w("entity/ItemCounterBlockEntity.java", entity(
 "ItemCounterBlockEntity","Alpha1eBlockEntities.ITEM_COUNTER",
 "物品计数器 - 统计漏斗/管道送入的物品总件数",
 [("total","int","0"),("recent","int","0"),("limit","int","1000")],
 '''        if (world.getTime() % 20 != 0) return;
        Inventory inv = net.minecraft.inventory.InventoryHelper.getInventory(world, pos.down());
        int c = 0;
        if (inv != null) for (int i = 0; i < inv.size(); i++) { ItemStack s = inv.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        if (c != be.recent) { be.total += Math.max(0, c - be.recent); be.recent = c; be.markDirty(); }''',
 '''    public int getTotal() { return total; }
    public int getRecent() { return recent; }
    public int getLimit() { return limit; }
    public void setLimit(int v) { this.limit = v; markDirty(); }''', extra="INV"))

# 4 流量阀：限制通过速率（每 N tick 放行 1 个）
w("entity/FlowValveBlockEntity.java", entity(
 "FlowValveBlockEntity","Alpha1eBlockEntities.FLOW_VALVE",
 "流量阀 - 每 interval tick 只放行 1 件物品",
 [("interval","int","20"),("cooldown","int","0"),("passed","int","0")],
 '''        if (be.cooldown > 0) { be.cooldown--; return; }
        if (!be.inventory.getStack(0).isEmpty()) {
            be.inventory.getStack(0).decrement(1);
            be.cooldown = be.interval;
            be.passed++;
            be.markDirty();
        }''',
 '''    public int getInterval() { return interval; }
    public void setInterval(int v) { this.interval = Math.max(1, v); markDirty(); }
    public int getPassed() { return passed; }''', extra="INV"))

# 5 脉冲编码器：把红石强度编码成 4 位二进制并输出计数
w("entity/PulseEncoderBlockEntity.java", entity(
 "PulseEncoderBlockEntity","Alpha1eBlockEntities.PULSE_ENCODER",
 "脉冲编码器 - 读取输入强度编码为 BCD，输出对应脉冲串",
 [("input","int","0"),("encoded","int","0"),("emitted","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        be.input = world.getReceivedRedstonePower(pos);
        int v = Math.max(0, Math.min(15, be.input));
        be.encoded = ((v / 8) % 2) * 1000 + ((v / 4) % 2) * 100 + ((v / 2) % 2) * 10 + (v % 2);
        if (be.input > 0) be.emitted++;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();''',
 '''    public int getInput() { return input; }
    public int getEncoded() { return encoded; }
    public int getEmitted() { return emitted; }'''))

# 6 循环计时器：自定义周期，循环输出
w("entity/CycleTimerBlockEntity.java", entity(
 "CycleTimerBlockEntity","Alpha1eBlockEntities.CYCLE_TIMER",
 "循环计时器 - 在 period 内 onTicks 时间输出高电平",
 [("period","int","200"),("onTicks","int","100"),("elapsed","int","0"),("cycles","int","0")],
 '''        be.elapsed++;
        if (be.elapsed >= be.period) { be.elapsed = 0; be.cycles++; be.markDirty(); }''',
 '''    public int getPeriod() { return period; }
    public void setPeriod(int v) { this.period = Math.max(2, v); markDirty(); }
    public int getOnTicks() { return onTicks; }
    public void setOnTicks(int v) { this.onTicks = Math.max(0, Math.min(period, v)); markDirty(); }
    public int getElapsed() { return elapsed; }
    public boolean isOn() { return elapsed < onTicks; }
    public int getCycles() { return cycles; }'''))

# 7 库存监视器：监视自身 inventory 总量，输出比例
w("entity/StockMonitorBlockEntity.java", entity(
 "StockMonitorBlockEntity","Alpha1eBlockEntities.STOCK_MONITOR",
 "库存监视器 - 按库存占比输出 0-15 红石（Create 阈值开关思路）",
 [("capacity","int","576"),("ratio","int","0")],
 '''        if (world.getTime() % 10 != 0) return;
        int c = 0;
        for (int i = 0; i < be.inventory.size(); i++) { ItemStack s = be.inventory.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        be.ratio = (int) Math.min(15L, (long) c * 15 / Math.max(1, be.capacity));
        world.updateComparators(pos, state.getBlock());
        be.markDirty();''',
 '''    public int getCapacity() { return capacity; }
    public int getRatio() { return ratio; }
    public int getCount() { int c=0; for (int i=0;i<inventory.size();i++){ItemStack s=inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();} return c; }''', extra="INV"))

# 8 物品请求终端：监听需求信号，空了发请求计数
w("entity/ItemRequestTerminalBlockEntity.java", entity(
 "ItemRequestTerminalBlockEntity","Alpha1eBlockEntities.ITEM_REQUEST_TERMINAL",
 "物品请求终端 - 库存低于阈值时累计请求次数并输出信号",
 [("minStock","int","8"),("requests","int","0"),("signal","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int c = 0;
        for (int i = 0; i < be.inventory.size(); i++) { ItemStack s = be.inventory.getStack(i); if (!s.isEmpty()) c += s.getCount(); }
        be.signal = c < be.minStock ? 15 : 0;
        if (be.signal > 0) be.requests++;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();''',
 '''    public int getMinStock() { return minStock; }
    public void setMinStock(int v) { this.minStock = v; markDirty(); }
    public int getRequests() { return requests; }
    public int getSignal() { return signal; }''', extra="INV"))

# 9 转速表：模拟传动网络转速（根据相邻传动方块数）
w("entity/StressGaugeBlockEntity.java", entity(
 "StressGaugeBlockEntity","Alpha1eBlockEntities.STRESS_GAUGE",
 "转速/应力表 - 统计相邻传动部件，显示网络负载",
 [("neighbors","int","0"),("speed","int","0"),("peak","int","0")],
 '''        if (world.getTime() % 20 != 0) return;
        int n = 0;
        for (Direction d : Direction.values()) {
            BlockPos p = pos.offset(d);
            String name = world.getBlockState(p).getBlock().getTranslationKey().toLowerCase();
            if (name.contains("gear") || name.contains("shaft") || name.contains("axle") || name.contains("cable")) n++;
        }
        be.neighbors = n;
        be.speed = Math.min(256, n * 16);
        if (be.speed > be.peak) be.peak = be.speed;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();''',
 '''    public int getNeighbors() { return neighbors; }
    public int getSpeed() { return speed; }
    public int getPeak() { return peak; }'''))

print("alpha1e control entities done (9)")
