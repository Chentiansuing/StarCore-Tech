package com.owner.techdemo.api;

import net.minecraft.nbt.NbtCompound;

/**
 * Implement this on a BlockEntity to expose an energy buffer to StarCore Comprehensive
 * and to other mods via {@link StarCoreApi#energy()}.
 *
 * Minimal, vanilla-only interface — addons can implement it without depending
 * on StarCore internals beyond this API package.
 *
 * @since 1.2.0-dev1 (build 221a)
 */
public interface IEnergyHandler {

    /** Current stored energy. */
    int getEnergy();

    /** Maximum capacity. */
    int getCapacity();

    /** Insert energy; return amount actually inserted. */
    default int receiveEnergy(int amount, boolean simulate) { return 0; }

    /** Extract energy; return amount actually extracted. */
    default int extractEnergy(int amount, boolean simulate) { return 0; }

    /** Optional NBT persistence hook for addons. */
    default void writeEnergyNbt(NbtCompound nbt) {}

    /** Optional NBT persistence hook for addons. */
    default void readEnergyNbt(NbtCompound nbt) {}
}
