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

/** build379a: 网络存储核心 - 统计连接的总线存储条目与占用 */
public class NetStorageCoreBlockEntity extends BlockEntity {
    private int channels = 8;
    private int used = 0;
    private int capacity = 1024;
    private int drives = 0;
    public NetStorageCoreBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.NET_STORAGE_CORE, pos, state); }
    public int getChannels() { return channels; }
    public void setChannels(int v) { this.channels = v; markDirty(); }
    public int getUsed() { return used; }
    public void setUsed(int v) { this.used = v; markDirty(); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int v) { this.capacity = v; markDirty(); }
    public int getDrives() { return drives; }
    public void setDrives(int v) { this.drives = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NetStorageCoreBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int used = 0; int drives = 0;
        for (int dx=-8; dx<=8; dx++) for (int dy=-4; dy<=4; dy++) for (int dz=-8; dz<=8; dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof StorageDriveBlockEntity d) { used += d.getFormatted(); drives++; }
        }
        be.used = used; be.drives = drives;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channels", channels);
        nbt.putInt("used", used);
        nbt.putInt("capacity", capacity);
        nbt.putInt("drives", drives);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.channels = nbt.getInt("channels");
        this.used = nbt.getInt("used");
        this.capacity = nbt.getInt("capacity");
        this.drives = nbt.getInt("drives");
    }
}
