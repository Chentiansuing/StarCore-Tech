package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 脉冲发生器 - 按设定周期输出红石脉冲 */
public class PulseGeneratorBlockEntity extends BlockEntity {
    private boolean active = false;
    private int duration = 20;
    private int remaining = 0;
    private int pulses = 0;
    public PulseGeneratorBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.PULSE_GENERATOR, pos, state); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public int getDuration() { return duration; }
    public int getRemaining() { return remaining; }
    public int getPulses() { return pulses; }
    public void setDuration(int v) { this.duration = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, PulseGeneratorBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.active) {
            be.active = true;
            be.remaining = be.duration;
            world.updateComparators(pos, state.getBlock());
        }
        if (be.active) {
            be.remaining--;
            if (be.remaining <= 0) { be.active = false; be.pulses++; be.markDirty(); }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("active", active);
        nbt.putInt("duration", duration);
        nbt.putInt("remaining", remaining);
        nbt.putInt("pulses", pulses);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.active = nbt.getBoolean("active");
        this.duration = nbt.getInt("duration");
        this.remaining = nbt.getInt("remaining");
        this.pulses = nbt.getInt("pulses");
    }
}
