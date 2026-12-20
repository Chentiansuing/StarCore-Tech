package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build379a: 网络能量单元 - 为网络设备储能供电 */
public class NetEnergyCellBlockEntity extends BlockEntity {
    private int energy = 0;
    private int capacity = 100000;
    private int rate = 100;
    private int discharged = 0;
    public NetEnergyCellBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.NET_ENERGY_CELL, pos, state); }
    public int getEnergy() { return energy; }
    public void setEnergy(int v) { this.energy = v; markDirty(); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getRate() { return rate; }
    public void setRate(int v) { this.rate = v; markDirty(); }
    public int getDischarged() { return discharged; }
    public void setDischarged(int v) { this.discharged = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NetEnergyCellBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.energy = Math.min(be.capacity, be.energy + be.rate);
        if (be.energy >= be.capacity) be.discharged++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", energy);
        nbt.putInt("capacity", capacity);
        nbt.putInt("rate", rate);
        nbt.putInt("discharged", discharged);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.energy = nbt.getInt("energy");
        this.capacity = nbt.getInt("capacity");
        this.rate = nbt.getInt("rate");
        this.discharged = nbt.getInt("discharged");
    }
}
