package com.owner.techdemo.frontier2.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.frontier2.Frontier2BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1 build20a — 能量管道（真实能量网络 + 接开发者 API）。
 *
 * 实现 IEnergyHandler，可被 StarCoreApi.energy() 操作，也能接电池/机器。
 * 每 tick 与相邻 6 格的 IEnergyHandler 做能量均衡：从多的流向少的，
 * 自动把电池的能量输送到用能设备。管道自身缓存少量能量。
 */
public class EnergyPipeBlockEntity extends BlockEntity implements IEnergyHandler {

    public static final int CAPACITY = 2000;
    public static final int RATE = 100;
    private int energy = 0;
    private int flow = 0; // 最近一 tick 的流量，供粒子可视化

    public EnergyPipeBlockEntity(BlockPos pos, BlockState state) {
        super(Frontier2BlockEntities.ENERGY_PIPE, pos, state);
    }

    @Override public int getEnergy() { return energy; }
    @Override public int getCapacity() { return CAPACITY; }
    public int getFlow() { return flow; }

    @Override public int receiveEnergy(int amount, boolean simulate) {
        int accepted = Math.min(Math.max(0, amount), CAPACITY - energy);
        if (!simulate) { energy += accepted; markDirty(); }
        return accepted;
    }

    @Override public int extractEnergy(int amount, boolean simulate) {
        int taken = Math.min(Math.max(0, amount), energy);
        if (!simulate) { energy -= taken; markDirty(); }
        return taken;
    }

    public static void tick(World world, BlockPos pos, BlockState state, EnergyPipeBlockEntity be) {
        if (world.isClient) return;
        int before = be.energy;
        // 找相邻能量接口，按能量差从高到低均衡
        for (Direction dir : Direction.values()) {
            BlockEntity other = world.getBlockEntity(pos.offset(dir));
            if (!(other instanceof IEnergyHandler h) || other == be) continue;
            if (h instanceof EnergyPipeBlockEntity && other.hashCode() < be.hashCode()) continue; // 避免双向重复
            int diff = be.energy - h.getEnergy();
            if (diff > 1) {
                int send = Math.min(Math.min(RATE, diff / 2), be.energy);
                int sent = h.receiveEnergy(send, false);
                be.energy -= sent;
            } else if (diff < -1) {
                int want = Math.min(Math.min(RATE, (-diff) / 2), h.getCapacity() - h.getEnergy());
                int got = h.extractEnergy(want, false);
                be.energy += got;
            }
        }
        be.energy = Math.max(0, Math.min(CAPACITY, be.energy));
        be.flow = Math.abs(be.energy - before);
        if (be.flow > 0) be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", energy);
        writeEnergyNbt(nbt);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energy = Math.max(0, Math.min(CAPACITY, nbt.getInt("energy")));
    }
}
