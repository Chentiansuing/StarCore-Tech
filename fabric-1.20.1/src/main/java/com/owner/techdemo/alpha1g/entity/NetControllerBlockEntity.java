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

/** build379a: 网络控制器 - 提供频道与能量，统计在线设备 */
public class NetControllerBlockEntity extends BlockEntity {
    private int channels = 32;
    private int power = 0;
    private boolean online = false;
    private int devices = 0;
    public NetControllerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.NET_CONTROLLER, pos, state); }
    public int getChannels() { return channels; }
    public void setChannels(int v) { this.channels = v; markDirty(); }
    public int getPower() { return power; }
    public void setPower(int v) { this.power = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public int getDevices() { return devices; }
    public void setDevices(int v) { this.devices = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NetControllerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.power = Math.min(100000, be.power + 100);
        int cnt = 0;
        for (int dx=-6;dx<=6;dx++) for (int dy=-3;dy<=3;dy++) for (int dz=-6;dz<=6;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha1g")) cnt++;
        }
        be.devices = cnt; be.online = be.power > 0 && cnt > 0;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("channels", channels);
        nbt.putInt("power", power);
        nbt.putBoolean("online", online);
        nbt.putInt("devices", devices);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.channels = nbt.getInt("channels");
        this.power = nbt.getInt("power");
        this.online = nbt.getBoolean("online");
        this.devices = nbt.getInt("devices");
    }
}
