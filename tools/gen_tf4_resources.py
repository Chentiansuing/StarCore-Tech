#!/usr/bin/env python3
"""2.0 原型 4 — StarCore Comprehensive 资源：30 方块 + 8 物品 + 38 配方 + 8 语言 + 掉落表 + labPBR。"""
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art
import hd_upgrade_textures as hd
import gen_p20_resources as g20
import gen_p30_pbr as pbr

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech"
MOD = "starcoretech:"

BLOCKS = [
    ("tf4_rope_anchor", "固定绳锚点", "Rope Anchor", (214, 158, 72)),
    ("tf4_rope_tensioner", "绳索张紧器", "Rope Tensioner", (204, 178, 86)),
    ("tf4_guyline", "固定拉索", "Fixed Guyline", (186, 168, 114)),
    ("tf4_bolt_bank", "高强螺栓库", "High-Strength Bolt Bank", (140, 148, 158)),
    ("tf4_torque_bench", "扭矩扳手台", "Torque Wrench Bench", (112, 132, 152)),
    ("tf4_seismic_base", "铅芯橡胶隔震支座", "Lead-Rubber Seismic Bearing", (64, 62, 68)),
    ("tf4_tmd", "调谐质量阻尼器", "Tuned Mass Damper", (198, 92, 78)),
    ("tf4_x_brace", "X 形抗震支撑", "X-Seismic Bracing", (132, 142, 152)),
    ("tf4_shear_key", "剪力键", "Shear Key", (156, 126, 86)),
    ("tf4_flex_joint", "柔性抗震接头", "Flexible Seismic Joint", (88, 148, 196)),
    ("tf4_seismic_sensor", "地震动传感器", "Seismic Motion Sensor", (228, 186, 74)),
    ("tf4_socket_2pin", "两孔插座", "2-Pin Socket", (232, 228, 216)),
    ("tf4_socket_3pin", "三相工业插座", "3-Phase Industrial Socket", (226, 184, 68)),
    ("tf4_patch_panel", "配线架", "Patch Panel", (82, 134, 188)),
    ("tf4_junction_box", "接线盒", "Junction Box", (148, 156, 166)),
    ("tf4_cable_tray", "电缆桥架", "Cable Tray", (126, 138, 150)),
    ("tf4_conduit", "穿线管", "Electrical Conduit", (116, 126, 136)),
    ("tf4_power_cable", "电力电缆", "Power Cable", (216, 114, 68)),
    ("tf4_fiber_cable", "光纤线缆", "Fiber Optic Cable", (86, 198, 218)),
    ("tf4_gravity_plating", "重力板", "Gravity Plating", (152, 96, 214)),
    ("tf4_gravity_lift", "重力升降机", "Gravity Lift", (134, 82, 198)),
    ("tf4_gravimeter", "重力仪", "Gravimeter", (96, 146, 216)),
    ("tf4_magnet_neodymium", "N52 钕铁硼磁块", "N52 Neodymium Magnet", (206, 74, 74)),
    ("tf4_magnet_electro", "电磁铁", "Electromagnet", (186, 92, 84)),
    ("tf4_magnet_super", "NbTi 超导磁体", "NbTi Superconducting Magnet", (86, 192, 218)),
    ("tf4_magnetic_clamp", "磁力夹具", "Magnetic Clamp", (216, 142, 72)),
    ("tf4_magnetic_separator", "磁选机", "Magnetic Separator", (116, 134, 148)),
    ("tf4_hall_sensor", "霍尔传感器", "Hall Effect Sensor", (104, 214, 142)),
    ("tf4_coil_winding", "励磁线圈", "Field Coil Winding", (216, 146, 82)),
    ("tf4_field_generator", "场发生器", "Field Generator", (156, 96, 216)),
]
assert len(BLOCKS) == 30

