package com.owner.techdemo.block.entity;

import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 自动熔炉方块实体 - 用电能驱动，消耗能量自动烧炼（Demo 4 功能逻辑）。
 * 简化实现：能量每 tick 累积，满 1000 时产出一份"烧炼进度"。
 */
public class AutoFurnaceBlockEntity extends BlockEntity {

    public static final int SLOT_COUNT = 4;
    public static final int COST_PER_OPERATION = 1_000;

    private final SimpleInventory inventory = new SimpleInventory(SLOT_COUNT);
    private final EnergyStorage energy = new EnergyStorage(100_000, 5_000);
    private int progress = 0;

    public AutoFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTO_FURNACE, pos, state);
    }

    public SimpleInventory getInventory() {
        return inventory;
    }

    public EnergyStorage getEnergyStorage() {
        return energy;
    }

    public int getProgress() {
        return progress;
    }

    /** 每 tick 消耗能量推进烧炼进度 */
    public static void tick(World world, BlockPos pos, BlockState state, AutoFurnaceBlockEntity be) {
        if (world.isClient) return;
        if (!be.inventory.isEmpty() && be.energy.extract(10, false) == 10) {
            be.progress += 10;
            if (be.progress >= COST_PER_OPERATION) {
                be.progress = 0;
                be.markDirty();
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress);
        energy.writeNbt(nbt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) {
            inventory.readNbtList(nbt.getList("Inventory", 10));
        }
        this.progress = nbt.getInt("Progress");
        energy.readNbt(nbt);
    }
}
