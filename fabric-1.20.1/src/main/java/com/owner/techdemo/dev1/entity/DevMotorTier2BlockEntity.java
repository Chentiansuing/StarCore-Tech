package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 二级马达 - 加强旋转动力，转速/扭矩/负载 */
public class DevMotorTier2BlockEntity extends BlockEntity {
    private int rpm = 0;
    private int torque = 25;
    private int load = 0;
    private boolean running = false;
    public DevMotorTier2BlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_MOTOR_TIER2, pos, state); }
    public int getRpm() { return rpm; }
    public void setRpm(int v) { this.rpm = v; markDirty(); }
    public int getTorque() { return torque; }
    public void setTorque(int v) { this.torque = v; markDirty(); }
    public int getLoad() { return load; }
    public void setLoad(int v) { this.load = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevMotorTier2BlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.rpm = Math.min(2000, be.rpm + 100); be.torque = 25; be.load = be.rpm / 10;
        be.running = be.rpm > 0; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("rpm", rpm);
        nbt.putInt("torque", torque);
        nbt.putInt("load", load);
        nbt.putBoolean("running", running); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.rpm = nbt.getInt("rpm");
        this.torque = nbt.getInt("torque");
        this.load = nbt.getInt("load");
        this.running = nbt.getBoolean("running"); }
}
