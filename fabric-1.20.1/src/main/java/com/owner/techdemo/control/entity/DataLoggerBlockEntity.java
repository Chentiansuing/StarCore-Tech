package com.owner.techdemo.control.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.control.ControlBlockEntities;
import com.owner.techdemo.steampower.ISteamHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build30a — 数据记录器。参与中央监控网络，真实读取相邻系统数据。
 */
public class DataLoggerBlockEntity extends BlockEntity {

    private int value = 0;
    private int peak = 0;

    public DataLoggerBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.LOGGER, pos, state);
    }

    public int getValue() { return value; }
    public int getPeak() { return peak; }

    public static void tick(World world, BlockPos pos, BlockState state, DataLoggerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 数据记录器：记录历史峰值
        int cur = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler e) cur = Math.max(cur, e.getEnergy());
            if (n instanceof ISteamHandler s) cur = Math.max(cur, s.getSteam());
        }
        if (cur > be.peak) be.peak = cur;
        be.value = cur;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", value);
        nbt.putInt("peak", peak);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        value = nbt.getInt("value");
        peak = nbt.getInt("peak");
    }
}
