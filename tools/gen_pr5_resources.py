#!/usr/bin/env python3
"""1.3 Prerelease 5 资源：60 方块 + 20 物品 + 100 配方 + 8 语言 + 掉落表。"""
import json
import pathlib
import sys
from PIL import Image

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art
import hd_upgrade_textures as hd

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech"
MOD = "starcoretech:"

# (id, 中文, English, RGB)
BLOCKS = [
    # 化工单元 20
    ("pr5c_reactor", "搅拌反应釜", "Agitated Reactor", (122, 134, 148)),
    ("pr5c_jacket_reactor", "夹套反应釜", "Jacketed Reactor", (136, 146, 158)),
    ("pr5c_distillation", "蒸馏塔", "Distillation Column", (96, 158, 184)),
    ("pr5c_fractionator", "精馏塔", "Fractionator", (82, 138, 186)),
    ("pr5c_absorber", "吸收塔", "Absorption Tower", (92, 168, 132)),
    ("pr5c_stripper", "汽提塔", "Stripper Column", (128, 186, 116)),
    ("pr5c_heat_exchanger", "管壳换热器", "Shell & Tube Exchanger", (188, 128, 76)),
    ("pr5c_plate_exchanger", "板式换热器", "Plate Exchanger", (156, 166, 178)),
    ("pr5c_cooler", "工业冷却器", "Process Cooler", (98, 172, 200)),
    ("pr5c_condenser", "冷凝器", "Condenser", (86, 144, 192)),
    ("pr5c_reboiler", "再沸器", "Reboiler", (198, 96, 72)),
    ("pr5c_centrifugal_pump", "离心泵", "Centrifugal Pump", (126, 136, 150)),
    ("pr5c_diaphragm_pump", "隔膜泵", "Diaphragm Pump", (102, 176, 128)),
    ("pr5c_compressor", "往复压缩机", "Reciprocating Compressor", (118, 128, 142)),
    ("pr5c_blower", "罗茨鼓风机", "Roots Blower", (142, 154, 168)),
    ("pr5c_storage_tank", "常压储罐", "Atmospheric Tank", (206, 210, 214)),
    ("pr5c_pressure_tank", "压力储罐", "Pressure Vessel", (188, 86, 74)),
    ("pr5c_cooling_tower", "冷却塔", "Cooling Tower", (154, 166, 178)),
    ("pr5c_dosing_pump", "计量加药泵", "Dosing Pump", (214, 182, 74)),
    ("pr5c_lab_analyzer", "在线化验台", "Process Analyzer", (92, 170, 194)),
    # 仓储物流 20
    ("pr5w_asrs_rack", "立体货架", "AS/RS Rack", (78, 128, 184)),
    ("pr5w_stack_crane", "堆垛机", "Stacker Crane", (216, 172, 66)),
    ("pr5w_pallet_infeed", "托盘入库站", "Pallet Infeed", (208, 138, 74)),
    ("pr5w_pallet_outfeed", "托盘出库站", "Pallet Outfeed", (124, 190, 108)),
    ("pr5w_palletizer", "码垛机", "Palletizer", (132, 142, 156)),
    ("pr5w_wrapper", "缠绕机", "Stretch Wrapper", (96, 174, 194)),
    ("pr5w_sorter", "交叉带分拣机", "Cross-Belt Sorter", (84, 138, 190)),
    ("pr5w_weigher", "检重秤", "Checkweigher", (162, 172, 184)),
    ("pr5w_barcode_scanner", "条码扫描门", "Barcode Gate", (196, 88, 76)),
    ("pr5w_rfid_gate", "RFID 门禁", "RFID Gate", (92, 178, 198)),
    ("pr5w_agv_dock", "AGV 充电桩", "AGV Charging Dock", (220, 180, 68)),
    ("pr5w_agv_station", "AGV 调度站", "AGV Dispatch Station", (102, 180, 126)),
    ("pr5w_conveyor_merge", "合流输送机", "Conveyor Merge", (126, 136, 150)),
    ("pr5w_conveyor_divert", "分流输送机", "Conveyor Divert", (126, 136, 150)),
    ("pr5w_vertical_lift", "垂直提升机", "Vertical Lift", (206, 138, 76)),
    ("pr5w_turntable", "转盘输送机", "Turntable Conveyor", (150, 160, 172)),
    ("pr5w_label_printer", "标签打印机", "Label Printer", (220, 220, 216)),
    ("pr5w_pick_light", "电子标签拣货台", "Pick-to-Light Station", (226, 188, 76)),
    ("pr5w_container", "周转箱", "Industrial Tote", (172, 132, 92)),
    ("pr5w_dock_leveler", "装卸月台调节板", "Dock Leveler", (118, 128, 142)),
    # 输配电与动力 20
    ("pr5e_stepup_transformer", "升压变压器", "Step-Up Transformer", (116, 128, 146)),
    ("pr5e_stepdown_transformer", "降压变压器", "Step-Down Transformer", (116, 128, 146)),
    ("pr5e_switchgear", "高压开关柜", "HV Switchgear", (150, 160, 172)),
    ("pr5e_breaker", "真空断路器", "Vacuum Breaker", (196, 88, 74)),
    ("pr5e_relay_panel", "继电保护柜", "Protection Relay Panel", (94, 168, 194)),
    ("pr5e_busbar", "母线槽", "Busbar Trunking", (206, 146, 78)),
    ("pr5e_capacitor_bank", "无功补偿电容组", "Capacitor Bank", (88, 140, 194)),
    ("pr5e_pf_meter", "功率因数表", "Power Factor Meter", (98, 186, 132)),
    ("pr5e_power_analyzer", "电能质量分析仪", "Power Quality Analyzer", (92, 172, 196)),
    ("pr5e_diesel_gen", "柴油发电机组", "Diesel Generator", (218, 178, 68)),
    ("pr5e_gas_turbine", "燃气轮机", "Gas Turbine", (204, 124, 72)),
    ("pr5e_heat_recovery", "余热锅炉", "Heat Recovery Boiler", (198, 96, 72)),
    ("pr5e_chiller", "冷水机组", "Industrial Chiller", (92, 176, 204)),
    ("pr5e_pump_station", "循环水泵站", "Circulation Pump Station", (84, 142, 194)),
    ("pr5e_substation", "变电站", "Substation", (120, 130, 144)),
    ("pr5e_ups", "不间断电源", "UPS Unit", (96, 182, 124)),
    ("pr5e_load_bank", "负载测试柜", "Resistive Load Bank", (198, 92, 76)),
    ("pr5e_grounding", "接地网", "Grounding Grid", (84, 156, 108)),
    ("pr5e_surge_arrestor", "避雷器", "Surge Arrestor", (216, 218, 220)),
    ("pr5e_smart_meter", "智能电表", "Smart Meter", (126, 196, 118)),
]
assert len(BLOCKS) == 60

