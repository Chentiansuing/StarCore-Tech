package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 传动轴 - 长距离传递旋转动力 */
public class DevGearShaftBlockEntity extends BlockEntity {
    private int speed = 0;
    private int links = 0;
    private int cycles = 0;
    public DevGearShaftBlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_GEAR_SHAFT, pos, state); }
    public int getSpeed() { return speed; }
    public void setSpeed(int v) { this.speed = v; markDirty(); }
    public int getLinks() { return links; }
    public void setLinks(int v) { this.links = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevGearShaftBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.cycles++; be.links = 2; be.speed = Math.min(4000, be.speed + 10); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("speed", speed);
        nbt.putInt("links", links);
        nbt.putInt("cycles", cycles); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.speed = nbt.getInt("speed");
        this.links = nbt.getInt("links");
        this.cycles = nbt.getInt("cycles"); }
}
