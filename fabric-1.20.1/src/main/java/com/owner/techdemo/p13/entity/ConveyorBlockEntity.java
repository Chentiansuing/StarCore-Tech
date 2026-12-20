package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 传送带 - 定向输送物品，记录吞吐与速度，串联成产线 */
public class ConveyorBlockEntity extends BlockEntity {
    private int items = 0;
    private int speed = 8;
    private boolean running = false;
    private int direction = 0;
    public ConveyorBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.CONVEYOR, pos, state); }
    public int getItems() { return items; }
    public void setItems(int v) { this.items = v; markDirty(); }
    public int getSpeed() { return speed; }
    public void setSpeed(int v) { this.speed = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public int getDirection() { return direction; }
    public void setDirection(int v) { this.direction = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.setItems(be.getItems()+be.getSpeed()/8);
        be.setRunning(be.getSpeed()>0); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("items", items);
        nbt.putInt("speed", speed);
        nbt.putBoolean("running", running);
        nbt.putInt("direction", direction); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.items = nbt.getInt("items");
        this.speed = nbt.getInt("speed");
        this.running = nbt.getBoolean("running");
        this.direction = nbt.getInt("direction"); }
}
