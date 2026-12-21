package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 逆变器：把红石信号（DC 0-15）逆变为交流输出。
 * 每级信号 = 14.7V（满信号 15 → 220.5V），额定 5A；无信号时 0V。
 */
public class InverterBlockEntity extends BlockEntity {
    private int redstoneIn = 0;
    private double outputVoltage = 0.0;

    public InverterBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.INVERTER, pos, state);
    }

    public int getRedstoneIn() { return redstoneIn; }
    public double getOutputVoltage() { return outputVoltage; }

    /** 读取六向最大红石输入并换算输出电压（求解器也会调用，纯读不写盘）。 */
    public double computeOutput(World world, BlockPos pos) {
        int sig = 0;
        for (Direction d : Direction.values()) {
            sig = Math.max(sig, world.getEmittedRedstonePower(pos, d));
        }
        redstoneIn = Math.min(15, sig);
        outputVoltage = redstoneIn <= 0 ? 0.0 : redstoneIn * 14.7;
        return outputVoltage;
    }

    public static void tick(World world, BlockPos pos, BlockState state, InverterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int oldSig = be.redstoneIn;
        double oldV = be.outputVoltage;
        be.computeOutput(world, pos);
        if (oldSig != be.redstoneIn || Math.abs(oldV - be.outputVoltage) > 0.01) be.markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("redstoneIn", redstoneIn);
        nbt.putDouble("outputVoltage", outputVoltage);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        redstoneIn = nbt.getInt("redstoneIn");
        outputVoltage = nbt.getDouble("outputVoltage");
    }
}
