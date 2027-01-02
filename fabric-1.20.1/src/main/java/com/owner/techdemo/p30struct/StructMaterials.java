package com.owner.techdemo.p30struct;

import java.util.Locale;

/**
 * 2.0 原型 3 — 真实工程材料库（SI 单位）。
 * E：Pa；fy/fc/ft：Pa；rho：kg/m³；alpha：1/K；nu：泊松比。
 * 数据来源对应国标 / 欧标常用设计值，用于结构强度、稳定与变形验算。
 */
public final class StructMaterials {

    public enum Kind {
        Q355B("Q355B 结构钢", 7850.0, 206.0e9, 0.30, 355.0e6, 470.0e6, 1.20e-5, 1.10, "GB/T 1591"),
        S355JR("S355JR 欧标钢", 7850.0, 210.0e9, 0.30, 355.0e6, 510.0e6, 1.20e-5, 1.10, "EN 10025-2"),
        C40("C40 混凝土", 2400.0, 32.5e9, 0.20, 40.0e6, 3.5e6, 1.00e-5, 1.45, "GB 50010"),
        C60("C60 混凝土", 2500.0, 36.0e9, 0.20, 60.0e6, 4.2e6, 1.00e-5, 1.45, "GB 50010"),
        GL24H("GL24h 胶合木", 470.0, 11.5e9, 0.30, 24.0e6, 16.0e6, 5.00e-6, 1.30, "EN 14080"),
        MU10("MU10 砖砌体", 1800.0, 5.0e9, 0.18, 10.0e6, 0.30e6, 6.00e-6, 1.60, "GB 50003"),
        AL6061("6061-T6 铝合金", 2700.0, 68.9e9, 0.33, 276.0e6, 310.0e6, 2.34e-5, 1.15, "ASTM B209"),
        QT500("QT500-7 球墨铸铁", 7100.0, 172.0e9, 0.275, 320.0e6, 500.0e6, 1.10e-5, 1.25, "GB/T 1348"),
        BFRP("玄武岩纤维 BFRP", 1900.0, 50.0e9, 0.25, 600.0e6, 800.0e6, 9.00e-6, 1.50, "JGJ/T 465");

        public final String label;
        /** 密度 kg/m³ */
        public final double rho;
        /** 弹性模量 Pa */
        public final double E;
        public final double nu;
        /** 抗压/屈服设计强度 Pa */
        public final double fc;
        /** 抗拉强度 Pa */
        public final double ft;
        /** 线膨胀系数 1/K */
        public final double alpha;
        /** 分项安全系数 γ_M */
        public final double gamma;
        public final String standard;

        Kind(String label, double rho, double E, double nu, double fc, double ft,
             double alpha, double gamma, String standard) {
            this.label = label;
            this.rho = rho;
            this.E = E;
            this.nu = nu;
            this.fc = fc;
            this.ft = ft;
            this.alpha = alpha;
            this.gamma = gamma;
            this.standard = standard;
        }

        /** 许用应力（强度设计值 f_d = f / γ_M，Pa）。 */
        public double allowable() {
            return (fc < ft ? fc : ft) / gamma;
        }

        /** 剪切模量 G = E / [2(1+ν)]。 */
        public double shearModulus() { return E / (2.0 * (1.0 + nu)); }

        /** 1 米立方体自重（N）。 */
        public double selfWeightPerM3N() { return rho * 9.80665; }
    }

    /** 截面几何属性（SI：A m², I m⁴, W m³, i m）。 */
    public record Section(String label, double A, double Ix, double Wx, double Iy, double Wy, double thickness) {
        /** 回转半径 i = √(I/A)。 */
        public double radiusGyration() { return Math.sqrt(Ix() / Math.max(1e-12, A())); }
        /** 单位长度自重 N/m（需乘材料密度）。 */
        public double weightPerM(double rho) { return A() * rho * 9.80665; }

        /** 矩形截面。 */
        public static Section rect(String label, double b, double h) {
            double A = b * h, I = b * h * h * h / 12.0, W = I / (h * 0.5);
            double Iy = h * b * b * b / 12.0, Wy = Iy / (b * 0.5);
            return new Section(label, A, I, W, Iy, Wy, Math.min(b, h));
        }

