package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsBlocks;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 插座：开关插座（右键通断）；通电（≥100V 且有电流）时 powered=true，
 * 并向外输出 1-15 强度红石信号（正比于电压）。相邻插头会从中取电（2A 负载）。
 */
public class SocketBlockEntity extends BlockEntity {
    private boolean switchedOn = true;
    private boolean powered = false;
    private int signal = 0;
    private double lastVoltage = 0.0;

    public SocketBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.SOCKET, pos, state);
    }

    public boolean isSwitchedOn() { return switchedOn; }
    public boolean isPowered() { return powered; }
    public int getSignal() { return signal; }
    public double getLastVoltage() { return lastVoltage; }

    public void toggle() {
        switchedOn = !switchedOn;
        markDirty();
        syncState();
    }

    private void syncState() {
        if (world == null || world.isClient) return;
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == MainsBlocks.SOCKET) {
            BlockState ns = s.with(MainsBlocks.SocketBlock.ON, switchedOn).with(MainsBlocks.SocketBlock.POWERED, powered);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, SocketBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double v = g.voltageAt(pos);
        boolean p = be.switchedOn && v >= 100.0 && g.current > 0.001;
        int sig = p ? Math.max(1, Math.min(15, (int) Math.round(v / MainsGrid.NOMINAL_V * 15.0))) : 0;
        if (p != be.powered || sig != be.signal || Math.abs(v - be.lastVoltage) > 0.5) {
            be.powered = p;
            be.signal = sig;
            be.lastVoltage = v;
            be.markDirty();
            be.syncState();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("switchedOn", switchedOn);
        nbt.putBoolean("powered", powered);
        nbt.putInt("signal", signal);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        switchedOn = !nbt.contains("switchedOn") || nbt.getBoolean("switchedOn");
        powered = nbt.getBoolean("powered");
        signal = nbt.getInt("signal");
    }
}
