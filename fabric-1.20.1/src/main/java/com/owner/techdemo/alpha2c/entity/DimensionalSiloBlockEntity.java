package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 维度筒仓 - 超大容量跨维度存储 */
public class DimensionalSiloBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int capacity = 10000000;
    private int stored = 0;
    private int dimensions = 1;
    private boolean sealed = true;
    public DimensionalSiloBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.DIMENSIONAL_SILO, pos, state); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getStored() { return stored; }
    public void setStored(int v) { this.stored = v; markDirty(); }
    public int getDimensions() { return dimensions; }
    public void setDimensions(int v) { this.dimensions = v; markDirty(); }
    public boolean getSealed() { return sealed; }
    public boolean isSealed() { return sealed; }
    public void setSealed(boolean v) { this.sealed = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DimensionalSiloBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        be.stored=c*1000; be.sealed = c < 1000; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("capacity", capacity);
        nbt.putInt("stored", stored);
        nbt.putInt("dimensions", dimensions);
        nbt.putBoolean("sealed", sealed);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.capacity = nbt.getInt("capacity");
        this.stored = nbt.getInt("stored");
        this.dimensions = nbt.getInt("dimensions");
        this.sealed = nbt.getBoolean("sealed");
    }
}
