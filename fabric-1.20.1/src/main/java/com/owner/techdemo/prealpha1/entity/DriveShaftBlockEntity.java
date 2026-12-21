package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 build43a: 传动杆 —— 真链式传递旋转动力（读相邻 IRotarySource / 上级传动杆） */
public class DriveShaftBlockEntity extends BlockEntity implements IRotarySource {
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

    @Override public float getOutputRpm() { return rpm / 20.0f; }

    public static void tick(World world, BlockPos pos, BlockState state, DriveShaftBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 4 != 0) return;
        // 从六邻找最强旋转源（动力设备或上级传动杆）
        int best = 0, fromDir = -1;
        for (int i = 0; i < 6; i++) {
            Direction d = Direction.values()[i];
            BlockEntity e = world.getBlockEntity(pos.offset(d));
            float src = 0;
            if (e instanceof IRotarySource rs && rs.isOutputting() && !(e instanceof DriveShaftBlockEntity)) {
                src = rs.getOutputRpm() * 20f;
            } else if (e instanceof DriveShaftBlockEntity ds && ds != be) {
                src = ds.rpm - 2; // 每级衰减，形成真实链式传递
            }
            if (src > best) { best = (int) src; fromDir = i; }
        }
        int newRpm = Math.max(0, best);
        if (newRpm != be.rpm) { be.rpm = newRpm; be.markDirty(); }
        be.active = be.rpm > 0;
        // 扭矩 = 下游传动杆数量（真实带动的负载）
        int load = 0;
        for (Direction d : Direction.values()) {
            BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (e instanceof DriveShaftBlockEntity ds && ds != be && ds.rpm < be.rpm) load++;
        }
        be.torque = load * 4;
        if (be.active) be.transmitted++;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("rpm", rpm); nbt.putInt("torque", torque);
        nbt.putInt("transmitted", transmitted); nbt.putBoolean("active", active);
        writeRotaryNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rpm = nbt.getInt("rpm"); torque = nbt.getInt("torque");
        transmitted = nbt.getInt("transmitted"); active = nbt.getBoolean("active");
        readRotaryNbt(nbt);
    }
}
