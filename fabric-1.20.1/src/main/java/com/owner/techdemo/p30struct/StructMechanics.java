package com.owner.techdemo.p30struct;

import java.util.Locale;

/**
 * 2.0 原型 3 — 结构力学与有限元核心（全 SI：N, m, Pa, m/s, J）。
 * 涵盖弯曲/剪切/挠度、欧拉屈曲、2D 桁架矩阵位移法（有限元）、
 * 荷载组合、地基沉降、温度变形与阻尼耗能。
 */
public final class StructMechanics {

    public static final double G = 9.80665;
    /** 恒载分项系数 γ_G / 活载分项系数 γ_Q（GB 50009 基本组合） */
    public static final double GAMMA_G = 1.2, GAMMA_Q = 1.4;
    /** 挠度限值：一般楼盖 L/250，精密设备基础 L/400 */
    public static final double DEFLECTION_LIMIT = 250.0;

    public record BeamResult(double momentNm, double shearN, double sigmaPa,
                             double tauPa, double deflectionM, double safetyFactor,
                             double spanRatio) {}

    /** 简支梁均布荷载：M=qL²/8, V=qL/2, σ=M/W, τ=1.5V/A, δ=5qL⁴/(384EI)。 */
    public static BeamResult simpleBeamUdl(double qNm, double L, StructMaterials.Kind mat,
                                           StructMaterials.Section sec, double loadFactor) {
        double q = qNm * loadFactor;
        double M = q * L * L / 8.0;
        double V = q * L / 2.0;
        double sigma = M / Math.max(1e-9, sec.Wx());
        double tau = 1.5 * V / Math.max(1e-9, sec.A());
        double delta = 5.0 * q * Math.pow(L, 4) / (384.0 * mat.E * Math.max(1e-12, sec.Ix()));
        double allow = mat.allowable();
        double sf = allow / Math.max(1.0, Math.max(sigma, tau * 1.15));
        return new BeamResult(M, V, sigma, tau, delta, sf, L / Math.max(1e-9, delta));
    }

    /** 简支梁跨中集中荷载：M=PL/4, V=P/2, δ=PL³/(48EI)。 */
    public static BeamResult simpleBeamPoint(double P, double L, StructMaterials.Kind mat,
                                             StructMaterials.Section sec, double loadFactor) {
        double p = P * loadFactor;
        double M = p * L / 4.0;
        double V = p / 2.0;
        double sigma = M / Math.max(1e-9, sec.Wx());
        double tau = 1.5 * V / Math.max(1e-9, sec.A());
        double delta = p * Math.pow(L, 3) / (48.0 * mat.E * Math.max(1e-12, sec.Ix()));
        double sf = mat.allowable() / Math.max(1.0, Math.max(sigma, tau * 1.15));
        return new BeamResult(M, V, sigma, tau, delta, sf, L / Math.max(1e-9, delta));
    }

    /** 悬臂梁均布荷载：M=qL²/2, V=qL, δ=qL⁴/(8EI)。 */
    public static BeamResult cantileverUdl(double qNm, double L, StructMaterials.Kind mat,
                                           StructMaterials.Section sec, double loadFactor) {
        double q = qNm * loadFactor;
        double M = q * L * L / 2.0;
        double V = q * L;
        double sigma = M / Math.max(1e-9, sec.Wx());
        double tau = 1.5 * V / Math.max(1e-9, sec.A());
        double delta = q * Math.pow(L, 4) / (8.0 * mat.E * Math.max(1e-12, sec.Ix()));
        double sf = mat.allowable() / Math.max(1.0, Math.max(sigma, tau * 1.15));
        return new BeamResult(M, V, sigma, tau, delta, sf, L / Math.max(1e-9, delta));
    }

    /** 欧拉临界屈曲荷载 P_cr = π²EI/(KL)²。 */
    public static double eulerBucklingN(double E, double I, double K, double L) {
        return Math.PI * Math.PI * E * I / Math.pow(Math.max(0.05, K * L), 2);
    }

