#!/usr/bin/env python3
"""2.0 原型 3 资源：22 结构方块 + 6 部件 + 30 配方 + 8 语言 + 掉落表 + 4 态方块状态。"""
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art
import hd_upgrade_textures as hd
import gen_p20_resources as g20

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech"
MOD = "starcoretech:"

BLOCKS = [
    ("p30_steel_beam", "I20a 工字钢梁", "I20a Steel I-Beam", (118, 130, 142)),
    ("p30_steel_column", "H300 型钢柱", "H300 Steel Column", (104, 116, 130)),
    ("p30_shs_column", "SHS100 方管柱", "SHS100 Square Column", (140, 150, 160)),
    ("p30_truss_diagonal", "L100 桁架斜撑", "L100 Truss Brace", (206, 148, 72)),
    ("p30_gusset_joint", "高强螺栓节点板", "Bolted Gusset Joint", (182, 152, 96)),
    ("p30_rc_beam", "RC 300×600 梁", "Reinforced Concrete Beam", (166, 168, 162)),
    ("p30_rc_column", "RC Ø400 柱", "Reinforced Concrete Column", (156, 158, 154)),
    ("p30_rc_slab", "RC 120 mm 楼板", "Reinforced Concrete Slab", (176, 178, 172)),
    ("p30_concrete_footing", "扩展基础", "Spread Footing", (142, 144, 138)),
    ("p30_pile_cap", "桩基承台", "Pile Cap", (132, 134, 130)),
    ("p30_masonry_wall", "240 mm 承重砖墙", "Load-Bearing Masonry Wall", (176, 96, 78)),
    ("p30_glulam_beam", "GL24h 胶合木梁", "GL24h Glulam Beam", (186, 142, 94)),
    ("p30_glulam_column", "GL24h 胶合木柱", "GL24h Glulam Column", (172, 128, 82)),
    ("p30_deck_plate", "压型钢板组合楼板", "Composite Steel Deck", (96, 142, 184)),
    ("p30_tie_rod", "Ø20 预应力拉杆", "Prestressed Tie Rod", (198, 202, 208)),
    ("p30_cable_anchor", "索锚具", "Cable Anchor", (204, 174, 86)),
    ("p30_shear_wall", "RC 250 mm 剪力墙", "RC Shear Wall", (150, 156, 162)),
    ("p30_damper", "黏滞阻尼器", "Viscous Damper", (206, 96, 86)),
    ("p30_expansion_joint", "伸缩缝装置", "Expansion Joint", (92, 186, 198)),
    ("p30_strain_gauge", "电阻应变片", "Resistance Strain Gauge", (84, 202, 214)),
    ("p30_load_cell", "荷载传感器", "Load Cell", (224, 188, 78)),
    ("p30_struct_monitor", "结构健康监测仪", "Structural Health Monitor", (78, 168, 214)),
]
assert len(BLOCKS) == 22

ITEMS = [
    ("p30i_bolt_m20", "M20 高强螺栓", "M20 High-Strength Bolt", (176, 184, 194)),
    ("p30i_struct_steel", "结构钢锭", "Structural Steel Ingot", (128, 140, 152)),
    ("p30i_rebar_bundle", "钢筋束", "Rebar Bundle", (142, 148, 156)),
    ("p30i_strand", "预应力钢绞线", "Prestressing Strand", (186, 192, 200)),
    ("p30i_damper_fluid", "阻尼液", "Damper Fluid", (206, 96, 82)),
    ("p30i_gauge_cable", "应变片线缆", "Strain Gauge Cable", (84, 188, 206)),
]
assert len(ITEMS) == 6

S = "starcoretech:t301a_steel_ingot"
A = "starcoretech:t301a_alloy_plate"
I = "minecraft:iron_ingot"
C = "minecraft:copper_ingot"
R = "minecraft:redstone"
G = "minecraft:glass"
K = "starcoretech:p58z_coil"
B = "minecraft:iron_block"
W = "minecraft:stone"
BR = "minecraft:bricks"
L = "minecraft:oak_log"
Q = "minecraft:quartz"

RECIPES = {}
_pats = [
    (["SSS", " S ", "SSS"], {"S": S}),
    (["S S", "SSS", "S S"], {"S": S}),
    (["SSS", "S S", "SSS"], {"S": S}),
    (["A A", " A ", "A A"], {"A": A}),
    (["AAA", "AGA", "AAA"], {"A": A, "G": G}),
]
for i, (bid, *_r) in enumerate(BLOCKS):
    pat, keys = _pats[i % len(_pats)]
    if 5 <= i <= 9 or i == 10 or i == 16:
        pat, keys = ["WWW", "WWW", "WWW"] if i != 10 else ["BBB", "BBB", "BBB"], {"W": W} if i != 10 else {"B": BR}
    if 11 <= i <= 12:
        pat, keys = ["LLL", " L ", "LLL"], {"L": L}
    RECIPES[bid] = (pat, keys, 1)

