#!/usr/bin/env python3
"""1.3 Prerelease 6 资源：32 方块 + 16 物品 + 48 配方 + 8 语言 + 掉落表。"""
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
    ("pr6_ore_screen", "矿石筛网", "Ore Screen", (126, 136, 148)),
    ("pr6_vib_screen", "高频振动筛", "High-Frequency Vibrating Screen", (142, 154, 166)),
    ("pr6_trommel", "滚筒筛", "Trommel Screen", (164, 132, 92)),
    ("pr6_driven_crushing_wheel", "传动粉碎轮", "Driven Crushing Wheel", (118, 128, 142)),
    ("pr6_brine_dissolver", "粗盐溶解槽", "Brine Dissolver", (210, 214, 216)),
    ("pr6_brine_saturator", "饱和盐水罐", "Saturated Brine Tank", (92, 172, 198)),
    ("pr6_brine_filter", "精密过滤器", "Precision Filter", (158, 168, 180)),
    ("pr6_brine_evaporator", "蒸发结晶器", "Evaporative Crystallizer", (196, 116, 72)),
    ("pr6_salt_centrifuge", "离心分离机", "Salt Centrifuge", (86, 144, 194)),
    ("pr6_salt_dryer", "细盐干燥机", "Salt Dryer", (220, 182, 72)),
    ("pr6_salt_grading", "细盐分级筛", "Salt Grading Screen", (158, 170, 182)),
    ("pr6_salt_silo", "细盐料仓", "Fine Salt Silo", (218, 222, 224)),
    ("pr6_chem_reactor", "化学合成反应釜", "Chemical Synthesis Reactor", (96, 178, 126)),
    ("pr6_titration_bench", "自动滴定台", "Automatic Titration Bench", (92, 172, 196)),
    ("pr6_ph_meter", "在线 pH 计", "Inline pH Meter", (120, 200, 118)),
    ("pr6_electrolyzer", "隔膜电解槽", "Diaphragm Electrolyzer", (84, 146, 198)),
    ("pr6_gas_generator", "气体发生器", "Gas Generator", (124, 136, 150)),
    ("pr6_gas_holder", "储气柜", "Gas Holder", (196, 92, 76)),
    ("pr6_crystallizer", "冷却结晶器", "Cooling Crystallizer", (96, 178, 204)),
    ("pr6_distiller", "精密蒸馏器", "Precision Distiller", (148, 160, 174)),
    ("pr6_periodic_table", "元素周期表展台", "Periodic Table Display", (78, 132, 192)),
    ("pr6_chem_analyzer", "质谱分析仪", "Mass Spectrometer", (90, 168, 194)),
    ("pr6_industrial_printer", "工业打印机", "Industrial Printer", (218, 220, 216)),
    ("pr6_report_archiver", "报表归档柜", "Report Archiver", (118, 130, 144)),
    ("pr6_mail_alert", "邮件警报器", "Mail Alert Beacon", (204, 88, 74)),
    ("pr6_ssaa_queue_terminal", "SSAA 队列终端", "SSAA Queue Terminal", (92, 172, 198)),
    ("pr6_ssaa_template_bench", "SSAA 模板工作站", "SSAA Template Workbench", (84, 138, 194)),
    ("pr6_bulk_report_machine", "批量报表机", "Bulk Report Machine", (98, 182, 124)),
    ("pr6_todo_board", "待办看板", "To-Do Board", (222, 184, 70)),
    ("pr6_label_press", "标签压制机", "Label Press", (206, 140, 76)),
    ("pr6_blueprint_plotter", "蓝图绘图仪", "Blueprint Plotter", (78, 128, 192)),
    ("pr6_chem_safety_shower", "化学安全喷淋", "Safety Shower", (104, 196, 120)),
]
assert len(BLOCKS) == 32

