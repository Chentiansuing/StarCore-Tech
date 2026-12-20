package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.text.Text;

/** build157a: 深空雷达 - 耗电扫描，累积信号强度，发现"深空信号" */
import net.minecraft.text.Text;

public class DeepSpaceRadarBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int signal = 0;
    private int scans = 0;
    private int discovered = 0;

    public DeepSpaceRadarBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.DEEP_SPACE_RADAR, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getSignal() { return signal; }
    public int getScans() { return scans; }
    public int getDiscovered() { return discovered; }

    public static void tick(World world, BlockPos pos, BlockState state, DeepSpaceRadarBlockEntity be) {
        if (world.isClient || world.getTime() % 100 != 0) return;
        be.energy.insert(100, false);
        if (be.energy.getEnergy() < 1000) return;
        be.energy.extract(1000, false);
        be.scans++;
        be.signal = world.random.nextInt(101);
        if (be.signal > 90) be.discovered++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Signal", signal); nbt.putInt("Scans", scans);
        nbt.putInt("Discovered", discovered); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.signal = nbt.getInt("Signal"); this.scans = nbt.getInt("Scans");
        this.discovered = nbt.getInt("Discovered"); energy.readNbt(nbt);
    }
}
