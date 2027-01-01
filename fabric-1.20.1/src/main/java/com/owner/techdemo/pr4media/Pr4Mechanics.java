package com.owner.techdemo.pr4media;

import java.util.Locale;
import java.util.Map;

/**
 * 1.3 Prerelease 4 — 影像光学 / 光盘存储 / 电子公式计算器 / 运行状态 / 矿石与绿石 SI 工程物理。
 *
 * <p>纯科技：光通量、曝光 EV、光盘容量与刻录时间、RC/LC 截止频率、
 * 表达式递归下降求值、绿石电路储能与变压器变比全部落到真实公式与 SI 单位。
 */
public final class Pr4Mechanics {

    // ---- 影像光学 ----
    public static final double SENSOR_W_MM = 36.0;        // mm 全画幅传感器宽
    public static final double FOCAL_MM = 35.0;           // mm 标准焦距
    public static final double F_NUMBER = 2.8;            // f/2.8 光圈
    public static final double SHUTTER_S = 1.0 / 125.0;   // s 快门
    public static final double ISO = 100.0;
    public static final double DEVELOPER_TEMP_C = 20.0;   // °C 显影液标准温度

    // ---- 光盘存储 ----
    public static final double CD_MB = 700.0;             // MB CD-R 容量
    public static final double DVD_MB = 4700.0;           // MB DVD-R 容量
    public static final double BD_MB = 25000.0;           // MB BD-R 容量
    public static final double CD_52X_MBS = 7.8;          // MB/s 52× CD 刻录速度
    public static final double DVD_16X_MBS = 22.16;       // MB/s 16× DVD
    public static final double BD_4X_MBS = 18.0;          // MB/s 4× BD

    // ---- 绿石电路 ----
    public static final double GS_CAPACITANCE_F = 0.0022; // F 绿石电容
    public static final double GS_VOLTAGE_V = 48.0;       // V 绿石母线电压
    public static final double GS_RESISTANCE_OHM = 120.0; // Ω 绿石阻抗
    public static final double GS_INDUCTANCE_H = 0.015;   // H 绿石电感
    public static final double GS_REFRACTIVE_INDEX = 1.62;// 绿石透镜折射率
    public static final double GS_EFFICIENCY = 0.94;

    /** 水平视场角 FOV = 2·atan(s / (2f))（度）。 */
    public static double fovDeg(double sensorMm, double focalMm) {
        return focalMm <= 1e-9 ? 0.0 : 2.0 * Math.toDegrees(Math.atan(sensorMm / (2.0 * focalMm)));
    }

    /** 曝光值 EV = log₂(N² / t)（ISO 100）。 */
    public static double exposureEv(double fNumber, double shutterS) {
        return fNumber <= 0 || shutterS <= 0 ? 0.0 : Math.log((fNumber * fNumber) / shutterS) / Math.log(2.0);
    }

    /** 等效曝光 EV_ISO = EV100 − log₂(ISO/100)。 */
    public static double exposureEvIso(double fNumber, double shutterS, double iso) {
        return iso <= 0 ? 0.0 : exposureEv(fNumber, shutterS) - Math.log(iso / 100.0) / Math.log(2.0);
    }

    /** 景深近似 DoF ≈ 2·N·c·u² / f²（mm），c=0.03 mm 弥散圆。 */
    public static double depthOfFieldMm(double fNumber, double focalMm, double focusDistMm) {
        return focalMm <= 1e-9 ? 0.0 : 2.0 * fNumber * 0.03 * focusDistMm * focusDistMm / (focalMm * focalMm);
    }

    /** 光盘刻录时间 t = C / v（s）。 */
    public static double burnSeconds(double capacityMb, double speedMbs) {
        return speedMbs <= 1e-9 ? 0.0 : capacityMb / speedMbs;
    }

    /** 光盘面密度 ρ = C / A（MB/in²），120 mm 盘有效面积约 16.6 in²。 */
    public static double arealDensityMbIn2(double capacityMb) {
        return capacityMb / 16.6;
    }

    /** 绿石电容储能 E = ½·C·V²（kJ）。 */
    public static double capacitorEnergyKj(double capacitanceF, double voltageV) {
        return 0.5 * capacitanceF * voltageV * voltageV / 1000.0;
    }

    /** RC 截止频率 f_c = 1/(2πRC)（Hz）。 */
    public static double rcCutoffHz(double resistanceOhm, double capacitanceF) {
        double d = 2.0 * Math.PI * resistanceOhm * capacitanceF;
        return d <= 1e-12 ? 0.0 : 1.0 / d;
    }

    /** LC 谐振频率 f = 1/(2π√(LC))（Hz）。 */
    public static double lcResonanceHz(double inductanceH, double capacitanceF) {
        double d = 2.0 * Math.PI * Math.sqrt(Math.max(0.0, inductanceH * capacitanceF));
        return d <= 1e-12 ? 0.0 : 1.0 / d;
    }

