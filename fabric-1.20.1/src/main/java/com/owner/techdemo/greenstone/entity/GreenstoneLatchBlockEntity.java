package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import com.owner.techdemo.greenstone.IGreenstoneOutput;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 绿石锁存器 - 输入激活时锁定满信号，断开后保持直到复位 */
public class GreenstoneLatchBlockEntity extends BlockEntity implements IGreenstoneOutput {
    private int output = 0;
    private boolean latched = false;
    public GreenstoneLatchBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_LATCH, pos, state); }
    @Override public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public boolean getLatched() { return latched; }
    public boolean isLatched() { return latched; }
    public void setLatched(boolean v) { this.latched = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneLatchBlockEntity be) {
        if (world.isClient) return;
        int in = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.NORTH);
        if (in > 0) be.setLatched(true);
        int rst = com.owner.techdemo.greenstone.GreenstoneNetwork.signalFrom(world, pos, net.minecraft.util.math.Direction.SOUTH);
        if (rst > 0) be.setLatched(false);
        be.setOutput(be.isLatched() ? 15 : 0); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("output", output);
        nbt.putBoolean("latched", latched); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.output = nbt.getInt("output");
        this.latched = nbt.getBoolean("latched"); }
}
