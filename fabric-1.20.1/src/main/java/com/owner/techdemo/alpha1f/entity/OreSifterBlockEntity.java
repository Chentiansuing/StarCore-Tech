package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 振动筛 - 筛精矿粉产晶体碎片 */
public class OreSifterBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int progress = 0;
    private int sifted = 0;    public int getProgress() { return progress; }
    public int getSifted() { return sifted; }
    public OreSifterBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.ORE_SIFTER, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, OreSifterBlockEntity be) {
        if (world.isClient) return;
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath().contains("concentrate")) return;
        be.progress += 50;
        if (be.progress >= 1000) {
            be.progress = 0; in.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","crystal_shard"))));
            be.sifted++; be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("progress", progress);
        nbt.putInt("sifted", sifted);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("progress");
        this.sifted = nbt.getInt("sifted");
    }
}