    /** 压杆稳定安全系数 SF = P_cr / N。 */
    public static double bucklingSafety(double Pcr, double axialN) {
        return Pcr / Math.max(1.0, Math.abs(axialN));
    }

    /** 长细比 λ = KL / i。 */
    public static double slenderness(double K, double L, StructMaterials.Section sec) {
        return K * L / Math.max(1e-6, sec.radiusGyration());
    }

    /** 基本荷载组合 S_ULS = 1.2G + 1.4Q（N 或 N/m）。 */
    public static double ultimateLoad(double dead, double live) {
        return GAMMA_G * dead + GAMMA_Q * live;
    }

    /** 标准组合 S_SLS = G + Q。 */
    public static double serviceLoad(double dead, double live) { return dead + live; }

    /** 矩形基础平均基底压力 q = N / A（Pa）。 */
    public static double footingPressurePa(double axialN, double widthM, double lengthM) {
        return axialN / Math.max(0.01, widthM * lengthM);
    }

    /** 均布矩形荷载下地基瞬时沉降 s = q·B·(1−ν²)/E_s·I_s（m），I_s≈0.88。 */
    public static double settlementM(double qPa, double widthM, double EsPa, double nu) {
        return qPa * widthM * (1.0 - nu * nu) / Math.max(1e3, EsPa) * 0.88;
    }

    /** 温度伸缩量 ΔL = α·L·ΔT（m）。 */
    public static double thermalExpansionM(double alpha, double L, double deltaTK) {
        return alpha * L * deltaTK;
    }

    /** 黏滞阻尼器单周期耗能 E = c·v²·t（J）。 */
    public static double damperEnergyJ(double cNsM, double vMs, double tS) {
        return cNsM * vMs * vMs * tS;
    }

    /** 应变片输出微应变 ε_μ = σ / E × 10⁶。 */
    public static double microStrain(double sigmaPa, double EPa) {
        return sigmaPa / Math.max(1.0, EPa) * 1.0e6;
    }

    /**
     * 2D 桁架矩阵位移法（有限元）：组装全局刚度矩阵 K，解 K·u = F，
     * 再由单元位移求每根杆轴力 N = EA/L·[(u_j−u_i)c + (v_j−v_i)s]。
     * 返回每根杆轴力（N，拉为正、压为负）。
     */
    public static double[] trussFiniteElement(double[][] nodes, int[][] members,
                                              boolean[] fixed, double[][] loads,
                                              StructMaterials.Kind mat, StructMaterials.Section sec) {
        int n = nodes.length, m = members.length, dof = 2 * n;
        double[][] K = new double[dof][dof];
        double[] F = new double[dof];
        for (int i = 0; i < n; i++) {
            F[2 * i] = loads[i][0];
            F[2 * i + 1] = loads[i][1];
        }
        double EA = mat.E * sec.A();
        for (int e = 0; e < m; e++) {
            int a = members[e][0], b = members[e][1];
            double dx = nodes[b][0] - nodes[a][0], dy = nodes[b][1] - nodes[a][1];
            double L = Math.hypot(dx, dy);
            if (L < 1e-6) continue;
            double c = dx / L, s = dy / L, k = EA / L;
            int[] idx = {2 * a, 2 * a + 1, 2 * b, 2 * b + 1};
            double[] t = {c, s, -c, -s};
            for (int r = 0; r < 4; r++)
                for (int col = 0; col < 4; col++)
                    K[idx[r]][idx[col]] += k * t[r] * t[col];
        }
        // 位移边界条件：固定自由度置 1 对角、荷载清零
        for (int i = 0; i < n; i++) {
            if (fixed[i]) {
                for (int j = 0; j < dof; j++) {
                    K[2 * i][j] = 0; K[2 * i + 1][j] = 0;
                }
                K[2 * i][2 * i] = 1; K[2 * i + 1][2 * i + 1] = 1;
                F[2 * i] = 0; F[2 * i + 1] = 0;
            }
        }
        double[] u = solveLinear(K, F);
        double[] axial = new double[m];
        for (int e = 0; e < m; e++) {
            int a = members[e][0], b = members[e][1];
            double dx = nodes[b][0] - nodes[a][0], dy = nodes[b][1] - nodes[a][1];
            double L = Math.hypot(dx, dy);
            if (L < 1e-6) continue;
            double c = dx / L, s = dy / L;
            axial[e] = EA / L * ((u[2 * b] - u[2 * a]) * c + (u[2 * b + 1] - u[2 * a + 1]) * s);
        }
        return axial;
    }

