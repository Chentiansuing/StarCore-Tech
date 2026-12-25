#!/usr/bin/env python3
"""Resources for 1.3 Alpha 3: 14 blocks + 13 items + 18 recipes + 8 langs + vehicle texture."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("a3i_frame_assembler", "车架装配台", "Frame Assembler", 0),
    ("a3i_powertrain_assembler", "动力总成装配台", "Powertrain Assembler", 1),
    ("a3i_avionics_assembler", "航电装配台", "Avionics Assembler", 2),
    ("a3i_final_dock", "总装龙门", "Final Assembly Gantry", 3),
    ("a3i_research_rig", "研究装置", "Research Rig", 4),
    ("a3i_auto_miner", "自动采掘机", "Auto Miner", 5),
    ("a3i_auto_harvester", "自动收割机", "Auto Harvester", 6),
    ("a3i_sorter", "智能分拣机", "Smart Sorter", 7),
    ("a3i_compressor", "高压压缩机", "High-Pressure Compressor", 8),
    ("a3i_centrifuge", "离心分离机", "Centrifuge", 9),
    ("a3i_vehicle_charger", "载具充电桩", "Vehicle Charger", 10),
    ("a3i_torque_shaft", "扭矩传动轴", "Torque Shaft", 11),
    ("a3i_dyno", "测功发电机", "Dynamo Generator", 12),
    ("a3i_unit_gauge", "多单位仪表", "SI Unit Gauge", 13),
]

ITEMS = [
    ("a3i_servo", "精密伺服", "Precision Servo", 20),
    ("a3i_wheel_set", "重载轮组", "Heavy Wheel Set", 21),
    ("a3i_aviation_alloy", "航空合金板", "Aviation Alloy Plate", 22),
    ("a3i_fusion_cell", "微型聚变电芯", "Micro Fusion Cell", 23),
    ("a3i_car_frame", "汽车车架", "Car Chassis", 24),
    ("a3i_plane_frame", "飞机机身", "Aircraft Fuselage", 25),
    ("a3i_electric_drive", "电驱总成", "Electric Drive Unit", 26),
    ("a3i_ice_engine", "高压内燃机组", "High-Compression ICE", 27),
    ("a3i_turbofan", "涡轮风扇", "Turbofan Engine", 28),
    ("a3i_motor_controller", "电控模块", "Motor Controller", 29),
    ("a3i_nav_module", "惯性导航仪", "Inertial Nav Module", 30),
    ("a3i_car_key", "汽车点火钥匙", "Car Ignition Key", 31),
    ("a3i_plane_key", "飞机点火钥匙", "Aircraft Ignition Key", 32),
]

P = "starcoretech:"
RECIPES = {
    "a3i_servo": ([" R ", "MCM", " R "], {"R": "minecraft:redstone", "M": P + "m113a_motor", "C": P + "a2f_chip"}, 2),
    "a3i_wheel_set": ([" S ", "SIS", " S "], {"S": P + "t301a_steel_ingot", "I": "minecraft:iron_ingot"}, 2),
    "a3i_aviation_alloy": (["A A", "ASA", "A A"], {"A": P + "t301a_alloy_plate", "S": P + "t301a_steel_ingot"}, 2),
    "a3i_fusion_cell": ([" C ", "RDR", " C "], {"C": P + "a2f_chip", "R": "minecraft:redstone", "D": "minecraft:diamond"}, 1),
    "a3i_frame_assembler": ([" S ", "CBC", " S "], {"S": P + "t301a_steel_ingot", "C": P + "a2f_chip", "B": P + "p58z_coil"}, 1),
    "a3i_powertrain_assembler": ([" I ", "MCM", " I "], {"I": "minecraft:iron_ingot", "M": P + "m113a_motor", "C": P + "p58z_coil"}, 1),
    "a3i_avionics_assembler": ([" T ", "BCB", " T "], {"T": P + "pa1x_transistor", "B": P + "a2f_bus_module", "C": P + "a2f_chip"}, 1),
    "a3i_final_dock": (["A A", "CSC", "A A"], {"A": P + "a3i_aviation_alloy", "C": P + "a2f_chip", "S": P + "t301a_steel_ingot"}, 1),
    "a3i_research_rig": ([" G ", "TCT", " G "], {"G": "minecraft:glass", "T": P + "t301a_thermocouple", "C": P + "a2f_chip"}, 1),
    "a3i_auto_miner": (["I I", "IMI", "I I"], {"I": "minecraft:iron_ingot", "M": P + "m113a_motor"}, 1),
    "a3i_auto_harvester": (["WSW", "SMS", "WSW"], {"W": "minecraft:wheat", "S": P + "t301a_steel_ingot", "M": P + "m113a_motor"}, 1),
    "a3i_sorter": ([" I ", "ICI", " I "], {"I": "minecraft:iron_ingot", "C": P + "a2f_chip"}, 1),
    "a3i_compressor": (["S S", "CMC", "S S"], {"S": P + "t301a_steel_ingot", "C": P + "p58z_coil", "M": P + "m113a_motor"}, 1),
    "a3i_centrifuge": ([" S ", "SMS", " S "], {"S": P + "t301a_steel_ingot", "M": P + "m113a_motor"}, 1),
    "a3i_vehicle_charger": ([" C ", "CBC", " C "], {"C": P + "p58z_coil", "B": P + "a2f_bus_module"}, 1),
    "a3i_torque_shaft": ([" S ", " G ", " S "], {"S": P + "t301a_steel_ingot", "G": "minecraft:iron_ingot"}, 8),
    "a3i_dyno": ([" C ", "MGM", " C "], {"C": P + "p58z_coil", "M": P + "m113a_motor", "G": "minecraft:gold_ingot"}, 1),
    "a3i_unit_gauge": ([" G ", "TRT", " G "], {"G": "minecraft:glass", "T": P + "t301a_thermocouple", "R": "minecraft:redstone"}, 1),
}

LANGS = {
    "zh_cn": ["车架装配台", "动力总成装配台", "航电装配台", "总装龙门", "研究装置", "自动采掘机",
              "自动收割机", "智能分拣机", "高压压缩机", "离心分离机", "载具充电桩", "扭矩传动轴",
              "测功发电机", "多单位仪表", "精密伺服", "重载轮组", "航空合金板", "微型聚变电芯",
              "汽车车架", "飞机机身", "电驱总成", "高压内燃机组", "涡轮风扇", "电控模块",
              "惯性导航仪", "汽车点火钥匙", "飞机点火钥匙"],
    "en_us": ["Frame Assembler", "Powertrain Assembler", "Avionics Assembler", "Final Assembly Gantry",
              "Research Rig", "Auto Miner", "Auto Harvester", "Smart Sorter", "High-Pressure Compressor",
              "Centrifuge", "Vehicle Charger", "Torque Shaft", "Dynamo Generator", "SI Unit Gauge",
              "Precision Servo", "Heavy Wheel Set", "Aviation Alloy Plate", "Micro Fusion Cell",
              "Car Chassis", "Aircraft Fuselage", "Electric Drive Unit", "High-Compression ICE",
              "Turbofan Engine", "Motor Controller", "Inertial Nav Module", "Car Ignition Key",
              "Aircraft Ignition Key"],
    "ja_jp": ["車枠組立台", "パワートレイン組立台", "航電組立台", "最終組立ゲート", "研究装置",
              "自動採掘機", "自動収穫機", "選別機", "高圧圧縮機", "遠心分離機", "載具充電器",
              "トルクシャフト", "ダイナモ発電機", "SI単位計", "精密サーボ", "重量車輪組",
              "航空合金板", "微型核融合セル", "車体フレーム", "機体胴体", "電動ドライブ",
              "高圧内燃機関", "ターボファン", "モータ制御盤", "慣性航法装置", "自動車点火鍵",
              "航空機点火鍵"],
    "ko_kr": ["차대 조립대", "파워트레인 조립대", "항전 조립대", "최종 조립 갠트리", "연구 장치",
              "자동 채굴기", "자동 수확기", "스마트 분류기", "고압 압축기", "원심 분리기",
              "차량 충전기", "토크 샤프트", "다이나모 발전기", "SI 단위 계기", "정밀 서보",
              "하중 바퀴 세트", "항공 합금판", "초소형 융합 전지", "자동차 섀시", "항공기 동체",
              "전기 구동 장치", "고압 내연 기관", "터보팬", "모터 제어기", "관성 항법 장치",
              "자동차 점화 키", "항공기 점화 키"],
    "fr_fr": ["Assembleur de châssis", "Assembleur de motorisation", "Assembleur avionique",
              "Portique d'assemblage final", "Laboratoire de recherche", "Mineur automatique",
              "Moissonneuse automatique", "Trieur intelligent", "Compresseur haute pression",
              "Centrifugeuse", "Chargeur de véhicules", "Arbre de couple", "Dynamo",
              "Jauge d'unités SI", "Servo de précision", "Jeu de roues lourdes",
              "Plaque d'alliage aéronautique", "Micro-cellule de fusion", "Châssis de voiture",
              "Fuselage d'avion", "Groupe électrique", "Moteur à combustion haute pression",
              "Turboréacteur", "Contrôleur moteur", "Module de navigation inertielle",
              "Clé de contact voiture", "Clé de contact avion"],
    "de_de": ["Rahmenmontagebank", "Antriebsstrang-Montagebank", "Avionik-Montagebank",
              "Endmontage-Portal", "Forschungslabor", "Automatischer Bergbau",
              "Automatische Ernte", "Intelligenter Sortierer", "Hochdruckkompressor",
              "Zentrifuge", "Fahrzeugladestation", "Drehmomentwelle", "Dynamogenerator",
              "SI-Einheitenanzeige", "Präzisionsservo", "Schweres Radset",
              "Luftfahrtlegierungsplatte", "Mikro-Fusionszelle", "Autochassis",
              "Flugzeugrumpf", "Elektroantrieb", "Hochdruck-Verbrennungsmotor",
              "Turbofan", "Motorsteuerung", "Trägheitsnavigationsmodul",
              "Autozündschlüssel", "Flugzeugzündschlüssel"],
    "ru_ru": ["Сборочный стан рамы", "Сборочный стан силовой установки", "Сборочный стан авионики",
              "Портал финальной сборки", "Исследовательская установка", "Автошахтёр",
              "Автокомбайн", "Умный сортировщик", "Компрессор высокого давления",
              "Центрифуга", "Зарядка транспорта", "Крутящий вал", "Динамогенератор",
              "Измеритель единиц SI", "Точный сервопривод", "Тяжёлый комплект колёс",
              "Авиационная пластина", "Микротермоядерный элемент", "Шасси автомобиля",
              "Фюзеляж самолёта", "Электропривод", "ДВС высокого сжатия",
              "Турбовентилятор", "Контроллер двигателя", "Инерциальная навигация",
              "Ключ зажигания авто", "Ключ зажигания самолёта"],
    "es_es": ["Ensamblador de chasis", "Ensamblador de tren motriz", "Ensamblador de aviónica",
              "Pórtico de ensamblaje final", "Laboratorio de investigación", "Minero automático",
              "Cosechadora automática", "Clasificador inteligente", "Compresor de alta presión",
              "Centrífuga", "Cargador de vehículos", "Eje de par motor", "Dinamo",
              "Medidor de unidades SI", "Servo de precisión", "Juego de ruedas pesadas",
              "Placa de aleación aeronáutica", "Microcelda de fusión", "Chasis de automóvil",
              "Fuselaje de avión", "Unidad eléctrica", "Motor de combustión alta compresión",
              "Turbofán", "Controlador de motor", "Módulo de navegación inercial",
              "Llave de encendido de coche", "Llave de encendido de avión"],
}


def new_tex(base):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    r, g, b = base
    d.rectangle([0, 0, 15, 15], fill=(r, g, b, 255))
    lt = (min(255, r + 28), min(255, g + 28), min(255, b + 28), 255)
    dk = (max(0, r - 34), max(0, g - 34), max(0, b - 34), 255)
    d.line([0, 0, 15, 0], fill=lt)
    d.line([0, 0, 0, 15], fill=lt)
    d.line([0, 15, 15, 15], fill=dk)
    d.line([15, 0, 15, 15], fill=dk)
    return im, d


def draw_block(kind):
    if kind == 0:
        im, d = new_tex((168, 112, 64))
        d.rectangle([2, 2, 13, 13], fill=(64, 58, 54, 255))
        d.polygon([(3, 12), (8, 4), (12, 12)], fill=(230, 190, 90, 255))
        return im
    if kind == 1:
        im, d = new_tex((196, 112, 52))
        d.rectangle([2, 3, 13, 12], fill=(52, 52, 58, 255))
        d.ellipse([4, 5, 8, 9], fill=(220, 220, 226, 255))
        d.ellipse([9, 5, 12, 8], fill=(110, 220, 240, 255))
        return im
    if kind == 2:
        im, d = new_tex((64, 156, 188))
        d.rectangle([2, 2, 13, 13], fill=(20, 34, 48, 255))
        for x in (4, 7, 10):
            d.line([x, 4, x, 11], fill=(120, 230, 255, 255))
        return im
    if kind == 3:
        im, d = new_tex((214, 176, 72))
        d.rectangle([1, 2, 14, 4], fill=(90, 92, 100, 255))
        d.rectangle([3, 5, 4, 14], fill=(90, 92, 100, 255))
        d.rectangle([11, 5, 12, 14], fill=(90, 92, 100, 255))
        d.polygon([(7, 6), (10, 12), (4, 12)], fill=(240, 220, 120, 255))
        return im
    if kind == 4:
        im, d = new_tex((74, 102, 186))
        d.rectangle([2, 2, 13, 13], fill=(24, 30, 54, 255))
        d.ellipse([5, 5, 10, 10], fill=(140, 230, 255, 255))
        for x in (2, 13):
            d.line([x, 4, x, 11], fill=(230, 190, 90, 255))
        return im
    if kind == 5:
        im, d = new_tex((122, 132, 140))
        d.polygon([(8, 2), (13, 12), (3, 12)], fill=(230, 190, 70, 255))
        d.line([8, 4, 8, 10], fill=(52, 52, 56, 255))
        return im
    if kind == 6:
        im, d = new_tex((110, 168, 86))
        d.rectangle([2, 2, 13, 13], fill=(52, 80, 46, 255))
        for x in (4, 7, 10):
            d.line([x, 12, x, 5], fill=(180, 236, 120, 255))
            d.point((x, 4), fill=(240, 210, 90, 255))
        return im
    if kind == 7:
        im, d = new_tex((96, 162, 200))
        d.rectangle([2, 2, 13, 13], fill=(38, 50, 60, 255))
        d.line([8, 8, 3, 3], fill=(120, 240, 180, 255))
        d.line([8, 8, 12, 3], fill=(120, 240, 180, 255))
        d.line([8, 8, 3, 12], fill=(120, 240, 180, 255))
        d.line([8, 8, 12, 12], fill=(120, 240, 180, 255))
        return im
    if kind == 8:
        im, d = new_tex((178, 78, 72))
        d.rectangle([2, 2, 13, 13], fill=(70, 62, 62, 255))
        d.line([3, 12, 12, 3], fill=(250, 210, 100, 255))
        d.line([3, 3, 12, 12], fill=(250, 210, 100, 255))
        return im
    if kind == 9:
        im, d = new_tex((150, 96, 186))
        d.rectangle([2, 2, 13, 13], fill=(48, 38, 62, 255))
        d.ellipse([4, 4, 11, 11], outline=(210, 160, 250, 255))
        d.line([7, 3, 7, 12], fill=(250, 230, 140, 255))
        return im
    if kind == 10:
        im, d = new_tex((126, 190, 104))
        d.rectangle([2, 2, 13, 13], fill=(38, 52, 42, 255))
        d.polygon([(8, 4), (11, 10), (5, 10)], fill=(130, 240, 140, 255))
        d.line([3, 12, 12, 12], fill=(240, 210, 90, 255))
        return im
    if kind == 11:
        im, d = new_tex((146, 152, 160))
        d.rectangle([0, 5, 15, 10], fill=(96, 104, 114, 255))
        for x in (2, 7, 12):
            d.line([x, 5, x, 10], fill=(220, 224, 230, 255))
        return im
    if kind == 12:
        im, d = new_tex((214, 178, 84))
        d.rectangle([2, 3, 13, 12], fill=(56, 52, 48, 255))
        d.ellipse([5, 5, 11, 11], fill=(230, 200, 100, 255))
        d.point((8, 8), fill=(40, 40, 44, 255))
        return im
    if kind == 13:
        im, d = new_tex((72, 164, 196))
        d.rectangle([2, 3, 13, 12], fill=(18, 30, 44, 255))
        d.line([3, 10, 6, 7, 9, 9, 12, 4], fill=(130, 250, 210, 255))
        return im
    return draw_item(kind)


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == 20:
        d.rectangle([5, 5, 10, 10], fill=(168, 176, 186, 255), outline=(80, 88, 96, 255))
        d.ellipse([6, 6, 9, 9], fill=(120, 230, 250, 255))
        return im
    if kind == 21:
        for x in (3, 10):
            d.rectangle([x, 4, x + 3, 11], fill=(36, 38, 42, 255), outline=(156, 162, 170, 255))
        d.line([2, 7, 13, 7], fill=(180, 186, 194, 255))
        return im
    if kind == 22:
        d.rectangle([2, 5, 13, 10], fill=(196, 210, 224, 255), outline=(90, 104, 120, 255))
        d.line([4, 7, 11, 7], fill=(250, 220, 110, 255))
        return im
    if kind == 23:
        d.rectangle([5, 2, 10, 13], fill=(60, 74, 110, 255), outline=(150, 220, 255, 255))
        d.ellipse([6, 5, 9, 9], fill=(150, 245, 255, 255))
        d.rectangle([4, 11, 11, 13], fill=(220, 180, 80, 255))
        return im
    if kind == 24:
        d.rectangle([1, 6, 14, 11], fill=(168, 52, 52, 255), outline=(70, 40, 40, 255))
        d.rectangle([4, 4, 11, 7], fill=(110, 190, 230, 255))
        return im
    if kind == 25:
        d.polygon([(8, 1), (11, 7), (11, 14), (5, 14), (5, 7)], fill=(210, 218, 226, 255), outline=(90, 100, 114, 255))
        d.rectangle([1, 8, 14, 10], fill=(60, 120, 200, 255))
        return im
    if kind == 26:
        d.rectangle([3, 5, 12, 11], fill=(70, 90, 120, 255), outline=(120, 220, 240, 255))
        d.ellipse([6, 6, 9, 9], fill=(240, 200, 90, 255))
        return im
    if kind == 27:
        d.rectangle([2, 5, 13, 11], fill=(150, 90, 60, 255), outline=(70, 50, 40, 255))
        for x in (4, 7, 10):
            d.line([x, 6, x, 10], fill=(230, 210, 160, 255))
        return im
    if kind == 28:
        d.polygon([(8, 2), (13, 12), (3, 12)], fill=(180, 196, 210, 255), outline=(70, 84, 96, 255))
        d.ellipse([6, 6, 10, 10], fill=(250, 190, 70, 255))
        return im
    if kind == 29:
        d.rectangle([3, 3, 12, 12], fill=(40, 50, 60, 255), outline=(110, 220, 240, 255))
        for x in (5, 8, 11):
            d.line([x, 5, x, 10], fill=(240, 200, 90, 255))
        return im
    if kind == 30:
        d.ellipse([3, 3, 12, 12], fill=(46, 62, 84, 255), outline=(140, 230, 255, 255))
        d.line([8, 5, 8, 11], fill=(240, 210, 100, 255))
        d.line([5, 8, 11, 8], fill=(240, 210, 100, 255))
        return im
    if kind == 31:
        d.ellipse([2, 5, 8, 11], outline=(220, 180, 80, 255), width=2)
        d.line([8, 8, 14, 8], fill=(220, 180, 80, 255))
        d.line([11, 8, 13, 5], fill=(220, 180, 80, 255))
        return im
    if kind == 32:
        d.ellipse([2, 5, 8, 11], outline=(150, 210, 250, 255), width=2)
        d.line([8, 8, 14, 8], fill=(150, 210, 250, 255))
        d.polygon([(11, 8), (14, 6), (14, 10)], fill=(150, 210, 250, 255))
        return im
    raise ValueError(kind)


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
    # 载具实体渲染用纯白基色贴图（顶点着色）
    Image.new("RGBA", (16, 16), (255, 255, 255, 255)).save(os.path.join(AST, "textures/entity/a3i_vehicle.png"))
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
    ids = [b[0] for b in BLOCKS] + [i[0] for i in ITEMS]
    for lang, names in LANGS.items():
        assert len(names) == len(ids), f"{lang}: {len(names)} vs {len(ids)}"
        p = os.path.join(AST, f"lang/{lang}.json")
        d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
        for rid, name in zip(ids, names):
            d[f"block.starcoretech.{rid}" if rid.startswith("a3i_") and rid in [b[0] for b in BLOCKS]
              else f"item.starcoretech.{rid}"] = name
        d["entity.starcoretech.a3i_car"] = "汽车" if lang == "zh_cn" else "Car"
        d["entity.starcoretech.a3i_plane"] = "飞机" if lang == "zh_cn" else "Aircraft"
        write_json(p, d)
    print(f"generated {len(BLOCKS)} blocks, {len(ITEMS)} items, {len(RECIPES)} recipes, {len(LANGS)} languages")


if __name__ == "__main__":
    main()
