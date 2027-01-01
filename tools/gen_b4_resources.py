#!/usr/bin/env python3
"""1.3 Beta 4 资源：22 方块（12 传动 + 10 机壳）+ 8 物品 + 20 配方 + 8 语言。"""
import json
import pathlib
from PIL import Image
import industrial_art as art

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
A = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
P = "starcoretech:"
M = "minecraft:"

BLOCKS = [
    ("b4t_drive_shaft", "主传动轴", "Drive Shaft", (142, 154, 170), "shaft"),
    ("b4t_gear_pair", "平行轴齿轮箱", "Parallel Gearbox", (182, 140, 72), "gear"),
    ("b4t_planetary_gear", "行星减速机", "Planetary Reducer", (158, 132, 88), "gear"),
    ("b4t_belt_drive", "V 带传动机", "V-Belt Drive", (76, 82, 94), "belt"),
    ("b4t_chain_drive", "滚子链传动机", "Roller Chain Drive", (118, 126, 138), "belt"),
    ("b4t_clutch", "摩擦离合器", "Friction Clutch", (196, 116, 64), "bearing"),
    ("b4t_coupling", "弹性联轴器", "Flexible Coupling", (152, 164, 178), "bearing"),
    ("b4t_flywheel", "飞轮储能机组", "Flywheel Energy Store", (96, 104, 118), "bearing"),
    ("b4t_bearing_block", "重载轴承座", "Heavy Bearing Block", (124, 138, 152), "bearing"),
    ("b4t_steam_turbine", "蒸汽轮机", "Steam Turbine", (194, 112, 68), "turbine"),
    ("b4t_dynamometer", "电力测功机", "Electric Dynamometer", (86, 152, 168), "turbine"),
    ("b4t_centrifugal_governor", "离心调速器", "Centrifugal Governor", (186, 86, 74), "turbine"),
    ("b4c_machine_casing", "钢制机械机壳", "Steel Machine Casing", (112, 124, 138), "casing"),
    ("b4c_transmission_casing", "传动机壳", "Transmission Casing", (146, 156, 168), "gear"),
    ("b4c_gear_casing", "齿轮机壳", "Gear Casing", (188, 146, 76), "gear"),
    ("b4c_brass_casing", "黄铜机壳", "Brass Casing", (198, 156, 78), "casing"),
    ("b4c_dark_steel_casing", "黑钢机壳", "Dark Steel Casing", (68, 74, 84), "casing"),
    ("b4c_glass_casing", "观察窗机壳", "Observation Casing", (98, 148, 168), "optic"),
    ("b4c_vent_casing", "通风栅机壳", "Ventilated Casing", (102, 112, 124), "casing"),
    ("b4c_hazard_casing", "警示条机壳", "Hazard Stripe Casing", (206, 160, 56), "casing"),
    ("b4c_frame_casing", "结构框架机壳", "Structural Frame Casing", (134, 142, 154), "casing"),
    ("b4c_riveted_plate", "铆钉钢板", "Riveted Steel Plate", (120, 128, 140), "casing"),
]

ITEMS = [
    ("b4t_steel_shaft", "精密钢轴", "Precision Steel Shaft", (168, 180, 196), "shaft"),
    ("b4t_helical_gear", "斜齿齿轮", "Helical Gear", (206, 158, 72), "gear"),
    ("b4t_v_belt", "V 型传动带", "V-Belt", (58, 62, 70), "belt"),
    ("b4t_roller_chain", "滚子链", "Roller Chain", (132, 140, 152), "belt"),
    ("b4t_friction_disc", "摩擦片", "Friction Disc", (190, 110, 62), "bearing"),
    ("b4t_ball_bearing", "深沟球轴承", "Deep Groove Ball Bearing", (176, 188, 200), "bearing"),
    ("b4t_torque_flange", "扭矩法兰", "Torque Flange", (146, 158, 172), "bearing"),
    ("b4c_casing_panel", "机壳面板", "Casing Panel", (128, 140, 152), "casing"),
]

STEEL = P + "t301a_steel_ingot"
ALLOY = P + "t301a_alloy_plate"
SEAL = P + "f220b_seal"
COOLER = P + "f220b_cooler"
TRANS = P + "pa1x_transistor"
CHIP = P + "a2f_chip"

