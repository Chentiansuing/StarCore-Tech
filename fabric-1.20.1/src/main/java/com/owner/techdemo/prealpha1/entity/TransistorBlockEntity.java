package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 build43a: 晶体管 —— 真读红石输入、放大输出到红石、统计翻转（高速开关） */
public class TransistorBlockEntity extends BlockEntity {
    private int input = 0;
    private int output = 0;
    private int switches = 0;
    private int gain = 3;
    private boolean prevOn = false;

    public TransistorBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.TRANSISTOR, pos, state); }
    public int getInput() { return input; }
    public void setInput(int v) { this.input = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public int getSwitches() { return switches; }
    public void setSwitches(int v) { this.switches = v; markDirty(); }
    public int getGain() { return gain; }

    public static void tick(World world, BlockPos pos, BlockState state, TransistorBlockEntity be) {
        if (world.isClient) return;
        // 真读背面红石输入
        Direction back = Direction.SOUTH;
        int in = world.getEmittedRedstonePower(pos.offset(back), back);
        // 放大输出
        int out = Math.min(15, in * be.gain);
        boolean on = in > 0;
        if (on != be.prevOn) { be.switches++; be.prevOn = on; }
        if (in != be.input || out != be.output) {
            be.input = in; be.output = out; be.markDirty();
            // 更新方块红石输出强度供比较器/线读取
            world.updateComparators(pos, state.getBlock());
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", input); nbt.putInt("output", output);
        nbt.putInt("switches", switches); nbt.putInt("gain", gain); nbt.putBoolean("prevOn", prevOn);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        input = nbt.getInt("input"); output = nbt.getInt("output");
        switches = nbt.getInt("switches"); gain = nbt.getInt("gain"); prevOn = nbt.getBoolean("prevOn");
    }
}
