#!/usr/bin/env python3
"""build193a Redstone Mega: 8 redstone block entities, single version 1.20.1."""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha1d"
os.makedirs(base + "/entity", exist_ok=True)

def w(rel, content):
    open(os.path.join(base, rel), "w", encoding="utf-8", newline="\n").write(content)
    print("  wrote", rel)

HEAD = '''package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
'''

# 通用模板：一个可配置的红石输出设备
def simple_entity(cls, be_field, desc, tick_body, extra_fields, extra_read, extra_write):
    fields = "\n".join(f"    private {t} {n} = {d};" for n, t, d in extra_fields)
    reads = "\n".join(f"        this.{n} = nbt.{meth}(\"{n}\");" for n, meth in extra_read)
    writes = "\n".join(f"        nbt.put{meth}(\"{n}\", {n});" for n, meth in extra_write)
    return HEAD + f'''
/** build193a: {desc} */
public class {cls} extends BlockEntity {{
{fields}
    public {cls}(BlockPos pos, BlockState state) {{ super({be_field}, pos, state); }}

    public static void tick(World world, BlockPos pos, BlockState state, {cls} be) {{
        if (world.isClient) return;
{tick_body}
    }}

    @Override protected void writeNbt(NbtCompound nbt) {{
        super.writeNbt(nbt);
{writes}
    }}
    @Override public void readNbt(NbtCompound nbt) {{
        super.readNbt(nbt);
{reads}
    }}
}}
'''

# 1. 脉冲发生器
w("entity/PulseGeneratorBlockEntity.java", simple_entity(
    "PulseGeneratorBlockEntity", "Alpha1dBlockEntities.PULSE_GENERATOR",
    "脉冲发生器 - 按设定周期输出红石脉冲",
    '''        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.active) {
            be.active = true;
            be.remaining = be.duration;
            world.updateComparators(pos, state.getBlock());
        }
        if (be.active) {
            be.remaining--;
            if (be.remaining <= 0) { be.active = false; be.pulses++; be.markDirty(); }
        }''',
    [("active","boolean","false"),("duration","int","20"),("remaining","int","0"),("pulses","int","0")],
    [("active","getBoolean"),("duration","getInt"),("remaining","getInt"),("pulses","getInt")],
    [("active","Boolean"),("duration","Int"),("remaining","Int"),("pulses","Int")],
))

# 2. 分频器
w("entity/FrequencyDividerBlockEntity.java", simple_entity(
    "FrequencyDividerBlockEntity", "Alpha1dBlockEntities.FREQUENCY_DIVIDER",
    "分频器 - 每 N 个输入脉冲输出 1 次",
    '''        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.wasPowered) {
            be.counter++;
            if (be.counter >= be.divisor) { be.counter = 0; be.outputs++; }
        }
        be.wasPowered = power > 0;
        be.markDirty();''',
    [("divisor","int","4"),("counter","int","0"),("outputs","int","0"),("wasPowered","boolean","false")],
    [("divisor","getInt"),("counter","getInt"),("outputs","getInt"),("wasPowered","getBoolean")],
    [("divisor","Int"),("counter","Int"),("outputs","Int"),("wasPowered","Boolean")],
))

# 3. 计数器
w("entity/RedstoneCounterBlockEntity.java", simple_entity(
    "RedstoneCounterBlockEntity", "Alpha1dBlockEntities.REDSTONE_COUNTER",
    "计数器 - 记录输入脉冲次数，达上限归零",
    '''        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.wasPowered) {
            be.count++;
            if (be.count > be.limit) be.count = 0;
        }
        be.wasPowered = power > 0;
        be.markDirty();''',
    [("count","int","0"),("limit","int","15"),("wasPowered","boolean","false"),("cycles","int","0")],
    [("count","getInt"),("limit","getInt"),("wasPowered","getBoolean"),("cycles","getInt")],
    [("count","Int"),("limit","Int"),("wasPowered","Boolean"),("cycles","Int")],
))

# 4. 定时器
w("entity/RedstoneTimerBlockEntity.java", simple_entity(
    "RedstoneTimerBlockEntity", "Alpha1dBlockEntities.REDSTONE_TIMER",
    "定时器 - 触发后延时输出，然后自动关闭",
    '''        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.running) { be.running = true; be.remaining = be.delay; }
        if (be.running) {
            be.remaining--;
            if (be.remaining <= 0) { be.running = false; be.fired++; be.markDirty(); }
        }''',
    [("delay","int","100"),("remaining","int","0"),("running","boolean","false"),("fired","int","0")],
    [("delay","getInt"),("remaining","getInt"),("running","getBoolean"),("fired","getInt")],
    [("delay","Int"),("remaining","Int"),("running","Boolean"),("fired","Int")],
))

