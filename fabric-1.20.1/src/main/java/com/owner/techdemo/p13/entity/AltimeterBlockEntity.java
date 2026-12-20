package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 海拔计 - 实时显示所在 Y 坐标与相对海平面的高度差 */
public class AltimeterBlockEntity extends BlockEntity {
    private int altitude = 0;
    private int peak = -999;
    private int samples = 0;
    public AltimeterBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.ALTIMETER, pos, state); }
    public int getAltitude() { return altitude; }
    public void setAltitude(int v) { this.altitude = v; markDirty(); }
    public int getPeak() { return peak; }
    public void setPeak(int v) { this.peak = v; markDirty(); }
    public int getSamples() { return samples; }
    public void setSamples(int v) { this.samples = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, AltimeterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.setAltitude(pos.getY());
        be.setPeak(Math.max(be.getPeak(), pos.getY()));
        be.setSamples(be.getSamples()+1); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("altitude", altitude);
        nbt.putInt("peak", peak);
        nbt.putInt("samples", samples); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.altitude = nbt.getInt("altitude");
        this.peak = nbt.getInt("peak");
        this.samples = nbt.getInt("samples"); }
}
