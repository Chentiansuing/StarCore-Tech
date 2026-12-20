package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 量子存储核心 - 聚合量子单元容量与占用 */
public class QuantumStorageCoreBlockEntity extends BlockEntity {
    private int capacity = 1048576;
    private int used = 0;
    private int cells = 0;
    private boolean online = false;
    public QuantumStorageCoreBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.QUANTUM_STORAGE_CORE, pos, state); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getUsed() { return used; }
    public void setUsed(int v) { this.used = v; markDirty(); }
    public int getCells() { return cells; }
    public void setCells(int v) { this.cells = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumStorageCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int used=0, cells=0;
        for (int dx=-8;dx<=8;dx++) for (int dy=-4;dy<=4;dy++) for (int dz=-8;dz<=8;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof QuantumDriveBlockEntity d) { used += d.getStored(); cells++; }
        }
        be.used=used; be.cells=cells; be.online=cells>0; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("capacity", capacity);
        nbt.putInt("used", used);
        nbt.putInt("cells", cells);
        nbt.putBoolean("online", online);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.capacity = nbt.getInt("capacity");
        this.used = nbt.getInt("used");
        this.cells = nbt.getInt("cells");
        this.online = nbt.getBoolean("online");
    }
}
