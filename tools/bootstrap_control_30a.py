#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""1.2 Beta 1.1 build30a — 中央监控台辅助设备生成器。9 个实体，各有真实逻辑+NBT。"""
import os, sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else "."
ENT = f"{ROOT}/fabric-1.20.1/src/main/java/com/owner/techdemo/control/entity"
os.makedirs(ENT, exist_ok=True)

HEADER = """package com.owner.techdemo.control.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.steampower.ISteamHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
"""

# (类, 字段, 中文, 类型)
DEVICES = [
    ("SensorNodeBlockEntity", "SENSOR", "传感器节点", "sensor"),
    ("StatusDisplayBlockEntity", "DISPLAY", "状态显示屏", "display"),
    ("AlarmBlockEntity", "ALARM", "报警器", "alarm"),
    ("PowerMeterBlockEntity", "POWER_METER", "能量表", "power"),
    ("SteamGaugeBlockEntity", "STEAM_GAUGE", "蒸汽压力表", "steam"),
    ("RpmMeterBlockEntity", "RPM_METER", "转速表", "rpm"),
    ("RedstoneBridgeBlockEntity", "BRIDGE", "红石信号桥", "bridge"),
    ("NetworkHubBlockEntity", "HUB", "数据中枢", "hub"),
    ("DataLoggerBlockEntity", "LOGGER", "数据记录器", "logger"),
]

LOGIC = {
"sensor": """
        // 传感器：扫描相邻设备，读出第一个找到的接口数值
        int val = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler e) { val = e.getEnergy(); be.kind = 0; break; }
            if (n instanceof ISteamHandler s) { val = s.getSteam(); be.kind = 1; break; }
            if (n instanceof IRotarySource r) { val = (int)(r.getOutputRpm()*100); be.kind = 2; break; }
        }
        be.value = val;""",
"display": """
        // 显示屏：从相邻传感器/任意接口读取并显示（取最大）
        int v = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity s) v = Math.max(v, s.getValue());
            if (n instanceof IEnergyHandler e) v = Math.max(v, e.getEnergy());
            if (n instanceof ISteamHandler s) v = Math.max(v, s.getSteam());
        }
        be.value = v;""",
"alarm": """
        // 报警器：相邻能量/蒸汽低于 10% 或转速超速时触发
        boolean alert = false;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler e && e.getCapacity() > 0 && e.getEnergy()*100/e.getCapacity() < 10) alert = true;
            if (n instanceof ISteamHandler s && s.getCapacity() > 0 && s.getSteam()*100/s.getCapacity() < 10) alert = true;
            if (n instanceof IRotarySource r && r.getOutputRpm() > 4.5f) alert = true;
        }
        be.alerting = alert;
        if (alert) be.alerts++;""",
"power": """
        // 能量表：统计相邻 5 格能量总量（采样）
        int total = 0;
        for (int x=-2;x<=2;x++) for (int y=-1;y<=1;y++) for (int z=-2;z<=2;z++) {
            BlockEntity n = world.getBlockEntity(pos.add(x,y,z));
            if (n instanceof IEnergyHandler e) total += e.getEnergy();
        }
        be.value = total;""",
"steam": """
        // 蒸汽表：统计相邻 5 格蒸汽总量
        int total = 0;
        for (int x=-2;x<=2;x++) for (int y=-1;y<=1;y++) for (int z=-2;z<=2;z++) {
            BlockEntity n = world.getBlockEntity(pos.add(x,y,z));
            if (n instanceof ISteamHandler s) total += s.getSteam();
        }
        be.value = total;""",
"rpm": """
        // 转速表：相邻峰值转速
        float peak = 0f;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IRotarySource r) peak = Math.max(peak, r.getOutputRpm());
        }
        be.value = (int)(peak*100);""",
"bridge": """
        // 红石桥：把相邻仪表数值线性映射到红石输出强度（0-15）
        int v = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity s) v = Math.max(v, s.getValue());
            if (n instanceof PowerMeterBlockEntity m) v = Math.max(v, m.getValue());
        }
        be.value = Math.min(15, v / 100);""",
"hub": """
        // 数据中枢：汇总相邻所有传感器/仪表读数之和
        int sum = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity s) sum += s.getValue();
            if (n instanceof PowerMeterBlockEntity m) sum += m.getValue();
            if (n instanceof SteamGaugeBlockEntity g) sum += g.getValue();
            if (n instanceof RpmMeterBlockEntity r) sum += r.getValue();
        }
        be.value = sum;""",
"logger": """
        // 数据记录器：记录历史峰值
        int cur = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler e) cur = Math.max(cur, e.getEnergy());
            if (n instanceof ISteamHandler s) cur = Math.max(cur, s.getSteam());
        }
        if (cur > be.peak) be.peak = cur;
        be.value = cur;""",
}

EXTRA = {
 "sensor": ("    private int kind = 0;\n", '        nbt.putInt("kind", kind);\n', '        kind = nbt.getInt("kind");\n'),
 "alarm": ("    private boolean alerting = false;\n    private int alerts = 0;\n", '        nbt.putBoolean("alert", alerting);\n        nbt.putInt("alerts", alerts);\n', '        alerting = nbt.getBoolean("alert");\n        alerts = nbt.getInt("alerts");\n'),
 "logger": ("    private int peak = 0;\n", '        nbt.putInt("peak", peak);\n', '        peak = nbt.getInt("peak");\n'),
}

def java(cls, field, cn, kind):
    extra_decl, extra_w, extra_r = EXTRA.get(kind, ("","",""))
    extra_getters = ""
    if kind == "sensor": extra_getters = "    public int getKind() { return kind; }\n"
    if kind == "alarm": extra_getters = "    public boolean isAlerting() { return alerting; }\n    public int getAlerts() { return alerts; }\n"
    if kind == "logger": extra_getters = "    public int getPeak() { return peak; }\n"
    return f"""{HEADER}
/**
 * 1.2 Beta 1.1 build30a — {cn}。参与中央监控网络，真实读取相邻系统数据。
 */
public class {cls} extends BlockEntity {{

    private int value = 0;
{extra_decl}
    public {cls}(BlockPos pos, BlockState state) {{
        super(ControlBlockEntities.{field}, pos, state);
    }}

    public int getValue() {{ return value; }}
{extra_getters}
    public static void tick(World world, BlockPos pos, BlockState state, {cls} be) {{
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
{LOGIC[kind]}
        be.markDirty();
    }}

    @Override protected void writeNbt(NbtCompound nbt) {{
        super.writeNbt(nbt);
        nbt.putInt("value", value);
{extra_w}    }}

    @Override public void readNbt(NbtCompound nbt) {{
        super.readNbt(nbt);
        value = nbt.getInt("value");
{extra_r}    }}
}}
"""

for cls, field, cn, kind in DEVICES:
    open(f"{ENT}/{cls}.java", "w", encoding="utf-8", newline="\n").write(java(cls, field, cn, kind))
print(f"generated {len(DEVICES)} control devices in {ENT}")