ITEMS = [
    ("pr5i_acid", "工业盐酸", "Industrial Acid", (186, 214, 96)),
    ("pr5i_soda_ash", "纯碱", "Soda Ash", (224, 226, 222)),
    ("pr5i_ammonia", "液氨", "Liquid Ammonia", (104, 194, 218)),
    ("pr5i_ethanol", "工业乙醇", "Industrial Ethanol", (118, 206, 168)),
    ("pr5i_lithium_salt", "电池级锂盐", "Battery-Grade Lithium Salt", (206, 210, 232)),
    ("pr5i_alumina", "冶金级氧化铝", "Smelter Alumina", (226, 222, 212)),
    ("pr5i_polymer", "工程聚合物", "Engineering Polymer", (122, 148, 198)),
    ("pr5i_catalyst", "催化剂颗粒", "Catalyst Pellets", (216, 168, 84)),
    ("pr5i_solvent", "萃取溶剂", "Extraction Solvent", (118, 192, 184)),
    ("pr5i_salt_slurry", "盐浆", "Brine Slurry", (206, 210, 202)),
    ("pr5i_europallet", "标准托盘", "Euro Pallet", (172, 134, 92)),
    ("pr5i_shrink_wrap", "缠绕膜", "Stretch Wrap", (154, 202, 218)),
    ("pr5i_shipping_label", "物流标签", "Shipping Label", (232, 228, 214)),
    ("pr5i_barcode_tag", "条码标签", "Barcode Tag", (226, 224, 218)),
    ("pr5i_agv_battery", "AGV 电池包", "AGV Battery Pack", (96, 188, 126)),
    ("pr5i_copper_busbar", "铜母排", "Copper Busbar", (214, 134, 84)),
    ("pr5i_silicon_steel", "硅钢片", "Silicon Steel Lamination", (128, 146, 162)),
    ("pr5i_capacitor_cell", "补偿电容单元", "Compensation Capacitor", (86, 140, 198)),
    ("pr5i_fuel_diesel", "柴油", "Diesel Fuel", (108, 104, 88)),
    ("pr5i_blueprint", "工程蓝图", "Engineering Blueprint", (78, 128, 194)),
]
assert len(ITEMS) == 20

