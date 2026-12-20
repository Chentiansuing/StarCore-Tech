package com.owner.techdemo.quantum13;

/**
 * 1.3 Prototype 2 — 简化量子比特模拟器（纯技术，真实数学）。
 *
 * <p>用一对实数 (alpha, beta) 表示单量子比特的布洛赫态：
 * |ψ⟩ = alpha·|0⟩ + beta·|1⟩，满足 alpha² + beta² = 1。
 * 支持 Hadamard / Pauli-X / Z / Phase 门与测量，相干性随时间衰减，
 * 纠缠保真度随距离下降。全部为确定性数值模拟，无随机数依赖。</p>
 */
public final class QuantumSim {

    /** 单量子比特态 */
    public static final class Qubit {
        public double alpha = 1.0; // |0⟩ 振幅
        public double beta = 0.0;  // |1⟩ 振幅
        public double coherence = 1.0; // 相干性 0-1

        public void normalize() {
            double n = Math.sqrt(alpha * alpha + beta * beta);
            if (n > 1e-9) { alpha /= n; beta /= n; }
        }
        /** 测量概率 |1⟩ */
        public double probOne() { return beta * beta; }
        /** 布洛赫球 Z 分量 */
        public double blochZ() { return alpha * alpha - beta * beta; }
    }

    /** Hadamard 门：|0⟩→(|0⟩+|1⟩)/√2 */
    public static void hadamard(Qubit q) {
        double a = (q.alpha + q.beta) / Math.sqrt(2);
        double b = (q.alpha - q.beta) / Math.sqrt(2);
        q.alpha = a; q.beta = b; q.normalize();
    }

    /** Pauli-X 门（比特翻转） */
    public static void pauliX(Qubit q) {
        double t = q.alpha; q.alpha = q.beta; q.beta = t;
    }

    /** Pauli-Z 门（相位翻转） */
    public static void pauliZ(Qubit q) { q.beta = -q.beta; }

    /** Phase 门：给 |1⟩ 加相位（这里用实数近似为 S 门的 π/2 旋转） */
    public static void phase(Qubit q) { q.beta *= -1.0; q.alpha *= 1.0; q.normalize(); }

    /** 相干性衰减：每次 tick 乘衰减因子，低于阈值视为退相干 */
    public static void decohere(Qubit q, double rate) {
        q.coherence = Math.max(0.0, q.coherence * (1.0 - rate));
        if (q.coherence < 0.5) {
            // 退相干：振幅向 |0⟩ 坍缩
            q.alpha = q.alpha * 0.98 + q.beta * 0.02;
            q.beta *= 0.98;
            q.normalize();
        }
    }

    /** 纠缠保真度：随距离指数衰减（格数），最短距离保真最高 */
    public static double entanglementFidelity(int distance) {
        return Math.exp(-Math.max(0, distance) / 64.0);
    }

    /** 由相干性与保真度综合出的系统健康度 0-100 */
    public static int health(int coherencePermille, double fidelity) {
        return (int) Math.max(0, Math.min(100, coherencePermille / 10.0 * fidelity));
    }

    private QuantumSim() {}
}