for i, (iid, *_r) in enumerate(ITEMS):
    pat, keys = [
        ([" S ", "SBS", " S "], {"S": S, "B": B}),
        (["SSS", "SSS", "SSS"], {"S": S}),
        (["S S", " S ", "S S"], {"S": S}),
        ([" C ", "CKC", " C "], {"C": C, "K": K}),
        ([" R ", "CQC", " R "], {"R": R, "C": C, "Q": Q}),
        ([" R ", "KAK", " R "], {"R": R, "K": K, "A": A}),
    ][i]
    RECIPES[iid] = (pat, keys, 4)

RECIPES["p30x_00"] = (["A A", "AAA", "A A"], {"A": A}, 2, "p30i_bolt_m20")
RECIPES["p30x_01"] = (["SRS", "RKR", "SRS"], {"S": S, "R": R, "K": K}, 2, "p30_strain_gauge")
assert len(RECIPES) == 30

ENTRIES = [(b[0], b[1], b[2]) for b in BLOCKS] + [(i[0], i[1], i[2]) for i in ITEMS]

PBR_METAL = {b[0] for b in BLOCKS} - {"p30_rc_beam", "p30_rc_column", "p30_rc_slab",
             "p30_concrete_footing", "p30_pile_cap", "p30_masonry_wall", "p30_glulam_beam",
             "p30_glulam_column", "p30_shear_wall"}
PBR_EMISSIVE = {"p30_strain_gauge", "p30_load_cell", "p30_struct_monitor"}


def write_block(id_, color):
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        hd.detail(art.draw_face(key, variant, color, "factory"), key).save(ASSETS / "textures/block" / (key + ".png"))
    (ASSETS / "models/block" / (id_ + ".json")).write_text(json.dumps({
        "parent": "minecraft:block/cube",
        "textures": {"down": MOD + "block/" + id_ + "_bottom", "up": MOD + "block/" + id_ + "_top",
                     "north": MOD + "block/" + id_ + "_side", "south": MOD + "block/" + id_,
                     "west": MOD + "block/" + id_ + "_side", "east": MOD + "block/" + id_ + "_side"}
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    variants = {f"p30_stress={s}": {"model": MOD + "block/" + id_} for s in range(4)}
    (ASSETS / "blockstates" / (id_ + ".json")).write_text(
        json.dumps({"variants": variants}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": MOD + "block/" + id_}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    lp = DATA / "loot_tables/blocks" / (id_ + ".json")
    lp.parent.mkdir(parents=True, exist_ok=True)
    lp.write_text(json.dumps({"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": MOD + id_}]}]}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def write_item(id_, color):
    hd.detail(art.draw_item(id_, color), id_).save(ASSETS / "textures/item" / (id_ + ".png"))
    (ASSETS / "models/item" / (id_ + ".json")).write_text(json.dumps({
        "parent": "minecraft:item/generated", "textures": {"layer0": MOD + "item/" + id_}
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    for bid, _zh, _en, color in BLOCKS:
        write_block(bid, color)
    for iid, _zh, _en, color in ITEMS:
        write_item(iid, color)
    rec_dir = DATA / "recipes"
    rec_dir.mkdir(parents=True, exist_ok=True)
    for rid, rec in RECIPES.items():
        pat, keys, count = rec[:3]
        target = rec[3] if len(rec) > 3 else rid
        used = set("".join(pat)) - {" "}
        if used != set(keys.keys()):
            print("SYMBOL ISSUE", rid, used ^ set(keys.keys()))
            continue
        (rec_dir / (rid + ".json")).write_text(json.dumps({
            "type": "minecraft:crafting_shaped", "pattern": pat,
            "key": {k: {"item": v} for k, v in keys.items()},
            "result": {"item": MOD + target, "count": count}
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for lang in g20.KEY_LABELS:
        lp = ASSETS / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        for bid, zh, en in ENTRIES:
            name = zh if lang == "zh_cn" else g20.localize(en, lang)
            d["block.starcoretech." + bid] = name
            d["item.starcoretech." + bid] = name
        if lang == "zh_cn":
            d["key.starcoretech.rt"] = "软件光追预览 (R)"
        elif lang == "en_us":
            d["key.starcoretech.rt"] = "Software Ray Tracing Preview (R)"
        else:
            d["key.starcoretech.rt"] = "Software Ray Tracing (R)"
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes, 8 languages")


if __name__ == "__main__":
    main()
