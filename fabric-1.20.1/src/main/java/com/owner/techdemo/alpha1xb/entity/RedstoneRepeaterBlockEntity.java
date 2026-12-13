package com.owner.techdemo.alpha1xb.entity;

import com.owner.techdemo.alpha1xb.Alpha1xbBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build110a: 红石中转器 - 带可配置延迟的红石信号转发，记录转发次数 */
public class RedstoneRepeaterBlockEntity extends BlockEntity {
    private int delay = 4;
    private int forwarded = 0;
    private int lastInput = 0;

    public RedstoneRepeaterBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xbBlockEntities.REDSTONE_REPEATER, pos, state);
    }

    public int getDelay() { return delay; }
    public int getForwarded() { return forwarded; }
    public int getLastInput() { return lastInput; }
    public void setDelay(int v) { this.delay = Math.max(1, Math.min(20, v)); markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, RedstoneRepeaterBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        if (power != be.lastInput) {
            be.lastInput = power;
            be.forwarded++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putInt("Delay", delay); nbt.putInt("Forwarded", forwarded); nbt.putInt("LastInput", lastInput);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); this.delay = nbt.getInt("Delay"); this.forwarded = nbt.getInt("Forwarded"); this.lastInput = nbt.getInt("LastInput");
    }
}