RECIPES = {
    "b4t_steel_shaft": ([" S ", " S ", " S "], {"S": STEEL}, 2),
    "b4t_helical_gear": ([" S ", "SGS", " S "], {"S": STEEL, "G": M + "gold_ingot"}, 2),
    "b4t_v_belt": (["SSS", " S ", "SSS"], {"S": SEAL}, 2),
    "b4t_roller_chain": (["SGS", "S S", "SGS"], {"S": STEEL, "G": M + "gold_ingot"}, 2),
    "b4t_friction_disc": ([" C ", "CSC", " C "], {"C": M + "copper_ingot", "S": SEAL}, 2),
    "b4t_ball_bearing": (["SSS", "SGS", "SSS"], {"S": STEEL, "G": M + "iron_ingot"}, 3),
    "b4t_torque_flange": (["SAS", "AGA", "SAS"], {"S": STEEL, "A": ALLOY, "G": M + "gold_ingot"}, 2),
    "b4c_casing_panel": (["SSS", "SRS", "SSS"], {"S": STEEL, "R": M + "iron_nugget"}, 4),
    "b4t_drive_shaft": ([" B ", "SHS", " B "], {"B": P + "b4t_ball_bearing", "S": P + "b4t_steel_shaft",
                                                "H": P + "b4c_transmission_casing"}, 1),
    "b4t_gear_pair": ([" G ", "GCG", " G "], {"G": P + "b4t_helical_gear", "C": P + "b4c_gear_casing"}, 1),
    "b4t_planetary_gear": (["GGG", "GFG", "GGG"], {"G": P + "b4t_helical_gear", "F": P + "b4t_torque_flange"}, 1),
    "b4t_belt_drive": ([" B ", "SPS", " B "], {"B": P + "b4t_ball_bearing", "S": P + "b4t_steel_shaft",
                                                "P": P + "b4t_v_belt"}, 1),
    "b4t_chain_drive": ([" C ", "SCS", " C "], {"C": P + "b4t_roller_chain", "S": P + "b4t_steel_shaft"}, 1),
    "b4t_clutch": ([" D ", "SGS", " D "], {"D": P + "b4t_friction_disc", "S": P + "b4t_steel_shaft",
                                            "G": P + "b4t_helical_gear"}, 1),
    "b4t_coupling": ([" F ", "SFS", " F "], {"F": P + "b4t_torque_flange", "S": P + "b4t_steel_shaft"}, 1),
    "b4t_flywheel": (["AAA", "ASA", "AAA"], {"A": ALLOY, "S": P + "b4t_steel_shaft"}, 1),
    "b4t_bearing_block": (["SSS", "SBS", "SSS"], {"S": STEEL, "B": P + "b4t_ball_bearing"}, 1),
    "b4t_steam_turbine": (["C C", "CSC", "AAA"], {"C": M + "copper_ingot", "S": P + "b4t_steel_shaft",
                                                   "A": ALLOY}, 1),
    "b4t_dynamometer": ([" T ", "CGC", "AAA"], {"T": TRANS, "C": M + "copper_ingot", "G": P + "b4t_helical_gear",
                                                 "A": ALLOY}, 1),
    "b4t_centrifugal_governor": ([" G ", "SGS", " A "], {"G": M + "gold_ingot", "S": P + "b4t_steel_shaft",
                                                          "A": ALLOY}, 1),
    "b4c_machine_casing": (["PPP", "P P", "PPP"], {"P": P + "b4c_casing_panel"}, 2),
    "b4c_transmission_casing": (["PFP", "P P", "PFP"], {"P": P + "b4c_casing_panel",
                                                         "F": P + "b4t_torque_flange"}, 2),
    "b4c_gear_casing": (["PGP", "P P", "PGP"], {"P": P + "b4c_casing_panel",
                                                 "G": P + "b4t_helical_gear"}, 2),
    "b4c_brass_casing": (["GGG", "G G", "GGG"], {"G": M + "gold_ingot"}, 2),
    "b4c_dark_steel_casing": (["DDD", "D D", "DDD"], {"D": P + "b4t_friction_disc"}, 2),
    "b4c_glass_casing": (["PgP", "P P", "PgP"], {"P": P + "b4c_casing_panel", "g": M + "glass"}, 2),
    "b4c_vent_casing": (["PVP", "P P", "PVP"], {"P": P + "b4c_casing_panel", "V": M + "iron_bars"}, 2),
    "b4c_hazard_casing": (["PYP", "P P", "PYP"], {"P": P + "b4c_casing_panel", "Y": M + "yellow_terracotta"}, 2),
    "b4c_frame_casing": (["PIP", "I I", "PIP"], {"P": P + "b4c_casing_panel", "I": M + "iron_ingot"}, 2),
    "b4c_riveted_plate": (["PIP", "IPI", "PIP"], {"P": P + "b4c_casing_panel", "I": M + "iron_nugget"}, 2),
}

