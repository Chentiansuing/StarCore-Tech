package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 自动卸货轨道 - 从经过矿车卸下物品到缓冲 */
public class RailUnloaderBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int unloaded = 0;
    private int rate = 1;
    private boolean enabled = true;
    public RailUnloaderBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.RAIL_UNLOADER, pos, state); }
    public int getUnloaded() { return unloaded; }
    public void setUnloaded(int v) { this.unloaded = v; markDirty(); }
    public int getRate() { return rate; }
    public void setRate(int v) { this.rate = v; markDirty(); }
    public boolean getEnabled() { return enabled; }
    public boolean isEnabled() { return enabled; }
    public static void tick(World world, BlockPos pos, BlockState state, RailUnloaderBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        if (be.enabled) { be.unloaded += be.inventory.size(); be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("unloaded", unloaded);
        nbt.putInt("rate", rate);
        nbt.putBoolean("enabled", enabled);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.unloaded = nbt.getInt("unloaded");
        this.rate = nbt.getInt("rate");
        this.enabled = nbt.getBoolean("enabled");
    }
}
