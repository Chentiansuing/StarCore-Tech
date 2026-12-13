package com.owner.techdemo.beta1.entity;

import com.owner.techdemo.beta1.Beta1BlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 自动采矿机 - 消耗能量挖掘下方方块，存入 9 格库存 */
public class AutoMinerBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 50_000);
    private int mined = 0;

    public AutoMinerBlockEntity(BlockPos pos, BlockState state) {
        super(Beta1BlockEntities.AUTO_MINER, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getMined() { return mined; }

    public static void tick(World world, BlockPos pos, BlockState state, AutoMinerBlockEntity be) {
        if (world.isClient || world.getTime()%20 != 0) return;
        be.energy.insert(100, false); // 自发充能
        BlockPos below = pos.down();
        BlockState target = world.getBlockState(below);
        if (target.isAir()) return;
        if (be.energy.extract(500, false) != 500) return;
        // 掉落物形式存入库存
        ItemStack drop = new ItemStack(target.getBlock().asItem());
        be.inventory.addStack(drop);
        world.breakBlock(below, false);
        be.mined++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Mined", mined); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.mined = nbt.getInt("Mined"); energy.readNbt(nbt);
    }
}
