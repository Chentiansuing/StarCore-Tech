package com.owner.techdemo.api;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Energy operations exposed to addons. All methods are null-safe and never
 * throw on empty/missing blocks — safe to call from arbitrary mod code.
 *
 * @since 1.2.0-dev1 (build 221a)
 */
public final class EnergyBridge {

    /** True if the block entity at pos exposes an energy buffer. */
    public boolean hasEnergy(World world, BlockPos pos) {
        return handler(world, pos) != null;
    }

    /** Insert energy into the block entity at pos; returns 0 if not an energy block. */
    public int insert(World world, BlockPos pos, int amount, boolean simulate) {
        IEnergyHandler h = handler(world, pos);
        return h == null ? 0 : h.receiveEnergy(amount, simulate);
    }

    /** Extract energy from the block entity at pos; returns 0 if not an energy block. */
    public int extract(World world, BlockPos pos, int amount, boolean simulate) {
        IEnergyHandler h = handler(world, pos);
        return h == null ? 0 : h.extractEnergy(amount, simulate);
    }

    /** Query stored energy; returns -1 if no energy block. */
    public int stored(World world, BlockPos pos) {
        IEnergyHandler h = handler(world, pos);
        return h == null ? -1 : h.getEnergy();
    }

    /** Query capacity; returns -1 if no energy block. */
    public int capacity(World world, BlockPos pos) {
        IEnergyHandler h = handler(world, pos);
        return h == null ? -1 : h.getCapacity();
    }

    private IEnergyHandler handler(World world, BlockPos pos) {
        if (world == null || pos == null || world.isClient) return null;
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof IEnergyHandler h ? h : null;
    }

    EnergyBridge() {}
}
