#!/usr/bin/env python3
"""全模组图标宣传片级重制：统一三次元金属倒角、铆钉、面板与机械母题。

保留每个方块/物品原有的主色与语义，仅重绘 16x16 像素工艺；
不新增方块、不改模型结构、不改配方、零学习成本。
"""
import json
import pathlib
import sys
from PIL import Image, ImageDraw
import industrial_art as art

A = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/resources/assets/starcoretech")
VARIANTS = ("front", "side", "top", "bottom")


def tex_path(rel):
    """'starcoretech:block/foo' -> assets/starcoretech/textures/block/foo.png"""
    s = rel.split(":", 1)[-1]
    return A / "textures" / (s + ".png")


def promote_blocks():
    faces_done = set()
    blocks = 0
    for mp in sorted((A / "models/block").glob("*.json")):
        m = json.loads(mp.read_text(encoding="utf-8"))
        tx = m.get("textures", {})
        if not tx:
            continue
        name = mp.stem
        motif = art.classify(name)
        # 以最显眼的正面纹理取主色
        ref = tx.get("south") or tx.get("all") or next(iter(tx.values()))
        if not isinstance(ref, str) or not ref.startswith("starcoretech:"):
            continue
        rp = tex_path(ref)
        if not rp.exists():
            continue
        c = art.dominant(Image.open(rp))
        mapping = {
            "front": tx.get("south") or tx.get("all"),
            "side": tx.get("north") or tx.get("east") or tx.get("west") or tx.get("all"),
            "top": tx.get("up") or tx.get("all"),
            "bottom": tx.get("down") or tx.get("all"),
        }
        for variant, ref_tex in mapping.items():
            if not isinstance(ref_tex, str) or not ref_tex.startswith("starcoretech:"):
                continue
            p = tex_path(ref_tex)
            if p is None or not p.exists() or p in faces_done:
                continue
            art.draw_face(name + "_" + variant, variant, c, motif).save(p)
            faces_done.add(p)
        blocks += 1
    return blocks, len(faces_done)


def promote_items():
    done = 0
    for mp in sorted((A / "models/item").glob("*.json")):
        m = json.loads(mp.read_text(encoding="utf-8"))
        if m.get("parent") != "minecraft:item/generated":
            continue
        layer = m.get("textures", {}).get("layer0")
        if not isinstance(layer, str) or not layer.startswith("starcoretech:item/"):
            continue
        p = tex_path(layer)
        if not p.exists():
            continue
        c = art.dominant(Image.open(p))
        art.draw_item(mp.stem, c).save(p)
        done += 1
    return done


def contact_sheet(out):
    """生成代表性纹理拼图，用于人工目检宣传片级效果。"""
    samples = [
        "b4t_gear_pair", "b4t_drive_shaft", "b4t_steam_turbine", "b4c_transmission_casing",
        "b4c_gear_casing", "b4c_hazard_casing", "b1i_cnc_machine", "a6s_euv_litho",
        "a5d_fusion_reactor", "t301a_steel_ingot", "b4t_helical_gear", "b4t_ball_bearing",
    ]
    cols = 6
    scale = 6
    cell = 16 * scale + 14
    sheet = Image.new("RGB", (cols * cell, 2 * cell), (24, 28, 36))
    d = ImageDraw.Draw(sheet)
    for i, name in enumerate(samples):
        p = A / "textures/block" / (name + ".png")
        if not p.exists():
            p = A / "textures/item" / (name + ".png")
        if not p.exists():
            continue
        im = Image.open(p).convert("RGBA").resize((16 * scale, 16 * scale), Image.Resampling.NEAREST)
        x = (i % cols) * cell + 7
        y = (i // cols) * cell + 7
        sheet.paste(im, (x, y), im)
        d.text((x, y + 16 * scale + 1), name[:18], fill=(200, 210, 224))
    sheet.save(out)
    print("contact sheet:", out)


def main():
    b, f = promote_blocks()
    it = promote_items()
    print("promoted blocks:", b, "faces:", f, "items:", it)
    if "--preview" in sys.argv:
        contact_sheet(pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/tools/icon_promo_preview.png"))


if __name__ == "__main__":
    main()
