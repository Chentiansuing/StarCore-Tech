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
 * 1.2 Beta 1.1 build30a — 报警器。参与中央监控网络，真实读取相邻系统数据。
 */
public class AlarmBlockEntity extends BlockEntity {

    private int value = 0;
    private boolean alerting = false;
    private int alerts = 0;

    public AlarmBlockEntity(BlockPos pos, BlockState state) {
        super(ControlBlockEntities.ALARM, pos, state);
    }

    public int getValue() { return value; }
    public boolean isAlerting() { return alerting; }
    public int getAlerts() { return alerts; }

    public static void tick(World world, BlockPos pos, BlockState state, AlarmBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 报警器：相邻能量/蒸汽低于 10% 或转速超速时触发
        boolean alert = false;
        for (Direction d : Direction.values()) {
            BlockEntity n = world.getBlockEntity(pos.offset(d));
            if (n instanceof IEnergyHandler e && e.getCapacity() > 0 && e.getEnergy()*100/e.getCapacity() < 10) alert = true;
            if (n instanceof ISteamHandler s && s.getCapacity() > 0 && s.getSteam()*100/s.getCapacity() < 10) alert = true;
            if (n instanceof IRotarySource r && r.getOutputRpm() > 4.5f) alert = true;
        }
        be.alerting = alert;
        if (alert) be.alerts++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("value", value);
        nbt.putBoolean("alert", alerting);
        nbt.putInt("alerts", alerts);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        value = nbt.getInt("value");
        alerting = nbt.getBoolean("alert");
        alerts = nbt.getInt("alerts");
    }
}
