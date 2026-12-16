package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 能源存储核心 - 超大规模能源缓存 */
public class EnergyStorageCoreBlockEntity extends BlockEntity {
    private int energy = 0;
    private int capacity = 10000000;
    private int input = 5000;
    private int output = 5000;
    public EnergyStorageCoreBlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.ENERGY_STORAGE_CORE, pos, state); }
    public int getEnergy() { return energy; }
    public void setEnergy(int v) { this.energy = v; markDirty(); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getInput() { return input; }
    public void setInput(int v) { this.input = v; markDirty(); }
    public int getOutput() { return output; }
    public void setOutput(int v) { this.output = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, EnergyStorageCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.energy = Math.min(be.capacity, be.energy + be.input);
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", energy);
        nbt.putInt("capacity", capacity);
        nbt.putInt("input", input);
        nbt.putInt("output", output);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.energy = nbt.getInt("energy");
        this.capacity = nbt.getInt("capacity");
        this.input = nbt.getInt("input");
        this.output = nbt.getInt("output");
    }
}
