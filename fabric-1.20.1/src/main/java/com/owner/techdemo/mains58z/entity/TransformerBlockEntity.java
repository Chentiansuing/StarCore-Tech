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
 * 1.3 build58z — 变压器：把经过它的电压降压为 1/2（220V → 110V，逐级 ×0.5）。
 * 下游负载在 110V 下：电灯（≥100V）仍可点亮微亮，电暖器（≥180V）与插座（≥100V）表现不同。
 */
public class TransformerBlockEntity extends BlockEntity {
    private double lastInV = 0.0;
    private double lastOutV = 0.0;

    public TransformerBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.TRANSFORMER, pos, state);
    }

    public double getLastInV() { return lastInV; }
    public double getLastOutV() { return lastOutV; }

    public static void tick(World world, BlockPos pos, BlockState state, TransformerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double out = g.voltageAt(pos);
        double in = 0.0;
        for (Direction d : Direction.values()) {
            BlockPos n = pos.offset(d);
            if (MainsBlocks.isMains(world.getBlockState(n).getBlock())) in = Math.max(in, g.voltageAt(n));
        }
        if (in > 0.0 && out > in) out = in; // 电源直接贴着变压器时展示更直观
        if (Math.abs(in - be.lastInV) > 0.1 || Math.abs(out - be.lastOutV) > 0.1) {
            be.lastInV = in;
            be.lastOutV = out;
            be.markDirty();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("lastInV", lastInV);
        nbt.putDouble("lastOutV", lastOutV);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lastInV = nbt.getDouble("lastInV");
        lastOutV = nbt.getDouble("lastOutV");
    }
}
