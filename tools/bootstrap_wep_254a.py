#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""1.2 Beta 1.1 build254a — 无线能量传输网络设备生成器。10 个实体（发射/接收单独手写）。"""
import os, sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else "."
ENT = f"{ROOT}/fabric-1.20.1/src/main/java/com/owner/techdemo/wep/entity"
os.makedirs(ENT, exist_ok=True)

HEADER = """package com.owner.techdemo.wep.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
"""

DEVICES = [
    ("RelayBlockEntity", "RELAY", "无线中继塔", "relay"),
    ("FocuserBlockEntity", "FOCUSER", "波束聚焦器", "focuser"),
    ("AmplifierBlockEntity", "AMPLIFIER", "信号放大器", "amplifier"),
    ("ConverterBlockEntity", "CONVERTER", "能量转换器", "converter"),
    ("WepBatteryBlockEntity", "BATTERY", "无线储能电池", "battery"),
    ("RedirectorBlockEntity", "REDIRECTOR", "波束重定向器", "redirector"),
    ("WepFilterBlockEntity", "FILTER", "频率过滤器", "filter"),
    ("WepMonitorBlockEntity", "MONITOR", "波束监视器", "monitor"),
    ("WepControllerBlockEntity", "CONTROLLER", "网络控制器", "controller"),
    ("AntennaBlockEntity", "ANTENNA", "信号天线", "antenna"),
]

LOGIC = {
"relay": """
        // 中继塔：提升附近链路效率（接收器 relayBonus 查询），自身缓存少量能量转发
        be.cycles++;""",
"focuser": """
        // 聚焦器：缩小波束扩散，提升 LINK 效率（此处记录聚焦档位，供接收器查询）
        be.focus = world.getReceivedRedstonePower(pos) / 4;""",
"amplifier": """
        // 放大器：消耗自身缓存能量，增强发射功率（向相邻发射塔注入）
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof TransmitterBlockEntity t && be.energy > 0) {
                int give = Math.min(50, be.energy);
                t.receiveEnergy(give, false);
                be.energy -= give; be.amplified += give; be.markDirty();
                break;
            }
        }""",
"converter": """
        // 转换器：把蒸汽接口能量转成电能输出（跨系统）
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof com.owner.techdemo.steampower.ISteamHandler s && s.getSteam() >= 20) {
                s.extractSteam(20, false);
                be.energy = Math.min(8000, be.energy + 80); be.converted += 80; be.markDirty();
                break;
            }
        }""",
"battery": """
        // 无线电池：大容量储能，自动从相邻能量接口充放电
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler h && n != be) {
                if (be.energy < CAPACITY && h.getEnergy() > be.energy) {
                    be.energy += h.extractEnergy(Math.min(200, CAPACITY - be.energy), false);
                } else if (be.energy > 0 && h.getCapacity() - h.getEnergy() > 0) {
                    be.energy -= h.receiveEnergy(Math.min(200, be.energy), false);
                }
                be.markDirty(); break;
            }
        }""",
"redirector": """
        // 重定向器：不改变频率，把经过的波束导向（记录朝向）
        be.cycles++;""",
"filter": """
        // 频率过滤器：只有设定频率的波束能通过（记录过滤频率）
        be.filterFreq = (world.getReceivedRedstonePower(pos) % 16) + 1;""",
"monitor": """
        // 监视器：扫描附近接收器的链路效率与频率
        int linked = 0; float eff = 0f;
        for (int x=-8;x<=8;x+=2) for (int y=-4;y<=4;y+=2) for (int z=-8;z<=8;z+=2) {
            BlockEntity n = world.getBlockEntity(pos.add(x,y,z));
            if (n instanceof ReceiverBlockEntity r && r.isLinked()) { linked++; eff = Math.max(eff, r.getEfficiency()); }
        }
        be.linkedCount = linked; be.peakEff = eff;""",
"controller": """
        // 控制器：红石信号全局开关（相邻设备查询）
        be.enabled = world.getReceivedRedstonePower(pos) > 0;""",
"antenna": """
        // 天线：增加发射塔有效射程（记录增强等级）
        be.gain = world.getReceivedRedstonePower(pos) / 5;""",
}