# 通用材料键
S = "starcoretech:t301a_steel_ingot"
A = "starcoretech:t301a_alloy_plate"
I = "minecraft:iron_ingot"
C = "minecraft:copper_ingot"
R = "minecraft:redstone"
G = "minecraft:glass"
P = "starcoretech:b4c_casing_panel"
M = "starcoretech:m113a_motor"
Q = "minecraft:quartz"
K = "starcoretech:p58z_coil"
H = "starcoretech:f220b_heat_core"
T = "starcoretech:greenstone_ingot"
O = "minecraft:gold_ingot"
D = "minecraft:diamond"
N = "minecraft:iron_bars"
W = "minecraft:stone"
B = "minecraft:iron_block"
L = "minecraft:bucket"

# 100 条配方：60 方块 + 20 物品 + 20 跨模块加工
RECIPES = {}
_stds = [
    (["SSS", "SAS", "SSS"], {"S": S, "A": A}),
    (["SIS", "IMI", "SIS"], {"S": S, "I": I, "M": M}),
    (["PAP", "AHA", "PAP"], {"P": P, "A": A, "H": H}),
    (["SRS", "RKR", "SRS"], {"S": S, "R": R, "K": K}),
    (["AAA", "AKA", "AAA"], {"A": A, "K": K}),
    (["SGS", "GQG", "SGS"], {"S": S, "G": G, "Q": Q}),
    (["CCC", "CIC", "CCC"], {"C": C, "I": I}),
    (["SNS", "NAN", "SNS"], {"S": S, "N": N, "A": A}),
    (["PTP", "TGT", "PTP"], {"P": P, "T": T, "G": G}),
    (["SDS", "DAD", "SDS"], {"S": S, "D": D, "A": A}),
]
for i, (bid, *_rest) in enumerate(BLOCKS):
    pat, keys = _stds[i % len(_stds)]
    # 让同类配方稍作差异化，避免全部同形
    if i % 3 == 1:
        pat = [row[::-1] for row in pat]
    RECIPES[bid] = (pat, keys, 1)

