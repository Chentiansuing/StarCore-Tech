package com.owner.techdemo.a5deepspace.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.A5DeepSpace;
import com.owner.techdemo.a5deepspace.DeepSpaceMechanics;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 5 — 离子推进深空探测器（服务端权威物理 + 遥测数据累积）。
 *
 * <p>霍尔/栅极离子推力器：F = 0.24 N、Isp = 3000 s、η = 0.60，
 * 氙工质质量流 ṁ = F/(Isp·g₀) ≈ 8.16 mg/s，电功率 P = F·Isp·g₀/(2η) ≈ 5.88 kW。
 * 任务时间按 1 tick = 3600 s 压缩，逐 tick 真实扣除氙气与电能并积分
 * Δv = (F/m)·Δt 与航程 s = ∫v dt；数据只在实际抵达目标距离且电芯有电时累积，
 * 由深空通信阵列按光行时握手后回传，绝不凭空到账。
 */
public final class DeepSpaceProbeEntity extends Entity {

    public static final double DRY_KG = 900.0;
    public static final double XENON_CAP_KG = 24.0;
    public static final double ENERGY_CAP_KWH = 4800.0;
    public static final double MISSION_SECONDS_PER_TICK = 3600.0;
    public static final double ETA = 0.60;
    public static final double G0 = 9.80665;

    public double targetAu = 0.52;
    public int payload = A5DeepSpace.PROBE_SURVEY;
    public double xenonKg = XENON_CAP_KG;
    public double energyKwh = ENERGY_CAP_KWH;
    public double speedMs = 0.0;
    public double distanceM = 0.0;
    public double dataUnits = 0.0;
    public boolean thrusting = false;
    public boolean arrived = false;
    public String callsign = "SCT-PROBE";
    public java.util.UUID ownerUuid = null;

    private int dataTimer = 0;

    public DeepSpaceProbeEntity(EntityType<DeepSpaceProbeEntity> type, World world) {
        super(type, world);
        this.ignoreCameraFrustum = true;
        this.noClip = true;
        this.setNoGravity(true);
    }

    public static String payloadName(int p) {
        return switch (p) {
            case A5DeepSpace.PROBE_SCIENCE -> "科学探测";
            case A5DeepSpace.PROBE_RELAY -> "深空中继";
            default -> "地形勘测";
        };
    }

    public static double mdotKgS() {
        return DeepSpaceMechanics.ION_THRUST_N / (DeepSpaceMechanics.ION_ISP * G0);
    }

    public static double powerKw() {
        return DeepSpaceMechanics.ION_THRUST_N * DeepSpaceMechanics.ION_ISP * G0 / (2.0 * ETA) / 1000.0;
    }

    public double massKg() { return DRY_KG + xenonKg; }

    public double targetDistanceM() { return Math.max(1.0, targetAu * DeepSpaceMechanics.AU); }

    @Override
    protected void initDataTracker() {}

    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeHitByProjectile() { return false; }
    @Override public boolean canAddPassenger(Entity passenger) { return false; }
    @Override public Vec3d getVelocity() { return Vec3d.ZERO; }
    @Override public void setVelocity(Vec3d velocity) {}

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof net.minecraft.server.world.ServerWorld sw)) return;
        // 探测器以锚点为中心缓慢远离，视觉上体现航行而不占用真实物理碰撞
        double targetDist = targetDistanceM();
        arrived = distanceM >= targetDist;
        thrusting = !arrived && xenonKg > 0.0 && energyKwh > 0.0;
        if (thrusting) {
            double xenonNeed = mdotKgS() * MISSION_SECONDS_PER_TICK;
            double kwhNeed = powerKw() * MISSION_SECONDS_PER_TICK / 3600.0;
            double used = Math.min(1.0, Math.min(xenonKg / xenonNeed, energyKwh / kwhNeed));
            xenonKg -= xenonNeed * used;
            energyKwh -= kwhNeed * used;
            double accel = DeepSpaceMechanics.ION_THRUST_N / massKg();
            double dt = MISSION_SECONDS_PER_TICK * used;
            distanceM += speedMs * dt + 0.5 * accel * dt * dt;
            speedMs += accel * dt;
            setPosition(getX() + Math.cos(phaseVisual()) * 0.02, getY(), getZ() + Math.sin(phaseVisual()) * 0.02);
        }
        // 载荷科学数据：抵达目标距离且电芯有电才产出
        energyKwh -= 0.02;
        if (arrived && energyKwh > 0.0) {
            int period = payload == A5DeepSpace.PROBE_SCIENCE ? 50
                    : payload == A5DeepSpace.PROBE_RELAY ? 100 : 75;
            if (++dataTimer >= period) {
                dataTimer = 0;
                dataUnits += 1.0;
                }
        }
    }

    private double phaseVisual() { return (getWorld().getTime() + getId()) * 0.02; }

    public String statusLine() {
        return "§b[深空探测器] §f" + callsign + " §7| 载荷 §f" + payloadName(payload)
                + " §7| 目标 §f" + Units.fmt(targetAu, 3) + " AU"
                + " §7| 航程 §f" + Units.distance(distanceM)
                + " §7| 速度 §f" + Units.speed(speedMs)
                + " §7| 推进 §f" + (thrusting ? "离子点火" : (arrived ? "抵达目标" : "待机"))
                + " §7| 氙 §f" + Units.fmt(xenonKg, 2) + " kg §7| 电芯 §f" + Units.kwh(energyKwh)
                + " §7| 待回传数据 §f" + Units.fmt(dataUnits, 0) + " U";
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        targetAu = Units.clamp(nbt.getDouble("targetAu"), 0.001, 10.0);
        payload = (int) Units.clamp(nbt.getInt("payload"), 0, 2);
        xenonKg = Units.clamp(nbt.getDouble("xenonKg"), 0.0, XENON_CAP_KG);
        energyKwh = Units.clamp(nbt.getDouble("energyKwh"), 0.0, ENERGY_CAP_KWH);
        speedMs = Math.max(0.0, nbt.getDouble("speedMs"));
        distanceM = Math.max(0.0, nbt.getDouble("distanceM"));
        dataUnits = Math.max(0.0, nbt.getDouble("dataUnits"));
        arrived = nbt.getBoolean("arrived");
        callsign = nbt.getString("callsign");
        ownerUuid = nbt.contains("ownerUuid") ? nbt.getUuid("ownerUuid") : null;
        if (callsign.isEmpty()) callsign = "SCT-PROBE";
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putDouble("targetAu", targetAu);
        nbt.putInt("payload", payload);
        nbt.putDouble("xenonKg", xenonKg);
        nbt.putDouble("energyKwh", energyKwh);
        nbt.putDouble("speedMs", speedMs);
        nbt.putDouble("distanceM", distanceM);
        nbt.putDouble("dataUnits", dataUnits);
        nbt.putBoolean("arrived", arrived);
        nbt.putString("callsign", callsign);
        if (ownerUuid != null) nbt.putUuid("ownerUuid", ownerUuid);
    }

    @Override
    public Text getName() { return Text.literal(callsign); }
}