ITEMS = [
    ("tf4i_bolt_m8", "M8 螺栓", "M8 Bolt", (164, 172, 182)),
    ("tf4i_bolt_m12", "M12 螺栓", "M12 Bolt", (152, 160, 170)),
    ("tf4i_bolt_m16", "M16 螺栓", "M16 Bolt", (140, 148, 158)),
    ("tf4i_nut", "高强螺母", "High-Strength Nut", (176, 184, 194)),
    ("tf4i_washer", "平垫圈", "Flat Washer", (188, 194, 202)),
    ("tf4i_anchor_bolt", "化学锚栓", "Chemical Anchor Bolt", (206, 156, 84)),
    ("tf4i_cable_copper", "铜芯电缆段", "Copper Cable Segment", (212, 116, 68)),
    ("tf4i_cable_fiber", "单模光纤段", "Single-Mode Fiber Segment", (86, 198, 218)),
]
assert len(ITEMS) == 8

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
Q = "minecraft:quartz"
L = "minecraft:oak_log"

RECIPES = {}
_pats = [
    (["SSS", "SAS", "SSS"], {"S": S, "A": A}),
    (["SIS", "IMI", "SIS"], {"S": S, "I": I, "M": M}),
    (["AAA", "AKA", "AAA"], {"A": A, "K": K}),
    (["SRS", "RKR", "SRS"], {"S": S, "R": R, "K": K}),
    (["CCC", "CIC", "CCC"], {"C": C, "I": I}),
]
for i, (bid, *_r) in enumerate(BLOCKS):
    pat, keys = _pats[i % len(_pats)]
    if 5 <= i <= 10:
        pat, keys = ["WWW", "WRW", "WWW"], {"W": W, "R": R}
    if 19 <= i <= 21 or i == 29:
        pat, keys = ["QRQ", "RKR", "QRQ"], {"Q": Q, "R": R, "K": K}
    if 22 <= i <= 28:
        pat, keys = ["CAC", "AKA", "CAC"], {"C": C, "A": A, "K": K}
    RECIPES[bid] = (pat, keys, 1)

_item_pats = [
    ([" S ", "S S", " S "], {"S": S}),
    ([" S ", "SSS", " S "], {"S": S}),
    (["SSS", "SSS", "SSS"], {"S": S}),
    ([" I ", "I I", " I "], {"I": I}),
    ([" I ", " I ", " I "], {"I": I}),
    ([" S ", "SQS", " S "], {"S": S, "Q": Q}),
    ([" C ", "CIC", " C "], {"C": C, "I": I}),
    ([" G ", "CGC", " G "], {"G": G, "C": C}),
]
for i, (iid, *_r) in enumerate(ITEMS):
    RECIPES[iid] = _item_pats[i] + (8,)
assert len(RECIPES) == 38

ENTRIES = [(b[0], b[1], b[2]) for b in BLOCKS] + [(i[0], i[1], i[2]) for i in ITEMS]

# labPBR 参数（rough, metal, emissive, albedo）
PBR = {
    "tf4_rope_anchor": (0.75, 0.45, 0.0, (0.84, 0.62, 0.28)),
    "tf4_rope_tensioner": (0.32, 0.90, 0.0, (0.80, 0.70, 0.34)),
    "tf4_guyline": (0.80, 0.35, 0.0, (0.73, 0.66, 0.45)),
    "tf4_bolt_bank": (0.26, 0.95, 0.0, (0.55, 0.58, 0.62)),
    "tf4_torque_bench": (0.30, 0.92, 0.0, (0.44, 0.52, 0.60)),
    "tf4_seismic_base": (0.90, 0.00, 0.0, (0.25, 0.24, 0.27)),
    "tf4_tmd": (0.34, 0.88, 0.0, (0.78, 0.36, 0.31)),
    "tf4_x_brace": (0.28, 0.94, 0.0, (0.52, 0.56, 0.60)),
    "tf4_shear_key": (0.36, 0.90, 0.0, (0.61, 0.49, 0.34)),
    "tf4_flex_joint": (0.60, 0.35, 0.0, (0.35, 0.58, 0.77)),
    "tf4_seismic_sensor": (0.20, 0.40, 0.85, (0.89, 0.73, 0.29)),
    "tf4_socket_2pin": (0.42, 0.05, 0.0, (0.91, 0.89, 0.85)),
    "tf4_socket_3pin": (0.38, 0.10, 0.0, (0.89, 0.72, 0.27)),
    "tf4_patch_panel": (0.28, 0.75, 0.0, (0.32, 0.53, 0.74)),
    "tf4_junction_box": (0.40, 0.65, 0.0, (0.58, 0.61, 0.65)),
    "tf4_cable_tray": (0.30, 0.92, 0.0, (0.49, 0.54, 0.59)),
    "tf4_conduit": (0.28, 0.94, 0.0, (0.45, 0.49, 0.53)),
    "tf4_power_cable": (0.45, 0.35, 0.0, (0.85, 0.45, 0.27)),
    "tf4_fiber_cable": (0.10, 0.05, 0.70, (0.34, 0.78, 0.86)),
    "tf4_gravity_plating": (0.16, 0.85, 0.85, (0.60, 0.38, 0.84)),
    "tf4_gravity_lift": (0.20, 0.88, 0.70, (0.53, 0.32, 0.78)),
    "tf4_gravimeter": (0.18, 0.60, 0.80, (0.38, 0.57, 0.85)),
    "tf4_magnet_neodymium": (0.18, 0.97, 0.0, (0.81, 0.29, 0.29)),
    "tf4_magnet_electro": (0.24, 0.95, 0.0, (0.73, 0.36, 0.33)),
    "tf4_magnet_super": (0.08, 0.92, 0.75, (0.34, 0.75, 0.85)),
    "tf4_magnetic_clamp": (0.26, 0.94, 0.0, (0.85, 0.56, 0.28)),
    "tf4_magnetic_separator": (0.32, 0.90, 0.0, (0.45, 0.53, 0.58)),
    "tf4_hall_sensor": (0.16, 0.35, 0.90, (0.41, 0.84, 0.56)),
    "tf4_coil_winding": (0.22, 0.96, 0.0, (0.85, 0.57, 0.32)),
    "tf4_field_generator": (0.15, 0.88, 0.90, (0.61, 0.38, 0.85)),
}


