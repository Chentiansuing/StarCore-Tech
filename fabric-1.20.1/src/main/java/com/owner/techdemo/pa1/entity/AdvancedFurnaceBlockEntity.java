package com.owner.techdemo.pa1.entity;

import com.owner.techdemo.pa1.PA1BlockEntities;

import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 高级熔炉 - 6 格输入，能量驱动，烧炼速度是自动熔炉的 3 倍 */
public class AdvancedFurnaceBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 6;
    public static final int COST_PER_OP = 500;
    private final SimpleInventory inventory = new SimpleInventory(SLOT_COUNT);
    private final EnergyStorage energy = new EnergyStorage(500_000, 20_000);
    private int progress = 0;
    private int completed = 0;

    public AdvancedFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(PA1BlockEntities.ADVANCED_FURNACE, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getProgress() { return progress; }
    public int getCompleted() { return completed; }

    public static void tick(World world, BlockPos pos, BlockState state, AdvancedFurnaceBlockEntity be) {
        if (world.isClient) return;
        if (!be.inventory.isEmpty() && be.energy.extract(30, false) == 30) {
            be.progress += 30;
            if (be.progress >= COST_PER_OP) {
                be.progress = 0;
                be.completed++;
                be.markDirty();
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress);
        nbt.putInt("Completed", completed);
        energy.writeNbt(nbt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress");
        this.completed = nbt.getInt("Completed");
        energy.readNbt(nbt);
    }
}
