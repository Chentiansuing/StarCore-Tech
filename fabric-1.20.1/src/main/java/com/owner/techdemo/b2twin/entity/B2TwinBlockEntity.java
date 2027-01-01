package com.owner.techdemo.b2twin.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.b1integration.B1Blocks;
import com.owner.techdemo.b1integration.entity.B1MachineBlockEntity;
import com.owner.techdemo.b2twin.B2Blocks;
import com.owner.techdemo.b2twin.B2Twin;
import com.owner.techdemo.b2twin.TwinMechanics;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Beta 2 — 数字孪生主控与预测性维护调度器（卡尔曼滤波 + 威布尔可靠性聚合）。 */
public final class B2TwinBlockEntity extends B2MachineBlockEntity {

    public final int kind;
    public double health = 1.0;
    public double reliability = 1.0;
    public double runtimeH = 0.0;
    public int deviceCount = 0;
    public double totalKw = 0.0;

    public B2TwinBlockEntity(BlockPos pos, BlockState state, int kind) {
        super(com.owner.techdemo.b2twin.B2BlockEntities.TWIN, pos, state, 2);
        this.kind = kind;
    }

    @Override
    protected double ratedKw() {
        return kind == B2Twin.PRED_SCHEDULER ? B2Twin.PRED_KW : B2Twin.TWIN_SERVER_KW;
    }

    @Override
    public String statusLine() {
        return kind == B2Twin.TWIN_SERVER
                ? "§b[数字孪生主控] §7健康度 §a" + TwinMechanics.pct(health)
                        + " §7| 设备 §f" + deviceCount + " 台 §7| 总负载 §f" + Units.power(totalKw)
                : "§b[预测性维护调度器] §7可靠度 §a" + TwinMechanics.pct(reliability)
                        + " §7| 运行 §f" + Units.fmt(runtimeH) + " h §7| MTTF §f"
                        + Units.fmt(TwinMechanics.weibullMttf(B2Twin.WEIBULL_ETA_H, B2Twin.WEIBULL_BETA)) + " h";
    }

    /**
     * 红石信号：数字孪生按健康度、预测性维护按可靠度线性映射 0~15。
     */
    @Override
    public int signal() {
        double v = kind == B2Twin.TWIN_SERVER ? health : reliability;
        return (int) Units.clamp(Math.round(v * 15), 0, 15);
    }

    public static void tick(World world, BlockPos pos, BlockState state, B2TwinBlockEntity be) {
        if (world.isClient) return;
        if (!be.enabled || !be.gridReady()) { be.lastPowerKw = 0.0; return; }
        ServerWorld sw = (ServerWorld) world;
        be.lastPowerKw = be.ratedKw();
        be.workTicks++;
        if (be.workTicks % 40L != 0L) return; // 2 s 孪生同步周期

        int r = (int) Math.ceil(B2Twin.TWIN_RADIUS);
        int count = 0;
        double kw = 0.0;
        double alarmRatio = 0.0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz > (int) (B2Twin.TWIN_RADIUS * B2Twin.TWIN_RADIUS)) continue;
                    BlockEntity other = sw.getBlockEntity(pos.add(dx, dy, dz));
                    if (other instanceof B1MachineBlockEntity b1
                            && B1Blocks.isB1(sw.getBlockState(other.getPos()).getBlock())) {
                        count++;
                        kw += b1.lastPowerKw;
                        if (b1.tripped) alarmRatio++;
                    } else if (other instanceof B2MachineBlockEntity b2
                            && B2Blocks.isB2(sw.getBlockState(other.getPos()).getBlock())) {
                        count++;
                        kw += b2.lastPowerKw;
                        if (b2 instanceof B2WorkBlockEntity work && work.alarmCount > 0) alarmRatio++;
                    }
                }
            }
        }
        be.deviceCount = count;
        be.totalKw = kw;
        // 运行小时数：真实世界 tick 累积（20 tick/s × 3600 s/h）
        be.runtimeH += 40.0 / (20.0 * 3600.0);
        double observedHealth = Units.clamp(1.0 - alarmRatio / Math.max(1.0, count) * 0.25, 0.0, 1.0);
        be.health = TwinMechanics.kalmanUpdate(be.health, observedHealth,
                TwinMechanics.kalmanGain(0.12, B2Twin.KALMAN_R));
        be.reliability = TwinMechanics.weibullReliability(be.runtimeH, B2Twin.WEIBULL_ETA_H, B2Twin.WEIBULL_BETA);
        be.lastReading = be.kind == B2Twin.TWIN_SERVER ? be.health : be.reliability;
        be.processedCount++;
        be.markDirty();
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        health = nbt.contains("health") ? nbt.getDouble("health") : 1.0;
        reliability = nbt.contains("reliability") ? nbt.getDouble("reliability") : 1.0;
        runtimeH = nbt.getDouble("runtimeH");
        deviceCount = nbt.getInt("deviceCount");
        totalKw = nbt.getDouble("totalKw");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putDouble("health", health);
        nbt.putDouble("reliability", reliability);
        nbt.putDouble("runtimeH", runtimeH);
        nbt.putInt("deviceCount", deviceCount);
        nbt.putDouble("totalKw", totalKw);
    }
}