    /** 放大器电压增益 dB = 20·log₁₀(A_v)。 */
    public static double gainDb(double voltageRatio) {
        return voltageRatio <= 0 ? 0.0 : 20.0 * Math.log10(voltageRatio);
    }

    /** 变压器变比 V₂/V₁ = N₂/N₁。 */
    public static double transformerRatio(int turnsPrimary, int turnsSecondary) {
        return turnsPrimary <= 0 ? 0.0 : (double) turnsSecondary / turnsPrimary;
    }

    /** 薄透镜焦距 1/f = (n−1)(1/R₁ − 1/R₂)（mm）。 */
    public static double lensFocalMm(double refractiveIndex, double r1Mm, double r2Mm) {
        double d = (refractiveIndex - 1.0) * (1.0 / r1Mm - 1.0 / r2Mm);
        return Math.abs(d) < 1e-9 ? 0.0 : 1.0 / d;
    }

    /** 矿石理论品位回收后质量：m_out = m_ore·grade·recovery（kg）。 */
    public static double oreYieldKg(double oreKg, double grade, double recovery) {
        return oreKg * grade * recovery;
    }

    // ---- 运行状态机 ----
    public enum State implements net.minecraft.util.StringIdentifiable {
        IDLE("待机", "§7"),
        RUNNING("运行", "§a"),
        STARVED("缺料", "§e"),
        OVERLOAD("过载", "§c"),
        OVERHEAT("过热", "§6"),
        OFFLINE("离线", "§8"),
        MAINTENANCE("维护", "§b");

        public final String label;
        public final String color;
        State(String label, String color) { this.label = label; this.color = color; }
        @Override public String asString() { return name().toLowerCase(Locale.ROOT); }
    }

    /** 根据 enabled / 电网 / 物料 / 功率 / 温度推导统一运行状态。 */
    public static State evaluate(boolean enabled, boolean gridReady, boolean hasInput, double loadRatio, double tempC) {
        if (!enabled) return State.OFFLINE;
        if (tempC > 1800.0) return State.OVERHEAT;
        if (!gridReady) return State.OFFLINE;
        if (loadRatio > 1.15) return State.OVERLOAD;
        if (!hasInput) return State.STARVED;
        return State.RUNNING;
    }

    /** 运行状态红石信号（0=离线，15=过载/过热报警）。 */
    public static int stateSignal(State s) {
        return switch (s) {
            case OFFLINE, MAINTENANCE -> 0;
            case IDLE -> 2;
            case STARVED -> 6;
            case RUNNING -> 10;
            case OVERLOAD, OVERHEAT -> 15;
        };
    }

    // ---- 电子公式计算器：真实递归下降表达式解析器 ----
    private static final Map<String, Double> CONSTANTS = Map.ofEntries(
            Map.entry("pi", Math.PI), Map.entry("π", Math.PI), Map.entry("e", Math.E),
            Map.entry("g", 9.80665), Map.entry("c", 299792458.0), Map.entry("h", 6.62607015e-34),
            Map.entry("na", 6.02214076e23), Map.entry("psi", 735.49875),
            Map.entry("hp", 745.699872), Map.entry("bar", 100.0), Map.entry("rpm", Math.PI / 30.0));

    public static String calculate(String raw) {
        if (raw == null || raw.isBlank()) return "§c表达式为空";
        try {
            Parser p = new Parser(raw.toLowerCase(Locale.ROOT).replaceAll("\\s+", ""));
            double v = p.expr();
            if (p.pos < p.s.length()) return "§c无法解析: " + p.s.substring(p.pos);
            if (Double.isNaN(v) || Double.isInfinite(v)) return "§c结果非有限数";
            return String.format(Locale.ROOT, "§a= %.6g", v);
        } catch (IllegalArgumentException ex) {
            return "§c" + ex.getMessage();
        }
    }

    private static final class Parser {
        final String s;
        int pos = 0;
        Parser(String s) { this.s = s; }

        double expr() { return term(); }

        double term() {
            double v = mul();
            while (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) {
                char op = s.charAt(pos++);
                double r = mul();
                v = op == '+' ? v + r : v - r;
            }
            return v;
        }

        double mul() {
            double v = unary();
            while (pos < s.length() && (s.charAt(pos) == '*' || s.charAt(pos) == '/')) {
                char op = s.charAt(pos++);
                double r = unary();
                v = op == '*' ? v * r : v / r;
            }
            return v;
        }

        double unary() {
            if (pos < s.length() && s.charAt(pos) == '-') { pos++; return -unary(); }
            if (pos < s.length() && s.charAt(pos) == '+') { pos++; return unary(); }
            return power();
        }

        double power() {
            double base = primary();
            if (pos < s.length() && s.charAt(pos) == '^') {
                pos++;
                return Math.pow(base, unary());
            }
            return base;
        }

