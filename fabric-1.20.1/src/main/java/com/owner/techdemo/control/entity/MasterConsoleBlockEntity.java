package com.owner.techdemo.control.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.steampower.ISteamHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build30a — 中央控制台（全系统仪表盘）。
 *
 * 周期性扫描范围内所有公开接口设备：
 *   IEnergyHandler（能量网）→ 总能量/容量
 *   ISteamHandler（蒸汽网）→ 总蒸汽/容量
 *   IRotarySource（传动链）→ 峰值转速/动力设备数
 * 把前面所有独立系统汇总成一个可查看的监控中心。
 */
public class MasterConsoleBlockEntity extends BlockEntity {

    private int energyTotal = 0, energyCap = 0, energyNodes = 0;
    private int steamTotal = 0, steamCap = 0, steamNodes = 0;
    private float peakRpm = 0f; private int rotaryNodes = 0;
    private int scanRadius = 12;
    private int ticks = 0;

    public MasterConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.CONSOLE, pos, state);
    }

    public int getEnergyTotal() { return energyTotal; }
    public int getEnergyCap() { return energyCap; }
    public int getEnergyNodes() { return energyNodes; }
    public int getSteamTotal() { return steamTotal; }
    public int getSteamCap() { return steamCap; }
    public int getSteamNodes() { return steamNodes; }
    public float getPeakRpm() { return peakRpm; }
    public int getRotaryNodes() { return rotaryNodes; }
    public int getScanRadius() { return scanRadius; }
    public void setScanRadius(int r) { this.scanRadius = Math.max(4, Math.min(24, r)); markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, MasterConsoleBlockEntity be) {
        if (world.isClient) return;
        if (++be.ticks % 20 != 0) return; // 每秒扫描一次

        int eT = 0, eC = 0, eN = 0, sT = 0, sC = 0, sN = 0, rN = 0;
        float pR = 0f;
        int R = be.scanRadius;
        // 1.2.1-prerelease2 性能: 原 pos.add() 每秒 new 出上千个 BlockPos，改用 Mutable 复用。
        net.minecraft.util.math.BlockPos.Mutable scanPos = new net.minecraft.util.math.BlockPos.Mutable();
        for (int dx = -R; dx <= R; dx += 2) {
            for (int dy = -4; dy <= 4; dy += 2) {
                for (int dz = -R; dz <= R; dz += 2) {
                    scanPos.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    BlockEntity other = world.getBlockEntity(scanPos);
                    if (other == null || other == be) continue;
                    if (other instanceof IEnergyHandler e) {
                        eT += e.getEnergy(); eC += e.getCapacity(); eN++;
                    }
                    if (other instanceof ISteamHandler s) {
                        sT += s.getSteam(); sC += s.getCapacity(); sN++;
                    }
                    if (other instanceof IRotarySource r && r.isOutputting()) {
                        pR = Math.max(pR, r.getOutputRpm()); rN++;
                    }
                }
            }
        }
        be.energyTotal = eT; be.energyCap = eC; be.energyNodes = eN;
        be.steamTotal = sT; be.steamCap = sC; be.steamNodes = sN;
        be.peakRpm = pR; be.rotaryNodes = rN;
        be.markDirty();
    }

    /** 系统健康度 0-100：综合各网络负载 */
    public int getHealth() {
        int score = 100;
        if (energyCap > 0 && energyTotal * 100 / Math.max(1, energyCap) < 10) score -= 20; // 电网空虚
        if (steamCap > 0 && steamTotal * 100 / Math.max(1, steamCap) < 10) score -= 20;  // 蒸汽不足
        if (peakRpm > 4.5f) score -= 15; // 超速预警
        if (energyNodes + steamNodes + rotaryNodes == 0) score = 0; // 无设备
        return Math.max(0, score);
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("eT", energyTotal); nbt.putInt("eC", energyCap); nbt.putInt("eN", energyNodes);
        nbt.putInt("sT", steamTotal); nbt.putInt("sC", steamCap); nbt.putInt("sN", steamNodes);
        nbt.putFloat("pR", peakRpm); nbt.putInt("rN", rotaryNodes);
        nbt.putInt("radius", scanRadius);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energyTotal = nbt.getInt("eT"); energyCap = nbt.getInt("eC"); energyNodes = nbt.getInt("eN");
        steamTotal = nbt.getInt("sT"); steamCap = nbt.getInt("sC"); steamNodes = nbt.getInt("sN");
        peakRpm = nbt.getFloat("pR"); rotaryNodes = nbt.getInt("rN");
        scanRadius = nbt.getInt("radius");
        if (scanRadius == 0) scanRadius = 12;
    }
}