# 5. 信号放大器
w("entity/SignalAmplifierBlockEntity.java", simple_entity(
    "SignalAmplifierBlockEntity", "Alpha1dBlockEntities.SIGNAL_AMPLIFIER",
    "信号放大器 - 把弱红石信号按增益放大到 0-15",
    '''        int power = world.getReceivedRedstonePower(pos);
        be.input = power;
        be.output = Math.min(15, power * be.gain);
        be.amplified += be.output > power ? 1 : 0;
        if (be.output != be.lastOutput) {
            be.lastOutput = be.output;
            world.updateComparators(pos, state.getBlock());
            be.markDirty();
        }''',
    [("input","int","0"),("output","int","0"),("gain","int","2"),("lastOutput","int","0"),("amplified","int","0")],
    [("input","getInt"),("output","getInt"),("gain","getInt"),("lastOutput","getInt"),("amplified","getInt")],
    [("input","Int"),("output","Int"),("gain","Int"),("lastOutput","Int"),("amplified","Int")],
))

# 6. 逻辑处理器（与/或/异或/非，可切换）
w("entity/LogicProcessorBlockEntity.java", simple_entity(
    "LogicProcessorBlockEntity", "Alpha1dBlockEntities.LOGIC_PROCESSOR",
    "逻辑处理器 - 可切换 AND/OR/XOR/NAND 四模式",
    '''        int a = world.getReceivedRedstonePower(pos.west());
        int b = world.getReceivedRedstonePower(pos.east());
        boolean x = a > 0, y = b > 0;
        switch (be.mode) {
            case 0 -> be.output = (x && y) ? 15 : 0;      // AND
            case 1 -> be.output = (x || y) ? 15 : 0;      // OR
            case 2 -> be.output = (x ^ y) ? 15 : 0;       // XOR
            default -> be.output = (x && y) ? 0 : 15;     // NAND
        }
        be.evaluations++;
        if (be.output != be.lastOutput) {
            be.lastOutput = be.output;
            world.updateComparators(pos, state.getBlock());
            be.markDirty();
        }''',
    [("mode","int","0"),("output","int","0"),("lastOutput","int","0"),("evaluations","int","0")],
    [("mode","getInt"),("output","getInt"),("lastOutput","getInt"),("evaluations","getInt")],
    [("mode","Int"),("output","Int"),("lastOutput","Int"),("evaluations","Int")],
))

# 7. 无线红石发射器
w("entity/WirelessTransmitterBlockEntity.java", simple_entity(
    "WirelessTransmitterBlockEntity", "Alpha1dBlockEntities.WIRELESS_TRANSMITTER",
    "无线红石发射器 - 把红石信号编码为频道广播",
    '''        int power = world.getReceivedRedstonePower(pos);
        be.signal = power;
        be.txCount++;
        be.markDirty();''',
    [("channel","int","1"),("signal","int","0"),("txCount","int","0")],
    [("channel","getInt"),("signal","getInt"),("txCount","getInt")],
    [("channel","Int"),("signal","Int"),("txCount","Int")],
))

# 8. 无线红石接收器
w("entity/WirelessReceiverBlockEntity.java", simple_entity(
    "WirelessReceiverBlockEntity", "Alpha1dBlockEntities.WIRELESS_RECEIVER",
    "无线红石接收器 - 接收同频道发射器信号并输出",
    '''        if (world.getTime() % 20 != 0) return; // 降频，避免每 tick 扫 2 万格
        int best = 0;
        for (int dx = -16; dx <= 16; dx++) for (int dz = -16; dz <= 16; dz++) {
            for (int dy = -4; dy <= 16; dy++) {
                BlockEntity e = world.getBlockEntity(pos.add(dx, dy, dz));
                if (e instanceof WirelessTransmitterBlockEntity t
                        && t.getChannel() == be.channel && t.getSignal() > best) best = t.getSignal();
            }
        }
        be.signal = best;
        if (be.signal > 0) be.rxCount++;
        be.markDirty();''',
    [("channel","int","1"),("signal","int","0"),("rxCount","int","0")],
    [("channel","getInt"),("signal","getInt"),("rxCount","getInt")],
    [("channel","Int"),("signal","Int"),("rxCount","Int")],
))
# 给发射器加 getter（接收器要读 channel/signal）
p = os.path.join(base, "entity/WirelessTransmitterBlockEntity.java")
s = open(p, encoding="utf-8").read()
s = s.replace('    public WirelessTransmitterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.WIRELESS_TRANSMITTER, pos, state); }',
'''    public WirelessTransmitterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.WIRELESS_TRANSMITTER, pos, state); }
    public int getChannel() { return channel; }
    public int getSignal() { return signal; }''')
open(p, "w", encoding="utf-8", newline="\n").write(s)
print("  added transmitter getters")
print("alpha1d redstone entities done")
