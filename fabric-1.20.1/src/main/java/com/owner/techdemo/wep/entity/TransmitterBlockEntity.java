package com.owner.techdemo.wep.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build254a — 无线能量发射塔。
 *
 * 从相邻能量接口（电网/电池/蒸汽轮机）抽取电能，按 frequency 频率发射能量束。
 * 功率受 power 档位限制；只有同频接收器能接收。发射塔记录本 tick 发射量供粒子可视化。
 */
public class TransmitterBlockEntity extends BlockEntity implements IEnergyHandler {

    public static final int CAPACITY = 8000;
    private int energy = 0;
    private int frequency = 1;      // 1-16 频道
    private int power = 100;        // 每 tick 最大发射功率
    private int transmitted = 0;    // 累计发射
    private int lastBeam = 0;       // 最近一 tick 发射量（粒子用）

    public TransmitterBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.TRANSMITTER, pos, state);
    }

    @Override public int getEnergy() { return energy; }
    @Override public int getCapacity() { return CAPACITY; }
    public int getFrequency() { return frequency; }
    public int getPower() { return power; }
    public int getTransmitted() { return transmitted; }
    public int getLastBeam() { return lastBeam; }
    public boolean isEmitting() { return lastBeam > 0; }

    public void setFrequency(int f) { frequency = Math.max(1, Math.min(16, f)); markDirty(); }
    public void setPower(int p) { power = Math.max(20, Math.min(1000, p)); markDirty(); }

    @Override public int receiveEnergy(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), CAPACITY - energy);
        if (!simulate) { energy += a; markDirty(); }
        return a;
    }

    @Override public int extractEnergy(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), energy);
        if (!simulate) { energy -= a; markDirty(); }
        return a;
    }

    public static void tick(World world, BlockPos pos, BlockState state, TransmitterBlockEntity be) {
        if (world.isClient) return;
        // 从相邻能量接口补充能量
        if (be.energy < CAPACITY) {
            for (Direction d : Direction.values()) {
                BlockEntity other = world.getBlockEntity(pos.offset(d));
                if (other instanceof IEnergyHandler h && other != be && h.getEnergy() > be.energy) {
                    int want = Math.min(be.power * 2, CAPACITY - be.energy);
                    int got = h.extractEnergy(want, false);
                    be.energy += got;
                    if (got > 0) be.markDirty();
                    break;
                }
            }
        }
        // 能量束由接收器主动拉取（见 ReceiverBlockEntity.tick），这里只衰减 lastBeam
        be.lastBeam = Math.max(0, be.lastBeam - 1);
    }

    /** 接收器拉取能量（频率匹配时调用） */
    public int drawBeam(int amount) {
        int taken = Math.min(Math.min(amount, power), energy);
        energy -= taken;
        transmitted += taken;
        lastBeam = Math.min(100, lastBeam + taken);
        markDirty();
        return taken;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", energy); nbt.putInt("freq", frequency); nbt.putInt("power", power);
        nbt.putInt("transmitted", transmitted); nbt.putInt("lastBeam", lastBeam);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energy = Math.max(0, Math.min(CAPACITY, nbt.getInt("energy")));
        frequency = Math.max(1, Math.min(16, nbt.getInt("freq")));
        power = Math.max(20, Math.min(1000, nbt.getInt("power")));
        transmitted = nbt.getInt("transmitted");
        lastBeam = nbt.getInt("lastBeam");
    }
}
