package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 绿石中继器 - 读取输入信号并满强度 15 重新输出，可延长任意距离 */
public class GreenstoneRepeaterBlockEntity extends BlockEntity {
    private int delay = 1;
    private int output = 0;
    public GreenstoneRepeaterBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_REPEATER, pos, state); }
    public int getDelay() { return delay; }
    public void setDelay(int v) { this.delay = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneRepeaterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int in = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.down());
        be.setOutput(in > 0 ? 15 : 0); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("delay", delay);
        nbt.putInt("output", output); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.delay = nbt.getInt("delay");
        this.output = nbt.getInt("output"); }
}
