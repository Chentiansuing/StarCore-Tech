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
 * 1.2 Beta 1.1 build30a — 状态显示屏。参与中央监控网络，真实读取相邻系统数据。
 */
public class StatusDisplayBlockEntity extends BlockEntity {

    private int value = 0;

    public StatusDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.DISPLAY, pos, state);
    }

    public int getValue() { return value; }

    public static void tick(World world, BlockPos pos, BlockState state, StatusDisplayBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 显示屏：从相邻传感器/任意接口读取并显示（取最大）
        int v = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity s) v = Math.max(v, s.getValue());
            if (n instanceof IEnergyHandler e) v = Math.max(v, e.getEnergy());
            if (n instanceof ISteamHandler s) v = Math.max(v, s.getSteam());
        }
        be.value = v;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", value);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        value = nbt.getInt("value");
    }
}
