#!/usr/bin/env python3
"""2.0 原型 1 资源：20 方块 + 8 物品 + 28 配方 + 8 语言 + 掉落表。"""
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art
import hd_upgrade_textures as hd

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech"
MOD = "starcoretech:"

BLOCKS = [
    ("p20_diesel_loco", "柴油机车", "Diesel Locomotive", (84, 156, 106)),
    ("p20_electric_loco", "电力机车", "Electric Locomotive", (78, 138, 196)),
    ("p20_mining_truck", "矿用自卸车", "Mining Dump Truck", (224, 180, 68)),
    ("p20_flatcar", "铁路平板车", "Rail Flatcar", (126, 136, 148)),
    ("p20_container", "标准集装箱", "Shipping Container", (198, 86, 74)),
    ("p20_rail_track", "重载钢轨", "Heavy Rail Track", (154, 162, 172)),
    ("p20_rail_switch", "道岔", "Rail Switch", (216, 152, 72)),
    ("p20_rail_signal", "铁路信号灯", "Railway Signal", (104, 196, 118)),
    ("p20_level_crossing", "道口栏杆", "Level Crossing Gate", (206, 88, 74)),
    ("p20_turntable", "机车转盘", "Locomotive Turntable", (124, 134, 146)),
    ("p20_coal_tender", "煤水车", "Coal Tender", (76, 80, 88)),
    ("p20_fueling_station", "加油机", "Fueling Station", (222, 182, 68)),
    ("p20_weighbridge", "称重桥", "Weighbridge", (158, 168, 180)),
    ("p20_loading_hopper", "快速装车站", "Rapid Loading Hopper", (206, 140, 76)),
    ("p20_unloader", "卸车机", "Wagon Unloader", (92, 174, 198)),
    ("p20_dispatch_tower", "调度塔", "Dispatch Tower", (82, 134, 192)),
    ("p20_milestone", "里程标", "Milestone Post", (226, 224, 216)),
    ("p20_sleeper", "混凝土轨枕", "Concrete Sleeper", (152, 150, 144)),
    ("p20_maintenance_bay", "机车检修台", "Locomotive Maintenance Bay", (118, 130, 144)),
    ("p20_brake_test_bench", "制动试验台", "Brake Test Bench", (198, 92, 76)),
]
assert len(BLOCKS) == 20

