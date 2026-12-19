package com.owner.techdemo.steampower.entity;

import com.owner.techdemo.steampower.ISteamHandler;
import com.owner.techdemo.steampower.SteamPowerBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 蒸汽管道：相邻 6 格蒸汽接口均衡——把锅炉的蒸汽输送到轮机/冷凝器。
 * 自身缓存少量蒸汽，flow 供粒子可视化。
 */
public class SteamPipeBlockEntity extends BlockEntity implements ISteamHandler {

    public static final int CAPACITY = 1000;
    public static final int RATE = 120;
    private int steam = 0;
    private int flow = 0;

    public SteamPipeBlockEntity(BlockPos pos, BlockState state) {
        super(SteamPowerBlockEntities.PIPE, pos, state);
    }

    @Override public int getSteam() { return steam; }
    @Override public int getCapacity() { return CAPACITY; }
    public int getFlow() { return flow; }

    @Override public int receiveSteam(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), CAPACITY - steam);
        if (!simulate) { steam += a; markDirty(); }
        return a;
    }

    @Override public int extractSteam(int amount, boolean simulate) {
        int a = Math.min(Math.max(0, amount), steam);
        if (!simulate) { steam -= a; markDirty(); }
        return a;
    }

    public static void tick(World world, BlockPos pos, BlockState state, SteamPipeBlockEntity be) {
        if (world.isClient) return;
        int before = be.steam;
        for (Direction dir : Direction.values()) {
            BlockEntity other = world.getBlockEntity(pos.offset(dir));
            if (!(other instanceof ISteamHandler h) || other == be) continue;
            if (other instanceof SteamPipeBlockEntity && other.hashCode() < be.hashCode()) continue;
            int diff = be.steam - h.getSteam();
            if (diff > 1) {
                int send = Math.min(Math.min(RATE, diff / 2), be.steam);
                int sent = h.receiveSteam(send, false);
                be.steam -= sent;
            } else if (diff < -1) {
                int want = Math.min(Math.min(RATE, (-diff) / 2), h.getCapacity() - h.getSteam());
                be.steam += h.extractSteam(want, false);
            }
        }
        be.steam = Math.max(0, Math.min(CAPACITY, be.steam));
        be.flow = Math.abs(be.steam - before);
        if (be.flow > 0) be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("steam", steam);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        steam = Math.max(0, Math.min(CAPACITY, nbt.getInt("steam")));
    }
}
