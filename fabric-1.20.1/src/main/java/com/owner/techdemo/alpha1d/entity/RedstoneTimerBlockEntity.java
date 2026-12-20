package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 定时器 - 触发后延时输出，然后自动关闭 */
public class RedstoneTimerBlockEntity extends BlockEntity {
    private int delay = 100;
    private int remaining = 0;
    private boolean running = false;
    private int fired = 0;
    public RedstoneTimerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.REDSTONE_TIMER, pos, state); }
    public int getDelay() { return delay; }
    public int getRemaining() { return remaining; }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public int getFired() { return fired; }
    public void setDelay(int v) { this.delay = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, RedstoneTimerBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.running) { be.running = true; be.remaining = be.delay; }
        if (be.running) {
            be.remaining--;
            if (be.remaining <= 0) { be.running = false; be.fired++; be.markDirty(); }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("delay", delay);
        nbt.putInt("remaining", remaining);
        nbt.putBoolean("running", running);
        nbt.putInt("fired", fired);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.delay = nbt.getInt("delay");
        this.remaining = nbt.getInt("remaining");
        this.running = nbt.getBoolean("running");
        this.fired = nbt.getInt("fired");
    }
}
