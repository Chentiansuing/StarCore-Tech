package com.owner.techdemo.a4space.entity;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a3industry.entity.AbstractVehicleEntity;
import com.owner.techdemo.a4space.A4Entities;
import com.owner.techdemo.a4space.A4Space;
import com.owner.techdemo.a4space.OrbitalMechanics;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 4 — 可驾驶液体火箭（服务端权威 SI 物理，继承 Alpha 3 载具控制框架）。
 *
 * 真实质量守恒：推进剂按 ṁ = F / (Isp·g0) 逐 tick 扣除；
 * 重力 g(h) = μ/(R+h)²、气动阻力 D = 0.5ρv²C_dA、重力转弯、齐奥尔科夫斯基 Δv 全程生效。
 * 达到 160 km 且速度 ≥ 95% 圆轨道速度时自动入轨并部署卫星载荷；
 * 推进剂耗尽未入轨则弹道回落，绝不凭空入轨。
 */
public final class RocketEntity extends AbstractVehicleEntity {

    /** 空载质量 (kg) */
    public static final double DRY_KG = 12_000.0;
    /** 最大推进剂质量 (kg)，约 42 t 起飞总质量 */
    public static final double MAX_PROP_KG = 30_000.0;
    /** 海平面推力 (N) */
    public static final double SEA_THRUST_N = 760_000.0;
    /** 阻力系数 × 迎风面积 */
    public static final double CD_AREA = 0.32 * 3.8;

    public double dryKg = DRY_KG;
    public double propKg = MAX_PROP_KG;
    public int propType = 0; // 0 = RP-1/LOX, 1 = LH2/LOX
    public int payload = A4Space.PAYLOAD_OBSERVER;
    public double altM = 0.0;
    public double downrangeM = 0.0;
    public double vy = 0.0;
    public double vh = 0.0;
    public double launchX = 0.0;
    public double launchZ = 0.0;
    public double baseY = 0.0;
    public boolean fired = false;
    public boolean deployed = false;
    public boolean crashed = false;

    public double lastThrustKn = 0.0;
    public double lastMassFlowKgs = 0.0;
    public double lastDragN = 0.0;
    public double lastPitchDeg = 90.0;
    public String callsign = "SCT-LAUNCH";
    public java.util.UUID ownerUuid = null;

    public RocketEntity(EntityType<RocketEntity> type, World world) {
        super(type, world);
        this.ignoreCameraFrustum = true;
        this.noClip = true;
        this.setNoGravity(true);
    }

    public OrbitalMechanics.Propellant propellant() {
        return propType == 1 ? OrbitalMechanics.Propellant.LH2_LOX : OrbitalMechanics.Propellant.RP1_LOX;
    }

    public double totalMassKg() { return dryKg + Math.max(0.0, propKg); }

    public double remainingDeltaV() {
        return OrbitalMechanics.tsiolkovsky(totalMassKg(), dryKg, propellant().isp(altM));
    }

    @Override
    public boolean canAddPassenger(Entity passenger) { return !hasPassengers() && !crashed && !deployed; }

    @Override
    public double getMountedHeightOffset() { return 1.6; }

    @Override
    protected void tickVehicle() {
        if (!(getWorld() instanceof ServerWorld sw)) return;
        double dt = OrbitalMechanics.SIM_SECONDS_PER_TICK;
        boolean throttle = ctrlForward > 0.05 && !crashed && !deployed && propKg > 0.0;
        double isp = propellant().isp(altM);
        double thrustN = throttle ? SEA_THRUST_N * (0.90 + 0.17 * Units.clamp(altM / 120_000.0, 0.0, 1.0)) : 0.0;
        double mdot = OrbitalMechanics.massFlow(thrustN, isp);
        double spentKg = Math.min(propKg, mdot * dt);
        if (throttle) {
            // 推进剂不足时按实际可用量缩放推力，保证质量与动量严格守恒
            if (mdot * dt > spentKg && spentKg > 0) {
                thrustN *= spentKg / (mdot * dt);
                mdot = OrbitalMechanics.massFlow(thrustN, isp);
            }
            propKg -= spentKg;
            fired = true;
        }
        lastThrustKn = thrustN / 1000.0;
        lastMassFlowKgs = mdot;

        double mass = totalMassKg();
        double speed = Math.hypot(vh, vy);
        double dragN = OrbitalMechanics.drag(altM, speed, 0.32, CD_AREA / 0.32);
        lastDragN = dragN;
        double g = OrbitalMechanics.gravity(altM);
        // 重力转弯：0 km 垂直 90°，120 km 转为水平 0°
        double pitchRad = Math.toRadians(90.0 * (1.0 - Units.clamp(altM / 120_000.0, 0.0, 1.0)));
        lastPitchDeg = Math.toDegrees(pitchRad);

        double thrustY = thrustN * Math.sin(pitchRad);
        double thrustH = thrustN * Math.cos(pitchRad);
        double dragY = speed > 0.01 ? dragN * (vy / speed) : 0.0;
        double dragH = speed > 0.01 ? dragN * (vh / speed) : 0.0;
        double ay = (thrustY - dragY) / mass - g;
        double ah = (thrustH - dragH) / mass;
        vy += ay * dt;
        vh += ah * dt;
        altM = Math.max(0.0, altM + vy * dt);
        downrangeM = Math.max(0.0, downrangeM + vh * dt);
        speedMs = Math.hypot(vh, vy);
        lastPowerKw = thrustN * OrbitalMechanics.G0 * isp / 2.0 / 1000.0; // 喷流机械功率量级

        // 入轨判定：160 km 以上且 ≥95% 圆轨道速度
        double vOrbit = OrbitalMechanics.orbitalSpeed(altM);
        if (!deployed && !crashed && altM >= OrbitalMechanics.ORBIT_MIN_ALT_M
                && speedMs >= vOrbit * 0.95) {
            deploySatellite(sw);
            return;
        }
        // 坠落判定
        if (fired && altM <= 0.01 && vy < 0.0) {
            crashed = true;
            vy = 0.0; vh = 0.0;
            net.minecraft.entity.player.PlayerEntity p = getControllingPassenger();
            if (p != null) {
                p.sendMessage(Text.literal("§c[发射失败] 推进剂耗尽未入轨 · 火箭已坠毁 · 需重新加注并点火"), false);
            }
        }

        // 视觉坐标映射（保持在 Minecraft 世界高度上限内，同时按里程绕发射点移动）
        double angle = downrangeM / 40_000.0;
        double r = Math.min(48.0, downrangeM / 1000.0);
        double visualY = baseY + Math.min(altM / 1400.0, 150.0);
        setPosition(launchX + Math.cos(angle) * r, visualY, launchZ + Math.sin(angle) * r);
        setVelocity(Vec3d.ZERO);
    }

