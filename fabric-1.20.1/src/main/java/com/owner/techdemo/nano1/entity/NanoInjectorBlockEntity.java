package com.owner.techdemo.nano1.entity;

import com.owner.techdemo.nano1.Nano1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Alpha 1: 纳米注入器 - 向目标注入纳米机器人，统计剂量 */
public class NanoInjectorBlockEntity extends BlockEntity {
    private int dose = 0;
    private int injected = 0;
    private int pressure = 50;
    private boolean active = false;
    public NanoInjectorBlockEntity(BlockPos pos, BlockState state) { super(Nano1BlockEntities.NANO_INJECTOR, pos, state); }
    public int getDose() { return dose; }
    public void setDose(int v) { this.dose = v; markDirty(); }
    public int getInjected() { return injected; }
    public void setInjected(int v) { this.injected = v; markDirty(); }
    public int getPressure() { return pressure; }
    public void setPressure(int v) { this.pressure = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NanoInjectorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.dose += be.pressure / 10; be.injected += be.dose;
        be.active = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("dose", dose);
        nbt.putInt("injected", injected);
        nbt.putInt("pressure", pressure);
        nbt.putBoolean("active", active); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.dose = nbt.getInt("dose");
        this.injected = nbt.getInt("injected");
        this.pressure = nbt.getInt("pressure");
        this.active = nbt.getBoolean("active"); }
}