def write_block(id_, color):
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        hd.detail(art.draw_face(key, variant, color, "factory"), key).save(ASSETS / "textures/block" / (key + ".png"))
    (ASSETS / "models/block" / (id_ + ".json")).write_text(json.dumps({
        "parent": "minecraft:block/cube",
        "textures": {"down": MOD + "block/" + id_ + "_bottom", "up": MOD + "block/" + id_ + "_top",
                     "north": MOD + "block/" + id_ + "_side", "south": MOD + "block/" + id_,
                     "west": MOD + "block/" + id_ + "_side", "east": MOD + "block/" + id_ + "_side"}
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    variants = {f"tf4_mode={s}": {"model": MOD + "block/" + id_} for s in range(4)}
    (ASSETS / "blockstates" / (id_ + ".json")).write_text(
        json.dumps({"variants": variants}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": MOD + "block/" + id_}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    lp = DATA / "loot_tables/blocks" / (id_ + ".json")
    lp.parent.mkdir(parents=True, exist_ok=True)
    lp.write_text(json.dumps({"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": MOD + id_}]}]}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    rough, metal, emis, _alb = PBR[id_]
    for suffix in ("", "_side", "_top", "_bottom"):
        pbr.write_pbr(id_ + suffix, rough, metal, emis, _alb)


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
    for rid, (pat, keys, count) in RECIPES.items():
        used = set("".join(pat)) - {" "}
        if used != set(keys.keys()):
            print("SYMBOL ISSUE", rid, used ^ set(keys.keys()))
            continue
        (rec_dir / (rid + ".json")).write_text(json.dumps({
            "type": "minecraft:crafting_shaped", "pattern": pat,
            "key": {k: {"item": v} for k, v in keys.items()},
            "result": {"item": MOD + rid, "count": count}
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for lang in g20.KEY_LABELS:
        lp = ASSETS / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        for bid, zh, en in ENTRIES:
            name = zh if lang == "zh_cn" else g20.localize(en, lang)
            d["block.starcoretech." + bid] = name
            d["item.starcoretech." + bid] = name
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    pbr_table = json.loads((ASSETS / "pbr_materials.json").read_text(encoding="utf-8"))
    for name, (rough, metal, emis, alb) in PBR.items():
        pbr_table["starcoretech:" + name] = {"roughness": rough, "metallic": metal,
                                             "emissive": emis, "albedo": list(alb)}
    (ASSETS / "pbr_materials.json").write_text(json.dumps(pbr_table, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes, 8 languages, PBR")


if __name__ == "__main__":
    main()
