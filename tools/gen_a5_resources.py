#!/usr/bin/env python3
"""Resources for 1.3 Alpha 5: 12 blocks + 8 items + 20 recipes + 8 langs + entity name."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("a5d_fusion_reactor", "D-T 聚变托卡马克", "D-T Fusion Tokamak", 0),
    ("a5d_isotope_separator", "同位素分离塔", "Isotope Separator", 1),
    ("a5d_life_support", "闭环生命维持系统", "Closed Life Support", 2),
    ("a5d_deep_space_array", "深空通信阵列", "Deep Space Array", 3),
    ("a5d_elevator_anchor", "太空电梯锚塔", "Space Elevator Anchor", 4),
    ("a5d_orbital_shipyard", "轨道船坞", "Orbital Shipyard", 5),
    ("a5d_station_core", "空间站核心舱", "Station Core", 6),
    ("a5d_asteroid_dock", "小行星对接舱", "Asteroid Dock", 7),
    ("a5d_mission_console", "深空任务控制台", "Deep Space Mission Console", 8),
    ("a5d_probe_assembler", "探测器总装台", "Probe Assembly Bench", 9),
    ("a5d_fusion_coil", "超导磁约束线圈", "Superconducting Fusion Coil", 10),
    ("a5d_radiation_shield", "复合辐射屏蔽板", "Composite Radiation Shield", 11),
]

ITEMS = [
    ("a5d_deuterium_cell", "氘燃料棒", "Deuterium Cell", 20),
    ("a5d_tritium_cell", "氚燃料棒", "Tritium Cell", 21),
    ("a5d_helium3_cell", "氦-3 燃料棒", "Helium-3 Cell", 22),
    ("a5d_superconductor", "高温超导带材", "HTS Superconductor Tape", 23),
    ("a5d_ion_thruster", "栅极离子推进器", "Gridded Ion Thruster", 24),
    ("a5d_probe_key", "深空探测器密钥", "Deep Space Probe Key", 25),
    ("a5d_station_key", "轨道站部署密钥", "Orbital Station Key", 26),
    ("a5d_ore_capsule", "小行星矿石胶囊", "Asteroid Ore Capsule", 27),
]

P = "starcoretech:"
M = "minecraft:"

RECIPES = {
    "a5d_fusion_reactor": (["CSC", "TFT", "CSC"], {"C": P + "a5d_fusion_coil", "S": P + "t301a_steel_ingot", "T": P + "t301a_alloy_plate", "F": P + "a3i_fusion_cell"}, 1),
    "a5d_isotope_separator": ([" G ", "CHC", " S "], {"G": M + "glass", "C": P + "a5d_superconductor", "H": P + "f220b_heat_core", "S": P + "t301a_steel_ingot"}, 1),
    "a5d_life_support": ([" I ", "CGC", " I "], {"I": P + "f220b_cooler", "C": P + "f220b_seal", "G": P + "f220b_gauge_glass"}, 1),
    "a5d_deep_space_array": ([" G ", "GCG", " S "], {"G": M + "gold_ingot", "C": P + "a2f_chip", "S": P + "a5d_superconductor"}, 1),
    "a5d_elevator_anchor": (["S S", "CBC", "S S"], {"S": P + "t301a_steel_ingot", "C": P + "a5d_superconductor", "B": P + "a2f_bus_module"}, 1),
    "a5d_orbital_shipyard": (["A A", "CSC", "A A"], {"A": P + "a3i_aviation_alloy", "C": P + "a2f_chip", "S": P + "t301a_steel_ingot"}, 1),
    "a5d_station_core": ([" G ", "TCT", " S "], {"G": M + "glass", "T": P + "pa1x_transistor", "C": P + "a3i_fusion_cell", "S": P + "t301a_alloy_plate"}, 1),
    "a5d_asteroid_dock": (["S S", "CBC", "S S"], {"S": P + "t301a_alloy_plate", "C": P + "f220b_seal", "B": P + "a2f_bus_module"}, 1),
    "a5d_mission_console": ([" G ", "TCT", " S "], {"G": M + "glass", "T": P + "pa1x_transistor", "C": P + "a2f_chip", "S": P + "a3i_aviation_alloy"}, 1),
    "a5d_probe_assembler": (["A A", "CSC", "A A"], {"A": P + "a3i_aviation_alloy", "C": P + "a4s_guidance_core", "S": P + "a5d_superconductor"}, 1),
    "a5d_fusion_coil": (["CCC", "CIC", "CCC"], {"C": M + "copper_ingot", "I": P + "a3i_fusion_cell"}, 1),
    "a5d_radiation_shield": (["AAA", "SAS", "AAA"], {"A": P + "a3i_aviation_alloy", "S": P + "t301a_steel_ingot"}, 2),
    "a5d_deuterium_cell": ([" I ", "ICI", " I "], {"I": M + "iron_ingot", "C": P + "f220b_cooler"}, 4),
    "a5d_tritium_cell": ([" G ", "LCL", " G "], {"G": M + "gold_ingot", "L": P + "a5d_deuterium_cell", "C": P + "a2f_chip"}, 4),
    "a5d_helium3_cell": ([" C ", "CTC", " C "], {"C": P + "a5d_tritium_cell", "T": P + "a5d_superconductor"}, 4),
    "a5d_superconductor": (["CCC", "TBT", "CCC"], {"C": M + "copper_ingot", "T": P + "p58z_coil", "B": P + "a3i_fusion_cell"}, 2),
    "a5d_ion_thruster": (["X X", "CSC", " N "], {"X": P + "a5d_superconductor", "C": P + "a2f_chip", "S": P + "t301a_alloy_plate", "N": P + "a4s_nozzle"}, 1),
    "a5d_probe_key": ([" D ", "CGC", " D "], {"D": M + "diamond", "C": P + "a4s_guidance_core", "G": M + "gold_ingot"}, 1),
    "a5d_station_key": ([" G ", "CDC", " G "], {"G": M + "gold_ingot", "C": P + "a5d_superconductor", "D": M + "diamond"}, 1),
    "a5d_ore_capsule": (["SSS", "C C", "SSS"], {"S": P + "t301a_steel_ingot", "C": P + "f220b_seal"}, 2),
}

LANGS = {
    "zh_cn": ["D-T 聚变托卡马克", "同位素分离塔", "闭环生命维持系统", "深空通信阵列", "太空电梯锚塔",
              "轨道船坞", "空间站核心舱", "小行星对接舱", "深空任务控制台", "探测器总装台",
              "超导磁约束线圈", "复合辐射屏蔽板", "氘燃料棒", "氚燃料棒", "氦-3 燃料棒",
              "高温超导带材", "栅极离子推进器", "深空探测器密钥", "轨道站部署密钥", "小行星矿石胶囊"],
    "en_us": ["D-T Fusion Tokamak", "Isotope Separator", "Closed Life Support", "Deep Space Array",
              "Space Elevator Anchor", "Orbital Shipyard", "Station Core", "Asteroid Dock",
              "Deep Space Mission Console", "Probe Assembly Bench", "Superconducting Fusion Coil",
              "Composite Radiation Shield", "Deuterium Cell", "Tritium Cell", "Helium-3 Cell",
              "HTS Superconductor Tape", "Gridded Ion Thruster", "Deep Space Probe Key",
              "Orbital Station Key", "Asteroid Ore Capsule"],
    "ja_jp": ["D-T 核融合トカマク", "同位体分離塔", "閉鎖型生命維持装置", "深宇宙通信アレイ",
              "宇宙エレベーター係留塔", "軌道造船所", "宇宙ステーション中核", "小惑星ドッキングベイ",
              "深宇宙ミッションコンソール", "探査機組立台", "超伝導磁場コイル", "複合放射線シールド",
              "重水素燃料棒", "三重水素燃料棒", "ヘリウム3燃料棒", "高温超伝導テープ",
              "グリッドイオンスラスタ", "深宇宙探査機キー", "軌道ステーションキー", "小惑星鉱石カプセル"],
    "ko_kr": ["D-T 핵융합 토카막", "동위 원소 분리탑", "폐쇄형 생명 유지 장치", "심우주 통신 배열",
              "우주 엘리베이터 앵커", "궤도 조선소", "우주 정거장 코어", "소행성 도킹 베이",
              "심우주 임무 콘솔", "탐사선 조립대", "초전도 자장 코일", "복합 방사선 차폐판",
              "중수소 연료봉", "삼중수소 연료봉", "헬륨-3 연료봉", "고온 초전도 테이프",
              "그리드 이온 추력기", "심우주 탐사선 키", "궤도 정거장 키", "소행성 광석 캡슐"],
    "fr_fr": ["Tokamak à fusion D-T", "Séparateur d'isotopes", "Soutien de vie fermé",
              "Réseau de communication spatiale", "Ancre d'ascenseur spatial", "Chantier orbital",
              "Cœur de station", "Quai d'astéroïde", "Console de mission spatiale", "Établi de sonde",
              "Bobine supraconductrice", "Blindage radiologique", "Cellule de deutérium",
              "Cellule de tritium", "Cellule d'hélium-3", "Ruban supraconducteur HTS",
              "Propulseur ionique à grille", "Clé de sonde spatiale", "Clé de station orbitale",
              "Capsule de minerai d'astéroïde"],
    "de_de": ["D-T-Fusionstokamak", "Isotopenseparator", "Geschlossene Lebenserhaltung",
              "Tiefraum-Kommunikationsarray", "Weltraumlift-Anker", "Orbitale Werft",
              "Raumstationskern", "Asteroiden-Dock", "Tiefraum-Missionskonsole", "Sondenmontagetisch",
              "Supraleitende Magnetspule", "Verbund-Strahlenschild", "Deuterium-Brennstab",
              "Tritium-Brennstab", "Helium-3-Brennstab", "HTS-Supraleiterband",
              "Ionenantrieb mit Gitter", "Tiefraum-Sondenschlüssel", "Orbitstationsschlüssel",
              "Asteroidenerzkapsel"],
    "ru_ru": ["Токамак D-T", "Изотопный сепаратор", "Замкнутая система жизнеобеспечения",
              "Антенна дальней связи", "Якорь космического лифта", "Орбитальная верфь",
              "Ядро орбитальной станции", "Стыковочный отсек астероида", "Пульт дальней миссии",
              "Сборочный стол зондов", "Сверхпроводящая катушка", "Композитный радиощит",
              "Дейтериевый стержень", "Тритиевый стержень", "Гелиевый стержень-3",
              "ВТСП-лента", "Сеточный ионный двигатель", "Ключ дальнего зонда",
              "Ключ орбитальной станции", "Капсула астероидной руды"],
    "es_es": ["Tokamak de fusión D-T", "Separador de isótopos", "Soporte vital cerrado",
              "Array de comunicación profunda", "Ancla del ascensor espacial", "Astillero orbital",
              "Núcleo de estación", "Muelle de asteroide", "Consola de misión profunda",
              "Banco de ensamblaje de sondas", "Bobina superconductora", "Blindaje radiológico",
              "Barra de deuterio", "Barra de tritio", "Barra de helio-3", "Cinta superconductora HTS",
              "Propulsor iónico de rejilla", "Clave de sonda profunda", "Clave de estación orbital",
              "Cápsula de mineral de asteroide"],
}


def draw_block(kind):
    im = Image.new("RGBA", (16, 16), (42, 46, 62, 255))
    d = ImageDraw.Draw(im)
    if kind == 0:  # 聚变托卡马克
        d.ellipse([1, 1, 14, 14], outline=(110, 225, 250, 255), width=2)
        d.ellipse([4, 4, 11, 11], fill=(95, 245, 255, 255), outline=(240, 250, 255, 255))
    elif kind == 1:  # 同位素分离塔
        d.rounded_rectangle([4, 1, 11, 14], radius=2, fill=(155, 195, 235, 255), outline=(235, 245, 255, 255))
        for y in (4, 7, 10):
            d.line([4, y, 11, y], fill=(60, 120, 190, 255))
        d.line([7, 1, 7, 14], fill=(120, 240, 255, 255))
    elif kind == 2:  # 闭环生命维持
        d.rectangle([2, 2, 13, 13], fill=(70, 135, 90, 255), outline=(175, 245, 185, 255))
        d.line([8, 3, 8, 12], fill=(130, 245, 170, 255), width=2)
        d.line([3, 8, 12, 8], fill=(130, 245, 170, 255), width=2)
        d.ellipse([6, 6, 10, 10], fill=(225, 255, 230, 255))
    elif kind == 3:  # 深空通信阵列
        d.polygon([(2, 13), (13, 13), (10, 4), (6, 4)], fill=(175, 130, 225, 255), outline=(235, 205, 255, 255))
        d.line([8, 4, 8, 1], fill=(120, 230, 255, 255), width=2)
        d.arc([3, 0, 13, 6], 200, 340, fill=(120, 230, 255, 255))
    elif kind == 4:  # 太空电梯锚塔
        d.rectangle([3, 1, 12, 14], fill=(85, 90, 100, 255), outline=(200, 205, 215, 255))
        d.line([8, 0, 8, 15], fill=(240, 200, 75, 255), width=2)
        d.line([3, 11, 12, 11], fill=(240, 200, 75, 255))
    elif kind == 5:  # 轨道船坞
        d.rectangle([1, 2, 14, 4], fill=(210, 140, 60, 255))
        d.rectangle([1, 12, 14, 14], fill=(210, 140, 60, 255))
        d.rectangle([2, 5, 4, 11], fill=(150, 155, 165, 255))
        d.rectangle([11, 5, 13, 11], fill=(150, 155, 165, 255))
        d.rectangle([6, 6, 9, 10], fill=(100, 220, 245, 255))
    elif kind == 6:  # 空间站核心
        d.rectangle([3, 5, 12, 10], fill=(230, 195, 80, 255), outline=(255, 240, 180, 255))
        d.rectangle([1, 6, 3, 9], fill=(30, 65, 145, 255))
        d.rectangle([12, 6, 14, 9], fill=(30, 65, 145, 255))
        d.rectangle([7, 2, 9, 5], fill=(200, 205, 215, 255))
    elif kind == 7:  # 小行星对接舱
        d.polygon([(3, 3), (12, 2), (14, 9), (9, 14), (2, 11)], fill=(125, 105, 90, 255), outline=(210, 185, 155, 255))
        d.rectangle([6, 6, 10, 10], fill=(220, 165, 80, 255))
    elif kind == 8:  # 深空任务控制台
        d.rectangle([2, 3, 13, 12], fill=(55, 48, 80, 255), outline=(175, 130, 230, 255))
        d.rectangle([4, 5, 11, 9], fill=(115, 220, 255, 255))
        d.line([5, 8, 10, 6], fill=(255, 240, 140, 255))
    elif kind == 9:  # 探测器总装台
        d.rectangle([1, 2, 14, 13], fill=(105, 70, 70, 255), outline=(230, 150, 130, 255))
        d.rectangle([5, 4, 10, 11], fill=(175, 135, 230, 255))
        d.line([5, 7, 10, 7], fill=(120, 240, 255, 255))
    elif kind == 10:  # 超导磁线圈
        d.ellipse([1, 1, 14, 14], outline=(90, 205, 245, 255), width=2)
        d.ellipse([4, 4, 11, 11], outline=(240, 210, 95, 255), width=2)
    else:  # 辐射屏蔽板
        d.rectangle([1, 1, 14, 14], fill=(125, 130, 140, 255), outline=(215, 220, 225, 255))
        for y in (4, 8, 12):
            d.line([2, y, 13, y], fill=(200, 175, 85, 255), width=2)
    return im


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind in (20, 21, 22):
        col = {20: (105, 200, 245, 255), 21: (235, 170, 65, 255), 22: (190, 145, 240, 255)}[kind]
        d.rounded_rectangle([5, 2, 10, 14], radius=2, fill=col, outline=(60, 68, 85, 255))
        d.rectangle([6, 1, 9, 2], fill=(220, 225, 235, 255))
        d.line([5, 8, 10, 8], fill=(245, 245, 255, 255))
    elif kind == 23:  # 超导带材
        d.rectangle([2, 5, 14, 10], fill=(95, 205, 240, 255), outline=(235, 240, 250, 255))
        d.line([4, 5, 4, 10], fill=(235, 200, 85, 255))
        d.line([11, 5, 11, 10], fill=(235, 200, 85, 255))
    elif kind == 24:  # 离子推进器
        d.polygon([(5, 2), (10, 2), (11, 9), (13, 13), (2, 13), (4, 9)], fill=(175, 180, 195, 255))
        d.ellipse([5, 9, 10, 13], fill=(105, 235, 255, 255))
    elif kind in (25, 26):  # 密钥
        d.ellipse([2, 5, 8, 11], outline=(195, 145, 245, 255) if kind == 25 else (240, 205, 90, 255), width=2)
        d.line([8, 8, 14, 8], fill=(240, 205, 90, 255))
        d.polygon([(11, 8), (14, 6), (14, 10)], fill=(240, 205, 90, 255))
    else:  # 矿石胶囊
        d.rounded_rectangle([3, 3, 12, 13], radius=3, fill=(165, 140, 110, 255), outline=(225, 215, 195, 255))
        d.rectangle([5, 6, 10, 10], fill=(230, 180, 90, 255))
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
        d["entity.starcoretech.a5d_probe"] = "深空探测器" if lang == "zh_cn" else "Deep Space Probe"
        write_json(p, d)
    print(f"generated {len(BLOCKS)} blocks, {len(ITEMS)} items, {len(RECIPES)} recipes, {len(LANGS)} languages")


if __name__ == "__main__":
    main()
