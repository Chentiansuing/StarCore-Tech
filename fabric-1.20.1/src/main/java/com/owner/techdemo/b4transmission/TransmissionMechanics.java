package com.owner.techdemo.b4transmission;

/**
 * 1.3 Beta 4 — 机械传动与热工动力核心物理（全部真实 SI 工程公式）。
 *
 * 不做游戏化魔法倍率：公式、效率与材料参数均来自机械设计手册与热力学第一/第二定律。
 */
public final class TransmissionMechanics {

    /** RPM → rad/s */
    public static double omega(double rpm) { return rpm * Math.PI / 30.0; }

    /** rad/s → RPM */
    public static double rpm(double omega) { return omega * 30.0 / Math.PI; }

    /** 轴功率 P [W] = τ [N·m] × ω [rad/s] */
    public static double shaftPowerW(double torqueNm, double rpm) {
        return torqueNm * omega(rpm);
    }

    /** 由轴功率与转速反推扭矩 [N·m] */
    public static double torqueNm(double powerW, double rpm) {
        double w = omega(rpm);
        return w < 1e-9 ? 0.0 : powerW / w;
    }

    /** 齿轮传动比 i = z₂ / z₁ */
    public static double gearRatio(int z1, int z2) { return (double) z2 / z1; }

    /** 齿轮副输出转速 [RPM] */
    public static double gearOutRpm(double inRpm, double ratio) { return inRpm / ratio; }

    /** 齿轮副输出扭矩 [N·m] = i · η · τ_in */
    public static double gearOutTorque(double inTorque, double ratio, double eff) {
        return inTorque * ratio * eff;
    }

    /** 行星排传动比 i = 1 + z_ring / z_sun （齿圈固定、太阳轮输入、行星架输出） */
    public static double planetaryRatio(int sun, int ring) { return 1.0 + (double) ring / sun; }

    /** 带速 v [m/s] = ω · r */
    public static double beltSpeed(double rpm, double radiusM) { return omega(rpm) * radiusM; }

    /** 实际从动轮转速（含滑移率） */
    public static double beltOutRpm(double inRpm, double r1, double r2, double slip) {
        return inRpm * (r1 / r2) * (1.0 - slip);
    }

    /** 链速 v [m/s] = z · p · RPM / 60 */
    public static double chainSpeed(double rpm, int teeth, double pitchM) {
        return teeth * pitchM * rpm / 60.0;
    }

    /** 摩擦离合器最大静摩擦扭矩 [N·m] = μ · F · R · n */
    public static double clutchTorque(double mu, double clampForceN, double radiusM, int surfaces) {
        return mu * clampForceN * radiusM * surfaces;
    }

    /** 飞轮转动惯量 [kg·m²]，实心圆盘 I = ½·m·r² */
    public static double flywheelInertia(double massKg, double radiusM) {
        return 0.5 * massKg * radiusM * radiusM;
    }

    /** 飞轮储能 [J] = ½·I·ω² */
    public static double flywheelEnergy(double inertiaKgM2, double rpm) {
        double w = omega(rpm);
        return 0.5 * inertiaKgM2 * w * w;
    }

    /** 滑动轴承摩擦扭矩 [N·m] = μ · F · r */
    public static double bearingFrictionTorque(double mu, double loadN, double journalRadiusM) {
        return mu * loadN * journalRadiusM;
    }

    /** 轴承摩擦损耗功率 [W] = T_f · ω */
    public static double bearingLossW(double frictionTorqueNm, double rpm) {
        return frictionTorqueNm * omega(rpm);
    }

    /** 润滑油温升 ΔT [K] = P_loss / (ṁ · c_p)，其中 c_p 输入 kJ/(kg·K) */
    public static double oilTempRiseK(double lossW, double flowKgS, double cpKjKgK) {
        return flowKgS <= 1e-9 || cpKjKgK <= 1e-9 ? 0.0 : lossW / 1000.0 / (flowKgS * cpKjKgK);
    }

    /** 蒸汽轮机内功率 [W] = ṁ [kg/s] × Δh [kJ/kg] × η × 1000 */
    public static double turbinePowerW(double massFlowKgS, double deltaHKjKg, double efficiency) {
        return massFlowKgS * deltaHKjKg * efficiency * 1000.0;
    }

    /** 传热Equation：Φ [W] = ṁ [kg/s] × c_p [kJ/(kg·K)] × ΔT [K] × 1000 */
    public static double heatFlowW(double massFlowKgS, double cpKjKgK, double deltaTK) {
        return massFlowKgS * cpKjKgK * deltaTK * 1000.0;
    }

