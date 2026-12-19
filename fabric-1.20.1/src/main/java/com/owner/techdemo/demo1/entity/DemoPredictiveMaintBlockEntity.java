package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 预测性维护 - 健康度/故障预测/已维护次数 */
public class DemoPredictiveMaintBlockEntity extends BlockEntity {
    private int health = 100;
    private int predicted = 0;
    private int maintained = 0;
    private boolean alert = false;
    public DemoPredictiveMaintBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_PREDICTIVE_MAINT, pos, state); }
    public int getHealth() { return health; }
    public void setHealth(int v) { this.health = v; markDirty(); }
    public int getPredicted() { return predicted; }
    public void setPredicted(int v) { this.predicted = v; markDirty(); }
    public int getMaintained() { return maintained; }
    public void setMaintained(int v) { this.maintained = v; markDirty(); }
    public boolean getAlert() { return alert; }
    public boolean isAlert() { return alert; }
    public void setAlert(boolean v) { this.alert = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoPredictiveMaintBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.health = Math.max(0, be.health - 1);
        be.predicted = 100 - be.health; be.alert = be.health < 30;
        if (be.health < 20) { be.health = 100; be.maintained++; }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("health", health);
        nbt.putInt("predicted", predicted);
        nbt.putInt("maintained", maintained);
        nbt.putBoolean("alert", alert); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.health = nbt.getInt("health");
        this.predicted = nbt.getInt("predicted");
        this.maintained = nbt.getInt("maintained");
        this.alert = nbt.getBoolean("alert"); }
}
