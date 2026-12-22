package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220b;
import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 流体过滤器：只允许指定流体通过，右键在 6 种流体间切换。 */
public class FilterBlockEntity extends FluidMachineBlockEntity {
    private static final String[] ALL = {
            Fluid220b.WATER, Fluid220b.LAVA, Fluid220b.MILK,
            Fluid220b.STEAM, Fluid220b.COOLANT, Fluid220b.ELECTROLYTE
    };
    private int allowedIndex = 0;

    public FilterBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.FILTER, pos, state);
    }

    public String getAllowed() { return ALL[allowedIndex]; }

    public void cycle() {
        allowedIndex = (allowedIndex + 1) % ALL.length;
        markDirty();
    }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public boolean uniformSides() { return false; }

    @Override
    public String sideFluid(World world, BlockPos pos, Direction toward) {
        return getAllowed();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("allowedIndex", allowedIndex);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        allowedIndex = Math.floorMod(nbt.getInt("allowedIndex"), ALL.length);
    }
}