    /** 对流传热 Φ [W] = h · A · ΔT */
    public static double convectionW(double hWm2K, double areaM2, double deltaTK) {
        return hWm2K * areaM2 * deltaTK;
    }

    /** 离心调速器飞球离心力 [N] = m · ω² · r */
    public static double governorForce(double massKg, double radiusM, double rpm) {
        double w = omega(rpm);
        return massKg * w * w * radiusM;
    }

    /** 弹性联轴器扭转角 θ [rad] = τ / k */
    public static double couplingTwistRad(double torqueNm, double stiffnessNmRad) {
        return stiffnessNmRad <= 1e-9 ? 0.0 : torqueNm / stiffnessNmRad;
    }

    /** 分级传动链总效率（各级相乘） */
    public static double chainEfficiency(double... effs) {
        double e = 1.0;
        for (double x : effs) e *= x;
        return e;
    }

    /** 能量守恒残差 [J]：输入 − 输出 − 损耗 − 储能变化 */
    public static double energyBalance(double inJ, double outJ, double lossJ, double storedDeltaJ) {
        return inJ - outJ - lossJ - storedDeltaJ;
    }

    // ---------- 命令报告 ----------

    public static String[] constants() {
        return new String[] {
                "§b=== Beta 4 机械传动与热工动力 · 工程常数 ===",
                "§7基准轴 §f" + PowerUnits.speedRot(B4Transmission.BASE_RPM)
                        + " §7× §f" + PowerUnits.torque(B4Transmission.BASE_TORQUE)
                        + " §7→ §f" + PowerUnits.kilowatt(B4Transmission.BASE_SHAFT_KW),
                "§7齿轮副 §fz₁=" + B4Transmission.GEAR_Z1 + " / z₂=" + B4Transmission.GEAR_Z2
                        + " §7i=" + PowerUnits.ratio(gearRatio(B4Transmission.GEAR_Z1, B4Transmission.GEAR_Z2))
                        + " §7η=" + PowerUnits.pct(B4Transmission.GEAR_EFF),
                "§7行星排 §fz_s=" + B4Transmission.PLANET_SUN + " / z_r=" + B4Transmission.PLANET_RING
                        + " §7i=" + PowerUnits.ratio(planetaryRatio(B4Transmission.PLANET_SUN, B4Transmission.PLANET_RING)),
                "§7V 带 §fr₁=" + B4Transmission.BELT_R1 + " m / r₂=" + B4Transmission.BELT_R2
                        + " m §7滑移 " + PowerUnits.pct(B4Transmission.BELT_SLIP),
                "§7滚子链 §fp=" + (B4Transmission.CHAIN_PITCH * 1000) + " mm §7z₁=" + B4Transmission.CHAIN_Z1
                        + " / z₂=" + B4Transmission.CHAIN_Z2,
                "§7摩擦离合器 §fμ=" + B4Transmission.CLUTCH_MU + " · F=" + PowerUnits.force(B4Transmission.CLUTCH_FORCE)
                        + " · R=" + B4Transmission.CLUTCH_R + " m · n=" + B4Transmission.CLUTCH_SURFACES,
                "§7飞轮 §fm=" + B4Transmission.FLYWHEEL_MASS + " kg · r=" + B4Transmission.FLYWHEEL_R
                        + " m §7I=" + PowerUnits.inertia(flywheelInertia(B4Transmission.FLYWHEEL_MASS, B4Transmission.FLYWHEEL_R)),
                "§7蒸汽轮机 §fṁ=" + PowerUnits.massFlow(B4Transmission.TURBINE_FLOW)
                        + " · Δh=" + PowerUnits.f(B4Transmission.TURBINE_DH) + " kJ/kg"
                        + " · η=" + PowerUnits.pct(B4Transmission.TURBINE_INTERNAL_EFF * B4Transmission.TURBINE_MECH_EFF),
                "§7用法 §f/starcoremain beta4 units | shaft <τ N·m> <RPM> | gear <z₁> <z₂> <τ> <RPM> | thermal <ṁ kg/s> <c_p> <ΔT K> | turbine <ṁ> <Δh> <η> | recipes | status"
        };
    }

