package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 结晶器 - 晶体碎片生长，满临界产出信号 */
public class CrystallizerBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int growth = 0;
    private int harvests = 0;    public int getGrowth() { return growth; }
    public int getHarvests() { return harvests; }
    public CrystallizerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.CRYSTALLIZER, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, CrystallizerBlockEntity be) {
        if (world.isClient) return;
        ItemStack in = be.inventory.getStack(0);
        if (in.isEmpty() || !net.minecraft.registry.Registries.ITEM.getId(in.getItem()).getPath().contains("crystal")) return;
        be.growth += 10;
        if (be.growth >= 1000) {
            be.growth = 0; in.decrement(1);
            be.harvests++; be.markDirty();
        }
        world.updateComparators(pos, state.getBlock());
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("growth", growth);
        nbt.putInt("harvests", harvests);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.growth = nbt.getInt("growth");
        this.harvests = nbt.getInt("harvests");
    }
}