        double primary() {
            if (pos >= s.length()) throw new IllegalArgumentException("表达式意外结束");
            char ch = s.charAt(pos);
            if (ch == '(') {
                pos++;
                double v = expr();
                if (pos >= s.length() || s.charAt(pos) != ')') throw new IllegalArgumentException("缺少右括号");
                pos++;
                return v;
            }
            // 函数或常量
            if (Character.isLetter(ch) || ch == 'π') {
                int start = pos;
                while (pos < s.length() && (Character.isLetterOrDigit(s.charAt(pos)) || s.charAt(pos) == 'π')) pos++;
                String name = s.substring(start, pos);
                if (pos < s.length() && s.charAt(pos) == '(') {
                    pos++;
                    double a = expr();
                    if (pos >= s.length() || s.charAt(pos) != ')') throw new IllegalArgumentException("函数缺少右括号");
                    pos++;
                    return switch (name) {
                        case "sin" -> Math.sin(a);
                        case "cos" -> Math.cos(a);
                        case "tan" -> Math.tan(a);
                        case "asin" -> Math.asin(a);
                        case "acos" -> Math.acos(a);
                        case "atan" -> Math.atan(a);
                        case "sqrt" -> Math.sqrt(a);
                        case "cbrt" -> Math.cbrt(a);
                        case "log", "log10" -> Math.log10(a);
                        case "log2" -> Math.log(a) / Math.log(2.0);
                        case "rad" -> Math.toRadians(a);
                        case "deg" -> Math.toDegrees(a);
                        case "ln" -> Math.log(a);
                        case "abs" -> Math.abs(a);
                        case "exp" -> Math.exp(a);
                        case "floor" -> Math.floor(a);
                        case "ceil" -> Math.ceil(a);
                        case "round" -> Math.round(a);
                        default -> throw new IllegalArgumentException("未知函数: " + name);
                    };
                }
                Double c = CONSTANTS.get(name);
                if (c == null) throw new IllegalArgumentException("未知常量: " + name);
                return c;
            }
            // 数字（含小数与科学计数法）
            int start = pos;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
            if (pos < s.length() && (s.charAt(pos) == 'e' || s.charAt(pos) == 'E')) {
                int save = pos;
                pos++;
                if (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) pos++;
                if (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    while (pos < s.length() && Character.isDigit(s.charAt(pos))) pos++;
                } else pos = save;
            }
            if (start == pos) throw new IllegalArgumentException("非法字符: " + ch);
            try { return Double.parseDouble(s.substring(start, pos)); }
            catch (NumberFormatException ex) { throw new IllegalArgumentException("非法数字: " + s.substring(start, pos)); }
        }
    }

    public static String[] opticsReport(double sensorMm, double focalMm, double fNumber, double shutterS, double iso) {
        return new String[]{
                "§b=== 相机光学计算（SI）===",
                "§7传感器 §f" + sensorMm + " mm §7| 焦距 " + focalMm + " mm §7| 水平视场角 "
                        + String.format("%.1f°", fovDeg(sensorMm, focalMm)),
                "§7光圈 f/" + fNumber + " §7| 快门 1/" + String.format("%.0f", 1.0 / shutterS)
                        + " s §7| ISO " + iso,
                "§7EV100 = §a" + String.format("%.2f", exposureEv(fNumber, shutterS))
                        + " §7| EV_ISO = §a" + String.format("%.2f", exposureEvIso(fNumber, shutterS, iso))
                        + " §7| 景深 ≈ §a" + String.format("%.0f mm", depthOfFieldMm(fNumber, focalMm, 3000.0))
        };
    }

    public static String[] discReport(String kind, double capacityMb, double speedMbs) {
        return new String[]{
                "§b=== 光盘刻录计算（SI / IEC）===",
                "§7介质 §f" + kind + " §7| 容量 " + capacityMb + " MB §7| 刻录速率 " + speedMbs + " MB/s",
                "§7理论刻录时间 §a" + String.format("%.1f s", burnSeconds(capacityMb, speedMbs)),
                "§7面密度 §a" + String.format("%.2f MB/in²", arealDensityMbIn2(capacityMb))
        };
    }

    public static String[] greenstoneReport() {
        return new String[]{
                "§b=== 绿石电路计算（SI）===",
                "§7母线 §f" + GS_VOLTAGE_V + " V §7| 电容 " + (GS_CAPACITANCE_F * 1000.0) + " mF"
                        + " §7| 储能 §a" + String.format("%.2f kJ", capacitorEnergyKj(GS_CAPACITANCE_F, GS_VOLTAGE_V)),
                "§7RC 截止 §a" + String.format("%.2f Hz", rcCutoffHz(GS_RESISTANCE_OHM, GS_CAPACITANCE_F))
                        + " §7| LC 谐振 §a" + String.format("%.2f Hz", lcResonanceHz(GS_INDUCTANCE_H, GS_CAPACITANCE_F)),
                "§7透镜折射率 §f" + GS_REFRACTIVE_INDEX + " §7| 双凸 R=120mm 焦距 §a"
                        + String.format("%.1f mm", lensFocalMm(GS_REFRACTIVE_INDEX, 120.0, -120.0))
        };
    }

    private Pr4Mechanics() {}
}
