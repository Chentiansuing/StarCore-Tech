package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 传动盒 - 多级变速与扭矩放大，连接旋转动力网络 */
public class GearboxBlockEntity extends BlockEntity {
    private int ratio = 1;
    private int rpm = 0;
    private int torque = 10;
    private boolean engaged = false;
    public GearboxBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.GEARBOX, pos, state); }
    public int getRatio() { return ratio; }
    public void setRatio(int v) { this.ratio = v; markDirty(); }
    public int getRpm() { return rpm; }
    public void setRpm(int v) { this.rpm = v; markDirty(); }
    public int getTorque() { return torque; }
    public void setTorque(int v) { this.torque = v; markDirty(); }
    public boolean getEngaged() { return engaged; }
    public boolean isEngaged() { return engaged; }
    public void setEngaged(boolean v) { this.engaged = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GearboxBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        com.owner.techdemo.api.IRotarySource src = null;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (e instanceof com.owner.techdemo.api.IRotarySource r && r.isOutputting()) { src=r; break; }
        }
        if (src!=null) { be.setRpm((int)(src.getOutputRpm()*100)); be.setEngaged(true);
            be.setTorque((int)(10*be.getRatio()*src.getOutputRpm())); }
        else { be.setRpm(0); be.setEngaged(false); }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("ratio", ratio);
        nbt.putInt("rpm", rpm);
        nbt.putInt("torque", torque);
        nbt.putBoolean("engaged", engaged); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.ratio = nbt.getInt("ratio");
        this.rpm = nbt.getInt("rpm");
        this.torque = nbt.getInt("torque");
        this.engaged = nbt.getBoolean("engaged"); }
}
