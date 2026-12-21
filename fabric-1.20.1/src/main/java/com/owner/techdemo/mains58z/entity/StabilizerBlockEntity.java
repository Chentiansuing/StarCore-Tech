package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsBlocks;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 稳压器：当上游电压 ≥180V 时把经过它的电压拉回标称 220V（消除线路压降/电压跌落），
 * 上游低于 180V 时不升压（原样通过）；统计稳压动作次数。
 */
public class StabilizerBlockEntity extends BlockEntity {
    private double lastInV = 0.0;
    private double lastOutV = 0.0;
    private int boostCount = 0;

    public StabilizerBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.STABILIZER, pos, state);
    }

    public double getLastInV() { return lastInV; }
    public double getLastOutV() { return lastOutV; }
    public int getBoostCount() { return boostCount; }

    public static void tick(World world, BlockPos pos, BlockState state, StabilizerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double out = g.voltageAt(pos);
        double in = 0.0;
        for (Direction d : Direction.values()) {
            BlockPos n = pos.offset(d);
            if (MainsBlocks.isMains(world.getBlockState(n).getBlock())) in = Math.max(in, g.voltageAt(n));
        }
        boolean changed = false;
        if (in >= 180.0 && in < MainsGrid.NOMINAL_V - 0.5 && out >= MainsGrid.NOMINAL_V - 0.5) {
            be.boostCount++;
            changed = true;
        }
        if (Math.abs(in - be.lastInV) > 0.1 || Math.abs(out - be.lastOutV) > 0.1) {
            be.lastInV = in;
            be.lastOutV = out;
            changed = true;
        }
        if (changed) be.markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("lastInV", lastInV);
        nbt.putDouble("lastOutV", lastOutV);
        nbt.putInt("boostCount", boostCount);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lastInV = nbt.getDouble("lastInV");
        lastOutV = nbt.getDouble("lastOutV");
        boostCount = nbt.getInt("boostCount");
    }
}
