package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.IGreenstoneOutput;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 绿石与门 - 东西两路输入，取较弱信号（双输入AND） */
public class GreenstoneAndGateBlockEntity extends BlockEntity implements IGreenstoneOutput {
    private int output = 0;
    public GreenstoneAndGateBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_AND_GATE, pos, state); }
    @Override public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneAndGateBlockEntity be) {
        if (world.isClient) return;
        int a = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.EAST);
        int b = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.WEST);
        be.setOutput(Math.min(a,b)); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("output", output); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.output = nbt.getInt("output"); }
}