ITEMS = [
    ("pr6i_coarse_salt", "粗盐", "Coarse Salt", (224, 220, 208)),
    ("pr6i_brine", "饱和盐水", "Saturated Brine", (148, 202, 216)),
    ("pr6i_filtered_brine", "精滤盐水", "Filtered Brine", (172, 222, 232)),
    ("pr6i_fine_salt", "细盐", "Fine Salt", (238, 238, 234)),
    ("pr6i_refined_salt", "高纯精盐", "Refined Salt", (248, 248, 246)),
    ("pr6i_caustic_soda", "烧碱", "Caustic Soda", (118, 206, 178)),
    ("pr6i_hcl", "盐酸", "Hydrochloric Acid", (188, 216, 96)),
    ("pr6i_chlorine", "液氯", "Chlorine", (174, 220, 108)),
    ("pr6i_hydrogen", "氢气", "Hydrogen", (198, 224, 238)),
    ("pr6i_sodium", "金属钠", "Sodium Metal", (160, 178, 196)),
    ("pr6i_ore_concentrate", "筛分精矿", "Ore Concentrate", (146, 130, 106)),
    ("pr6i_ore_tailings", "筛分尾矿", "Ore Tailings", (112, 106, 98)),
    ("pr6i_element_card", "元素样品卡", "Element Sample Card", (86, 140, 198)),
    ("pr6i_printed_report", "打印报表", "Printed Report", (234, 232, 222)),
    ("pr6i_csv_disc", "CSV 数据盘", "CSV Data Disc", (108, 178, 206)),
    ("pr6i_reaction_kit", "化学试剂组", "Reaction Kit", (126, 198, 132)),
]
assert len(ITEMS) == 16

# 材料键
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
W = "minecraft:stone"
N = "minecraft:iron_bars"
B = "minecraft:iron_block"
L = "minecraft:bucket"
D = "minecraft:diamond"

RECIPES = {}
_stds = [
    (["SNS", "NAN", "SNS"], {"S": S, "N": N, "A": A}),
    (["SIS", "IMI", "SIS"], {"S": S, "I": I, "M": M}),
    (["PAP", "AHA", "PAP"], {"P": P, "A": A, "H": H}),
    (["SRS", "RKR", "SRS"], {"S": S, "R": R, "K": K}),
    (["AAA", "AKA", "AAA"], {"A": A, "K": K}),
    (["SGS", "GQG", "SGS"], {"S": S, "G": G, "Q": Q}),
    (["CCC", "CIC", "CCC"], {"C": C, "I": I}),
    (["PTP", "TGT", "PTP"], {"P": P, "T": T, "G": G}),
    (["SPS", "PRP", "SPS"], {"S": S, "P": P, "R": R}),
    (["SDS", "DAD", "SDS"], {"S": S, "D": D, "A": A}),
]
for i, (bid, *_rest) in enumerate(BLOCKS):
    pat, keys = _stds[i % len(_stds)]
    if i % 3 == 1:
        pat = [row[::-1] for row in pat]
    RECIPES[bid] = (pat, keys, 1)

_item_pats = [
    ([" G ", "GQG", " G "], {"G": G, "Q": Q}),
    ([" S ", "SQS", " S "], {"S": S, "Q": Q}),
    ([" P ", "PRP", " P "], {"P": P, "R": R}),
    ([" C ", "CQC", " C "], {"C": C, "Q": Q}),
    ([" T ", "TGT", " T "], {"T": T, "G": G}),
    ([" B ", "BLB", " B "], {"B": B, "L": L}),
    ([" A ", "APA", " A "], {"A": A, "P": P}),
    ([" O ", "OKO", " O "], {"O": O, "K": K}),
]
for i, (iid, *_rest) in enumerate(ITEMS):
    pat, keys = _item_pats[i % len(_item_pats)]
    RECIPES[iid] = (pat, keys, 2)

KEY_LABELS = {
    "zh_cn": ("元素周期表 (Y)", "待办清单 (T)"),
    "en_us": ("Periodic Table (Y)", "To-Do List (T)"),
    "de_de": ("Periodensystem (Y)", "Aufgabenliste (T)"),
    "es_es": ("Tabla Periódica (Y)", "Lista de Tareas (T)"),
    "fr_fr": ("Table Périodique (Y)", "Liste de Tâches (T)"),
    "ru_ru": ("Периодическая таблица (Y)", "Список задач (T)"),
    "ko_kr": ("주기율표 (Y)", "할 일 목록 (T)"),
    "ja_jp": ("元素周期表 (Y)", "やることリスト (T)"),
}