    public static String[] shaftReport(double torqueNm, double rpm) {
        double w = omega(rpm);
        double powerW = shaftPowerW(torqueNm, rpm);
        double tf = bearingFrictionTorque(B4Transmission.BEARING_MU, B4Transmission.BEARING_LOAD_N, B4Transmission.BEARING_JOURNAL_R);
        double lossW = bearingLossW(tf, rpm);
        double dT = oilTempRiseK(lossW, B4Transmission.BEARING_OIL_FLOW, B4Transmission.OIL_CP);
        return new String[] {
                "§b=== 轴功率与动力单位（SI）===",
                "§7角速度 §f" + PowerUnits.omega(w),
                "§7输入扭矩 §f" + PowerUnits.torque(torqueNm),
                "§7轴功率 §f" + PowerUnits.watt(powerW)
                        + " §7= §f" + PowerUnits.metricHp(powerW) + " / " + PowerUnits.imperialHp(powerW),
                "§7轴承摩擦扭矩 §f" + PowerUnits.torque(tf) + " §7摩擦损耗 §f" + PowerUnits.watt(lossW),
                "§7润滑油温升 §f" + PowerUnits.deltaT(dT) + " §7(ṁ=" + PowerUnits.massFlow(B4Transmission.BEARING_OIL_FLOW)
                        + ", c_p=" + PowerUnits.specificHeat(B4Transmission.OIL_CP) + ")",
                "§7传动效率 §f" + PowerUnits.pct((powerW - lossW) / Math.max(1.0, powerW))
        };
    }

    public static String[] gearReport(int z1, int z2, double torqueNm, double rpm) {
        double i = gearRatio(z1, z2);
        double outRpm = gearOutRpm(rpm, i);
        double outT = gearOutTorque(torqueNm, i, B4Transmission.GEAR_EFF);
        double inW = shaftPowerW(torqueNm, rpm);
        double outW = shaftPowerW(outT, outRpm);
        double lossW = inW - outW;
        return new String[] {
                "§b=== 齿轮传动比与扭矩放大（SI）===",
                "§7齿数 §fz₁=" + z1 + " · z₂=" + z2 + " §7传动比 §f" + PowerUnits.ratio(i),
                "§7输入 §f" + PowerUnits.speedRot(rpm) + " × " + PowerUnits.torque(torqueNm)
                        + " §7→ §f" + PowerUnits.watt(inW),
                "§7输出 §f" + PowerUnits.speedRot(outRpm) + " × " + PowerUnits.torque(outT)
                        + " §7→ §f" + PowerUnits.watt(outW),
                "§7啮合效率 §f" + PowerUnits.pct(B4Transmission.GEAR_EFF)
                        + " §7功率损耗 §f" + PowerUnits.watt(lossW),
                "§7能量守恒残差 §f" + PowerUnits.f(energyBalance(inW * B4Transmission.SECONDS_PER_TICK,
                        outW * B4Transmission.SECONDS_PER_TICK, lossW * B4Transmission.SECONDS_PER_TICK, 0.0), 2) + " J"
        };
    }

    public static String[] thermalReport(double massFlowKgS, double cpKjKgK, double deltaTK) {
        double flowW = heatFlowW(massFlowKgS, cpKjKgK, deltaTK);
        double qTickKj = flowW * B4Transmission.SECONDS_PER_TICK / 1000.0;
        return new String[] {
                "§b=== 热力单位与载热计算（SI）===",
                "§7质量流量 §f" + PowerUnits.massFlow(massFlowKgS),
                "§7比热容 §f" + PowerUnits.specificHeat(cpKjKgK) + " §7温差 §f" + PowerUnits.deltaT(deltaTK),
                "§7热流率 §f" + PowerUnits.watt(flowW)
                        + " §7= §f" + PowerUnits.f(flowW / PowerUnits.W_PER_BTUH, 1) + " BTU/h",
                "§7每 tick 输送热量 §f" + PowerUnits.heat(qTickKj)
                        + " §7= §f" + PowerUnits.kwh(qTickKj / 3600.0),
                "§7对流参考 §fh=120 W/(m²·K) · A=1 m² → §f"
                        + PowerUnits.watt(convectionW(120.0, 1.0, deltaTK))
        };
    }

    public static String[] turbineReport(double massFlowKgS, double deltaHKjKg, double eff) {
        double powerW = turbinePowerW(massFlowKgS, deltaHKjKg, eff);
        double heatInW = massFlowKgS * deltaHKjKg * 1000.0;
        return new String[] {
                "§b=== 蒸汽轮机能量平衡（SI）===",
                "§7蒸汽流量 §f" + PowerUnits.massFlow(massFlowKgS)
                        + " §7焓降 §f" + PowerUnits.f(deltaHKjKg) + " kJ/kg",
                "§7输入热流 §f" + PowerUnits.watt(heatInW),
                "§7轴功率 §f" + PowerUnits.watt(powerW)
                        + " §7= §f" + PowerUnits.metricHp(powerW),
                "§7排热 §f" + PowerUnits.watt(heatInW - powerW)
                        + " §7总效率 §f" + PowerUnits.pct(eff)
        };
    }

    private TransmissionMechanics() {}
}
