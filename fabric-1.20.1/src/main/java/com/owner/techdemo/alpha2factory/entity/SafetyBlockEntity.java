package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities;
import com.owner.techdemo.alpha2factory.FactoryGrid;
import com.owner.techdemo.thermal301a.entity.HeatValveBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 安全联锁器：超温/超压/跳闸时输出红石 15，并主动关闭相邻热闸阀防止事故扩大。 */
public final class SafetyBlockEntity extends FactoryMachineBlockEntity {

    private boolean interlocked = false;
    private long trips = 0;
    private String lastReason = "正常";

    public SafetyBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2FactoryBlockEntities.SAFETY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, SafetyBlockEntity be) {
        be.onTick(world, pos);
    }

    @Override public String factoryRole() { return "safety"; }

    public void setInterlocked(boolean v) {
        if (v && !interlocked) trips++;
        interlocked = v;
        signal = v ? 15 : 0;
        markDirty();
    }

    public boolean isInterlocked() { return interlocked; }
    public long getTrips() { return trips; }
    public String getLastReason() { return lastReason; }

    @Override
    protected void onCycle(World world, BlockPos pos) {
        FactoryGrid.Domain d = FactoryGrid.at(world, pos);
        lastReason = d.reason;
        setInterlocked(d.interlocked);
        if (d.interlocked) {
            for (Direction dir : Direction.values()) {
                if (world.getBlockEntity(pos.offset(dir)) instanceof HeatValveBlockEntity valve && valve.isOpen()) {
                    valve.toggle(world, pos.offset(dir));
                }
            }
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        interlocked = nbt.getBoolean("interlocked");
        trips = nbt.getLong("trips");
        lastReason = nbt.getString("reason");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("interlocked", interlocked);
        nbt.putLong("trips", trips);
        nbt.putString("reason", lastReason);
    }
}
