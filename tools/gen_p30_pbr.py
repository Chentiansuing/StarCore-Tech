#!/usr/bin/env python3
"""2.0 原型 3 — labPBR / Iris 光追材质生成。
输出 <key>_s.png (R=粗糙度 G=金属度 B=发光强度)、<key>_n.png (切线空间法线)、
<key>_e.png (自发光)，以及 pbr_materials.json 与方块标签。
"""
import json
import pathlib
import numpy as np
from PIL import Image

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech"
TEX = ASSETS / "textures/block"

# (roughness, metallic, emissive, albedo rgb)
MATERIALS = {
    "p30_steel_beam":        (0.26, 0.95, 0.0, (0.46, 0.51, 0.56)),
    "p30_steel_column":      (0.30, 0.95, 0.0, (0.41, 0.45, 0.51)),
    "p30_shs_column":        (0.24, 0.95, 0.0, (0.55, 0.59, 0.63)),
    "p30_truss_diagonal":    (0.34, 0.90, 0.0, (0.81, 0.58, 0.28)),
    "p30_gusset_joint":      (0.28, 0.92, 0.0, (0.71, 0.60, 0.38)),
    "p30_rc_beam":           (0.86, 0.00, 0.0, (0.65, 0.66, 0.64)),
    "p30_rc_column":         (0.88, 0.00, 0.0, (0.61, 0.62, 0.60)),
    "p30_rc_slab":           (0.85, 0.00, 0.0, (0.69, 0.70, 0.67)),
    "p30_concrete_footing":  (0.90, 0.00, 0.0, (0.56, 0.57, 0.54)),
    "p30_pile_cap":          (0.87, 0.00, 0.0, (0.52, 0.53, 0.51)),
    "p30_masonry_wall":      (0.92, 0.00, 0.0, (0.69, 0.38, 0.31)),
    "p30_glulam_beam":       (0.72, 0.00, 0.0, (0.73, 0.56, 0.37)),
    "p30_glulam_column":     (0.74, 0.00, 0.0, (0.67, 0.50, 0.32)),
    "p30_deck_plate":        (0.22, 0.94, 0.0, (0.38, 0.56, 0.72)),
    "p30_tie_rod":           (0.16, 0.98, 0.0, (0.78, 0.79, 0.82)),
    "p30_cable_anchor":      (0.25, 0.95, 0.0, (0.80, 0.68, 0.34)),
    "p30_shear_wall":        (0.84, 0.00, 0.0, (0.59, 0.61, 0.64)),
    "p30_damper":            (0.30, 0.90, 0.0, (0.81, 0.38, 0.34)),
    "p30_expansion_joint":   (0.20, 0.92, 0.0, (0.36, 0.73, 0.78)),
    "p30_strain_gauge":      (0.18, 0.35, 0.85, (0.33, 0.79, 0.84)),
    "p30_load_cell":         (0.24, 0.70, 0.75, (0.88, 0.74, 0.31)),
    "p30_struct_monitor":    (0.15, 0.45, 0.95, (0.31, 0.66, 0.84)),
}

# 已有代表性方块也赋予 PBR 光追表现
EXTRA = {
    "b4t_gear_pair": (0.20, 0.96, 0.0, None),
    "b4t_helical_gear": (0.18, 0.97, 0.0, None),
    "b4c_glass_casing": (0.06, 0.05, 0.0, None),
    "b4c_brass_casing": (0.22, 0.94, 0.0, None),
    "pr4_photo_camera": (0.16, 0.88, 0.0, None),
    "pr4_gs_crystal": (0.08, 0.10, 0.90, None),
    "pr5e_stepup_transformer": (0.28, 0.92, 0.0, None),
}


