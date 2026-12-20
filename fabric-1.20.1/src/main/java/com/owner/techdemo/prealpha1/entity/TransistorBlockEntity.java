package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 晶体管 - 高速红石信号放大/开关，输入强则满强度输出 */
public class TransistorBlockEntity extends BlockEntity {
    private int input = 0;
    private int output = 0;
    private int switches = 0;
    public TransistorBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.TRANSISTOR, pos, state); }
    public int getInput() { return input; }
    public void setInput(int v) { this.input = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getSwitches() { return switches; }
    public void setSwitches(int v) { this.switches = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, TransistorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int in = world.getEmittedRedstonePower(pos.down(), net.minecraft.util.math.Direction.DOWN);
        be.setInput(in);
        int out = in>0 ? 15 : 0;
        if (out!=be.getOutput()) be.setSwitches(be.getSwitches()+1);
        be.setOutput(out); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("input", input);
        nbt.putInt("output", output);
        nbt.putInt("switches", switches); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.input = nbt.getInt("input");
        this.output = nbt.getInt("output");
        this.switches = nbt.getInt("switches"); }
}
