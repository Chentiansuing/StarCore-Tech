#!/usr/bin/env python3
"""2.0 原型 2 资源：8 方块 + 4 物品 + 30 配方 + 8 语言 + 掉落表。"""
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
    ("p20b_frame", "结构钢框架", "Structural Steel Frame", (128, 138, 150)),
    ("p20b_depot_core", "机车整备库核心", "Locomotive Depot Core", (72, 138, 206)),
    ("p20b_scale_core", "轨道衡核心", "Rail Scale Core", (170, 178, 190)),
    ("p20b_layer_core", "轨枕铺设机核心", "Sleeper Layer Core", (218, 146, 72)),
    ("p20b_tower_core", "重载装车塔核心", "Heavy Loading Tower Core", (224, 186, 72)),
    ("p20b_axle_counter", "计轴器", "Axle Counter", (206, 92, 78)),
    ("p20b_block_signal", "闭塞信号机", "Block Signal", (102, 202, 122)),
    ("p20b_rail_terminal", "调度终端", "Dispatch Terminal", (84, 178, 202)),
]
assert len(BLOCKS) == 8

ITEMS = [
    ("p20bi_diesel_loco_key", "柴油机车钥匙", "Diesel Locomotive Key", (82, 168, 110)),
    ("p20bi_electric_loco_key", "电力机车钥匙", "Electric Locomotive Key", (82, 142, 208)),
    ("p20bi_wagon_key", "货厢挂签", "Wagon Tag", (214, 180, 86)),
    ("p20bi_coupler", "13号重载车钩", "Type-13 Heavy Coupler", (142, 152, 164)),
]
assert len(ITEMS) == 4

S = "starcoretech:t301a_steel_ingot"
A = "starcoretech:t301a_alloy_plate"
I = "minecraft:iron_ingot"
C = "minecraft:copper_ingot"
R = "minecraft:redstone"
G = "minecraft:glass"
K = "starcoretech:p58z_coil"
M = "starcoretech:m113a_motor"
B = "minecraft:iron_block"
W = "minecraft:stone"
CR = "starcoretech:pr5i_catalyst"

RECIPES = {}
_pats = [
    (["SSS", "SAS", "SSS"], {"S": S, "A": A}),
    (["SIS", "IMI", "SIS"], {"S": S, "I": I, "M": M}),
    (["AAA", "AKA", "AAA"], {"A": A, "K": K}),
    (["SRS", "RKR", "SRS"], {"S": S, "R": R, "K": K}),
    (["PAP", "AHA", "PAP"], {"P": A, "A": A, "H": CR}),
]
for i, (bid, *_r) in enumerate(BLOCKS):
    pat, keys = _pats[i % len(_pats)]
    RECIPES[bid] = (pat, keys, 1)
for i, (iid, *_r) in enumerate(ITEMS):
    pat, keys = [
        ([" S ", "SMS", " R "], {"S": S, "M": M, "R": R}),
        ([" S ", "SKS", " R "], {"S": S, "K": K, "R": R}),
        ([" A ", "ARI", " A "], {"A": A, "R": R, "I": I}),
        ([" S ", "SBS", " S "], {"S": S, "B": B}),
    ][i]
    RECIPES[iid] = (pat, keys, 2)

# 18 条结构件与轨道维护多途径配方（输出既有注册物品）
_extra = [
    ("p20b_frame", ["A A", " S ", "A A"], {"A": A, "S": S}, 4),
    ("p20b_frame", ["SSS", " A ", "SSS"], {"S": S, "A": A}, 2),
    ("p20bi_coupler", [" I ", "IBI", " I "], {"I": I, "B": B}, 4),
    ("p20bi_coupler", [" S ", "SRS", " S "], {"S": S, "R": R}, 3),
    ("p20_sleeper", ["WWW", "W W", "WWW"], {"W": W}, 6),
    ("p20_sleeper", ["SSS", "S S", "SSS"], {"S": S}, 4),
    ("p20_rail_track", ["SSS", " I ", "SSS"], {"S": S, "I": I}, 4),
    ("p20_rail_track", ["AAA", " I ", "AAA"], {"A": A, "I": I}, 6),
    ("p20_rail_switch", [" S ", "SRS", " S "], {"S": S, "R": R}, 2),
    ("p20_rail_signal", [" G ", "RKR", " S "], {"G": G, "R": R, "K": K, "S": S}, 2),
    ("p20_coal_tender", ["AAA", "A A", "AAA"], {"A": A}, 1),
    ("p20_flatcar", ["SSS", "III", "SSS"], {"S": S, "I": I}, 1),
    ("p20_container", ["AAA", "ACA", "AAA"], {"A": A, "C": C}, 1),
    ("p20_milestone", [" S ", " W ", " W "], {"S": S, "W": W}, 4),
    ("p20b_axle_counter", ["R R", "SKS", "R R"], {"R": R, "S": S, "K": K}, 2),
    ("p20b_block_signal", [" G ", "KAK", " S "], {"G": G, "K": K, "A": A, "S": S}, 2),
    ("p20b_rail_terminal", [" G ", "AKA", " S "], {"G": G, "A": A, "K": K, "S": S}, 2),
    ("p20bi_wagon_key", [" A ", "A C", " A "], {"A": A, "C": C}, 4),
]
for idx, (rid, pat, keys, cnt) in enumerate(_extra):
    RECIPES[f"p20b_x_{idx:02d}"] = (pat, keys, cnt, rid)
assert len(RECIPES) == 30

ENTRIES = [(b[0], b[1], b[2]) for b in BLOCKS] + [(i[0], i[1], i[2]) for i in ITEMS]


def write_block(id_, color):
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        hd.detail(art.draw_face(key, variant, color, "factory"), key).save(ASSETS / "textures/block" / (key + ".png"))
    (ASSETS / "models/block" / (id_ + ".json")).write_text(json.dumps({
        "parent": "minecraft:block/cube",
        "textures": {"down": MOD + "block/" + id_ + "_bottom", "up": MOD + "block/" + id_ + "_top",
                     "north": MOD + "block/" + id_ + "_side", "south": MOD + "block/" + id_,
                     "west": MOD + "block/" + id_ + "_side", "east": MOD + "block/" + id_ + "_side"}
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    variants = {f"p20_signal={s}": {"model": MOD + "block/" + id_} for s in range(4)}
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
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes, 8 languages")


if __name__ == "__main__":
    main()
