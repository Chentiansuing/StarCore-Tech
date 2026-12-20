package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 绿石比较器 - 比较两路信号，输出差值，支持同强度/弱信号模式 */
public class GreenstoneComparatorBlockEntity extends BlockEntity {
    private int mode = 0;
    private int output = 0;
    private int difference = 0;
    public GreenstoneComparatorBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_COMPARATOR, pos, state); }
    public int getMode() { return mode; }
    public void setMode(int v) { this.mode = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getDifference() { return difference; }
    public void setDifference(int v) { this.difference = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneComparatorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int a = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.west());
        int b = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.east());
        be.setDifference(Math.abs(a-b));
        be.setOutput((be.getMode()==0 ? Math.max(a,b) : Math.max(0,a-b)));
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("mode", mode);
        nbt.putInt("output", output);
        nbt.putInt("difference", difference); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.mode = nbt.getInt("mode");
        this.output = nbt.getInt("output");
        this.difference = nbt.getInt("difference"); }
}
