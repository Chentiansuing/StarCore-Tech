package com.owner.techdemo.wep.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build254a — 无线能量接收器。
 *
 * 玩法核心：
 *  ① 只接收同频率（frequency）发射塔的能量
 *  ② 距离衰减：距离越远效率越低（每格 -2%，中继可延长）
 *  ③ 视线遮挡：射线检测发射塔与接收器之间是否有实体方块，有则阻断
 *  ④ 接收的能量输出到相邻能量接口（电网/电池）
 *
 * 玩家要优化：配对频率、拉直线视、控制距离、必要时加中继——不是拉根线就完事。
 */
public class ReceiverBlockEntity extends BlockEntity implements IEnergyHandler {

    public static final int CAPACITY = 4000;
    public static final int MAX_RANGE = 24;
    private int energy = 0;
    private int frequency = 1;
    private int received = 0;
    private int lastBeam = 0;
    private BlockPos linked = null;   // 当前锁定的发射塔
    private float efficiency = 0f;    // 当前效率（距离*遮挡）

    public ReceiverBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.RECEIVER, pos, state);
    }

    @Override public int getEnergy() { return energy; }
    @Override public int getCapacity() { return CAPACITY; }
    public int getFrequency() { return frequency; }
    public int getReceived() { return received; }
    public int getLastBeam() { return lastBeam; }
    public BlockPos getLinked() { return linked; }
    public float getEfficiency() { return efficiency; }
    public boolean isLinked() { return linked != null && efficiency > 0; }

    public void setFrequency(int f) { frequency = Math.max(1, Math.min(16, f)); markDirty(); }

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

    public static void tick(World world, BlockPos pos, BlockState state, ReceiverBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 5 != 0) return; // 每 5 tick 重算一次链路

        // 1) 找同频、距离内、视线无遮挡的最强发射塔
        TransmitterBlockEntity best = null;
        float bestEff = 0f;
        double bestDist = 0;
        for (int dx = -MAX_RANGE; dx <= MAX_RANGE; dx += 2) {
            for (int dy = -8; dy <= 8; dy += 2) {
                for (int dz = -MAX_RANGE; dz <= MAX_RANGE; dz += 2) {
                    BlockPos p = pos.add(dx, dy, dz);
                    if (p.equals(pos)) continue;
                    BlockEntity other = world.getBlockEntity(p);
                    if (!(other instanceof TransmitterBlockEntity t) || t.getFrequency() != be.frequency) continue;
                    double dist = Math.sqrt(pos.getSquaredDistance(p));
                    if (dist > MAX_RANGE || dist < 1) continue;
                    // 距离衰减：每格 -2%，最低 10%
                    float eff = Math.max(0.10f, 1f - (float) dist * 0.02f);
                    // 视线遮挡检测
                    if (!hasLineOfSight(world, pos, p)) continue;
                    // 中继加成（附近中继塔提升效率）
                    eff = Math.min(1f, eff + relayBonus(world, pos, p));
                    if (eff > bestEff) { bestEff = eff; best = t; bestDist = dist; }
                }
            }
        }

        if (best == null) {
            be.linked = null; be.efficiency = 0f; be.lastBeam = Math.max(0, be.lastBeam - 1);
            be.markDirty();
        } else {
            be.linked = best.getPos();
            be.efficiency = bestEff;
            // 2) 拉取能量（按功率*效率）
            int want = (int) (best.getPower() * bestEff);
            int got = best.drawBeam(want);
            be.energy = Math.min(CAPACITY, be.energy + got);
            be.received += got;
            be.lastBeam = got;
            be.markDirty();
        }

        // 3) 输出到相邻能量接口
        if (be.energy > 0) {
            for (Direction d : Direction.values()) {
                BlockEntity other = world.getBlockEntity(pos.offset(d));
                if (other instanceof IEnergyHandler h && other != be) {
                    int room = h.getCapacity() - h.getEnergy();
                    if (room > 0) {
                        int send = Math.min(Math.min(be.energy, room), 200);
                        int sent = h.receiveEnergy(send, false);
                        be.energy -= sent;
                        if (sent > 0) be.markDirty();
                        break;
                    }
                }
            }
        }
    }

    /** 视线遮挡：从接收器中心到发射塔中心射线检测，遇到实心方块则阻断（排除两端） */
    private static boolean hasLineOfSight(World world, BlockPos from, BlockPos to) {
        Vec3d a = Vec3d.ofCenter(from);
        Vec3d b = Vec3d.ofCenter(to);
        double dist = a.distanceTo(b);
        int steps = (int) Math.ceil(dist * 2); // 每 0.5 格采样
        for (int i = 1; i < steps; i++) {
            double t = (double) i / steps;
            BlockPos p = new BlockPos((int) Math.floor(a.x + (b.x - a.x) * t),
                                      (int) Math.floor(a.y + (b.y - a.y) * t),
                                      (int) Math.floor(a.z + (b.z - a.z) * t));
            if (p.equals(from) || p.equals(to)) continue;
            BlockState s = world.getBlockState(p);
            if (s.isOpaque() && !s.isAir()) return false; // 有遮挡
        }
        return true;
    }

    /** 中继加成：链路中点附近有同频中继塔则 +15% */
    private static float relayBonus(World world, BlockPos from, BlockPos to) {
        BlockPos mid = new BlockPos((from.getX() + to.getX()) / 2,
                                    (from.getY() + to.getY()) / 2,
                                    (from.getZ() + to.getZ()) / 2);
        for (int x = -3; x <= 3; x++) for (int y = -3; y <= 3; y++) for (int z = -3; z <= 3; z++) {
            BlockEntity be = world.getBlockEntity(mid.add(x, y, z));
            if (be instanceof RelayBlockEntity r && r.getFrequency() == 1) return 0.15f; // 简化：中继默认全频
        }
        return 0f;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", energy); nbt.putInt("freq", frequency);
        nbt.putInt("received", received); nbt.putInt("lastBeam", lastBeam);
        nbt.putFloat("eff", efficiency);
        if (linked != null) {
            NbtCompound l = new NbtCompound();
            l.putInt("x", linked.getX()); l.putInt("y", linked.getY()); l.putInt("z", linked.getZ());
            nbt.put("linked", l);
        }
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        energy = Math.max(0, Math.min(CAPACITY, nbt.getInt("energy")));
        frequency = Math.max(1, Math.min(16, nbt.getInt("freq")));
        received = nbt.getInt("received"); lastBeam = nbt.getInt("lastBeam");
        efficiency = nbt.getFloat("eff");
        if (nbt.contains("linked", 10)) {
            NbtCompound l = nbt.getCompound("linked");
            linked = new BlockPos(l.getInt("x"), l.getInt("y"), l.getInt("z"));
        }
    }
}
