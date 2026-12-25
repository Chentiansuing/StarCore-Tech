package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.A4Space;
import com.owner.techdemo.a4space.OrbitalMechanics;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 4 — 在轨卫星实体（开普勒圆轨道 + 载荷真实耗电产出）。
 *
 * 轨道周期由 T = 2π√((R+h)³/μ) 真实计算；游戏内按 1 tick = 15 s 轨道时间加速，
 * 使 200 km 低轨约 18 秒绕行一圈，便于地面测控天线建立链路。
 * 载荷只有被地面站链接且自身电芯有电时才产出，绝不凭空生成 RP 或企业币。
 */
public final class SatelliteEntity extends Entity {

    public static final double MAX_ENERGY_KWH = 20.0;
    public static final double ORBIT_TIME_SECONDS_PER_TICK = 15.0;

    public double orbitAltKm = A4Space.TARGET_ORBIT_KM;
    public double inclinationDeg = 28.0;
    public double phase = 0.0;
    public double anchorX = 0.0;
    public double anchorZ = 0.0;
    public double energyKwh = 8.0;
    public int payload = A4Space.PAYLOAD_OBSERVER;
    public boolean linked = false;
    public double dataUnits = 0.0;
    public String callsign = "SCT-ORBIT";
    public long paidCoins = 0L;
    public java.util.UUID ownerUuid = null;
    public int linkTimer = 0;

    private int workTimer = 0;

    public SatelliteEntity(EntityType<SatelliteEntity> type, World world) {
        super(type, world);
        this.ignoreCameraFrustum = true;
        this.noClip = true;
        this.setNoGravity(true);
    }

    public static String payloadName(int p) {
        return switch (p) {
            case A4Space.PAYLOAD_RELAY -> "遥测中继";
            case A4Space.PAYLOAD_OBSERVER -> "对地遥感";
            case A4Space.PAYLOAD_LAB -> "微重力实验";
            default -> "未知载荷";
        };
    }

    public double periodSeconds() {
        return OrbitalMechanics.orbitalPeriod(orbitAltKm * 1000.0);
    }

    public double speedMs() {
        return OrbitalMechanics.orbitalSpeed(orbitAltKm * 1000.0);
    }

    public double charge(double kwh) {
        double add = Math.min(Math.max(0.0, kwh), MAX_ENERGY_KWH - energyKwh);
        energyKwh += add;
        return add;
    }

    @Override
    protected void initDataTracker() {}

    @Override
    public boolean isPushable() { return false; }
    @Override
    public boolean canBeHitByProjectile() { return false; }
    @Override
    public boolean canAddPassenger(Entity passenger) { return false; }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (linkTimer > 0) linkTimer--;
        else linked = false;
        // 开普勒圆轨道推进
        phase += 2.0 * Math.PI * ORBIT_TIME_SECONDS_PER_TICK / Math.max(60.0, periodSeconds());
        if (phase > 2.0 * Math.PI) phase -= 2.0 * Math.PI;
        double frac = Units.clamp((orbitAltKm - 160.0) / 400.0, 0.0, 1.0);
        double radius = 24.0 + 36.0 * frac;
        double y = 165.0 + 70.0 * frac + Math.sin(phase) * Math.sin(Math.toRadians(inclinationDeg)) * 6.0;
        setPosition(anchorX + Math.cos(phase) * radius, y, anchorZ + Math.sin(phase) * radius);
        setVelocity(Vec3d.ZERO);

        // 载荷真实耗电产出（需地面测控链路）

        if (++workTimer >= 100) {
            workTimer = 0;
            if (!linked || energyKwh <= 0.05) return;
            if (payload == A4Space.PAYLOAD_LAB) {
                double got = Math.min(energyKwh, 0.4);
                energyKwh -= got;
                if (got >= 0.39) dataUnits += 1.0; // 由地面微重力解算站兑现为 RP
            } else if (payload == A4Space.PAYLOAD_OBSERVER) {
                double got = Math.min(energyKwh, 0.2);
                energyKwh -= got;
                if (got >= 0.19) dataUnits += 1.0;
            } else if (payload == A4Space.PAYLOAD_RELAY) {
                double got = Math.min(energyKwh, 0.05);
                energyKwh -= got;
            }
        }
    }

    public String statusLine() {
        return "§b[卫星 " + callsign + "] §7载荷 §f" + payloadName(payload)
                + " §7| 轨道 §f" + Units.fmt(orbitAltKm, 1) + " km"
                + " §7| 速度 §f" + Units.speed(speedMs())
                + " §7| 周期 §f" + Units.fmt(periodSeconds() / 60.0, 1) + " min"
                + " §7| 电芯 §f" + Units.kwh(energyKwh)
                + " §7| 链路 §f" + (linked ? "§a接通" : "§c中断")
                + " §7| 数据 §f" + Units.fmt(dataUnits, 0);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        orbitAltKm = Units.clamp(nbt.getDouble("orbitAltKm"), 120.0, 600.0);
        inclinationDeg = Units.clamp(nbt.getDouble("inclinationDeg"), 0.0, 90.0);
        phase = nbt.getDouble("phase");
        anchorX = nbt.getDouble("anchorX");
        anchorZ = nbt.getDouble("anchorZ");
        energyKwh = Units.clamp(nbt.getDouble("energyKwh"), 0.0, MAX_ENERGY_KWH);
        payload = (int) Units.clamp(nbt.getInt("payload"), 0, 2);
        linked = nbt.getBoolean("linked");
        dataUnits = Math.max(0.0, nbt.getDouble("dataUnits"));
        callsign = nbt.getString("callsign");
        paidCoins = Math.max(0L, nbt.getLong("paidCoins"));
        linkTimer = nbt.getInt("linkTimer");
        ownerUuid = nbt.contains("ownerUuid") ? nbt.getUuid("ownerUuid") : null;
        if (callsign.isEmpty()) callsign = "SCT-ORBIT";
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putDouble("orbitAltKm", orbitAltKm);
        nbt.putDouble("inclinationDeg", inclinationDeg);
        nbt.putDouble("phase", phase);
        nbt.putDouble("anchorX", anchorX);
        nbt.putDouble("anchorZ", anchorZ);
        nbt.putDouble("energyKwh", energyKwh);
        nbt.putInt("payload", payload);
        nbt.putBoolean("linked", linked);
        nbt.putDouble("dataUnits", dataUnits);
        nbt.putString("callsign", callsign);
        nbt.putLong("paidCoins", paidCoins);
        nbt.putInt("linkTimer", linkTimer);
        if (ownerUuid != null) nbt.putUuid("ownerUuid", ownerUuid);
    }
}
