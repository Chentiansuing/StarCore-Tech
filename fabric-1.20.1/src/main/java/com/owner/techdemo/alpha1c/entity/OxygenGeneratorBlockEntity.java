package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 氧气发生器 - 耗电生产氧气，为邻近空间站模块供氧 */
public class OxygenGeneratorBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(500_000, 50_000);
    private int oxygen = 0;
    private int produced = 0;
    private int linkedStations = 0;

    public OxygenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.OXYGEN_GENERATOR, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getOxygen() { return oxygen; }
    public int getProduced() { return produced; }
    public int getLinkedStations() { return linkedStations; }

    public static void tick(World world, BlockPos pos, BlockState state, OxygenGeneratorBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        be.energy.insert(50, false);
        if (be.energy.getEnergy() >= 100 && be.oxygen < 1000) {
            be.energy.extract(100, false);
            be.oxygen += 10;
            be.produced += 10;
        }
        // 扫描邻近空间站核心
        int linked = 0;
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            if (world.getBlockEntity(pos.add(dx, 0, dz)) instanceof SpaceStationCoreBlockEntity) linked++;
        }
        be.linkedStations = linked;
        if (be.oxygen > 0 && linked > 0) be.oxygen -= Math.min(be.oxygen, linked);
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Oxygen", oxygen); nbt.putInt("Produced", produced);
        nbt.putInt("LinkedStations", linkedStations); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.oxygen = nbt.getInt("Oxygen"); this.produced = nbt.getInt("Produced");
        this.linkedStations = nbt.getInt("LinkedStations"); energy.readNbt(nbt);
    }
}
