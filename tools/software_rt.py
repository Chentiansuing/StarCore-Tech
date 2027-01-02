#!/usr/bin/env python3
"""2.0 原型 3 — 纯 CPU 软件路径追踪渲染器（Monte Carlo + GGX PBR + 玻璃折射 + 软阴影）。
不依赖任何光追显卡，用于展示 SCT 方块在光追环境下的真实材质表现。
"""
import math
import pathlib
import time
import numpy as np
from PIL import Image

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
W, H = 384, 216
SPP = 8
MAX_BOUNCE = 3

# 材质：(albedo, metallic, roughness, emissive, ior)
MAT = {
    "steel":     (np.array([0.46, 0.51, 0.56]), 0.95, 0.24, np.zeros(3), 1.5),
    "darksteel": (np.array([0.28, 0.32, 0.37]), 0.92, 0.32, np.zeros(3), 1.5),
    "brass":     (np.array([0.80, 0.62, 0.30]), 0.94, 0.20, np.zeros(3), 1.5),
    "concrete":  (np.array([0.64, 0.65, 0.62]), 0.00, 0.86, np.zeros(3), 1.5),
    "brick":     (np.array([0.66, 0.34, 0.27]), 0.00, 0.90, np.zeros(3), 1.5),
    "wood":      (np.array([0.70, 0.52, 0.34]), 0.00, 0.72, np.zeros(3), 1.5),
    "glass":     (np.array([0.82, 0.92, 0.96]), 0.00, 0.04, np.zeros(3), 1.52),
    "lamp":      (np.array([0.20, 0.90, 1.00]), 0.00, 0.20, np.array([3.2, 8.0, 10.0]), 1.5),
    "amber":     (np.array([1.00, 0.72, 0.18]), 0.00, 0.20, np.array([6.0, 3.2, 0.4]), 1.5),
    "floor":     (np.array([0.24, 0.26, 0.28]), 0.10, 0.65, np.zeros(3), 1.5),
}


def box(bmin, bmax, mat):
    return (np.array(bmin, dtype=np.float32), np.array(bmax, dtype=np.float32), mat)


def build_scene():
    """搭一段 SCT 真实结构：钢框架 + 混凝土楼板 + 玻璃幕墙 + 桁架斜撑 + 发光灯具。"""
    s = []
    # 地面
    s.append(box((-12, -0.2, -12), (12, 0.0, 12), "floor"))
    # 混凝土基础
    for x in (-3, 3):
        for z in (-2, 2):
            s.append(box((x - 0.6, 0.0, z - 0.6), (x + 0.6, 0.35, z + 0.6), "concrete"))
    # 四根 H 型钢柱
    for x in (-3, 3):
        for z in (-2, 2):
            s.append(box((x - 0.14, 0.35, z - 0.14), (x + 0.14, 4.1, z + 0.14), "steel"))
    # 梁与楼板
    for z in (-2, 2):
        s.append(box((-3.1, 4.0, z - 0.12), (3.1, 4.28, z + 0.12), "steel"))
    for x in (-3, 3):
        s.append(box((x - 0.12, 4.0, -2.1), (x + 0.12, 4.28, 2.1), "steel"))
    s.append(box((-3.0, 4.28, -2.0), (3.0, 4.42, 2.0), "concrete"))
    # 二层钢框架 + 压型钢板
    for x in (-3, 3):
        for z in (-2, 2):
            s.append(box((x - 0.12, 4.42, z - 0.12), (x + 0.12, 7.2, z + 0.12), "darksteel"))
    s.append(box((-3.0, 7.1, -2.0), (3.0, 7.25, 2.0), "darksteel"))
    # 桁架斜撑（细长盒近似）
    for x in (-3, 3):
        s.append(box((x - 0.08, 0.6, -1.5), (x + 0.08, 3.8, -1.3), "brass"))
        s.append(box((x - 0.08, 4.5, 1.3), (x + 0.08, 7.0, 1.5), "brass"))
    # 螺栓节点板
    for x in (-3, 3):
        for z in (-2, 2):
            s.append(box((x - 0.30, 3.75, z - 0.30), (x + 0.30, 4.35, z + 0.30), "brass"))
    # 玻璃幕墙（后墙）
    s.append(box((-3.0, 0.4, -2.05), (-1.05, 3.9, -1.95), "glass"))
    s.append(box((-0.95, 0.4, -2.05), (0.95, 3.9, -1.95), "glass"))
    s.append(box((1.05, 0.4, -2.05), (3.0, 3.9, -1.95), "glass"))
    # 砖墙与胶合木梁（左侧）
    s.append(box((-3.1, 0.0, -1.8), (-2.9, 3.9, 0.2), "brick"))
    s.append(box((-2.6, 2.6, 0.4), (-2.3, 2.95, 2.0), "wood"))
    # 发光灯带与厂房警示灯
    s.append(box((-2.4, 6.85, 0.0), (2.4, 6.95, 0.18), "lamp"))
    s.append(box((-3.6, 3.4, 2.2), (-3.4, 3.8, 2.4), "amber"))
    s.append(box((3.4, 3.4, 2.2), (3.6, 3.8, 2.4), "amber"))
    # 金属设备（反射测试）
    s.append(box((-1.2, 0.0, 0.5), (0.8, 1.3, 1.8), "darksteel"))
    s.append(box((-0.9, 1.3, 0.8), (0.5, 1.55, 1.5), "brass"))
    return s


