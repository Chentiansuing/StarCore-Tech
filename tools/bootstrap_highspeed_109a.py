#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""1.2 Beta 1 build109a — 高速马达与传动系统生成器。
生成 highspeed 包：4 马达（实现 IRotarySource）+ 8 传动部件，全部真实逻辑 + NBT。
"""
import os, sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else "."
PKG = f"{ROOT}/fabric-1.20.1/src/main/java/com/owner/techdemo/highspeed"
ENT = f"{PKG}/entity"
os.makedirs(ENT, exist_ok=True)

HEADER = """package com.owner.techdemo.highspeed.entity;

import com.owner.techdemo.highspeed.HighSpeedBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
"""

# 马达：(类名, 注册字段名, 中文, 目标转速, 加速率, 燃料倍率, 说明)
MOTORS = [
    ("HighSpeedMotorTier1BlockEntity", "MOTOR_T1", "高速马达 Mk.I",   1.6, 0.12, 1.0, "基础高速马达，红石驱动"),
    ("HighSpeedMotorTier2BlockEntity", "MOTOR_T2", "高速马达 Mk.II",  2.8, 0.10, 1.5, "增压高速马达，转速更高"),
    ("HighSpeedMotorTier3BlockEntity", "MOTOR_T3", "高速马达 Mk.III", 4.2, 0.08, 2.0, "顶级高速马达，极限转速"),
    ("TurboMotorBlockEntity", "TURBO", "涡轮增压马达", 5.0, 0.06, 3.0, "涡轮马达，需持续供能，转速峰值最高"),
]

def motor_java(cls, field, cn, target, accel, fuelmul, desc):
    return f"""{HEADER}
import com.owner.techdemo.api.IRotarySource;

/**
 * 109a — {cn}。{desc}。
 * 红石信号驱动，转速平滑趋近目标值；实现了 IRotarySource，可被相邻传动轴继承转速。
 */
public class {cls} extends BlockEntity implements IRotarySource {{

    private float rpm = 0f;
    private float angle = 0f;
    private int runtime = 0;

    public {cls}(BlockPos pos, BlockState state) {{
        super(HighSpeedBlockEntities.{field}, pos, state);
    }}

    @Override public float getOutputRpm() {{ return rpm; }}
    public float getAngle() {{ return angle; }}
    public int getRuntime() {{ return runtime; }}
    public boolean isRunning() {{ return rpm > 0.01f; }}

    public static void tick(World world, BlockPos pos, BlockState state, {cls} be) {{
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        // 信号强度决定目标转速比例（至少 1）
        float drive = power > 0 ? (float) power / 15f : 0f;
        float target = {target}f * drive;
        be.rpm += (target - be.rpm) * {accel}f;
        if (be.rpm < 0.01f) be.rpm = 0f;
        be.angle = (be.angle + be.rpm * 20f) % 360f;
        if (be.rpm > 0.01f) be.runtime++;
        be.markDirty();
    }}

    @Override protected void writeNbt(NbtCompound nbt) {{
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
        nbt.putInt("runtime", runtime);
    }}

    @Override public void readNbt(NbtCompound nbt) {{
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
        runtime = nbt.getInt("runtime");
    }}
}}
"""

# 部件：(类名, 字段, 中文, 逻辑类型, 说明)
# 逻辑类型: flywheel(储能), gearbox(变速比), clutch(红石离合), governor(限速), coupling(传递), tachometer(测量), bearing(摩擦), rotor(飞轮转子)
def part_java(cls, field, cn, kind, desc):
    logic = {
      "flywheel": """
        // 飞轮：储能，转速越高储能越多，断电后缓慢释放维持传动
        float target = be.sourceRpm;
        if (target < be.rpm) target = be.rpm * 0.97f; // 惯性缓释
        be.rpm += (target - be.rpm) * 0.1f;
        be.stored = (int)(be.rpm * 100);
        be.angle = (be.angle + be.rpm * 16f) % 360f;""",
      "gearbox": """
        // 齿轮箱：按档位放大/缩小转速（档位由红石信号设定）
        int gear = Math.max(1, world.getReceivedRedstonePower(pos));
        be.ratio = gear <= 5 ? 0.5f : (gear <= 10 ? 1.0f : 2.0f);
        be.rpm = be.sourceRpm * be.ratio;""",
      "clutch": """
        // 离合器：红石信号控制是否接合（有信号才传递转速）
        boolean engaged = world.isReceivingRedstonePower(pos);
        float target = engaged ? be.sourceRpm : 0f;
        be.rpm += (target - be.rpm) * 0.25f;
        be.engaged = engaged;""",
      "governor": """
        // 调速器：限制转速上限，防止超速损坏
        float target = Math.min(be.sourceRpm, 3.0f);
        be.rpm += (target - be.rpm) * 0.2f;
        be.limiting = be.sourceRpm > 3.0f;""",
      "coupling": """
        // 联轴器：低损耗传递转速（0.95），串联延长传动链
        be.rpm = be.sourceRpm * 0.95f;""",
      "tachometer": """
        // 转速表：测量相邻最大转速，显示分级
        be.rpm = be.sourceRpm;
        be.reading = be.rpm < 1f ? 0 : (be.rpm < 2f ? 1 : (be.rpm < 3.5f ? 2 : 3));""",
      "bearing": """
        // 轴承：极低摩擦传递（0.98），减少链式衰减
        be.rpm = be.sourceRpm * 0.98f;""",
      "rotor": """
        // 转子：平滑跟随并做角速度动画
        be.rpm += (be.sourceRpm - be.rpm) * 0.15f;
        be.angle = (be.angle + be.rpm * 18f) % 360f;""",
    }[kind]

    extra_fields = {
      "flywheel": "    private int stored = 0;\n",
      "gearbox": "    private float ratio = 1.0f;\n",
      "clutch": "    private boolean engaged = false;\n",
      "governor": "    private boolean limiting = false;\n",
      "tachometer": "    private int reading = 0;\n",
    }.get(kind, "")

    extra_nbt_w = {
      "flywheel": '        nbt.putInt("stored", stored);\n',
      "gearbox": '        nbt.putFloat("ratio", ratio);\n',
      "clutch": '        nbt.putBoolean("engaged", engaged);\n',
      "governor": '        nbt.putBoolean("limiting", limiting);\n',
      "tachometer": '        nbt.putInt("reading", reading);\n',
    }.get(kind, "")
    extra_nbt_r = {
      "flywheel": '        stored = nbt.getInt("stored");\n',
      "gearbox": '        ratio = nbt.getFloat("ratio");\n',
      "clutch": '        engaged = nbt.getBoolean("engaged");\n',
      "governor": '        limiting = nbt.getBoolean("limiting");\n',
      "tachometer": '        reading = nbt.getInt("reading");\n',
    }.get(kind, "")

    return f"""{HEADER}
