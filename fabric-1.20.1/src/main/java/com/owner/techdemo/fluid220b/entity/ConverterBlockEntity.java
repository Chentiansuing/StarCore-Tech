package com.owner.techdemo.fluid220b.entity;

import com.owner.techdemo.fluid220b.Fluid220bBlocks;
import com.owner.techdemo.fluid220b.FluidGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build 220b — 单向流体转换器基类：背面进料、正面出料，两侧流体互不串流。
 * 输出缓冲保存在基类 fluidId/amountMb 中。
 */
public abstract class ConverterBlockEntity extends FluidMachineBlockEntity {
    protected ConverterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract String inputFluid();
    public abstract String outputFluid();

    @Override public int capacityMb() { return 4000; }
    @Override public double pressureBoost() { return 120.0; }
    @Override public boolean uniformSides() { return false; }

    protected Direction facing(World world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        return s.contains(Fluid220bBlocks.ConverterBlock.FACING)
                ? s.get(Fluid220bBlocks.ConverterBlock.FACING) : Direction.NORTH;
    }

    public Direction inputSide(World world, BlockPos pos) { return facing(world, pos).getOpposite(); }
    public Direction outputSide(World world, BlockPos pos) { return facing(world, pos); }

    @Override
    public boolean sideConducts(World world, BlockPos pos, Direction toward) {
        return toward == facing(world, pos) || toward == facing(world, pos).getOpposite();
    }

    @Override
    public String sideFluid(World world, BlockPos pos, Direction toward) {
        if (toward == facing(world, pos)) {
            return fluidId.isEmpty() ? outputFluid() : fluidId;
        }
        if (toward == facing(world, pos).getOpposite()) return inputFluid();
        return "";
    }

    @Override
    public int sideAmount(World world, BlockPos pos, Direction toward) {
        return toward == facing(world, pos) ? amountMb : 0;
    }

    @Override
    public double sidePressure(World world, BlockPos pos, Direction toward) {
        return toward == facing(world, pos) && amountMb > 0 ? pressureBoost() : 0.0;
    }

    @Override
    public int drainSide(World world, BlockPos pos, Direction toward, String id, int mb) {
        if (toward != facing(world, pos) || !id.equals(fluidId)) return 0;
        int take = Math.min(amountMb, mb);
        amountMb -= take;
        if (amountMb <= 0) { amountMb = 0; fluidId = ""; }
        if (take > 0) markDirty();
        return take;
    }

    /** 从上游管网取出 1000 mB 输入流体，成功返回 true。 */
    protected boolean intake(World world, BlockPos pos, int mb) {
        FluidGrid.Grid g = FluidGrid.at(world, pos.offset(inputSide(world, pos)));
        if (!g.hasFluid(inputFluid()) || g.peakPressure < 60.0) return false;
        return g.consume(world, inputFluid(), mb) == mb;
    }

    /** 把产物写入输出缓冲（供下游管网抽取）。 */
    protected boolean produce(int mb) {
        if (amountMb + mb > capacityMb()) return false;
        if (!fluidId.isEmpty() && !fluidId.equals(outputFluid())) return false;
        fluidId = outputFluid();
        amountMb += mb;
        countWork();
        return true;
    }
}