_item_pats = [
    ([" G ", "GQG", " G "], {"G": G, "Q": Q}),
    ([" S ", "SQS", " S "], {"S": S, "Q": Q}),
    ([" C ", "CQC", " C "], {"C": C, "Q": Q}),
    ([" P ", "PRP", " P "], {"P": P, "R": R}),
    ([" T ", "TGT", " T "], {"T": T, "G": G}),
    ([" W ", "WCW", " W "], {"W": W, "C": C}),
    ([" A ", "APA", " A "], {"A": A, "P": P}),
    ([" K ", "KRK", " K "], {"K": K, "R": R}),
    ([" O ", "OGO", " O "], {"O": O, "G": G}),
    ([" L ", "LWL", " L "], {"L": L, "W": W}),
]
for i, (iid, *_rest) in enumerate(ITEMS):
    pat, keys = _item_pats[i % len(_item_pats)]
    RECIPES[iid] = (pat, keys, 2)

# 跨模块加工链 20 条（把 Pr4 矿石/材料与 Pr5 化工品连接，喜欢的人可继续深入）
_CHAIN = [
    ("minecraft:white_dye", "pr5i_salt_slurry", [" B ", "BLB", " B "], {"B": B, "L": L}),
    ("minecraft:sugar", "pr5i_ethanol", [" G ", "GCG", " G "], {"G": G, "C": C}),
    ("minecraft:clay_ball", "pr5i_alumina", [" W ", "WSW", " W "], {"W": W, "S": S}),
    ("minecraft:glass", "pr5i_soda_ash", [" W ", "WCW", " W "], {"W": W, "C": C}),
    ("minecraft:gunpowder", "pr5i_acid", [" R ", "RGR", " R "], {"R": R, "G": G}),
    ("starcoretech:pr4_raw_lithium", "pr5i_lithium_salt", [" T ", "TGT", " T "], {"T": T, "G": G}),
    ("starcoretech:pr4_raw_bauxite", "pr5i_alumina", [" A ", "AHA", " A "], {"A": A, "H": H}),
    ("starcoretech:pr4_raw_rare_earth", "pr5i_catalyst", [" O ", "OKO", " O "], {"O": O, "K": K}),
    ("starcoretech:pr4_raw_rocksalt", "pr5i_salt_slurry", [" B ", "BLB", " B "], {"B": B, "L": L}),
    ("starcoretech:pr4_raw_phosphorite", "pr5i_acid", [" R ", "RGR", " R "], {"R": R, "G": G}),
    ("starcoretech:pr4_raw_potash", "pr5i_ammonia", [" C ", "CRC", " C "], {"C": C, "R": R}),
    ("starcoretech:pr4_raw_quartz", "pr5i_silicon_steel", [" S ", "SQS", " S "], {"S": S, "Q": Q}),
    ("starcoretech:b4c_casing_panel", "pr5i_europallet", [" P ", "PIP", " P "], {"P": P, "I": I}),
    ("minecraft:coal", "pr5i_fuel_diesel", [" W ", "WCW", " W "], {"W": W, "C": C}),
    ("minecraft:paper", "pr5i_shipping_label", [" P ", "PRP", " P "], {"P": P, "R": R}),
    ("minecraft:stick", "pr5i_europallet", [" P ", "PIP", " P "], {"P": P, "I": I}),
    ("minecraft:redstone", "pr5i_agv_battery", [" R ", "RTR", " R "], {"R": R, "T": T}),
    ("minecraft:copper_ingot", "pr5i_copper_busbar", [" C ", "CIC", " C "], {"C": C, "I": I}),
    ("minecraft:iron_ingot", "pr5i_silicon_steel", [" S ", "SQS", " S "], {"S": S, "Q": Q}),
    ("minecraft:gold_ingot", "pr5i_capacitor_cell", [" K ", "KOK", " K "], {"K": K, "O": O}),
]
for idx, (src_id, dst_id, pat, keys) in enumerate(_CHAIN):
    RECIPES[f"pr5x_chain_{idx:02d}"] = (pat, keys, 2, src_id, dst_id)

# 8 语言：中文与英文精翻，其余 6 语言用英/中术语词典做本地化
LANGS = ("zh_cn", "en_us", "de_de", "es_es", "fr_fr", "ru_ru", "ko_kr", "ja_jp")