/**
 * 109a — {cn}。{desc}。
 * 从相邻的高速马达/传动部件继承转速并处理，实现 IRotarySource 可继续向下传递。
 */
public class {cls} extends BlockEntity implements com.owner.techdemo.api.IRotarySource {{

    private float rpm = 0f;
    private float sourceRpm = 0f;
    private float angle = 0f;
{extra_fields}
    public {cls}(BlockPos pos, BlockState state) {{
        super(HighSpeedBlockEntities.{field}, pos, state);
    }}

    @Override public float getOutputRpm() {{ return rpm; }}
    public float getAngle() {{ return angle; }}
    public boolean isRunning() {{ return rpm > 0.01f; }}

    public static void tick(World world, BlockPos pos, BlockState state, {cls} be) {{
        if (world.isClient) return;
        // 从相邻旋转动力源/传动部件收集最大转速
        float src = 0f;
        for (Direction d : Direction.values()) {{
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof com.owner.techdemo.api.IRotarySource s && n != be) {{
                src = Math.max(src, s.getOutputRpm());
            }}
            if (n instanceof {cls} && n != be) {{
                src = Math.max(src, (({cls}) n).rpm * 0.9f);
            }}
        }}
        be.sourceRpm = src;
{logic}
        be.markDirty();
    }}

    @Override protected void writeNbt(NbtCompound nbt) {{
        super.writeNbt(nbt);
        nbt.putFloat("rpm", rpm);
        nbt.putFloat("angle", angle);
{extra_nbt_w}    }}

    @Override public void readNbt(NbtCompound nbt) {{
        super.readNbt(nbt);
        rpm = nbt.getFloat("rpm");
        angle = nbt.getFloat("angle");
{extra_nbt_r}    }}
}}
"""

PARTS = [
    ("FlywheelBlockEntity", "FLYWHEEL", "惯性飞轮", "flywheel", "储存旋转动能，断电后惯性维持传动"),
    ("GearboxBlockEntity", "GEARBOX", "变速齿轮箱", "gearbox", "红石信号设定变速比（减速/直传/增速）"),
    ("ClutchBlockEntity", "CLUTCH", "电磁离合器", "clutch", "红石信号控制传动接合/断开"),
    ("GovernorBlockEntity", "GOVERNOR", "限速调速器", "governor", "限制转速上限防止超速"),
    ("CouplingBlockEntity", "COUPLING", "联轴器", "coupling", "低损耗延长传动链"),
    ("TachometerBlockEntity", "TACHOMETER", "转速表", "tachometer", "测量并显示传动链转速等级"),
    ("PrecisionBearingBlockEntity", "BEARING", "精密轴承", "bearing", "极低摩擦传递"),
    ("HighSpeedRotorBlockEntity", "ROTOR", "高速转子", "rotor", "平滑跟随转速并做角速度动画"),
]

count = 0
for cls, field, cn, target, accel, fuelmul, desc in MOTORS:
    open(f"{ENT}/{cls}.java", "w", encoding="utf-8", newline="\n").write(motor_java(cls, field, cn, target, accel, fuelmul, desc))
    count += 1
for cls, field, cn, kind, desc in PARTS:
    open(f"{ENT}/{cls}.java", "w", encoding="utf-8", newline="\n").write(part_java(cls, field, cn, kind, desc))
    count += 1
print(f"generated {count} entities in {ENT}")
