package com.owner.techdemo.alpha1xb.entity;

import com.owner.techdemo.alpha1xb.Alpha1xbBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * build110a: 核弹生产器 —— 纯 Minecraft 游戏内虚构道具的生产机器。
 * 消耗能量与原料，产出"玩具核弹"游戏物品（仅作装饰/成就用途，不会爆炸）。
 */
public class NukeFactoryBlockEntity extends BlockEntity {
    private final SimpleInventory inventory = new SimpleInventory(9);
    private final EnergyStorage energy = new EnergyStorage(5_000_000, 500_000);
    private int progress = 0;
    private int produced = 0;

    public NukeFactoryBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xbBlockEntities.NUKE_FACTORY, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getProgress() { return progress; }
    public int getProduced() { return produced; }

    public static void tick(World world, BlockPos pos, BlockState state, NukeFactoryBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(500, false);
        ItemStack input = be.inventory.getStack(0);
        if (input.isEmpty()) return;
        if (be.energy.getEnergy() < 10_000) return;
        be.energy.extract(10_000, false);
        be.progress += 100;
        if (be.progress >= 10_000) {
            be.progress = 0;
            input.decrement(1);
            // 产出游戏内玩具核弹（装饰品）
            be.inventory.addStack(new ItemStack(
                    net.minecraft.registry.Registries.ITEM.get(
                            new net.minecraft.util.Identifier("starcoretech", "toy_nuke"))));
            be.produced++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress); nbt.putInt("Produced", produced); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress"); this.produced = nbt.getInt("Produced"); energy.readNbt(nbt);
    }
}
