package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 传动杆 - 链式传递旋转动力，逐格衰减，接 IRotarySource */
public class DriveShaftBlockEntity extends BlockEntity {
    private int rpm = 0;
    private int torque = 0;
    private int transmitted = 0;
    private boolean active = false;
    public DriveShaftBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.DRIVE_SHAFT, pos, state); }
    public int getRpm() { return rpm; }
    public void setRpm(int v) { this.rpm = v; markDirty(); }
    public int getTorque() { return torque; }
    public void setTorque(int v) { this.torque = v; markDirty(); }
    public int getTransmitted() { return transmitted; }
    public void setTransmitted(int v) { this.transmitted = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DriveShaftBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        float best=0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (e instanceof com.owner.techdemo.api.IRotarySource s && s.isOutputting()) best=Math.max(best,s.getOutputRpm());
        }
        be.setRpm((int)(best*100)); be.setTorque((int)(best*50));
        be.setActive(best>0); if(best>0) be.setTransmitted(be.getTransmitted()+1);
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("rpm", rpm);
        nbt.putInt("torque", torque);
        nbt.putInt("transmitted", transmitted);
        nbt.putBoolean("active", active); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.rpm = nbt.getInt("rpm");
        this.torque = nbt.getInt("torque");
        this.transmitted = nbt.getInt("transmitted");
        this.active = nbt.getBoolean("active"); }
}