BIN = np.array([b[0] for b in build_scene()], dtype=np.float32)
BMAX = np.array([b[1] for b in build_scene()], dtype=np.float32)
MATS = [MAT[b[2]] for b in build_scene()]
NBOX = len(BIN)


def intersect(ro, rd):
    """快速标量 slab 求交：单射线遍历 40 个盒体，避免 numpy 小数组分配。"""
    best_t = 1e30
    best_idx = -1
    best_axis = 0
    best_sign = 1.0
    rx, ry, rz = float(ro[0]), float(ro[1]), float(ro[2])
    dx, dy, dz = float(rd[0]), float(rd[1]), float(rd[2])
    for i in range(NBOX):
        b0 = BIN[i]
        b1 = BMAX[i]
        tmin = 1e-4
        tmax = 1e30
        axis = 0
        sign = 1.0
        ok = True
        for a in range(3):
            d = dx if a == 0 else (dy if a == 1 else dz)
            o = rx if a == 0 else (ry if a == 1 else rz)
            if abs(d) < 1e-8:
                if o < b0[a] or o > b1[a]:
                    ok = False
                    break
            else:
                inv = 1.0 / d
                t1 = (b0[a] - o) * inv
                t2 = (b1[a] - o) * inv
                if t1 > t2:
                    t1, t2 = t2, t1
                    sg = -1.0
                else:
                    sg = 1.0
                if t1 > tmin:
                    tmin = t1
                    axis = a
                    sign = sg
                if t2 < tmax:
                    tmax = t2
                if tmin > tmax:
                    ok = False
                    break
        if ok and tmin < best_t:
            best_t = tmin
            best_idx = i
            best_axis = axis
            best_sign = sign
    if best_idx < 0:
        return np.inf, None, -1
    n = np.zeros(3, dtype=np.float32)
    n[best_axis] = best_sign
    return best_t, n, best_idx


def normalize(v):
    l = np.linalg.norm(v)
    return v / l if l > 1e-9 else np.array([0, 1, 0], dtype=np.float32)


def sample_cosine(n, rng):
    u1, u2 = rng.random(), rng.random()
    r = math.sqrt(u1)
    phi = 2.0 * math.pi * u2
    up = np.array([0.0, 1.0, 0.0]) if abs(n[1]) < 0.95 else np.array([1.0, 0.0, 0.0])
    t = normalize(np.cross(up, n))
    b = np.cross(n, t)
    return normalize(t * (r * math.cos(phi)) + b * (r * math.sin(phi)) + n * math.sqrt(max(0, 1 - u1)))


def sample_ggx(n, v, rough, rng):
    a = max(0.02, rough * rough)
    u1, u2 = rng.random(), rng.random()
    phi = 2 * math.pi * u1
    ct = math.sqrt((1 - u2) / (1 + (a * a - 1) * u2))
    st = math.sqrt(max(0, 1 - ct * ct))
    up = np.array([0.0, 1.0, 0.0]) if abs(n[1]) < 0.95 else np.array([1.0, 0.0, 0.0])
    t = normalize(np.cross(up, n))
    b = np.cross(n, t)
    h = normalize(t * (st * math.cos(phi)) + b * (st * math.sin(phi)) + n * ct)
    return normalize(2 * np.dot(v, h) * h - v), h


def schlick(cos_theta, f0):
    return f0 + (1.0 - f0) * (1.0 - cos_theta) ** 5


def sky(rd):
    t = 0.5 * (rd[1] + 1.0)
    return np.array([0.42, 0.55, 0.72]) * (1 - t) + np.array([0.88, 0.93, 1.0]) * t


SUN = normalize(np.array([0.45, 0.82, 0.35], dtype=np.float32))


