package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 无人机 - 自动巡航并统计飞行距离与巡检点 */
public class DroneBlockEntity extends BlockEntity {
    private int flightTicks = 0;
    private int distance = 0;
    private int patrols = 0;
    private boolean online = true;
    public DroneBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.DRONE, pos, state); }
    public int getFlightTicks() { return flightTicks; }
    public void setFlightTicks(int v) { this.flightTicks = v; markDirty(); }
    public int getDistance() { return distance; }
    public void setDistance(int v) { this.distance = v; markDirty(); }
    public int getPatrols() { return patrols; }
    public void setPatrols(int v) { this.patrols = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DroneBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.isOnline()) { be.setFlightTicks(be.getFlightTicks()+1);
            be.setDistance(be.getDistance()+1);
            if (be.getFlightTicks()%100==0) be.setPatrols(be.getPatrols()+1); }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("flightTicks", flightTicks);
        nbt.putInt("distance", distance);
        nbt.putInt("patrols", patrols);
        nbt.putBoolean("online", online); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.flightTicks = nbt.getInt("flightTicks");
        this.distance = nbt.getInt("distance");
        this.patrols = nbt.getInt("patrols");
        this.online = nbt.getBoolean("online"); }
}
