package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 压力表：实时读取管网压力并按压力输出 0-15 红石信号。 */
public class GaugeBlockEntity extends FluidMachineBlockEntity {
    private int signal = 0;

    public GaugeBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.GAUGE, pos, state);
    }

    public int getSignal() { return signal; }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public boolean uniformSides() { return false; }

    public static void tick(World world, BlockPos pos, BlockState state, GaugeBlockEntity be) {
        if (world.isClient || world.getTime() % 10 != 0) return;
        double p = FluidGrid.at(world, pos).peakPressure;
        int sig = p < 20.0 ? 0 : Math.max(1, Math.min(15, (int) Math.round(p / 30.0)));
        if (Math.abs(p - be.lastPressure) > 0.1 || sig != be.signal) {
            be.lastPressure = p;
            be.signal = sig;
            be.markDirty();
            world.updateComparators(pos, state.getBlock());
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("signal", signal);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        signal = nbt.getInt("signal");
    }
}
