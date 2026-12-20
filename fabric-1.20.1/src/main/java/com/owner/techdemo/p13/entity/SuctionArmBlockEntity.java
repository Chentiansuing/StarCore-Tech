package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 吸附式机械臂 - 真空吸附抓取，统计抓取/释放次数与吸附力 */
public class SuctionArmBlockEntity extends BlockEntity {
    private int grabs = 0;
    private int releases = 0;
    private boolean holding = false;
    private int power = 100;
    public SuctionArmBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.SUCTION_ARM, pos, state); }
    public int getGrabs() { return grabs; }
    public void setGrabs(int v) { this.grabs = v; markDirty(); }
    public int getReleases() { return releases; }
    public void setReleases(int v) { this.releases = v; markDirty(); }
    public boolean getHolding() { return holding; }
    public boolean isHolding() { return holding; }
    public void setHolding(boolean v) { this.holding = v; markDirty(); }
    public int getPower() { return power; }
    public void setPower(int v) { this.power = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, SuctionArmBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.getPower()>0) {
            boolean h = !be.isHolding();
            if (h) { be.setGrabs(be.getGrabs()+1); be.setHolding(true); }
            else { be.setReleases(be.getReleases()+1); be.setHolding(false); }
            be.setPower(Math.max(0,be.getPower()-1)); }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("grabs", grabs);
        nbt.putInt("releases", releases);
        nbt.putBoolean("holding", holding);
        nbt.putInt("power", power); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.grabs = nbt.getInt("grabs");
        this.releases = nbt.getInt("releases");
        this.holding = nbt.getBoolean("holding");
        this.power = nbt.getInt("power"); }
}
