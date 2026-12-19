package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 能量探针 - 读取周围能量存储总量 */
public class DevEnergyProbeBlockEntity extends BlockEntity {
    private int detected = 0;
    private int peak = 0;
    private int samples = 0;
    public DevEnergyProbeBlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_ENERGY_PROBE, pos, state); }
    public int getDetected() { return detected; }
    public void setDetected(int v) { this.detected = v; markDirty(); }
    public int getPeak() { return peak; }
    public void setPeak(int v) { this.peak = v; markDirty(); }
    public int getSamples() { return samples; }
    public void setSamples(int v) { this.samples = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevEnergyProbeBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int total=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof com.owner.techdemo.api.IEnergyHandler h) total += h.getEnergy();
        }
        be.detected = total; be.peak = Math.max(be.peak, total); be.samples++; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("detected", detected);
        nbt.putInt("peak", peak);
        nbt.putInt("samples", samples); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.detected = nbt.getInt("detected");
        this.peak = nbt.getInt("peak");
        this.samples = nbt.getInt("samples"); }
}
