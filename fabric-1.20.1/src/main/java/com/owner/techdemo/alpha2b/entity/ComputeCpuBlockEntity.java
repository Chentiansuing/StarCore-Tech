package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 处理器CPU - 执行指令计数与温度 */
public class ComputeCpuBlockEntity extends BlockEntity {
    private int instructions = 0;
    private int temperature = 20;
    private int cores = 4;
    private boolean throttled = false;
    public ComputeCpuBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.COMPUTE_CPU, pos, state); }
    public int getInstructions() { return instructions; }
    public void setInstructions(int v) { this.instructions = v; markDirty(); }
    public int getTemperature() { return temperature; }
    public void setTemperature(int v) { this.temperature = v; markDirty(); }
    public int getCores() { return cores; }
    public void setCores(int v) { this.cores = v; markDirty(); }
    public boolean getThrottled() { return throttled; }
    public boolean isThrottled() { return throttled; }
    public void setThrottled(boolean v) { this.throttled = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ComputeCpuBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        be.instructions += be.cores * 100;
        be.temperature = Math.min(100, be.temperature + 1);
        be.throttled = be.temperature >= 90;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("instructions", instructions);
        nbt.putInt("temperature", temperature);
        nbt.putInt("cores", cores);
        nbt.putBoolean("throttled", throttled);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.instructions = nbt.getInt("instructions");
        this.temperature = nbt.getInt("temperature");
        this.cores = nbt.getInt("cores");
        this.throttled = nbt.getBoolean("throttled");
    }
}