DICT = {
    "de_de": {"Screen": "Sieb", "Wheel": "Rad", "Brine": "Sole", "Salt": "Salz",
              "Reactor": "Reaktor", "Meter": "Messgerät", "Table": "Tabelle",
              "Printer": "Drucker", "Terminal": "Terminal", "Board": "Tafel",
              "Filter": "Filter", "Dryer": "Trockner", "Electrolyzer": "Elektrolyseur"},
    "es_es": {"Screen": "Tamiz", "Wheel": "Rueda", "Brine": "Salmuera", "Salt": "Sal",
              "Reactor": "Reactor", "Meter": "Medidor", "Table": "Tabla",
              "Printer": "Impresora", "Terminal": "Terminal", "Board": "Tablero",
              "Filter": "Filtro", "Dryer": "Secador", "Electrolyzer": "Electrolizador"},
    "fr_fr": {"Screen": "Crible", "Wheel": "Roue", "Brine": "Saumure", "Salt": "Sel",
              "Reactor": "Réacteur", "Meter": "Compteur", "Table": "Tableau",
              "Printer": "Imprimante", "Terminal": "Terminal", "Board": "Tableau",
              "Filter": "Filtre", "Dryer": "Séchoir", "Electrolyzer": "Électrolyseur"},
    "ru_ru": {"Screen": "Грохот", "Wheel": "Колесо", "Brine": "Рассол", "Salt": "Соль",
              "Reactor": "Реактор", "Meter": "Измеритель", "Table": "Таблица",
              "Printer": "Принтер", "Terminal": "Терминал", "Board": "Доска",
              "Filter": "Фильтр", "Dryer": "Сушилка", "Electrolyzer": "Электролизёр"},
    "ko_kr": {"Screen": "체", "Wheel": "휠", "Brine": "염수", "Salt": "소금",
              "Reactor": "반응기", "Meter": "미터", "Table": "표",
              "Printer": "프린터", "Terminal": "터미널", "Board": "보드",
              "Filter": "필터", "Dryer": "건조기", "Electrolyzer": "전해조"},
    "ja_jp": {"Screen": "ふるい", "Wheel": "ホイール", "Brine": "飽和食塩水", "Salt": "塩",
              "Reactor": "反応釜", "Meter": "計器", "Table": "表",
              "Printer": "プリンター", "Terminal": "端末", "Board": "ボード",
              "Filter": "フィルター", "Dryer": "乾燥機", "Electrolyzer": "電解槽"},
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
        hd.detail(art.draw_face(key, variant, color, motif), key).save(ASSETS / "textures/block" / (key + ".png"))
    (ASSETS / "models/block" / (id_ + ".json")).write_text(json.dumps({
        "parent": "minecraft:block/cube",
        "textures": {
            "down": MOD + "block/" + id_ + "_bottom",
            "up": MOD + "block/" + id_ + "_top",
            "north": MOD + "block/" + id_ + "_side",
            "south": MOD + "block/" + id_,
            "west": MOD + "block/" + id_ + "_side",
            "east": MOD + "block/" + id_ + "_side",
        }
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "blockstates" / (id_ + ".json")).write_text(
        json.dumps({"variants": {"": {"model": MOD + "block/" + id_}}}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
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
        motif = art.classify(bid)
        if "screen" in bid or "trommel" in bid:
            motif = "factory"
        if "printer" in bid or "plotter" in bid or "board" in bid or "terminal" in bid or "table" in bid:
            motif = "circuit"
        if "salt" in bid or "brine" in bid or "filter" in bid:
            motif = "pipe"
        write_block(bid, color, motif)
    for iid, _zh, _en, color in ITEMS:
        write_item(iid, color)

    rec_dir = DATA / "recipes"
    rec_dir.mkdir(parents=True, exist_ok=True)
    for rid, (pat, keys, count) in RECIPES.items():
        used = set("".join(pat)) - {" "}
        if used != set(keys.keys()):
            print("SYMBOL ISSUE", rid, "missing", used - set(keys.keys()), "unused", set(keys.keys()) - used)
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
            name = zh if lang == "zh_cn" else localize(en, lang)
            d["block.starcoretech." + bid] = name
            d["item.starcoretech." + bid] = name
        d["key.starcoretech.periodic"], d["key.starcoretech.todo"] = KEY_LABELS[lang]
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes, 8 languages")


if __name__ == "__main__":
    main()
