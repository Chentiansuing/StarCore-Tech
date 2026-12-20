package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 粒子探测器 - 计数/效率/信号 */
public class ParticleDetectorBlockEntity extends BlockEntity {
    private int counts = 0;
    private int efficiency = 90;
    private int signals = 0;
    private boolean online = false;
    public ParticleDetectorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.PARTICLE_DETECTOR, pos, state); }
    public int getCounts() { return counts; }
    public void setCounts(int v) { this.counts = v; markDirty(); }
    public int getEfficiency() { return efficiency; }
    public void setEfficiency(int v) { this.efficiency = v; markDirty(); }
    public int getSignals() { return signals; }
    public void setSignals(int v) { this.signals = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ParticleDetectorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.signals = Math.min(1_000_000_000, be.signals + 1); be.counts = Math.min(1_000_000_000, be.counts + be.efficiency / 10);
        be.online = be.efficiency > 0; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("counts", counts);
        nbt.putInt("efficiency", efficiency);
        nbt.putInt("signals", signals);
        nbt.putBoolean("online", online);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.counts = nbt.getInt("counts");
        this.efficiency = nbt.getInt("efficiency");
        this.signals = nbt.getInt("signals");
        this.online = nbt.getBoolean("online");
    }
}
