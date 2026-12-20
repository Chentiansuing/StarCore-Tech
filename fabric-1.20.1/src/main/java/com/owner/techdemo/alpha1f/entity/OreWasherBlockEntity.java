package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 洗矿机 - 洗矿石产精矿粉（每 5 件 ore -> 1 concentrate） */
public class OreWasherBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int progress = 0;
    private int washed = 0;    public int getProgress() { return progress; }
    public int getWashed() { return washed; }
    public OreWasherBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.ORE_WASHER, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, OreWasherBlockEntity be) {
        if (world.isClient) return;
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty()) return;
        String path = net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath();
        if (!path.contains("ore")) return;
        be.progress += 100;
        if (be.progress >= 1000) {
            be.progress = 0; in.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","ore_concentrate"))));
            be.washed++; be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("progress", progress);
        nbt.putInt("washed", washed);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("progress");
        this.washed = nbt.getInt("washed");
    }
}