    /** 高斯消元（带主元选择）求解稠密线性方程组 A·x = b。 */
    public static double[] solveLinear(double[][] A, double[] b) {
        int n = b.length;
        double[][] M = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            System.arraycopy(A[i], 0, M[i], 0, n);
            M[i][n] = b[i];
        }
        for (int col = 0; col < n; col++) {
            int piv = col;
            for (int r = col + 1; r < n; r++)
                if (Math.abs(M[r][col]) > Math.abs(M[piv][col])) piv = r;
            double[] tmp = M[col]; M[col] = M[piv]; M[piv] = tmp;
            double d = M[col][col];
            if (Math.abs(d) < 1e-14) continue;
            for (int j = col; j <= n; j++) M[col][j] /= d;
            for (int r = 0; r < n; r++) {
                if (r == col) continue;
                double f = M[r][col];
                if (f == 0) continue;
                for (int j = col; j <= n; j++) M[r][j] -= f * M[col][j];
            }
        }
        double[] x = new double[n];
        for (int i = 0; i < n; i++) x[i] = M[i][n];
        return x;
    }

    public static String[] report() {
        var b = simpleBeamUdl(12_000.0, 6.0, StructMaterials.Kind.Q355B, StructMaterials.I20A, 1.0);
        var c = simpleBeamUdl(25_000.0, 4.0, StructMaterials.Kind.C40, StructMaterials.RC_BEAM, 1.0);
        double pcr = eulerBucklingN(StructMaterials.Kind.Q355B.E, StructMaterials.H300.Ix(), 1.0, 4.0);
        double q = footingPressurePa(850_000.0, 1.6, 1.6);
        return new String[]{
                "§b=== 2.0 原型 3 · 结构力学 SI 验算 ===",
                "§fI20a 简支 6m @12 kN/m：M=" + String.format(Locale.ROOT, "%.1f kN·m", b.momentNm() / 1000.0)
                        + " σ=" + String.format(Locale.ROOT, "%.1f MPa", b.sigmaPa() / 1e6)
                        + " δ=" + String.format(Locale.ROOT, "%.2f mm", b.deflectionM() * 1000.0)
                        + " SF=" + String.format(Locale.ROOT, "%.2f", b.safetyFactor()),
                "§fRC 300×600 简支 4m @25 kN/m：M=" + String.format(Locale.ROOT, "%.1f kN·m", c.momentNm() / 1000.0)
                        + " σ=" + String.format(Locale.ROOT, "%.2f MPa", c.sigmaPa() / 1e6)
                        + " δ=" + String.format(Locale.ROOT, "%.2f mm", c.deflectionM() * 1000.0),
                "§fH300 柱 4m 两端铰接欧拉屈曲 P_cr=" + String.format(Locale.ROOT, "%.0f kN", pcr / 1000.0)
                        + " | 长细比 λ=" + String.format(Locale.ROOT, "%.1f", slenderness(1.0, 4.0, StructMaterials.H300)),
                "§f基础 1.6×1.6m @850 kN：q=" + String.format(Locale.ROOT, "%.1f kPa", q / 1000.0)
                        + " 沉降=" + String.format(Locale.ROOT, "%.2f mm", settlementM(q, 1.6, 30e6, 0.3) * 1000.0),
                "§f荷载组合 1.2G+1.4Q：20+10 kN/m → "
                        + String.format(Locale.ROOT, "%.1f kN/m", ultimateLoad(20, 10))
                        + " | 20°C 温差 10m 钢梁伸缩 " + String.format(Locale.ROOT, "%.2f mm",
                        thermalExpansionM(StructMaterials.Kind.Q355B.alpha, 10.0, 30.0) * 1000.0)
        };
    }

    private StructMechanics() {}
}
