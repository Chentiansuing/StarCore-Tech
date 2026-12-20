package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 货运站 - 统计停靠矿车与装卸货物 */
public class CargoStationBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int docked = 0;
    private int loaded = 0;
    private int unloaded = 0;
    private int capacity = 27;
    public CargoStationBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.CARGO_STATION, pos, state); }
    public int getDocked() { return docked; }
    public void setDocked(int v) { this.docked = v; markDirty(); }
    public int getLoaded() { return loaded; }
    public void setLoaded(int v) { this.loaded = v; markDirty(); }
    public int getUnloaded() { return unloaded; }
    public void setUnloaded(int v) { this.unloaded = v; markDirty(); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, CargoStationBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        be.loaded = c; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("docked", docked);
        nbt.putInt("loaded", loaded);
        nbt.putInt("unloaded", unloaded);
        nbt.putInt("capacity", capacity);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.docked = nbt.getInt("docked");
        this.loaded = nbt.getInt("loaded");
        this.unloaded = nbt.getInt("unloaded");
        this.capacity = nbt.getInt("capacity");
    }
}
