package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 开发控制器 - 统一管理 dev1 设备，开关与功率 */
public class DevControllerBlockEntity extends BlockEntity {
    private int power = 100;
    private boolean active = true;
    private int links = 0;
    private int cycles = 0;
    public DevControllerBlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_CONTROLLER, pos, state); }
    public int getPower() { return power; }
    public void setPower(int v) { this.power = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public int getLinks() { return links; }
    public void setLinks(int v) { this.links = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevControllerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.cycles++; int n=0;
        for (int dx=-5;dx<=5;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-5;dz<=5;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("dev1")) n++;
        }
        be.links = n; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("power", power);
        nbt.putBoolean("active", active);
        nbt.putInt("links", links);
        nbt.putInt("cycles", cycles); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.power = nbt.getInt("power");
        this.active = nbt.getBoolean("active");
        this.links = nbt.getInt("links");
        this.cycles = nbt.getInt("cycles"); }
}