LANGS = {
    "zh_cn": [b[1] for b in BLOCKS] + [i[1] for i in ITEMS],
    "en_us": [b[2] for b in BLOCKS] + [i[2] for i in ITEMS],
    "ja_jp": ["主駆動軸", "平行軸ギアボックス", "遊星減速機", "Vベルト駆動機", "ローラーチェーン駆動機",
              "摩擦クラッチ", "弾性カップリング", "フライホイール蓄能機", "重荷重軸受台", "蒸気タービン",
              "電力ダイナモメータ", "遠心調速機", "鋼製マシンケーシング", "伝動ケーシング", "ギアケーシング",
              "真鍮ケーシング", "黒鋼ケーシング", "観察窓ケーシング", "通風グリルケーシング", "警告縞ケーシング",
              "構造フレームケーシング", "リベット鋼板", "精密鋼軸", "はすば歯車", "Vベルト", "ローラーチェーン",
              "摩擦ディスク", "深溝玉軸受", "トルクフランジ", "ケーシングパネル"],
    "ko_kr": ["주 구동축", "평행축 기어박스", "유성 감속기", "V-벨트 구동기", "롤러 체인 구동기",
              "마찰 클러치", "탄성 커플링", "플라이휠 축에너지 장치", "중하중 베어링 블록", "증기 터빈",
              "전력 동력계", "원심 조속기", "강철 기계 케이싱", "전동 케이싱", "기어 케이싱",
              "황동 케이싱", "흑강 케이싱", "관찰창 케이싱", "통풍 그릴 케이싱", "경고 줄무늬 케이싱",
              "구조 프레임 케이싱", "리벳 강판", "정밀 강축", "헬리컬 기어", "V-벨트", "롤러 체인",
              "마찰 디스크", "Deep Groove 볼 베어링", "토크 플랜지", "케이싱 패널"],
    "de_de": ["Antriebswelle", "Parallelgetriebe", "Planetengetriebe", "Keilriemenantrieb", "Rollenkettenantrieb",
              "Reibungskupplung", "Elastische Kupplung", "Schwungradspeicher", "Schwerlastlagerblock", "Dampfturbine",
              "Elektrischer Dynamometer", "Fliehkraftregler", "Stahl-Maschinenverkleidung", "Getriebegehäuse",
              "Zahnradgehäuse", "Messinggehäuse", "Dunkelstahlgehäuse", "Sichtfenstergehäuse", "Lüftungsgehäuse",
              "Warnstreifen-Gehäuse", "Rahmengehäuse", "Genietete Stahlplatte", "Präzisionswelle",
              "Schrägstirnrad", "Keilriemen", "Rollenkette", "Reibscheibe", "Kugellager", "Drehmomentflansch",
              "Gehäusepaneel"],
    "fr_fr": ["Arbre de transmission", "Boîte à engrenages parallèles", "Réducteur planétaire", "Entraînement par courroie",
              "Entraînement par chaîne", "Embrayage à friction", "Accouplement élastique", "Volant d'inertie",
              "Palier lourd", "Turbine à vapeur", "Dynamomètre électrique", "Régulateur centrifuge",
              "Carter machine acier", "Carter de transmission", "Carter d'engrenage", "Carter laiton",
              "Carter acier noir", "Carter à hublot", "Carter ventilé", "Carter à bandes de sécurité",
              "Carter structurel", "Plaque d'acier rivetée", "Arbre en acier de précision", "Pignon hélicoïdal",
              "Courroie trapézoïdale", "Chaîne à rouleaux", "Disque de friction", "Roulement à billes",
              "Bride de couple", "Panneau de carter"],
    "es_es": ["Eje de transmisión", "Caja de engranajes paralelos", "Reductor planetario", "Transmisión por correa",
              "Transmisión por cadena", "Embrague de fricción", "Acoplamiento elástico", "Volante de inercia",
              "Soporte de rodamiento pesado", "Turbina de vapor", "Dinamómetro eléctrico", "Regulador centrífugo",
              "Carcasa de acero", "Carcasa de transmisión", "Carcasa de engranajes", "Carcasa de latón",
              "Carcasa de acero oscuro", "Carcasa con ventana", "Carcasa ventilada", "Carcasa con franjas de seguridad",
              "Carcasa estructural", "Placa de acero remachada", "Eje de acero de precisión", "Engranaje helicoidal",
              "Correa en V", "Cadena de rodillos", "Disco de fricción", "Rodamiento de bolas",
              "Brida de par", "Panel de carcasa"],
    "ru_ru": ["Приводной вал", "Параллельный редуктор", "Планетарный редуктор", "Клиноременная передача",
              "Роликоцепочная передача", "Фрикционная муфта", "Упругая муфта", "Маховичный накопитель",
              "Тяжёлый подшипниковый узел", "Паровая турбина", "Электрический динамометр", "Центробежный регулятор",
              "Стальной кожух", "Кожух трансмиссии", "Кожух шестерён", "Латунный кожух",
              "Кожух из тёмной стали", "Кожух с окном", "Вентилируемый кожух", "Кожух с предупредительной полосой",
              "Каркасный кожух", "Клёпаная стальная плита", "Прецизионный вал", "Косозубая шестерня",
              "Клиновой ремень", "Роликовая цепь", "Фрикционный диск", "Шариковый подшипник",
              "Фланец момента", "Панель кожуха"],
}