DICT = {
    "de_de": {"Reactor": "Reaktor", "Column": "Kolonne", "Tower": "Turm", "Pump": "Pumpe",
              "Compressor": "Kompressor", "Tank": "Tank", "Exchanger": "Wärmetauscher",
              "Rack": "Regal", "Crane": "Kran", "Sorter": "Sortierer", "Transformer": "Transformator",
              "Generator": "Generator", "Meter": "Zähler", "Boiler": "Kessel", "Turbine": "Turbine",
              "Pallet": "Palette", "Station": "Station", "Gate": "Tor", "Label": "Etikett",
              "Battery": "Batterie", "Busbar": "Sammelschiene", "Steel": "Stahl"},
    "es_es": {"Reactor": "Reactor", "Column": "Columna", "Tower": "Torre", "Pump": "Bomba",
              "Compressor": "Compresor", "Tank": "Tanque", "Exchanger": "Intercambiador",
              "Rack": "Estantería", "Crane": "Grúa", "Sorter": "Clasificador", "Transformer": "Transformador",
              "Generator": "Generador", "Meter": "Medidor", "Boiler": "Caldera", "Turbine": "Turbina",
              "Pallet": "Palé", "Station": "Estación", "Gate": "Puerta", "Label": "Etiqueta",
              "Battery": "Batería", "Busbar": "Barra colectora", "Steel": "Acero"},
    "fr_fr": {"Reactor": "Réacteur", "Column": "Colonne", "Tower": "Tour", "Pump": "Pompe",
              "Compressor": "Compresseur", "Tank": "Réservoir", "Exchanger": "Échangeur",
              "Rack": "Rayonnage", "Crane": "Grue", "Sorter": "Trieur", "Transformer": "Transformateur",
              "Generator": "Générateur", "Meter": "Compteur", "Boiler": "Chaudière", "Turbine": "Turbine",
              "Pallet": "Palette", "Station": "Station", "Gate": "Portique", "Label": "Étiquette",
              "Battery": "Batterie", "Busbar": "Jeu de barres", "Steel": "Acier"},
    "ru_ru": {"Reactor": "Реактор", "Column": "Колонна", "Tower": "Башня", "Pump": "Насос",
              "Compressor": "Компрессор", "Tank": "Резервуар", "Exchanger": "Теплообменник",
              "Rack": "Стеллаж", "Crane": "Кран", "Sorter": "Сортировщик", "Transformer": "Трансформатор",
              "Generator": "Генератор", "Meter": "Счётчик", "Boiler": "Котёл", "Turbine": "Турбина",
              "Pallet": "Паллета", "Station": "Станция", "Gate": "Ворота", "Label": "Этикетка",
              "Battery": "Аккумулятор", "Busbar": "Шина", "Steel": "Сталь"},
    "ko_kr": {"Reactor": "반응기", "Column": "컬럼", "Tower": "탑", "Pump": "펌프",
              "Compressor": "압축기", "Tank": "탱크", "Exchanger": "열교환기",
              "Rack": "랙", "Crane": "크레인", "Sorter": "분류기", "Transformer": "변압기",
              "Generator": "발전기", "Meter": "미터", "Boiler": "보일러", "Turbine": "터빈",
              "Pallet": "팔레트", "Station": "스테이션", "Gate": "게이트", "Label": "라벨",
              "Battery": "배터리", "Busbar": "모선", "Steel": "강철"},
    "ja_jp": {"Reactor": "反応釜", "Column": "蒸留塔", "Tower": "塔", "Pump": "ポンプ",
              "Compressor": "圧縮機", "Tank": "タンク", "Exchanger": "熱交換器",
              "Rack": "ラック", "Crane": "クレーン", "Sorter": "選別機", "Transformer": "変圧器",
              "Generator": "発電機", "Meter": "計器", "Boiler": "ボイラー", "Turbine": "タービン",
              "Pallet": "パレット", "Station": "ステーション", "Gate": "ゲート", "Label": "ラベル",
              "Battery": "バッテリー", "Busbar": "母線", "Steel": "鋼"},
}


