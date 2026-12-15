package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 化学反应釜 - 催化 + 矿石 -> 反应产物（累积反应次数） */
public class ChemicalReactorBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int progress = 0;
    private int reactions = 0;    public int getProgress() { return progress; }
    public int getReactions() { return reactions; }
    public ChemicalReactorBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.CHEMICAL_REACTOR, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, ChemicalReactorBlockEntity be) {
        if (world.isClient) return;
        ItemStack cat = be.inventory.getStack(0);
        ItemStack ore = be.inventory.getStack(1);
        if (cat.isEmpty() || ore.isEmpty()) return;
        if (!net.minecraft.registry.Registries.ITEM.getId(cat.getItem()).getPath().contains("catalyst")) return;
        be.progress += 25;
        if (be.progress >= 1000) {
            be.progress = 0; ore.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","ore_concentrate")), 2));
            be.reactions++; be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("progress", progress);
        nbt.putInt("reactions", reactions);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("progress");
        this.reactions = nbt.getInt("reactions");
    }
}
