package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains113a.Mains113aBlocks;
import com.owner.techdemo.mains58z.MainsDevice;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ContactorBlockEntity extends BlockEntity implements MainsDevice {
    public static final int MODE_AUTO = 0;
    public static final int MODE_ON = 1;
    public static final int MODE_OFF = 2;

    private int mode = MODE_AUTO;
    private boolean closed = false;
    private int lastSignal = 0;
    private int switchCount = 0;

    public ContactorBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.CONTACTOR, pos, state);
    }

    public int getMode() { return mode; }
    public boolean isClosed() { return closed; }
    public int getLastSignal() { return lastSignal; }
    public int getSwitchCount() { return switchCount; }

    public void cycleMode() {
        mode = (mode + 1) % 3;
        markDirty();
    }

    public String modeText() {
        return mode == MODE_AUTO ? "自动(红石)" : mode == MODE_ON ? "强制闭合" : "强制断开";
    }

    public static int readSignal(World world, BlockPos pos) {
        int sig = 0;
        for (Direction d : Direction.values()) {
            sig = Math.max(sig, world.getEmittedRedstonePower(pos, d));
        }
        return sig;
    }

    public boolean computeClosed(World world, BlockPos pos) {
        if (mode == MODE_ON) return true;
        if (mode == MODE_OFF) return false;
        return readSignal(world, pos) > 0;
    }

    @Override
    public boolean mainsConducts(World world, BlockPos pos) {
        return computeClosed(world, pos);
    }

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return computeClosed(world, pos) ? 0.1 : 0.0;
    }

    private void sync(World world, BlockPos pos, boolean now) {
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == Mains113aBlocks.CONTACTOR) {
            BlockState ns = s.with(Mains113aBlocks.ContactorBlock.CLOSED, now);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, ContactorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        int sig = readSignal(world, pos);
        boolean now = be.computeClosed(world, pos);
        if (now != be.closed) {
            be.closed = now;
            be.switchCount++;
            be.markDirty();
            be.sync(world, pos, now);
        }
        if (sig != be.lastSignal) {
            be.lastSignal = sig;
            be.markDirty();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("mode", mode);
        nbt.putBoolean("closed", closed);
        nbt.putInt("lastSignal", lastSignal);
        nbt.putInt("switchCount", switchCount);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        mode = nbt.getInt("mode");
        closed = nbt.getBoolean("closed");
        lastSignal = nbt.getInt("lastSignal");
        switchCount = nbt.getInt("switchCount");
    }
}