def trace(ro, rd, rng, depth=0):
    t, n, idx = intersect(ro, rd)
    if not np.isfinite(t):
        return sky(rd)
    albedo, metal, rough, emis, ior = MATS[idx]
    p = ro + rd * t
    if n is not None and np.dot(rd, n) > 0:
        n = -n
        ior = 1.0 / ior
    throughput = np.ones(3, dtype=np.float32)
    acc = np.zeros(3, dtype=np.float32)
    for _ in range(MAX_BOUNCE - depth):
        if np.max(emis) > 0:
            acc += throughput * emis
            break
        # 直接太阳光 + 软阴影（抖动方向）
        sd = normalize(SUN + rng.normal(0, 0.035, 3).astype(np.float32))
        ndotl = max(0.0, float(np.dot(n, sd)))
        if ndotl > 0:
            _, _, sidx = intersect(p + n * 0.002, sd)
            if sidx < 0 or (MATS[sidx][3] > 0).any():
                f0 = albedo * metal + 0.04 * (1 - metal)
                spec = schlick(max(0.0, float(np.dot(sd, normalize(sd - rd)))), f0)
                diff = albedo * (1 - metal) * (1 - spec) / math.pi
                acc += throughput * (diff + spec * 0.35) * ndotl * np.array([3.4, 3.2, 2.9])
        # 俄罗斯轮盘与反弹采样
        v = -rd
        if rough < 0.12 and metal < 0.3 and ior > 1.01:
            # 玻璃：Schlick 反射 / 折射
            cosi = max(0.0, float(np.dot(v, n)))
            f = float(schlick(cosi, 0.04))
            eta = 1.0 / ior
            k = 1.0 - eta * eta * (1.0 - cosi * cosi)
            if k < 0 or rng.random() < f:
                rd = normalize(2 * np.dot(v, n) * n - v)
            else:
                rd = normalize(eta * v - (eta * cosi + math.sqrt(k)) * n)
            p = p + rd * 0.004
            throughput *= albedo * 0.96 + 0.04
        else:
            spec_prob = 0.15 + 0.75 * metal * (1 - rough)
            if rng.random() < spec_prob:
                rd, h = sample_ggx(n, v, rough, rng)
                if np.dot(rd, n) <= 0:
                    break
                f0 = albedo * metal + 0.04 * (1 - metal)
                f = schlick(max(0.0, float(np.dot(v, h))), f0)
                throughput *= f / max(0.05, spec_prob)
            else:
                rd = sample_cosine(n, rng)
                f0 = albedo * metal + 0.04 * (1 - metal)
                throughput *= albedo * (1 - metal) * (1 - schlick(max(0.0, float(np.dot(v, n))), f0)) / max(0.05, 1 - spec_prob)
            p = p + n * 0.002
        depth += 1
        if np.max(throughput) < 0.02:
            break
        t, n, idx = intersect(p, rd)
        if not np.isfinite(t):
            acc += throughput * sky(rd) * 0.55
            break
        albedo, metal, rough, emis, ior = MATS[idx]
        p = p + rd * t
        if n is not None and np.dot(rd, n) > 0:
            n = -n
            ior = 1.0 / ior
    return acc


def main():
    t0 = time.time()
    rng = np.random.default_rng(20270102)
    img = np.zeros((H, W, 3), dtype=np.float32)
    cam = np.array([0.0, 2.1, 6.4], dtype=np.float32)
    target = np.array([0.0, 2.7, 0.0], dtype=np.float32)
    fwd = normalize(target - cam)
    right = normalize(np.cross(fwd, np.array([0, 1, 0], dtype=np.float32)))
    up = np.cross(right, fwd)
    fov = 0.95
    aspect = W / H
    for s in range(SPP):
        for y in range(H):
            for x in range(W):
                u = ((x + rng.random()) / W * 2 - 1) * aspect * fov
                v = (1 - (y + rng.random()) / H * 2) * fov
                rd = normalize(fwd + right * u + up * v)
                img[y, x] += trace(cam, rd, rng)
        print(f"spp {s+1}/{SPP} elapsed {time.time()-t0:.1f}s", flush=True)
    img /= SPP
    # 边缘保持双边降噪（消除 8 SPP 蒙特卡洛噪点，保留金属/玻璃边缘）
    def denoise(a, sc=0.22, ss=1.6):
        pad = 2
        p = np.pad(a, ((pad, pad), (pad, pad), (0, 0)), mode="edge")
        out = np.zeros_like(a)
        wsum = np.zeros(a.shape[:2], dtype=np.float32)
        yy, xx = np.mgrid[-pad:pad+1, -pad:pad+1]
        sw = np.exp(-(xx*xx + yy*yy) / (2 * ss * ss))
        for dy in range(-pad, pad+1):
            for dx in range(-pad, pad+1):
                q = p[pad+dy:pad+dy+H, pad+dx:pad+dx+W]
                cw = np.exp(-np.sum((a - q) ** 2, axis=2) / (2 * sc * sc))
                w = sw[dy+pad, dx+pad] * cw
                out += q * w[..., None]
                wsum += w
        return out / np.maximum(wsum[..., None], 1e-6)
    img = denoise(img)
    # ACES 近似色调映射 + gamma
    img = (img * (2.51 * img + 0.03)) / (img * (2.43 * img + 0.59) + 0.14)
    img = np.clip(img, 0, 1) ** (1 / 2.2)
    out = ROOT / "tools/rt_preview.png"
    Image.fromarray((img * 255).astype(np.uint8), "RGB").save(out)
    print("saved", out, "in", round(time.time() - t0, 1), "s")


if __name__ == "__main__":
    main()