        /** 空心矩形 / 方管。 */
        public static Section box(String label, double b, double h, double t) {
            double bi = Math.max(0.001, b - 2 * t), hi = Math.max(0.001, h - 2 * t);
            double A = b * h - bi * hi;
            double I = (b * h * h * h - bi * hi * hi * hi) / 12.0;
            double Iy = (h * b * b * b - hi * bi * bi * bi) / 12.0;
            return new Section(label, A, I, I / (h * 0.5), Iy, Iy / (b * 0.5), t);
        }

        /** 圆形实心截面。 */
        public static Section circle(String label, double d) {
            double A = Math.PI * d * d / 4.0, I = Math.PI * Math.pow(d, 4) / 64.0;
            return new Section(label, A, I, I / (d * 0.5), I, I / (d * 0.5), d);
        }

        /** 工字形截面（h 总高, b 翼缘宽, tw 腹板厚, tf 翼缘厚）。 */
        public static Section iBeam(String label, double h, double b, double tw, double tf) {
            double hw = Math.max(0.001, h - 2 * tf);
            double A = 2 * b * tf + tw * hw;
            double I = 2 * (b * Math.pow(tf, 3) / 12.0 + b * tf * Math.pow(h / 2 - tf / 2, 2))
                    + tw * Math.pow(hw, 3) / 12.0;
            double Iy = 2 * (tf * Math.pow(b, 3) / 12.0) + hw * Math.pow(tw, 3) / 12.0;
            return new Section(label, A, I, I / (h * 0.5), Iy, Iy / (b * 0.5), tw);
        }
    }

    /** 按 1 格 = 1 m 的实际工程截面。 */
    public static final Section I20A   = Section.iBeam("I20a 工字钢", 0.200, 0.100, 0.007, 0.0114);
    public static final Section H300   = Section.iBeam("H300×150 型钢", 0.300, 0.150, 0.0065, 0.009);
    public static final Section SHS100 = Section.box("SHS100×100×6 方管", 0.100, 0.100, 0.006);
    public static final Section L100   = Section.box("L100×100×10 等效角钢", 0.100, 0.100, 0.010);
    public static final Section RC_BEAM = Section.rect("RC 300×600 梁", 0.300, 0.600);
    public static final Section RC_COL = Section.circle("RC Ø400 柱", 0.400);
    public static final Section RC_SLAB = Section.rect("RC 120 mm 楼板", 1.000, 0.120);
    public static final Section MASONRY = Section.rect("240 mm 承重砖墙", 1.000, 0.240);
    public static final Section GLULAM_B = Section.rect("GL24h 160×360 梁", 0.160, 0.360);
    public static final Section GLULAM_C = Section.rect("GL24h 180×180 柱", 0.180, 0.180);
    public static final Section DECK = Section.rect("压型钢板组合楼板 130 mm", 1.000, 0.130);
    public static final Section TIE = Section.circle("Ø20 预应力拉杆", 0.020);
    public static final Section SHEAR_WALL = Section.rect("RC 250 mm 剪力墙", 1.000, 0.250);

    public static String[] table() {
        return new String[]{
                "§b=== 2.0 原型 3 · 真实工程材料库（SI） ===",
                format(Kind.Q355B), format(Kind.C40), format(Kind.GL24H),
                format(Kind.MU10), format(Kind.AL6061), format(Kind.BFRP),
                "§7截面：I20a I=" + String.format(Locale.ROOT, "%.0f cm⁴", I20A.Ix() * 1e8)
                        + " W=" + String.format(Locale.ROOT, "%.0f cm³", I20A.Wx() * 1e6)
                        + " | RC Ø400 A=" + String.format(Locale.ROOT, "%.3f m²", RC_COL.A())
        };
    }

    private static String format(Kind k) {
        return String.format(Locale.ROOT,
                "§f%s §7| ρ=%.0f kg/m³ E=%.1f GPa f=%.0f MPa γ=%.2f §8[%s]",
                k.label, k.rho, k.E / 1e9, Math.min(k.fc, k.ft) / 1e6, k.gamma, k.standard);
    }

    private StructMaterials() {}
}
