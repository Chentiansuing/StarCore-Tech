package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 矿石富集机 MK2 - 精矿粉 + 能量 -> 提纯锭 */
public class OreEnricherMk2BlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int progress = 0;
    private int produced = 0;
    private int energy = 0;    public int getProgress() { return progress; }
    public int getProduced() { return produced; }
    public int getEnergy() { return energy; }
    public OreEnricherMk2BlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.ORE_ENRICHER_MK2, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, OreEnricherMk2BlockEntity be) {
        if (world.isClient) return;
        be.energy = Math.min(100000, be.energy + 500);
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath().contains("concentrate")) return;
        if (be.energy < 5000) return;
        be.energy -= 5000; be.progress += 200;
        if (be.progress >= 1000) {
            be.progress = 0; in.decrement(1);
            be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","purified_ingot"))));
            be.produced++; be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("progress", progress);
        nbt.putInt("produced", produced);
        nbt.putInt("energy", energy);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("progress");
        this.produced = nbt.getInt("produced");
        this.energy = nbt.getInt("energy");
    }
}
