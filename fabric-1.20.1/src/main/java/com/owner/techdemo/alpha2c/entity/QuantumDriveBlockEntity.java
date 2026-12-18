package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 量子驱动器 - 量子态物品存储 */
public class QuantumDriveBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int tier = 1;
    private int stored = 0;
    private boolean formatted = false;
    private int cycles = 0;
    public QuantumDriveBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.QUANTUM_DRIVE, pos, state); }
    public int getTier() { return tier; }
    public void setTier(int v) { this.tier = v; markDirty(); }
    public int getStored() { return stored; }
    public void setStored(int v) { this.stored = v; markDirty(); }
    public boolean getFormatted() { return formatted; }
    public boolean isFormatted() { return formatted; }
    public void setFormatted(boolean v) { this.formatted = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumDriveBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        be.stored=c*be.tier; be.cycles++; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("tier", tier);
        nbt.putInt("stored", stored);
        nbt.putBoolean("formatted", formatted);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.tier = nbt.getInt("tier");
        this.stored = nbt.getInt("stored");
        this.formatted = nbt.getBoolean("formatted");
        this.cycles = nbt.getInt("cycles");
    }
}