ITEMS = [
    ("p20i_diesel_engine", "大功率柴油机", "Heavy Diesel Engine", (96, 174, 118)),
    ("p20i_traction_motor", "牵引电机", "Traction Motor", (88, 148, 202)),
    ("p20i_bogie", "转向架", "Bogie", (126, 136, 148)),
    ("p20i_coupler", "重载车钩", "Heavy Coupler", (142, 152, 164)),
    ("p20i_rail_section", "重轨型钢", "Heavy Rail Section", (158, 166, 176)),
    ("p20i_brake_shoe", "合成闸瓦", "Composite Brake Shoe", (196, 96, 74)),
    ("p20i_container_shell", "集装箱壳体", "Container Shell", (194, 88, 76)),
    ("p20i_waybill", "货运运单", "Freight Waybill", (230, 226, 214)),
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

RECIPES = {}
_stds = [
    (["SSS", "AMA", "SIS"], {"S": S, "A": A, "M": M, "I": I}),
    (["SRS", "RKR", "SRS"], {"S": S, "R": R, "K": K}),
    (["AAA", "AWA", "AAA"], {"A": A, "W": W}),
    (["SIS", "IBI", "SIS"], {"S": S, "I": I, "B": B}),
]
for i, (bid, *_rest) in enumerate(BLOCKS):
    pat, keys = _stds[i % len(_stds)]
    if i % 3 == 1:
        pat = [row[::-1] for row in pat]
    RECIPES[bid] = (pat, keys, 1)

_item_pats = [
    ([" S ", "SMS", " S "], {"S": S, "M": M}),
    ([" C ", "CKC", " C "], {"C": C, "K": K}),
    ([" A ", "AIA", " A "], {"A": A, "I": I}),
    ([" W ", "WRW", " W "], {"W": W, "R": R}),
]
for i, (iid, *_rest) in enumerate(ITEMS):
    RECIPES[iid] = _item_pats[i % len(_item_pats)] + (2,)

KEY_LABELS = {
    "zh_cn": ("元素周期表 (Y)", "待办清单 (T)", "关于模组 (B)"),
    "en_us": ("Periodic Table (Y)", "To-Do List (T)", "About Mod (B)"),
    "de_de": ("Periodensystem (Y)", "Aufgabenliste (T)", "Über das Mod (B)"),
    "es_es": ("Tabla Periódica (Y)", "Lista de Tareas (T)", "Acerca del Mod (B)"),
    "fr_fr": ("Table Périodique (Y)", "Liste de Tâches (T)", "À propos du Mod (B)"),
    "ru_ru": ("Периодическая таблица (Y)", "Список задач (T)", "О моде (B)"),
    "ko_kr": ("주기율표 (Y)", "할 일 목록 (T)", "모듈 정보 (B)"),
    "ja_jp": ("元素周期表 (Y)", "やることリスト (T)", "MODについて (B)"),
}

DICT = {
    "de_de": {"Locomotive": "Lokomotive", "Truck": "Lkw", "Rail": "Schiene",
              "Signal": "Signal", "Switch": "Weiche", "Station": "Station", "Tower": "Turm"},
    "es_es": {"Locomotive": "Locomotora", "Truck": "Camión", "Rail": "Riel",
              "Signal": "Señal", "Switch": "Desvío", "Station": "Estación", "Tower": "Torre"},
    "fr_fr": {"Locomotive": "Locomotive", "Truck": "Camion", "Rail": "Rail",
              "Signal": "Signal", "Switch": "Aiguillage", "Station": "Station", "Tower": "Tour"},
    "ru_ru": {"Locomotive": "Локомотив", "Truck": "Грузовик", "Rail": "Рельс",
              "Signal": "Сигнал", "Switch": "Стрелка", "Station": "Станция", "Tower": "Башня"},
    "ko_kr": {"Locomotive": "기관차", "Truck": "트럭", "Rail": "레일",
              "Signal": "신호기", "Switch": "분기기", "Station": "역", "Tower": "타워"},
    "ja_jp": {"Locomotive": "機関車", "Truck": "トラック", "Rail": "レール",
              "Signal": "信号機", "Switch": "分岐器", "Station": "駅", "Tower": "タワー"},
}


def localize(en, lang):
    if lang in ("zh_cn", "en_us"):
        return en
    out = en
    for k, v in DICT.get(lang, {}).items():
        out = out.replace(k, v)
    return out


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
        pat, keys, count = rec
        used = set("".join(pat)) - {" "}
        if used != set(keys.keys()):
            print("SYMBOL ISSUE", rid, used ^ set(keys.keys()))
            continue
        (rec_dir / (rid + ".json")).write_text(json.dumps({
            "type": "minecraft:crafting_shaped", "pattern": pat,
            "key": {k: {"item": v} for k, v in keys.items()},
            "result": {"item": MOD + rid, "count": count}
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    entries = [(b[0], b[1], b[2]) for b in BLOCKS] + [(i[0], i[1], i[2]) for i in ITEMS]
    for lang in KEY_LABELS:
        lp = ASSETS / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        for bid, zh, en in entries:
            d["block.starcoretech." + bid] = zh if lang == "zh_cn" else localize(en, lang)
            d["item.starcoretech." + bid] = zh if lang == "zh_cn" else localize(en, lang)
        d["key.starcoretech.periodic"], d["key.starcoretech.todo"], d["key.starcoretech.about"] = KEY_LABELS[lang]
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes, 8 languages")


if __name__ == "__main__":
    main()
