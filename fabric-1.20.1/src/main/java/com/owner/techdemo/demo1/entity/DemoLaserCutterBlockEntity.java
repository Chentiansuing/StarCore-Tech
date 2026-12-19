package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 激光切割机 - 功率/切割计数/热量 */
public class DemoLaserCutterBlockEntity extends BlockEntity {
    private int power = 100;
    private int cuts = 0;
    private int heat = 0;
    private boolean active = false;
    public DemoLaserCutterBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_LASER_CUTTER, pos, state); }
    public int getPower() { return power; }
    public void setPower(int v) { this.power = v; markDirty(); }
    public int getCuts() { return cuts; }
    public void setCuts(int v) { this.cuts = v; markDirty(); }
    public int getHeat() { return heat; }
    public void setHeat(int v) { this.heat = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoLaserCutterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.cuts += be.power / 10; be.heat = Math.min(100, be.heat + 2);
        be.active = be.power > 0; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("power", power);
        nbt.putInt("cuts", cuts);
        nbt.putInt("heat", heat);
        nbt.putBoolean("active", active); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.power = nbt.getInt("power");
        this.cuts = nbt.getInt("cuts");
        this.heat = nbt.getInt("heat");
        this.active = nbt.getBoolean("active"); }
}
