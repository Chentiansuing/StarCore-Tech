package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220bBlockEntities;
import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 阀门：右键开关，关闭时阻断流体连通；通电时保持关闭。 */
public class ValveBlockEntity extends FluidMachineBlockEntity {
    private boolean open = true;

    public ValveBlockEntity(BlockPos pos, BlockState state) {
        super(Fluid220bBlockEntities.VALVE, pos, state);
    }

    public boolean isOpen() { return open; }

    public void toggle(World world, BlockPos pos) {
        open = !open;
        markDirty();
        sync(world, pos);
    }

    private void sync(World world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == Fluid220bBlocks.VALVE) {
            BlockState ns = s.with(Fluid220bBlocks.ValveBlock.OPEN, open);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    @Override public double ratedAmps() { return 0.0; }
    @Override public double minVoltage() { return 0.0; }
    @Override public boolean uniformSides() { return false; }

    @Override
    public boolean sideConducts(World world, BlockPos pos, Direction toward) {
        return open;
    }
}
