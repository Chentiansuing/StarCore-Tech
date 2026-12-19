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
 * 1.2 Beta 1.1 build30a — 数据中枢。参与中央监控网络，真实读取相邻系统数据。
 */
public class NetworkHubBlockEntity extends BlockEntity {

    private int value = 0;

    public NetworkHubBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.HUB, pos, state);
    }

    public int getValue() { return value; }

    public static void tick(World world, BlockPos pos, BlockState state, NetworkHubBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 数据中枢：汇总相邻所有传感器/仪表读数之和
        int sum = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity s) sum += s.getValue();
            if (n instanceof PowerMeterBlockEntity m) sum += m.getValue();
            if (n instanceof SteamGaugeBlockEntity g) sum += g.getValue();
            if (n instanceof RpmMeterBlockEntity r) sum += r.getValue();
        }
        be.value = sum;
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
