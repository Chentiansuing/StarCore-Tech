#!/usr/bin/env python3
"""Resources for 1.3 Alpha 4: 12 blocks + 10 items + 22 recipes + 8 langs + entity texture."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("a4s_launch_pad", "发射台", "Launch Pad", 0),
    ("a4s_propellant_tank", "推进剂储罐", "Propellant Tank", 1),
    ("a4s_cryo_cooler", "低温制冷机", "Cryogenic Cooler", 2),
    ("a4s_rocket_assembler", "火箭总装架", "Rocket Assembly Gantry", 3),
    ("a4s_telemetry_dish", "地面测控天线", "Telemetry Dish", 4),
    ("a4s_mission_console", "任务控制台", "Mission Console", 5),
    ("a4s_solar_array", "太阳能阵列", "Solar Array", 6),
    ("a4s_orbit_relay", "轨道中继器", "Orbital Relay", 7),
    ("a4s_earth_observer", "对地遥感仪", "Earth Observer", 8),
    ("a4s_microgravity_lab", "微重力实验舱", "Microgravity Lab", 9),
    ("a4s_orbit_tether", "轨道升降机锚站", "Orbital Tether Anchor", 10),
    ("a4s_satellite_tracker", "卫星追踪屏", "Satellite Tracker", 11),
]

ITEMS = [
    ("a4s_rp1_canister", "RP-1 煤油燃料罐", "RP-1 Fuel Canister", 20),
    ("a4s_lox_canister", "液氧罐", "LOX Canister", 21),
    ("a4s_lh2_canister", "液氢罐", "LH2 Canister", 22),
    ("a4s_nozzle", "拉瓦尔喷管", "De Laval Nozzle", 23),
    ("a4s_turbopump", "涡轮泵", "Turbopump", 24),
    ("a4s_guidance_core", "制导计算机", "Guidance Computer", 25),
    ("a4s_heat_shield", "防热大底", "Heat Shield", 26),
    ("a4s_solar_panel", "砷化镓太阳翼", "GaAs Solar Panel", 27),
    ("a4s_rocket_key", "火箭发射密钥", "Rocket Launch Key", 28),
    ("a4s_satellite_key", "卫星发射密钥", "Satellite Launch Key", 29),
]

P = "starcoretech:"
M = "minecraft:"

RECIPES = {
    "a4s_launch_pad": (["STS", "CBC", "STS"], {"S": P + "t301a_steel_ingot", "T": P + "a3i_aviation_alloy", "C": P + "a2f_chip", "B": P + "a2f_bus_module"}, 1),
    "a4s_propellant_tank": (["SSS", "TCT", "SSS"], {"S": P + "t301a_steel_ingot", "T": P + "t301a_alloy_plate", "C": P + "f220b_seal"}, 1),
    "a4s_cryo_cooler": ([" I ", "CHC", " I "], {"I": P + "f220b_heat_core", "C": P + "p58z_coil", "H": P + "f220b_cooler"}, 1),
    "a4s_rocket_assembler": (["A A", "CSC", "A A"], {"A": P + "a3i_aviation_alloy", "C": P + "a2f_chip", "S": P + "t301a_steel_ingot"}, 1),
    "a4s_telemetry_dish": ([" G ", "GCG", " S "], {"G": M + "gold_ingot", "C": P + "a2f_chip", "S": P + "t301a_steel_ingot"}, 1),
    "a4s_mission_console": ([" G ", "TCT", " S "], {"G": M + "glass", "T": P + "pa1x_transistor", "C": P + "a2f_chip", "S": P + "t301a_steel_ingot"}, 1),
    "a4s_solar_array": (["BBB", "TTT", "BBB"], {"B": P + "a4s_solar_panel", "T": P + "t301a_alloy_plate"}, 1),
    "a4s_orbit_relay": ([" R ", "RCR", " R "], {"R": M + "redstone", "C": P + "a2f_bus_module"}, 1),
    "a4s_earth_observer": ([" G ", "GCG", " G "], {"G": P + "f220b_gauge_glass", "C": P + "a3i_nav_module"}, 1),
    "a4s_microgravity_lab": ([" G ", "CGC", " G "], {"G": M + "glass", "C": P + "a3i_fusion_cell"}, 1),
    "a4s_orbit_tether": (["S S", "CBC", "S S"], {"S": P + "t301a_steel_ingot", "C": P + "a3i_aviation_alloy", "B": P + "a2f_bus_module"}, 1),
    "a4s_satellite_tracker": ([" G ", "TRT", " G "], {"G": M + "glass", "T": P + "pa1x_transistor", "R": M + "redstone"}, 1),
    "a4s_rp1_canister": ([" S ", "SCS", " S "], {"S": P + "t301a_steel_ingot", "C": P + "f220b_seal"}, 4),
    "a4s_lox_canister": ([" S ", "SCS", " S "], {"S": P + "t301a_alloy_plate", "C": P + "f220b_seal"}, 4),
    "a4s_lh2_canister": ([" A ", "ACA", " A "], {"A": P + "a3i_aviation_alloy", "C": P + "f220b_seal"}, 4),
    "a4s_nozzle": (["S S", "S S", " S "], {"S": P + "t301a_steel_ingot"}, 2),
    "a4s_turbopump": ([" I ", "IMI", " I "], {"I": M + "iron_ingot", "M": P + "m113a_motor"}, 2),
    "a4s_guidance_core": ([" T ", "BCB", " T "], {"T": P + "pa1x_transistor", "B": P + "a2f_bus_module", "C": P + "a3i_nav_module"}, 1),
    "a4s_heat_shield": (["AAA", "CAC", "AAA"], {"A": P + "a3i_aviation_alloy", "C": M + "coal"}, 2),
    "a4s_solar_panel": (["GGG", "BTB", "GGG"], {"G": M + "glass", "B": P + "a3i_aviation_alloy", "T": P + "pa1x_transistor"}, 2),
    "a4s_rocket_key": ([" D ", "CGC", " D "], {"D": M + "diamond", "C": P + "a2f_chip", "G": M + "gold_ingot"}, 1),
    "a4s_satellite_key": ([" G ", "CDC", " G "], {"G": M + "gold_ingot", "C": P + "a2f_chip", "D": M + "diamond"}, 1),
}

LANGS = {
    "zh_cn": ["发射台", "推进剂储罐", "低温制冷机", "火箭总装架", "地面测控天线", "任务控制台",
              "太阳能阵列", "轨道中继器", "对地遥感仪", "微重力实验舱", "轨道升降机锚站", "卫星追踪屏",
              "RP-1 煤油燃料罐", "液氧罐", "液氢罐", "拉瓦尔喷管", "涡轮泵", "制导计算机",
              "防热大底", "砷化镓太阳翼", "火箭发射密钥", "卫星发射密钥"],
    "en_us": ["Launch Pad", "Propellant Tank", "Cryogenic Cooler", "Rocket Assembly Gantry",
              "Telemetry Dish", "Mission Console", "Solar Array", "Orbital Relay", "Earth Observer",
              "Microgravity Lab", "Orbital Tether Anchor", "Satellite Tracker", "RP-1 Fuel Canister",
              "LOX Canister", "LH2 Canister", "De Laval Nozzle", "Turbopump", "Guidance Computer",
              "Heat Shield", "GaAs Solar Panel", "Rocket Launch Key", "Satellite Launch Key"],
    "ja_jp": ["発射台", "推進剤タンク", "極低温冷却機", "ロケット組立架", "地上テレメトリアンテナ",
              "ミッションコンソール", "太陽電池アレイ", "軌道リレー", "対地観測装置", "微小重力実験室",
              "軌道エレベーター係留所", "衛星追跡画面", "RP-1 燃料缶", "液体酸素缶", "液体水素缶",
              "ラバールノズル", "ターボポンプ", "誘導計算機", "耐熱シールド", "GaAs 太陽翼",
              "ロケット発射キー", "衛星発射キー"],
    "ko_kr": ["발사대", "추진제 탱크", "극저온 냉각기", "로켓 조립대", "지상 텔레메트리 안테나",
              "임무 콘솔", "태양 전지 어레이", "궤도 중계기", "대지 관측기", "미세중력 실험실",
              "궤도 엘리베이터 정박소", "위성 추적 화면", "RP-1 연료 캔", "액체 산소 캔", "액체 수소 캔",
              "라발 노즐", "터보펌프", "유도 컴퓨터", "내열 실드", "GaAs 태양 날개",
              "로켓 발사 키", "위성 발사 키"],
    "fr_fr": ["Pad de lancement", "Réservoir de propergol", "Refroidisseur cryogénique",
              "Portique d'assemblage", "Antenne de télémétrie", "Console de mission", "Panneau solaire",
              "Relais orbital", "Observateur terrestre", "Laboratoire de microgravité",
              "Ancre d'ascenseur orbital", "Écran de suivi satellite", "Bidon RP-1", "Bidon LOX",
              "Bidon LH2", "Tuyère de Laval", "Turbopompe", "Ordinateur de guidage", "Bouclier thermique",
              "Voile solaire GaAs", "Clé de lancement de fusée", "Clé de lancement de satellite"],
    "de_de": ["Startrampe", "Treibstofftank", "Kryokühler", "Raketenmontagegestell",
              "Telemetrie-Antenne", "Missionskonsole", "Solararray", "Orbital-Relais", "Erdbeobachter",
              "Mikrogravitationslabor", "Orbitaler Seilbahnanker", "Satelliten-Tracker",
              "RP-1-Treibstoffkanister", "LOX-Kanister", "LH2-Kanister", "Laval-Düse", "Turbopumpe",
              "Leitcomputer", "Hitzeschild", "GaAs-Solarflügel", "Raketenstartschlüssel",
              "Satellitenstartschlüssel"],
    "ru_ru": ["Стартовая площадка", "Бак с топливом", "Криоохладитель", "Сборочный стан ракет",
              "Антенна телеметрии", "Пульт миссии", "Солнечная панель", "Орбитальный ретранслятор",
              "Спутник наблюдения", "Микрогравитационная лаборатория", "Якорь орбитального лифта",
              "Трекер спутников", "Канистра RP-1", "Канистра LOX", "Канистра LH2", "Сопло Лаваля",
              "Турбонасос", "Навигационный компьютер", "Тепловой экран", "Солнечное крыло GaAs",
              "Ключ запуска ракеты", "Ключ запуска спутника"],
    "es_es": ["Plataforma de lanzamiento", "Tanque de propulsante", "Refrigerador criogénico",
              "Pórtico de ensamblaje", "Antena de telemetría", "Consola de misión", "Panel solar",
              "Relé orbital", "Observador terrestre", "Laboratorio de microgravedad",
              "Ancla del ascensor orbital", "Rastreador de satélites", "Bote de RP-1", "Bote de LOX",
              "Bote de LH2", "Tobera de Laval", "Turbobomba", "Ordenador de guiado", "Escudo térmico",
              "Ala solar GaAs", "Clave de lanzamiento de cohete", "Clave de lanzamiento de satélite"],
}


def draw_block(kind):
    im = Image.new("RGBA", (16, 16), (62, 68, 82, 255))
    d = ImageDraw.Draw(im)
    if kind == 0:  # 发射台
        d.rectangle([1, 1, 14, 14], fill=(48, 52, 60, 255), outline=(140, 148, 160, 255))
        d.line([1, 8, 14, 8], fill=(220, 110, 40, 255), width=2)
        d.line([8, 1, 8, 14], fill=(220, 110, 40, 255), width=2)
        d.rectangle([6, 6, 9, 9], fill=(90, 190, 240, 255))
    elif kind == 1:  # 推进剂储罐
        d.rounded_rectangle([3, 1, 12, 14], radius=3, fill=(225, 230, 238, 255), outline=(90, 100, 115, 255))
        d.line([3, 6, 12, 6], fill=(80, 170, 230, 255), width=2)
        d.line([3, 10, 12, 10], fill=(230, 130, 60, 255), width=2)
    elif kind == 2:  # 低温制冷机
        d.rectangle([2, 2, 13, 13], fill=(70, 120, 175, 255), outline=(190, 225, 250, 255))
        for i in range(2, 14, 3):
            d.line([i, 3, i, 12], fill=(205, 240, 255, 255))
    elif kind == 3:  # 火箭总装架
        d.rectangle([1, 2, 14, 4], fill=(165, 170, 180, 255))
        d.rectangle([1, 12, 14, 14], fill=(165, 170, 180, 255))
        d.rectangle([2, 4, 4, 12], fill=(165, 170, 180, 255))
        d.rectangle([11, 4, 13, 12], fill=(165, 170, 180, 255))
        d.polygon([(7, 4), (9, 8), (7, 12), (5, 8)], fill=(235, 140, 50, 255))
    elif kind == 4:  # 测控天线
        d.polygon([(2, 13), (14, 13), (9, 4), (7, 4)], fill=(215, 185, 75, 255))
        d.ellipse([6, 2, 10, 6], outline=(120, 220, 250, 255), width=1)
        d.line([8, 4, 8, 1], fill=(120, 220, 250, 255))
    elif kind == 5:  # 任务控制台
        d.rectangle([2, 3, 13, 12], fill=(55, 62, 74, 255), outline=(190, 160, 70, 255))
        d.rectangle([4, 5, 11, 9], fill=(80, 200, 230, 255))
        d.point((6, 7), fill=(255, 255, 255, 255))
        d.point((9, 7), fill=(255, 255, 255, 255))
    elif kind == 6:  # 太阳能阵列
        d.rectangle([0, 3, 15, 12], fill=(20, 55, 130, 255), outline=(180, 190, 205, 255))
        for i in range(0, 16, 4):
            d.line([i, 3, i, 12], fill=(120, 170, 235, 255))
        d.line([0, 7, 15, 7], fill=(120, 170, 235, 255))
    elif kind in (7, 8, 9):  # 轨道载荷
        col = {7: (165, 95, 215, 255), 8: (100, 200, 110, 255), 9: (205, 90, 175, 255)}[kind]
        d.rectangle([4, 4, 11, 11], fill=col, outline=(235, 205, 90, 255))
        d.rectangle([1, 6, 4, 9], fill=(25, 65, 145, 255))
        d.rectangle([11, 6, 14, 9], fill=(25, 65, 145, 255))
    elif kind == 10:  # 轨道升降机锚站
        d.rectangle([2, 1, 13, 14], fill=(80, 85, 95, 255), outline=(190, 195, 205, 255))
        d.line([8, 1, 8, 14], fill=(230, 190, 70, 255), width=2)
        d.line([2, 8, 13, 8], fill=(230, 190, 70, 255))
    else:  # 卫星追踪屏
        d.rectangle([1, 2, 14, 13], fill=(45, 55, 68, 255), outline=(125, 200, 230, 255))
        d.ellipse([4, 4, 11, 11], outline=(110, 225, 250, 255))
        d.line([8, 3, 8, 12], fill=(110, 225, 250, 255))
        d.line([3, 8, 12, 8], fill=(110, 225, 250, 255))
    return im


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind in (20, 21, 22):  # 推进剂罐
        col = {20: (195, 130, 55, 255), 21: (110, 195, 240, 255), 22: (225, 235, 250, 255)}[kind]
        d.rounded_rectangle([4, 2, 11, 14], radius=2, fill=col, outline=(60, 68, 80, 255))
        d.rectangle([6, 1, 9, 2], fill=(150, 155, 165, 255))
        d.line([4, 8, 11, 8], fill=(245, 245, 245, 255))
    elif kind == 23:  # 拉瓦尔喷管
        d.polygon([(5, 2), (10, 2), (9, 8), (13, 14), (2, 14), (6, 8)], fill=(175, 180, 190, 255))
        d.line([8, 3, 8, 13], fill=(240, 140, 50, 255))
    elif kind == 24:  # 涡轮泵
        d.ellipse([3, 3, 12, 12], fill=(150, 155, 165, 255), outline=(70, 75, 85, 255))
        for a in range(0, 360, 60):
            import math
            x = 8 + 4 * math.cos(math.radians(a))
            y = 8 + 4 * math.sin(math.radians(a))
            d.line([8, 8, x, y], fill=(230, 140, 50, 255), width=2)
    elif kind == 25:  # 制导计算机
        d.rectangle([3, 2, 12, 13], fill=(40, 48, 60, 255), outline=(120, 210, 240, 255))
        d.rectangle([5, 4, 10, 8], fill=(90, 200, 235, 255))
        d.point((7, 10), fill=(120, 245, 140, 255))
        d.point((9, 10), fill=(245, 190, 80, 255))
    elif kind == 26:  # 防热大底
        d.polygon([(2, 4), (13, 4), (11, 12), (4, 12)], fill=(65, 58, 55, 255), outline=(235, 130, 55, 255))
        d.arc([3, 5, 12, 12], 0, 180, fill=(255, 175, 70, 255), width=2)
    elif kind == 27:  # 太阳翼
        d.rectangle([1, 4, 14, 11], fill=(25, 60, 145, 255), outline=(200, 205, 215, 255))
        for i in range(1, 15, 3):
            d.line([i, 4, i, 11], fill=(130, 180, 240, 255))
    elif kind in (28, 29):  # 发射密钥
        d.ellipse([2, 5, 8, 11], outline=(240, 200, 80, 255), width=2)
        d.line([8, 8, 14, 8], fill=(240, 200, 80, 255))
        d.polygon([(11, 8), (14, 6), (14, 10)], fill=(240, 200, 80, 255))
        if kind == 29:
            d.point((5, 8), fill=(120, 220, 255, 255))
    return im


def write_json(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def main():
    for sub in ("blockstates", "models/block", "models/item", "textures/block", "textures/item", "textures/entity"):
        os.makedirs(os.path.join(AST, sub), exist_ok=True)
    os.makedirs(DATA, exist_ok=True)
    for bid, zh, en, kind in BLOCKS:
        draw_block(kind).save(os.path.join(AST, f"textures/block/{bid}.png"))
        write_json(os.path.join(AST, f"blockstates/{bid}.json"), {"variants": {"": {"model": f"starcoretech:block/{bid}"}}})
        write_json(os.path.join(AST, f"models/block/{bid}.json"), {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"starcoretech:block/{bid}"},
        })
        write_json(os.path.join(AST, f"models/item/{bid}.json"), {"parent": f"starcoretech:block/{bid}"})
    for iid, zh, en, kind in ITEMS:
        draw_item(kind).save(os.path.join(AST, f"textures/item/{iid}.png"))
        write_json(os.path.join(AST, f"models/item/{iid}.json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"starcoretech:item/{iid}"},
        })
    Image.new("RGBA", (16, 16), (255, 255, 255, 255)).save(os.path.join(AST, "textures/entity/a4i_vehicle.png"))
    for rid, (pattern, key, count) in RECIPES.items():
        assert len(pattern) == 3 and all(len(r) == 3 for r in pattern), f"bad pattern {rid}"
        used = {ch for row in pattern for ch in row if ch != " "}
        assert used == set(key), f"key mismatch {rid}: {used} vs {set(key)}"
        write_json(os.path.join(DATA, f"{rid}.json"), {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": {k: {"item": v} for k, v in key.items()},
            "result": {"item": f"starcoretech:{rid}", "count": count},
        })
    block_ids = {b[0] for b in BLOCKS}
    ids = [b[0] for b in BLOCKS] + [i[0] for i in ITEMS]
    for lang, names in LANGS.items():
        assert len(names) == len(ids), f"{lang}: {len(names)} vs {len(ids)}"
        p = os.path.join(AST, f"lang/{lang}.json")
        d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
        for rid, name in zip(ids, names):
            d[f"block.starcoretech.{rid}" if rid in block_ids else f"item.starcoretech.{rid}"] = name
        d["entity.starcoretech.a4s_rocket"] = "液体火箭" if lang == "zh_cn" else "Rocket"
        d["entity.starcoretech.a4s_satellite"] = "轨道卫星" if lang == "zh_cn" else "Satellite"
        write_json(p, d)
    print(f"generated {len(BLOCKS)} blocks, {len(ITEMS)} items, {len(RECIPES)} recipes, {len(LANGS)} languages")


if __name__ == "__main__":
    main()