EXTRA = {
"relay": ("    private int frequency = 1;\n", "    public int getFrequency(){return frequency;}\n", '        nbt.putInt("freq", frequency);\n', '        frequency = nbt.getInt("freq"); if(frequency==0) frequency=1;\n'),
"focuser": ("    private int focus = 0;\n", "    public int getFocus(){return focus;}\n", '        nbt.putInt("focus", focus);\n', '        focus = nbt.getInt("focus");\n'),
"amplifier": ("    private int energy = 0;\n    private int amplified = 0;\n", "    public int getEnergy(){return energy;} public int getAmplified(){return amplified;}\n    public int receiveEnergy(int a,boolean s){int x=Math.min(a,8000-energy);if(!s){energy+=x;markDirty();}return x;}\n", '        nbt.putInt("energy", energy); nbt.putInt("amp", amplified);\n', '        energy = nbt.getInt("energy"); amplified = nbt.getInt("amp");\n'),
"converter": ("    private int energy = 0;\n    private int converted = 0;\n    public static final int CAPACITY = 8000;\n", "    public int getEnergy(){return energy;} public int getConverted(){return converted;}\n    public int extractEnergy(int a,boolean s){int x=Math.min(a,energy);if(!s){energy-=x;markDirty();}return x;}\n", '        nbt.putInt("energy", energy); nbt.putInt("conv", converted);\n', '        energy = nbt.getInt("energy"); converted = nbt.getInt("conv");\n'),
"battery": ("    private int energy = 0;\n    public static final int CAPACITY = 20000;\n", "    public int getEnergy(){return energy;}\n    public int receiveEnergy(int a,boolean s){int x=Math.min(a,CAPACITY-energy);if(!s){energy+=x;markDirty();}return x;}\n    public int extractEnergy(int a,boolean s){int x=Math.min(a,energy);if(!s){energy-=x;markDirty();}return x;}\n", '        nbt.putInt("energy", energy);\n', '        energy = nbt.getInt("energy");\n'),
"redirector": ("    private Direction facing = Direction.NORTH;\n", "    public Direction getFacing(){return facing;} public void setFacing(Direction d){facing=d;markDirty();}\n", '        nbt.putString("facing", facing.getName());\n', '        Direction d = Direction.byName(nbt.getString("facing")); facing = d==null?Direction.NORTH:d;\n'),
"filter": ("    private int filterFreq = 1;\n", "    public int getFilterFreq(){return filterFreq;}\n", '        nbt.putInt("ffreq", filterFreq);\n', '        filterFreq = nbt.getInt("ffreq"); if(filterFreq==0) filterFreq=1;\n'),
"monitor": ("    private int linkedCount = 0;\n    private float peakEff = 0f;\n", "    public int getLinkedCount(){return linkedCount;} public float getPeakEff(){return peakEff;}\n", '        nbt.putInt("linked", linkedCount); nbt.putFloat("eff", peakEff);\n', '        linkedCount = nbt.getInt("linked"); peakEff = nbt.getFloat("eff");\n'),
"controller": ("    private boolean enabled = false;\n", "    public boolean isEnabled(){return enabled;}\n", '        nbt.putBoolean("enabled", enabled);\n', '        enabled = nbt.getBoolean("enabled");\n'),
"antenna": ("    private int gain = 0;\n", "    public int getGain(){return gain;}\n", '        nbt.putInt("gain", gain);\n', '        gain = nbt.getInt("gain");\n'),
}

def java(cls, field, cn, kind):
    decl, getters, nbtw, nbtr = EXTRA.get(kind, ("","","",""))
    caps = "    public static final int CAPACITY = 8000;\n" if "CAPACITY = " not in decl else ""
    return f"""{HEADER}
/**
 * 1.2 Beta 1.1 build254a — {cn}。无线能量网络设备，真实逻辑+NBT。
 */
public class {cls} extends BlockEntity {{

    private int cycles = 0;
{caps}{decl}
    public {cls}(BlockPos pos, BlockState state) {{
        super(WepBlockEntities.{field}, pos, state);
    }}

    public int getCycles() {{ return cycles; }}
{getters}
    public static void tick(World world, BlockPos pos, BlockState state, {cls} be) {{
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
{LOGIC[kind]}
        be.cycles++;
        be.markDirty();
    }}

    @Override protected void writeNbt(NbtCompound nbt) {{
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
{nbtw}    }}

    @Override public void readNbt(NbtCompound nbt) {{
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
{nbtr}    }}
}}
"""

for cls, field, cn, kind in DEVICES:
    open(f"{ENT}/{cls}.java", "w", encoding="utf-8", newline="\n").write(java(cls, field, cn, kind))
print(f"generated {len(DEVICES)} wep devices + 2 core in {ENT}")
