package com.owner.techdemo.alpha1d.entity;

import com.owner.techdemo.alpha1d.Alpha1dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build193a: 分频器 - 每 N 个输入脉冲输出 1 次 */
public class FrequencyDividerBlockEntity extends BlockEntity {
    private int divisor = 4;
    private int counter = 0;
    private int outputs = 0;
    private boolean wasPowered = false;
    public FrequencyDividerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1dBlockEntities.FREQUENCY_DIVIDER, pos, state); }
    public int getDivisor() { return divisor; }
    public int getCounter() { return counter; }
    public int getOutputs() { return outputs; }
    public boolean getWasPowered() { return wasPowered; }
    public boolean isWasPowered() { return wasPowered; }
    public void setDivisor(int v) { this.divisor = v; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, FrequencyDividerBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        if (power > 0 && !be.wasPowered) {
            be.counter++;
            if (be.counter >= be.divisor) { be.counter = 0; be.outputs++; }
        }
        be.wasPowered = power > 0;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("divisor", divisor);
        nbt.putInt("counter", counter);
        nbt.putInt("outputs", outputs);
        nbt.putBoolean("wasPowered", wasPowered);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.divisor = nbt.getInt("divisor");
        this.counter = nbt.getInt("counter");
        this.outputs = nbt.getInt("outputs");
        this.wasPowered = nbt.getBoolean("wasPowered");
    }
}
