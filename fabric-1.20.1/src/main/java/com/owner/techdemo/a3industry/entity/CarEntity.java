package com.owner.techdemo.a3industry.entity;

import com.owner.techdemo.a3industry.Units;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.world.World;

/**
 * 1.3 Alpha 3 — 可驾驶汽车（真实 SI 动力学：N·m / RPM / kW / m/s / km/h）。
 *
 * 驱动力 F = τ × 传动比 / 轮半径；发动机功率上限恒定，高速时扭矩按 P/ω 自然衰减；
 * 滚阻 + 空气阻力 + 电芯 kWh 消耗全部按真实公式计算。
 */
public final class CarEntity extends AbstractVehicleEntity {

    public static final EntityType<CarEntity> TYPE = EntityType.Builder
            .create(CarEntity::new, SpawnGroup.MISC)
            .setDimensions(1.7F, 1.3F)
            .maxTrackingRange(10)
            .trackingTickInterval(2)
            .build("a3i_car");

    public static final double MASS_KG = 900.0;
    public static final double WHEEL_RADIUS_M = 0.35;
    public static final double GEAR_RATIO = 4.5;
    public static final double MAX_TORQUE_NM = 450.0;
    public static final double MAX_POWER_KW = 118.0;
    public static final double DRIVETRAIN_EFF = 0.88;
    public static final double ROLL_COEFF = 0.018;
    public static final double DRAG_COEFF = 0.32;
    public static final double FRONTAL_AREA_M2 = 2.2;
    public static final double MAX_SPEED_MS = 45.0; // 162 km/h

    public CarEntity(EntityType<CarEntity> type, World world) { super(type, world); }

    @Override
    protected void tickVehicle() {
        double dt = 1.0 / 20.0;
        double throttle = ctrlForward;
        double steer = ctrlSideways;
        boolean braking = ctrlJump;

        // 由车轮线速度反推发动机转速 RPM
        double wheelRpm = speedMs / (2.0 * Math.PI * WHEEL_RADIUS_M) * 60.0;
        double engineRpm = Math.max(600.0, wheelRpm * GEAR_RATIO);
        double availableTorque = Math.min(MAX_TORQUE_NM,
                Units.torqueFromKw(MAX_POWER_KW, engineRpm));

        double driveN = 0.0;
        if (throttle > 0.01 && energyKwh > 0) {
            double wantKw = Units.mechKw(availableTorque, engineRpm) / DRIVETRAIN_EFF;
            double supply = drawPower(wantKw);
            lastTorqueNm = availableTorque * supply * throttle;
            lastPowerKw = wantKw * supply * throttle;
            driveN = lastTorqueNm * GEAR_RATIO / WHEEL_RADIUS_M;
            status = "驱动";
        } else if (throttle < -0.01 && speedMs > 0.5 && energyKwh > 0) {
            double wantKw = MAX_POWER_KW * 0.35;
            double supply = drawPower(wantKw);
            lastTorqueNm = availableTorque * 0.4 * supply;
            lastPowerKw = wantKw * supply;
            driveN = -lastTorqueNm * GEAR_RATIO / WHEEL_RADIUS_M;
            status = "倒车";
        } else {
            lastTorqueNm = 0.0;
            lastPowerKw = 0.0;
            status = energyKwh <= 0 ? "§c电芯耗尽" : "滑行";
        }

        double rollN = ROLL_COEFF * MASS_KG * Units.GRAVITY;
        double airN = 0.5 * Units.AIR_DENSITY * DRAG_COEFF * FRONTAL_AREA_M2 * speedMs * speedMs;
        double accel = (driveN - rollN - airN) / MASS_KG;
        if (braking) accel -= 12.0 * (speedMs >= 0 ? 1.0 : -1.0);
        speedMs = Units.clamp(speedMs + accel * dt, 0.0, MAX_SPEED_MS);
        if (Math.abs(speedMs) < 0.03) speedMs = 0.0;

        if (Math.abs(steer) > 0.01 && speedMs > 0.4) {
            double factor = Units.clamp(speedMs / 4.0, 0.0, 1.0);
            setYaw(getYaw() + (float) (steer * factor * 2.2 * dt * (throttle < -0.01 ? -1.0 : 1.0)));
        }

        double rad = Math.toRadians(getYaw());
        double vx = -Math.sin(rad) * speedMs;
        double vz = Math.cos(rad) * speedMs;
        moveWithCollisions(vx, getVelocity().y, vz);
    }

    @Override
    public String hudLine() {
        double rangeKm = energyKwh / 0.18; // 约 18 kWh/100 km 的整车能耗基准
        return "§b[汽车] §f" + Units.speed(speedMs)
                + " §7| 功率 §f" + Units.power(lastPowerKw)
                + " §7| 扭矩 §f" + Units.torque(lastTorqueNm)
                + " §7| 电芯 §f" + Units.kwh(energyKwh)
                + " §7| 续航 §f" + Units.distance(rangeKm)
                + " §7| 里程 §f" + Units.distance(odometerKm * 1000.0)
                + " §7| " + status;
    }
}
