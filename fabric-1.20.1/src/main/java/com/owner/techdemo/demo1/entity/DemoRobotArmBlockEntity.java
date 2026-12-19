package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 工业机器人臂 - 抓取/放置计数与角度 */
public class DemoRobotArmBlockEntity extends BlockEntity {
    private int angle = 0;
    private int picks = 0;
    private int places = 0;
    private boolean active = false;
    public DemoRobotArmBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_ROBOT_ARM, pos, state); }
    public int getAngle() { return angle; }
    public void setAngle(int v) { this.angle = v; markDirty(); }
    public int getPicks() { return picks; }
    public void setPicks(int v) { this.picks = v; markDirty(); }
    public int getPlaces() { return places; }
    public void setPlaces(int v) { this.places = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoRobotArmBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.angle = (be.angle + 15) % 360; be.picks++; be.places++;
        be.active = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("angle", angle);
        nbt.putInt("picks", picks);
        nbt.putInt("places", places);
        nbt.putBoolean("active", active); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.angle = nbt.getInt("angle");
        this.picks = nbt.getInt("picks");
        this.places = nbt.getInt("places");
        this.active = nbt.getBoolean("active"); }
}
