package com.owner.techdemo.alpha1xb.entity;

import com.owner.techdemo.alpha1xb.Alpha1xbBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build110a: 红石随机器 - 按随机间隔输出 0-15 强度的红石信号 */
public class RedstoneRandomizerBlockEntity extends BlockEntity {
    private int output = 0;
    private int ticks = 0;
    private int interval = 20;

    public RedstoneRandomizerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xbBlockEntities.REDSTONE_RANDOMIZER, pos, state);
    }

    public int getOutput() { return output; }
    public int getInterval() { return interval; }
    public void setInterval(int v) { this.interval = Math.max(1, Math.min(200, v)); markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, RedstoneRandomizerBlockEntity be) {
        if (world.isClient) return;
        if (++be.ticks >= be.interval) {
            be.ticks = 0;
            int old = be.output;
            be.output = world.random.nextInt(16);
            if (old != be.output) {
                world.updateComparators(pos, state.getBlock());
                be.markDirty();
            }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putInt("Output", output); nbt.putInt("Interval", interval);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); this.output = nbt.getInt("Output"); this.interval = nbt.getInt("Interval");
    }
}