def localize(en, lang):
    if lang in ("zh_cn", "en_us"):
        return en
    out = en
    for k, v in DICT.get(lang, {}).items():
        out = out.replace(k, v)
    return out


def write_block(id_, color, motif=None):
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        im = art.draw_face(key, variant, color, motif)
        hd.detail(im, key).save(ASSETS / "textures/block" / (key + ".png"))
    model = {
        "parent": "minecraft:block/cube",
        "textures": {
            "down": MOD + "block/" + id_ + "_bottom",
            "up": MOD + "block/" + id_ + "_top",
            "north": MOD + "block/" + id_ + "_side",
            "south": MOD + "block/" + id_,
            "west": MOD + "block/" + id_ + "_side",
            "east": MOD + "block/" + id_ + "_side",
        }
    }
    (ASSETS / "models/block" / (id_ + ".json")).write_text(json.dumps(model, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "blockstates" / (id_ + ".json")).write_text(
        json.dumps({"variants": {"": {"model": MOD + "block/" + id_}}}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": MOD + "block/" + id_}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    loot = {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": MOD + id_}]}]
    }
    lp = DATA / "loot_tables/blocks" / (id_ + ".json")
    lp.parent.mkdir(parents=True, exist_ok=True)
    lp.write_text(json.dumps(loot, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def write_item(id_, color):
    im = art.draw_item(id_, color)
    hd.detail(im, id_).save(ASSETS / "textures/item" / (id_ + ".png"))
    (ASSETS / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": MOD + "item/" + id_}},
                   ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    for bid, _zh, _en, color in BLOCKS:
        motif = art.classify(bid)
        if "rack" in bid or "pallet" in bid or "tote" in bid or "container" in bid:
            motif = "factory"
        if "transformer" in bid or "switchgear" in bid or "breaker" in bid or "meter" in bid or "busbar" in bid:
            motif = "electric"
        if "reactor" in bid or "distillation" in bid or "fractionator" in bid or "absorber" in bid or "stripper" in bid:
            motif = "pipe"
        write_block(bid, color, motif)
    for iid, _zh, _en, color in ITEMS:
        write_item(iid, color)

    rec_dir = DATA / "recipes"
    rec_dir.mkdir(parents=True, exist_ok=True)
    for rid, rec in RECIPES.items():
        pat, keys, count = rec[0], rec[1], rec[2]
        used = set("".join(pat)) - {" "}
        if used != set(keys.keys()):
            print("SYMBOL ISSUE", rid, "missing", used - set(keys.keys()), "unused", set(keys.keys()) - used)
            continue
        if len(rid) > 12 and rid.startswith("pr5x_chain_"):
            # 加工链配方：直接由指定原料合成目标物品，保证零门槛可用
            src_id, dst_id = rec[3], rec[4]
            recipe = {
                "type": "minecraft:crafting_shapeless",
                "ingredients": [{"item": src_id}],
                "result": {"item": MOD + dst_id, "count": 2},
            }
        else:
            recipe = {
                "type": "minecraft:crafting_shaped",
                "pattern": pat,
                "key": {k: {"item": v} for k, v in keys.items()},
                "result": {"item": MOD + rid, "count": count},
            }
        (rec_dir / (rid + ".json")).write_text(json.dumps(recipe, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    all_entries = [(b[0], b[1], b[2]) for b in BLOCKS] + [(i[0], i[1], i[2]) for i in ITEMS]
    for lang in LANGS:
        lp = ASSETS / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        for bid, zh, en in all_entries:
            name = zh if lang == "zh_cn" else localize(en, lang)
            d["block.starcoretech." + bid] = name
            d["item.starcoretech." + bid] = name
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes,", len(LANGS), "languages")


if __name__ == "__main__":
    main()