def write_block(id_, color, motif):
    c = color
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        art.draw_face(key, variant, c, motif).save(A / "textures/block" / (key + ".png"))
    model = {
        "parent": "minecraft:block/cube",
        "textures": {
            "down": P + "block/" + id_ + "_bottom",
            "up": P + "block/" + id_ + "_top",
            "north": P + "block/" + id_ + "_side",
            "south": P + "block/" + id_,
            "west": P + "block/" + id_ + "_side",
            "east": P + "block/" + id_ + "_side",
        }
    }
    (A / "models/block" / (id_ + ".json")).write_text(json.dumps(model, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (A / "blockstates" / (id_ + ".json")).write_text(
        json.dumps({"variants": {"": {"model": P + "block/" + id_}}}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (A / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": P + "block/" + id_}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def write_item(id_, color, motif):
    art.draw_item(id_, color, motif).save(A / "textures/item" / (id_ + ".png"))
    (A / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": P + "item/" + id_}},
                   ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    for id_, _, _, color, motif in BLOCKS:
        write_block(id_, color, motif)
    for id_, _, _, color, motif in ITEMS:
        write_item(id_, color, motif)
    for id_, (pattern, keys, count) in RECIPES.items():
        recipe = {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": {k: {"item": v} for k, v in keys.items()},
            "result": {"item": P + id_, "count": count},
        }
        (DATA / (id_ + ".json")).write_text(json.dumps(recipe, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    keys = [b[0] for b in BLOCKS] + [i[0] for i in ITEMS]
    for lang, names in LANGS.items():
        assert len(names) == len(keys), (lang, len(names), len(keys))
        lp = A / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        prefix_map = {"zh_cn": "block.starcoretech.", "en_us": "block.starcoretech."}
        for id_, name in zip(keys, names):
            kind = "item" if id_ in {i[0] for i in ITEMS} else "block"
            d[kind + ".starcoretech." + id_] = name
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes,", len(LANGS), "languages")


if __name__ == "__main__":
    main()