    /** 入轨后部署真实卫星实体，乘客自动切到卫星视角之外的安全提示。 */
    private void deploySatellite(ServerWorld sw) {
        deployed = true;
        SatelliteEntity sat = A4Entities.SATELLITE_TYPE.create(sw);
        if (sat == null) return;
        sat.orbitAltKm = altM / 1000.0;
        sat.inclinationDeg = 28.0 + (float) (Math.abs(getYaw()) % 30.0);
        sat.phase = downrangeM / 40_000.0;
        sat.anchorX = launchX;
        sat.anchorZ = launchZ;
        sat.payload = payload;
        sat.energyKwh = Math.min(SatelliteEntity.MAX_ENERGY_KWH, 4.0 + energyKwh * 0.25);
        sat.callsign = callsign;
        sat.ownerUuid = ownerUuid;
        sw.spawnEntity(sat);
        net.minecraft.entity.player.PlayerEntity p = getControllingPassenger();
        if (p != null) {
            p.sendMessage(Text.literal("§a[入轨成功] " + sat.statusLine()), false);
            p.sendMessage(Text.literal("§7载荷已部署 · 用地面测控天线建立链路后开始工作"), false);
            p.stopRiding();
        }
        discard();
    }

    @Override
    public String hudLine() {
        String stage = crashed ? "§c坠毁" : deployed ? "§a已入轨" : fired ? "§e飞行中" : "§7待点火";
        OrbitalMechanics.Propellant p = propellant();
        return "§b[火箭 " + callsign + "] " + stage
                + " §7| 高度 §f" + Units.fmt(altM / 1000.0, 2) + " km"
                + " §7| 速度 §f" + Units.speed(speedMs)
                + " §7| 推力 §f" + Units.fmt(lastThrustKn, 0) + " kN"
                + " §7| 质量流 §f" + Units.fmt(lastMassFlowKgs, 1) + " kg/s"
                + " §7| 推进剂 §f" + Units.mass(propKg)
                + " §7| 剩余 Δv §f" + Units.fmt(remainingDeltaV(), 0) + " m/s"
                + " §7| Isp §f" + Units.fmt(p.isp(altM), 0) + " s"
                + " §7| W 点火 · 目标 160 km / " + Units.fmt(OrbitalMechanics.orbitalSpeed(160_000.0) * 0.95, 0) + " m/s";
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        dryKg = Math.max(1.0, nbt.getDouble("dryKg"));
        propKg = Units.clamp(nbt.getDouble("propKg"), 0.0, MAX_PROP_KG);
        propType = (int) Units.clamp(nbt.getInt("propType"), 0, 1);
        payload = (int) Units.clamp(nbt.getInt("payload"), 0, 2);
        altM = Math.max(0.0, nbt.getDouble("altM"));
        downrangeM = Math.max(0.0, nbt.getDouble("downrangeM"));
        vy = nbt.getDouble("vy");
        vh = nbt.getDouble("vh");
        launchX = nbt.getDouble("launchX");
        launchZ = nbt.getDouble("launchZ");
        baseY = nbt.getDouble("baseY");
        fired = nbt.getBoolean("fired");
        deployed = nbt.getBoolean("deployed");
        crashed = nbt.getBoolean("crashed");
        callsign = nbt.getString("callsign");
        ownerUuid = nbt.contains("ownerUuid") ? nbt.getUuid("ownerUuid") : null;
        if (callsign.isEmpty()) callsign = "SCT-LAUNCH";
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putDouble("dryKg", dryKg);
        nbt.putDouble("propKg", propKg);
        nbt.putInt("propType", propType);
        nbt.putInt("payload", payload);
        nbt.putDouble("altM", altM);
        nbt.putDouble("downrangeM", downrangeM);
        nbt.putDouble("vy", vy);
        nbt.putDouble("vh", vh);
        nbt.putDouble("launchX", launchX);
        nbt.putDouble("launchZ", launchZ);
        nbt.putDouble("baseY", baseY);
        nbt.putBoolean("fired", fired);
        nbt.putBoolean("deployed", deployed);
        nbt.putBoolean("crashed", crashed);
        nbt.putString("callsign", callsign);
        if (ownerUuid != null) nbt.putUuid("ownerUuid", ownerUuid);
    }
}
