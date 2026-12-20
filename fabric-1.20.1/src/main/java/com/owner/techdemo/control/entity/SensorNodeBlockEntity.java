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
 * 1.2 Beta 1.1 build30a — 传感器节点。参与中央监控网络，真实读取相邻系统数据。
 */
public class SensorNodeBlockEntity extends BlockEntity {

    private int value = 0;
    private int kind = 0;

    public SensorNodeBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.SENSOR, pos, state);
    }

    public int getValue() { return value; }
    public int getKind() { return kind; }

    public static void tick(World world, BlockPos pos, BlockState state, SensorNodeBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 传感器：扫描相邻设备，读出第一个找到的接口数值
        int val = 0;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler e) { val = e.getEnergy(); be.kind = 0; break; }
            if (n instanceof ISteamHandler s) { val = s.getSteam(); be.kind = 1; break; }
            if (n instanceof IRotarySource r) { val = (int)(r.getOutputRpm()*100); be.kind = 2; break; }
        }
        be.value = val;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", value);
        nbt.putInt("kind", kind);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        value = nbt.getInt("value");
        kind = nbt.getInt("kind");
    }
}
