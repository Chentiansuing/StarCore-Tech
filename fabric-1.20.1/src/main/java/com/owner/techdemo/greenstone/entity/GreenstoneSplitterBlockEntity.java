package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.IGreenstoneOutput;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 绿石信号分配器 - 一路输入，五路输出相同信号（一进多出） */
public class GreenstoneSplitterBlockEntity extends BlockEntity implements IGreenstoneOutput {
    private int output = 0;
    private int channels = 5;
    public GreenstoneSplitterBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_SPLITTER, pos, state); }
    @Override public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getChannels() { return channels; }
    public void setChannels(int v) { this.channels = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneSplitterBlockEntity be) {
        if (world.isClient) return;
        int in = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            if (d == net.minecraft.util.math.Direction.UP) continue;
            in = Math.max(in, com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, d));
        }
        be.setOutput(in); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("output", output);
        nbt.putInt("channels", channels); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.output = nbt.getInt("output");
        this.channels = nbt.getInt("channels"); }
}
