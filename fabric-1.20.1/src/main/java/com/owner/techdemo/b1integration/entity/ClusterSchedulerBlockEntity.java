package com.owner.techdemo.b1integration.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.entity.HpcRackBlockEntity;
import com.owner.techdemo.b1integration.B1Integration;
import com.owner.techdemo.b1integration.IntegrationMechanics;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Beta 1 — 超算集群调度器：扫描液冷机柜，跑 M/M/c 排队与算力能效账本。 */
public final class ClusterSchedulerBlockEntity extends B1MachineBlockEntity {

    public static final int SCAN_TICKS = 40;
    public static final double JOB_ARRIVAL_RATE = 4.0;   // λ = 4.0 job/s
    public static final double NODE_SERVICE_RATE = 1.2;  // μ = 1.2 job/s / 机柜

    public int rackCount = 0;
    public double totalTflops = 0.0;
    public double itKw = 0.0;
    public double lastWaitS = 0.0;
    public double lastErlangC = 0.0;

    public ClusterSchedulerBlockEntity(BlockPos pos, BlockState state) {
        super(com.owner.techdemo.b1integration.B1BlockEntities.SCHED, pos, state, 4);
    }

    @Override
    protected double ratedKw() { return B1Integration.SCHED_KW; }

    @Override
    public int signal() {
        return (int) Units.clamp(Math.round(lastErlangC * 15.0), 0, 15);
    }

    @Override
    public String statusLine() {
        return "§b[集群调度器] §f" + rackCount + " 机柜 §7| §f" + Units.fmt(totalTflops)
                + " TFLOPS §7| IT §f" + Units.power(itKw)
                + " §7| Erlang C §f" + IntegrationMechanics.pct(lastErlangC)
                + " §7| 等待 §f" + (Double.isFinite(lastWaitS) ? Units.fmt(lastWaitS) + " s" : "∞");
    }

    public static void tick(World world, BlockPos pos, BlockState state, ClusterSchedulerBlockEntity be) {
        if (world.isClient) return;
        if (!be.gridReady()) { be.lastPowerKw = 0.0; return; }
        be.lastPowerKw = B1Integration.SCHED_KW;
        be.workTicks++;
        if (be.workTicks % SCAN_TICKS != 0) return;

        ServerWorld sw = (ServerWorld) world;
        int racks = 0;
        double tflops = 0.0;
        double kw = 0.0;
        for (int dx = -12; dx <= 12; dx++)
            for (int dy = -4; dy <= 6; dy++)
                for (int dz = -12; dz <= 12; dz++) {
                    if (sw.getBlockEntity(pos.add(dx, dy, dz)) instanceof HpcRackBlockEntity r
                            && r.isEnabled()) {
                        racks++;
                        tflops += r.lastTflops;
                        kw += r.lastPowerKw;
                    }
                }
        be.rackCount = racks;
        be.totalTflops = tflops;
        be.itKw = kw;
        be.lastErlangC = IntegrationMechanics.erlangC(JOB_ARRIVAL_RATE, NODE_SERVICE_RATE, racks);
        be.lastWaitS = IntegrationMechanics.queueWaitS(JOB_ARRIVAL_RATE, NODE_SERVICE_RATE, racks);
        be.markDirty();
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        rackCount = nbt.getInt("rackCount");
        totalTflops = nbt.getDouble("totalTflops");
        itKw = nbt.getDouble("itKw");
        lastWaitS = nbt.getDouble("lastWaitS");
        lastErlangC = nbt.getDouble("lastErlangC");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("rackCount", rackCount);
        nbt.putDouble("totalTflops", totalTflops);
        nbt.putDouble("itKw", itKw);
        nbt.putDouble("lastWaitS", lastWaitS);
        nbt.putDouble("lastErlangC", lastErlangC);
    }
}
