package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 信号放大器 - 把弱红石信号按增益放大到 0-15 */
public class SignalAmplifierBlockEntity extends BlockEntity {
    private int input = 0;
    private int output = 0;
    private int gain = 2;
    private int lastOutput = 0;
    private int amplified = 0;
    public SignalAmplifierBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.SIGNAL_AMPLIFIER, pos, state); }
    public int getInput() { return input; }
    public int getOutput() { return output; }
    public int getGain() { return gain; }
    public int getLastOutput() { return lastOutput; }
    public int getAmplified() { return amplified; }
    public void setGain(int v) { this.gain = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, SignalAmplifierBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        be.input = power;
        be.output = Math.min(15, power * be.gain);
        be.amplified += be.output > power ? 1 : 0;
        if (be.output != be.lastOutput) {
            be.lastOutput = be.output;
            world.updateComparators(pos, state.getBlock());
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", input);
        nbt.putInt("output", output);
        nbt.putInt("gain", gain);
        nbt.putInt("lastOutput", lastOutput);
        nbt.putInt("amplified", amplified);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.output = nbt.getInt("output");
        this.gain = nbt.getInt("gain");
        this.lastOutput = nbt.getInt("lastOutput");
        this.amplified = nbt.getInt("amplified");
    }
}
