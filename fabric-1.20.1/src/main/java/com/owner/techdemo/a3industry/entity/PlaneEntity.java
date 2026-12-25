package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.Units;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 3 — 可驾驶飞机（真实升力/推力/阻力气动模型）。
 *
 * L = 0.5 × ρ × v² × S × C_L；起飞速度 ~65 km/h，低于该速度升力不足会失速下坠；
 * 推力 P/v 随空速衰减，爬升消耗重力势能，全部由聚变电芯 kWh 真实供能。
 */
public final class PlaneEntity extends AbstractVehicleEntity {

    public static final EntityType<PlaneEntity> TYPE = EntityType.Builder
            .create(PlaneEntity::new, SpawnGroup.MISC)
            .setDimensions(2.4F, 1.4F)
            .maxTrackingRange(16)
            .trackingTickInterval(2)
            .build("a3i_plane");

    public static final double MASS_KG = 650.0;
    public static final double WING_AREA_M2 = 10.0;
    public static final double MAX_THRUST_KW = 180.0;
    public static final double PROP_EFF = 0.72;
    public static final double DRAG_COEFF = 0.06;
    public static final double FRONTAL_AREA_M2 = 1.2;
    public static final double MAX_SPEED_MS = 85.0; // 306 km/h
    public static final double MAX_ALTITUDE = 320.0;

    public double pitch = 0.0;   // 抬头角参数 [-0.5, 1.0]
    public double liftN = 0.0;

    public PlaneEntity(EntityType<PlaneEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
    }

    @Override
    public double getMountedHeightOffset() { return 1.1; }

    @Override
    protected void tickVehicle() {
        double dt = 1.0 / 20.0;
        double throttle = ctrlForward;
        double steer = ctrlSideways;

        // 抬头 / 低头（Space 抬升，Shift 下压），松开后缓慢回中
        if (ctrlJump) pitch += 1.6 * dt;
        else if (ctrlSneak) pitch -= 1.6 * dt;
        else pitch *= 0.985;
        pitch = Units.clamp(pitch, -0.45, 1.0);

        double thrustKw = 0.0;
        double thrustN = 0.0;
        if (throttle > 0.01 && energyKwh > 0) {
            double wantKw = MAX_THRUST_KW * throttle;
            double supply = drawPower(wantKw / 0.92);
            thrustKw = wantKw * supply;
            thrustN = thrustKw * 1000.0 * PROP_EFF / Math.max(speedMs, 8.0);
        }
        lastPowerKw = thrustKw;
        lastTorqueNm = Units.torqueFromKw(thrustKw, Math.max(1200.0, speedMs * 90.0));

        double cl = 0.35 + 0.85 * Math.max(0.0, pitch);
        liftN = Units.liftN(speedMs, WING_AREA_M2, cl);
        lastLiftN = liftN;
        double weightN = MASS_KG * Units.GRAVITY;
        double dragN = 0.5 * Units.AIR_DENSITY * DRAG_COEFF * FRONTAL_AREA_M2 * speedMs * speedMs
                + (isOnGround() ? 0.015 * weightN : 0.0);
        double climbN = weightN * Math.sin(pitch * 0.55);
        double accel = (thrustN - dragN - climbN) / MASS_KG;
        speedMs = Units.clamp(speedMs + accel * dt, 0.0, MAX_SPEED_MS);

        // 垂直升力：地面滑行时不能穿地，离地后按 L-W 加速
        double vy = getVelocity().y;
        if (isOnGround() && liftN <= weightN) {
            vy = Math.max(0.0, vy);
        } else {
            vy = (liftN - weightN) / MASS_KG * dt + vy * 0.94;
            vy = Units.clamp(vy, -14.0, 12.0);
        }
        if (getY() > MAX_ALTITUDE && vy > 0) vy = 0;

        if (Math.abs(steer) > 0.01 && (speedMs > 1.0 || !isOnGround())) {
            setYaw(getYaw() + (float) (steer * 1.5 * dt));
        }

        double rad = Math.toRadians(getYaw());
        double vx = -Math.sin(rad) * speedMs;
        double vz = Math.cos(rad) * speedMs;
        moveWithCollisions(vx, vy, vz);

        if (isOnGround()) status = speedMs < 15.0 ? "地面滑行" : "起飞加速";
        else if (liftN < weightN * 0.92) status = "§c失速警告";
        else if (vy > 0.5) status = "爬升";
        else if (vy < -0.5) status = "下降";
        else status = "巡航";
    }

    @Override
    public String hudLine() {
        return "§b[飞机] §f" + Units.speed(speedMs)
                + " §7| 高度 §f" + Units.distance(getY())
                + " §7| 升力 §f" + Units.fmt(liftN / 1000.0, 2) + " kN"
                + " §7| 推力 §f" + Units.power(lastPowerKw)
                + " §7| 电芯 §f" + Units.kwh(energyKwh)
                + " §7| 里程 §f" + Units.distance(odometerKm * 1000.0)
                + " §7| " + status;
    }
}
