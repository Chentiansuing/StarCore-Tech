package com.owner.techdemo.alpha1.entity;

import com.owner.techdemo.alpha1.Alpha1BlockEntities;
import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 一级/二级电池 - 分级容量，自发充电，NBT 持久化 */
public class TieredBatteryBlockEntity extends BlockEntity implements IEnergyHandler {
    private final int tier;
    private final EnergyStorage energy;

    public TieredBatteryBlockEntity(BlockPos pos, BlockState state, int tier,
                                    net.minecraft.block.entity.BlockEntityType<?> type) {
        super(type, pos, state);
        this.tier = tier;
        int cap = tier == 1 ? 50_000 : 200_000;
        this.energy = new EnergyStorage(cap, cap / 10);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getTier() { return tier; }

    // ---- StarCore Developer API (IEnergyHandler, since build221a) ----
    @Override public int getEnergy() { return energy.getEnergy(); }
    @Override public int getCapacity() { return energy.getCapacity(); }
    @Override public int receiveEnergy(int amount, boolean simulate) { return energy.insert(amount, simulate); }
    @Override public int extractEnergy(int amount, boolean simulate) { return energy.extract(amount, simulate); }

    public static void tick(World world, BlockPos pos, BlockState state, TieredBatteryBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(be.tier == 1 ? 20 : 80, false);
    }

    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt); nbt.putInt("Tier", tier); energy.writeNbt(nbt); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt); energy.readNbt(nbt); }
}
