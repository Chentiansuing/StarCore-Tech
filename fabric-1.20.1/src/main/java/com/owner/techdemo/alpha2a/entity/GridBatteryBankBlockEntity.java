package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 电池组 - 大容量储能，充放电统计 */
public class GridBatteryBankBlockEntity extends BlockEntity {
    private int charge = 0;
    private int capacity = 1000000;
    private int rate = 1000;
    private int cycles = 0;
    public GridBatteryBankBlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.GRID_BATTERY_BANK, pos, state); }
    public int getCharge() { return charge; }
    public void setCharge(int v) { this.charge = v; markDirty(); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getRate() { return rate; }
    public void setRate(int v) { this.rate = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GridBatteryBankBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (world.isReceivingRedstonePower(pos)) be.charge = Math.min(be.capacity, be.charge + be.rate);
        else be.charge = Math.max(0, be.charge - be.rate/2);
        if (be.charge >= be.capacity) be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("charge", charge);
        nbt.putInt("capacity", capacity);
        nbt.putInt("rate", rate);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.charge = nbt.getInt("charge");
        this.capacity = nbt.getInt("capacity");
        this.rate = nbt.getInt("rate");
        this.cycles = nbt.getInt("cycles");
    }
}