def normal_from_height(gray: np.ndarray, strength: float = 2.2) -> Image.Image:
    h = gray.astype(np.float32) / 255.0
    dx = np.roll(h, -1, axis=1) - np.roll(h, 1, axis=1)
    dy = np.roll(h, -1, axis=0) - np.roll(h, 1, axis=0)
    nx = -dx * strength
    ny = -dy * strength
    nz = np.ones_like(h)
    inv = 1.0 / np.sqrt(nx * nx + ny * ny + nz * nz)
    rgb = np.stack([(nx * inv * 0.5 + 0.5) * 255,
                    (ny * inv * 0.5 + 0.5) * 255,
                    (nz * inv * 0.5 + 0.5) * 255], axis=2)
    return Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB")


def write_pbr(key, rough, metal, emissive, albedo):
    src = TEX / (key + ".png")
    if not src.exists():
        return 0
    im = Image.open(src).convert("RGB")
    w, h = im.size
    rng = np.random.default_rng(abs(hash(key)) % (2**32))
    # 粗糙度微扰：骨料/拉丝变化
    rr = np.clip((rough + rng.normal(0, 0.035, (h, w))) * 255, 0, 255).astype(np.uint8)
    gg = np.full((h, w), int(round(metal * 255)), dtype=np.uint8)
    bb = np.full((h, w), int(round(emissive * 255)), dtype=np.uint8)
    Image.fromarray(np.stack([rr, gg, bb], axis=2), "RGB").save(TEX / (key + "_s.png"))

    # 法线：来自亮度高度 + 细粒微凸
    arr = np.asarray(im.convert("L"), dtype=np.float32)
    arr += rng.normal(0, 6.0, arr.shape)
    normal_from_height(arr, 2.0 + 2.0 * (1.0 - rough)).save(TEX / (key + "_n.png"))

    if emissive > 0:
        base = np.asarray(im, dtype=np.float32)
        glow = np.clip(base * (0.4 + 0.6 * emissive), 0, 255).astype(np.uint8)
        # 只让高亮区域发光（指示灯/屏幕）
        mask = (np.asarray(im.convert("L")) > 140).astype(np.float32)[..., None]
        Image.fromarray(np.clip(glow * mask, 0, 255).astype(np.uint8), "RGB").save(TEX / (key + "_e.png"))
    return 1


def main():
    count = 0
    for key, (rough, metal, emis, albedo) in MATERIALS.items():
        for suffix in ("", "_side", "_top", "_bottom"):
            count += write_pbr(key + suffix, rough, metal, emis, albedo)
    for key, (rough, metal, emis, albedo) in EXTRA.items():
        for suffix in ("", "_side", "_top", "_bottom"):
            count += write_pbr(key + suffix, rough, metal, emis, albedo or (0.5, 0.5, 0.5))
    # PBR 参数表（供 CPU 软件光追屏读取）
    table = {}
    for name, (rough, metal, emis, albedo) in MATERIALS.items():
        table["starcoretech:" + name] = {
            "roughness": rough, "metallic": metal, "emissive": emis, "albedo": list(albedo)
        }
    (ASSETS / "pbr_materials.json").write_text(
        json.dumps(table, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    # 光追标签（Iris / 其它 shader 可直接按标签识别材质类别）
    tag_dir = DATA / "tags/blocks"
    tag_dir.mkdir(parents=True, exist_ok=True)
    tags = {
        "pbr_metal": sorted(k for k, v in MATERIALS.items() if v[1] >= 0.7),
        "pbr_glass": ["p30_expansion_joint"],
        "pbr_emissive": sorted(k for k, v in MATERIALS.items() if v[2] > 0),
        "pbr_rough": sorted(k for k, v in MATERIALS.items() if v[0] >= 0.7),
    }
    for tag, ids in tags.items():
        (tag_dir / (tag + ".json")).write_text(json.dumps({
            "replace": False, "values": ["starcoretech:" + x for x in ids]
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", count, "labPBR texture sets,", len(MATERIALS), "materials,", len(tags), "tags")


if __name__ == "__main__":
    main()
