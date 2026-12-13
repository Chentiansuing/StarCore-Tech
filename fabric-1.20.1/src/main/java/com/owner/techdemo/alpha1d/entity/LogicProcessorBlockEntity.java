package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 逻辑处理器 - 可切换 AND/OR/XOR/NAND 四模式 */
public class LogicProcessorBlockEntity extends BlockEntity {
    private int mode = 0;
    private int output = 0;
    private int lastOutput = 0;
    private int evaluations = 0;
    public LogicProcessorBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.LOGIC_PROCESSOR, pos, state); }
    public int getMode() { return mode; }
    public int getOutput() { return output; }
    public int getLastOutput() { return lastOutput; }
    public int getEvaluations() { return evaluations; }
    public void setMode(int v) { this.mode = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, LogicProcessorBlockEntity be) {
        if (world.isClient) return;
        int a = world.getReceivedRedstonePower(pos.west());
        int b = world.getReceivedRedstonePower(pos.east());
        boolean x = a > 0, y = b > 0;
        switch (be.mode) {
            case 0 -> be.output = (x && y) ? 15 : 0;      // AND
            case 1 -> be.output = (x || y) ? 15 : 0;      // OR
            case 2 -> be.output = (x ^ y) ? 15 : 0;       // XOR
            default -> be.output = (x && y) ? 0 : 15;     // NAND
        }
        be.evaluations++;
        if (be.output != be.lastOutput) {
            be.lastOutput = be.output;
            world.updateComparators(pos, state.getBlock());
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("mode", mode);
        nbt.putInt("output", output);
        nbt.putInt("lastOutput", lastOutput);
        nbt.putInt("evaluations", evaluations);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.mode = nbt.getInt("mode");
        this.output = nbt.getInt("output");
        this.lastOutput = nbt.getInt("lastOutput");
        this.evaluations = nbt.getInt("evaluations");
    }
}
