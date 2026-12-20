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
 * 1.2 Beta 1.1 build30a — 红石信号桥。参与中央监控网络，真实读取相邻系统数据。
 */
public class RedstoneBridgeBlockEntity extends BlockEntity {

    private int value = 0;

    public RedstoneBridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.BRIDGE, pos, state);
    }

    public int getValue() { return value; }

    public static void tick(World world, BlockPos pos, BlockState state, RedstoneBridgeBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 红石桥：把相邻仪表数值线性映射到红石输出强度（0-15）
        int v = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof SensorNodeBlockEntity s) v = Math.max(v, s.getValue());
            if (n instanceof PowerMeterBlockEntity m) v = Math.max(v, m.getValue());
        }
        be.value = Math.min(15, v / 100);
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
