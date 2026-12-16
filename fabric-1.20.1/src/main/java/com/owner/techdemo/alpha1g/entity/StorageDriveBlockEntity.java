package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build379a: 存储驱动器 - 9 格物品存储，统计占用字节 */
public class StorageDriveBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int tier = 4;
    private boolean formatting = false;
    private int formatted = 0;
    public StorageDriveBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.STORAGE_DRIVE, pos, state); }
    public int getTier() { return tier; }
    public void setTier(int v) { this.tier = v; markDirty(); }
    public boolean getFormatting() { return formatting; }
    public boolean isFormatting() { return formatting; }
    public int getFormatted() { return formatted; }
    public void setFormatted(int v) { this.formatted = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, StorageDriveBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c = 0;
        for (int i=0;i<be.inventory.size();i++){ ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount(); }
        be.formatted = c;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("tier", tier);
        nbt.putBoolean("formatting", formatting);
        nbt.putInt("formatted", formatted);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.tier = nbt.getInt("tier");
        this.formatting = nbt.getBoolean("formatting");
        this.formatted = nbt.getInt("formatted");
    }
}
