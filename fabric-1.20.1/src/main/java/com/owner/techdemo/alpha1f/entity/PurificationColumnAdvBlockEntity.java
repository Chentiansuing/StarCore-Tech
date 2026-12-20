package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 净化塔 ADV - 从下方蒸馏塔取液，提纯产出 purified_ingot */
public class PurificationColumnAdvBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int impurity = 100;
    private int purified = 0;
    private int progress = 0;    public int getImpurity() { return impurity; }
    public int getPurified() { return purified; }
    public int getProgress() { return progress; }
    public PurificationColumnAdvBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.PURIFICATION_COLUMN_ADV, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, PurificationColumnAdvBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 40 != 0) return;
        BlockEntity below = world.getBlockEntity(pos.down());
        if (below instanceof DistillationTowerBlockEntity tower && tower.getPurity() > 0) {
            be.impurity = Math.max(0, be.impurity - tower.getPurity());
            be.progress += 10;
            if (be.progress >= 1000) {
                be.progress = 0; be.purified++;
                be.inventory.addStack(new ItemStack(net.minecraft.registry.Registries.ITEM.get(new net.minecraft.util.Identifier("starcoretech","purified_ingot"))));
                be.markDirty();
            }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("impurity", impurity);
        nbt.putInt("purified", purified);
        nbt.putInt("progress", progress);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.impurity = nbt.getInt("impurity");
        this.purified = nbt.getInt("purified");
        this.progress = nbt.getInt("progress");
    }
}
