package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 自动装货轨道 - 把缓冲物品装入经过的矿车 */
public class RailLoaderBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int loaded = 0;
    private int rate = 1;
    private boolean enabled = true;
    public RailLoaderBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.RAIL_LOADER, pos, state); }
    public int getLoaded() { return loaded; }
    public void setLoaded(int v) { this.loaded = v; markDirty(); }
    public int getRate() { return rate; }
    public void setRate(int v) { this.rate = v; markDirty(); }
    public boolean getEnabled() { return enabled; }
    public boolean isEnabled() { return enabled; }
    public static void tick(World world, BlockPos pos, BlockState state, RailLoaderBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        if (be.enabled) {
            int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
            be.loaded += c; be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("loaded", loaded);
        nbt.putInt("rate", rate);
        nbt.putBoolean("enabled", enabled);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.loaded = nbt.getInt("loaded");
        this.rate = nbt.getInt("rate");
        this.enabled = nbt.getBoolean("enabled");
    }
}
