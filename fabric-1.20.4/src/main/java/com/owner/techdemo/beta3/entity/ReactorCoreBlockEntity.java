package com.owner.techdemo.beta3.entity;

import com.owner.techdemo.beta3.Beta3BlockEntities;
import com.owner.techdemo.beta3.Beta3Blocks;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 核反应堆核心 - 链式反应模拟。
 * 燃料棒 → _chain reaction_ → 热量 → 蒸汽涡轮 → 发电。
 * 控制棒插入深度控制反应速率；冷却塔不足会过热（熔毁警告）。
 */
public class ReactorCoreBlockEntity extends BlockEntity {
    public static final int MAX_FUEL = 100;
    public static final int MAX_HEAT = 1000;
    private final EnergyStorage energy = new EnergyStorage(50_000_000, 2_000_000);
    private int fuel = 0;
    private int heat = 0;
    private int controlRods = 50; // 0-100 插入深度，越高反应越慢
    private int cooling = 0;      // 相邻冷却塔数量
    private boolean melting = false;
    private long totalGenerated = 0;

    public ReactorCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Beta3BlockEntities.REACTOR_CORE, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getFuel() { return fuel; }
    public int getHeat() { return heat; }
    public int getControlRods() { return controlRods; }
    public int getCooling() { return cooling; }
    public boolean isMelting() { return melting; }
    public long getTotalGenerated() { return totalGenerated; }

    public void setControlRods(int v) { this.controlRods = Math.max(0, Math.min(100, v)); markDirty(); }
    public void insertFuel(int amount) { this.fuel = Math.min(MAX_FUEL, fuel + amount); markDirty(); }

    /** 扫描相邻冷却塔 */
    private void scanCooling(World world, BlockPos pos) {
        cooling = 0;
        for (int dx=-2; dx<=2; dx++) for (int dz=-2; dz<=2; dz++) {
            if (world.getBlockState(pos.add(dx,0,dz)).isOf(Beta3Blocks.COOLING_TOWER)) cooling++;
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, ReactorCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime()%20 == 0) be.scanCooling(world, pos);
        if (be.fuel <= 0) { be.heat = Math.max(0, be.heat - 5); return; }

        // 链式反应速率 = (100 - 控制棒) × 燃料系数
        int rate = (100 - be.controlRods) / 10;
        if (rate <= 0) return;
        int burn = Math.min(be.fuel, rate);
        be.fuel -= burn;
        be.heat += burn * 20;
        int dissipated = 50 + be.cooling * 100;
        be.heat = Math.max(0, be.heat - dissipated);

        // 热量转电能（蒸汽涡轮效应）
        int gen = be.heat * 100;
        be.energy.insert(gen, false);
        be.totalGenerated += gen;

        // 过热检测
        be.melting = be.heat > MAX_HEAT;
        if (be.melting) be.heat = MAX_HEAT; // 上限保护（不真的熔毁世界）
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Fuel", fuel); nbt.putInt("Heat", heat); nbt.putInt("ControlRods", controlRods);
        nbt.putInt("Cooling", cooling); nbt.putBoolean("Melting", melting);
        nbt.putLong("TotalGenerated", totalGenerated); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.fuel = nbt.getInt("Fuel"); this.heat = nbt.getInt("Heat"); this.controlRods = nbt.getInt("ControlRods");
        this.cooling = nbt.getInt("Cooling"); this.melting = nbt.getBoolean("Melting");
        this.totalGenerated = nbt.getLong("TotalGenerated"); energy.readNbt(nbt);
    }
}
