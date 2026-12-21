#!/usr/bin/env python3
"""Generate resources for 1.3 alpha-m1-interim-alpha2 build58z mains power system.

13 blocks + 3 items: 16x16 textures, property-aware blockstates, cube_all models,
shaped recipes, 8 languages. Follows the exact formats already used by the pack.
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

from PIL import Image, ImageDraw

# (id, zh, en, kind)
BLOCKS = [
    ("p58z_generator", "交流发电机", "AC Generator", 0),
    ("p58z_socket", "插座", "Wall Socket", 1),
    ("p58z_plug", "插头", "Plug", 2),
    ("p58z_cable", "电线", "Power Cable", 3),
    ("p58z_meter", "电表", "Electricity Meter", 4),
    ("p58z_breaker", "断路器", "Circuit Breaker", 5),
    ("p58z_distbox", "配电箱", "Distribution Box", 6),
    ("p58z_transformer", "变压器", "Transformer", 7),
    ("p58z_stabilizer", "稳压器", "Voltage Stabilizer", 8),
    ("p58z_inverter", "逆变器", "Inverter", 9),
    ("p58z_battery", "蓄电池", "Storage Battery", 10),
    ("p58z_lamp", "电灯", "Electric Lamp", 11),
    ("p58z_heater", "电暖器", "Electric Heater", 12),
]

ITEMS = [
    ("p58z_coil", "铜线圈", "Copper Coil"),
    ("p58z_fuse", "保险丝", "Fuse"),
    ("p58z_bulb", "灯泡", "Light Bulb"),
]

# blockstate properties (must match the Java BooleanProperty names)
PROPS = {
    "p58z_socket": ("on", "powered"),
    "p58z_plug": ("plugged",),
    "p58z_breaker": ("closed", "tripped"),
    "p58z_lamp": ("lit",),
}

RECIPES = {
    "p58z_coil": ([" C ", "CRC", " C "], {"C": "minecraft:copper_ingot", "R": "minecraft:redstone"}, 2),
    "p58z_fuse": ([" I ", "GRG", " I "], {"I": "minecraft:iron_nugget", "G": "minecraft:glass", "R": "minecraft:redstone"}, 2),
    "p58z_bulb": ([" G ", "GRG", " I "], {"G": "minecraft:glass", "R": "minecraft:glowstone_dust", "I": "minecraft:iron_ingot"}, 1),
    "p58z_cable": (["   ", "CCC", " R "], {"C": "minecraft:copper_ingot", "R": "minecraft:redstone"}, 6),
    "p58z_socket": (["   ", "CRC", " I "], {"C": "starcoretech:p58z_coil", "R": "minecraft:redstone", "I": "minecraft:iron_ingot"}, 2),
    "p58z_plug": ([" I ", " R ", " C "], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "C": "starcoretech:p58z_coil"}, 2),
    "p58z_meter": ([" G ", "GRG", " O "], {"G": "minecraft:glass", "R": "minecraft:redstone", "O": "starcoretech:p58z_coil"}, 1),
    "p58z_breaker": ([" I ", "FRF", " I "], {"I": "minecraft:iron_ingot", "F": "starcoretech:p58z_fuse", "R": "minecraft:lever"}, 1),
    "p58z_distbox": (["III", "FOF", "III"], {"I": "minecraft:iron_ingot", "F": "starcoretech:p58z_fuse", "O": "starcoretech:p58z_coil"}, 1),
    "p58z_transformer": (["OOO", "III", "OOO"], {"O": "starcoretech:p58z_coil", "I": "minecraft:iron_ingot"}, 1),
    "p58z_stabilizer": ([" G ", "ORO", " G "], {"G": "minecraft:glass", "O": "starcoretech:p58z_coil", "R": "minecraft:redstone"}, 1),
    "p58z_inverter": (["OIO", "IRI", "OIO"], {"O": "starcoretech:p58z_coil", "I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, 1),
    "p58z_battery": (["OOO", "RPR", "OOO"], {"O": "starcoretech:p58z_coil", "P": "minecraft:redstone_block", "R": "minecraft:redstone"}, 1),
    "p58z_lamp": ([" G ", "GBG", " I "], {"G": "minecraft:glass", "B": "starcoretech:p58z_bulb", "I": "minecraft:iron_ingot"}, 2),
    "p58z_heater": (["O O", "OOO", "IFI"], {"O": "starcoretech:p58z_coil", "I": "minecraft:iron_ingot", "F": "starcoretech:p58z_fuse"}, 1),
    "p58z_generator": (["OOO", "IRI", "OOO"], {"O": "starcoretech:p58z_coil", "I": "minecraft:iron_ingot", "R": "minecraft:redstone_block"}, 1),
}

LANGS = {
    "zh_cn": ("交流发电机", "插座", "插头", "电线", "电表", "断路器", "配电箱", "变压器", "稳压器", "逆变器", "蓄电池", "电灯", "电暖器", "铜线圈", "保险丝", "灯泡"),
    "en_us": ("AC Generator", "Wall Socket", "Plug", "Power Cable", "Electricity Meter", "Circuit Breaker", "Distribution Box", "Transformer", "Voltage Stabilizer", "Inverter", "Storage Battery", "Electric Lamp", "Electric Heater", "Copper Coil", "Fuse", "Light Bulb"),
    "ja_jp": ("交流発電機", "コンセント", "プラグ", "電力ケーブル", "電力量計", "サーキットブレーカー", "分電盤", "変圧器", "電圧安定器", "インバーター", "蓄電池", "電灯", "電気ヒーター", "銅コイル", "ヒューズ", "電球"),
    "ko_kr": ("교류 발전기", "콘센트", "플러그", "전력 케이블", "전력량계", "회로 차단기", "분전함", "변압기", "전압 안정기", "인버터", "축전지", "전등", "전기 히터", "구리 코일", "퓨즈", "전구"),
    "fr_fr": ("Alternateur", "Prise murale", "Fiche", "Câble électrique", "Compteur électrique", "Disjoncteur", "Tableau de distribution", "Transformateur", "Stabilisateur de tension", "Onduleur", "Batterie de stockage", "Lampe électrique", "Radiateur électrique", "Bobine de cuivre", "Fusible", "Ampoule"),
    "de_de": ("Wechselstromgenerator", "Steckdose", "Stecker", "Stromkabel", "Stromzähler", "Leitungsschutzschalter", "Verteilerkasten", "Transformator", "Spannungsstabilisator", "Wechselrichter", "Akkumulator", "Elektrische Lampe", "Elektroheizung", "Kupferspule", "Sicherung", "Glühbirne"),
    "ru_ru": ("Генератор переменного тока", "Розетка", "Вилка", "Силовой кабель", "Электросчётчик", "Автоматический выключатель", "Распределительный щит", "Трансформатор", "Стабилизатор напряжения", "Инвертор", "Аккумулятор", "Электролампа", "Электрообогреватель", "Медная катушка", "Предохранитель", "Лампочка"),
    "es_es": ("Generador de CA", "Enchufe de pared", "Clavija", "Cable eléctrico", "Medidor de electricidad", "Disyuntor", "Caja de distribución", "Transformador", "Estabilizador de voltaje", "Inversor", "Batería de almacenamiento", "Lámpara eléctrica", "Calentador eléctrico", "Bobina de cobre", "Fusible", "Bombilla"),
}


def new_tex(base, shade=0.72, light=1.25):
    """16x16 base plate with subtle border bevel (pixel-art friendly)."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    r, g, b = base
    d.rectangle([0, 0, 15, 15], fill=(r, g, b, 255))
    d.line([0, 0, 15, 0], fill=(min(255, int(r * light)), min(255, int(g * light)), min(255, int(b * light)), 255))
    d.line([0, 0, 0, 15], fill=(min(255, int(r * light)), min(255, int(g * light)), min(255, int(b * light)), 255))
    d.line([0, 15, 15, 15], fill=(int(r * shade), int(g * shade), int(b * shade), 255))
    d.line([15, 0, 15, 15], fill=(int(r * shade), int(g * shade), int(b * shade), 255))
    return im, d


def draw_block(kind):
    if kind == 0:  # generator: steel body, vents, yellow warning strip, gauge
        im, d = new_tex((96, 102, 112))
        for y in (3, 5, 7):
            d.line([3, y, 9, y], fill=(40, 44, 50, 255))
        d.rectangle([11, 3, 13, 5], fill=(30, 30, 30, 255))
        d.point((12, 4), fill=(120, 255, 160, 255))
        d.rectangle([2, 11, 13, 13], fill=(230, 190, 40, 255))
        d.line([3, 12, 5, 12], fill=(30, 30, 30, 255))
        d.line([7, 12, 9, 12], fill=(30, 30, 30, 255))
        d.line([11, 12, 12, 12], fill=(30, 30, 30, 255))
        return im
    if kind == 1:  # socket: white plate, two slots + earth hole
        im, d = new_tex((232, 230, 222))
        d.rectangle([3, 3, 12, 12], outline=(170, 168, 160, 255))
        d.rectangle([5, 6, 5, 8], fill=(30, 30, 30, 255))
        d.rectangle([10, 6, 10, 8], fill=(30, 30, 30, 255))
        d.rectangle([7, 10, 8, 10], fill=(30, 30, 30, 255))
        d.point((8, 4), fill=(200, 60, 60, 255))
        return im
    if kind == 2:  # plug: dark body + brass prongs + cable
        im, d = new_tex((62, 66, 72))
        d.rectangle([5, 2, 6, 6], fill=(220, 180, 70, 255))
        d.rectangle([9, 2, 10, 6], fill=(220, 180, 70, 255))
        d.rectangle([3, 6, 12, 10], fill=(40, 42, 48, 255))
        d.rectangle([3, 6, 12, 6], fill=(86, 90, 98, 255))
        d.rectangle([7, 10, 8, 14], fill=(150, 50, 40, 255))
        return im
    if kind == 3:  # cable: dark red insulation with copper stripe
        im, d = new_tex((116, 36, 34))
        for i in range(16):
            d.point((i, (i + 3) % 16), fill=(214, 132, 60, 255))
            d.point((i, (i + 4) % 16), fill=(168, 96, 46, 255))
        d.rectangle([0, 0, 15, 1], fill=(60, 20, 20, 255))
        d.rectangle([0, 14, 15, 15], fill=(60, 20, 20, 255))
        return im
    if kind == 4:  # meter: gray body + glass window + cyan digits
        im, d = new_tex((170, 176, 182))
        d.rectangle([2, 3, 13, 10], fill=(16, 30, 36, 255))
        for x in (4, 7, 10):
            d.line([x, 5, x, 8], fill=(70, 235, 220, 255))
        d.line([4, 7, 5, 7], fill=(70, 235, 220, 255))
        d.line([7, 6, 8, 6], fill=(70, 235, 220, 255))
        d.line([10, 8, 11, 8], fill=(70, 235, 220, 255))
        d.rectangle([4, 12, 11, 12], fill=(200, 60, 50, 255))
        return im
    if kind == 5:  # breaker: dark module + white lever + red flag
        im, d = new_tex((74, 78, 86))
        d.rectangle([5, 2, 10, 6], fill=(230, 230, 225, 255))
        d.rectangle([6, 7, 9, 12], fill=(46, 48, 54, 255))
        d.rectangle([7, 8, 8, 11], fill=(210, 70, 60, 255))
        return im
    if kind == 6:  # distbox: light panel with rows of mini breakers
        im, d = new_tex((150, 156, 162))
        for ry in (3, 8):
            for cx in (3, 6, 9, 12):
                d.rectangle([cx, ry, cx + 1, ry + 4], fill=(44, 46, 52, 255))
                d.point((cx, ry + 1), fill=(90, 220, 140, 255))
        d.rectangle([2, 13, 13, 13], fill=(210, 170, 50, 255))
        return im
    if kind == 7:  # transformer: copper coils + iron core
        im, d = new_tex((186, 108, 46))
        for y in range(1, 15):
            c = (236, 150, 70, 255) if y % 3 == 0 else (150, 82, 32, 255)
            d.line([1, y, 6, y], fill=c)
            d.line([9, y, 14, y], fill=c)
        d.rectangle([7, 0, 8, 15], fill=(110, 116, 124, 255))
        d.rectangle([7, 0, 7, 15], fill=(150, 158, 168, 255))
        return im
    if kind == 8:  # stabilizer: gray-green panel + dial
        im, d = new_tex((150, 170, 150))
        d.ellipse([3, 3, 12, 12], fill=(24, 32, 28, 255), outline=(90, 110, 96, 255))
        for a in ((8, 3), (12, 8), (8, 12), (4, 8)):
            d.point(a, fill=(120, 220, 150, 255))
        d.line([8, 8, 11, 5], fill=(90, 240, 130, 255))
        d.point((8, 8), fill=(230, 250, 230, 255))
        return im
    if kind == 9:  # inverter: purple body + sine wave + fins
        im, d = new_tex((92, 62, 128))
        for x in range(2, 14):
            import math
            y = int(round(6 + 3 * math.sin((x - 2) / 11.0 * 2 * math.pi)))
            d.point((x, y), fill=(210, 170, 255, 255))
            d.point((x, y + 1), fill=(160, 120, 220, 255))
        for x in (3, 5, 7, 9, 11, 13):
            d.line([x, 11, x, 14], fill=(44, 30, 62, 255))
        return im
    if kind == 10:  # battery: red case, 3 cells, lightning
        im, d = new_tex((156, 44, 40))
        for cx in (3, 7, 11):
            d.rectangle([cx, 4, cx + 2, 12], fill=(226, 228, 232, 255))
            d.rectangle([cx, 2, cx + 2, 3], fill=(210, 180, 60, 255))
            d.point((cx + 1, 7), fill=(40, 44, 50, 255))
            d.point((cx + 1, 10), fill=(40, 44, 50, 255))
        d.line([8, 7, 7, 9], fill=(250, 220, 60, 255))
        d.line([7, 9, 9, 9], fill=(250, 220, 60, 255))
        d.line([9, 9, 8, 11], fill=(250, 220, 60, 255))
        return im
    if kind == 11:  # lamp: glowing bulb + base
        im, d = new_tex((210, 190, 96))
        d.ellipse([3, 2, 12, 11], fill=(255, 236, 130, 255), outline=(190, 150, 50, 255))
        d.ellipse([5, 4, 8, 7], fill=(255, 252, 210, 255))
        d.rectangle([6, 12, 9, 13], fill=(130, 130, 136, 255))
        d.rectangle([7, 14, 8, 14], fill=(90, 90, 96, 255))
        return im
    if kind == 12:  # heater: orange body + glowing bars
        im, d = new_tex((150, 92, 44))
        for y in (3, 6, 9):
            d.rectangle([2, y, 13, y + 1], fill=(255, 120, 40, 255))
            d.line([3, y, 12, y], fill=(255, 200, 90, 255))
        for x in (2, 5, 8, 11, 14):
            d.line([x, 2, x, 12], fill=(70, 44, 24, 255))
        d.rectangle([3, 13, 12, 14], fill=(40, 40, 44, 255))
        return im
    raise ValueError(kind)


def draw_item(name):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if name == "p58z_coil":
        for r, col in ((6, (214, 132, 60, 255)), (4, (240, 160, 80, 255)), (2, (120, 70, 30, 255))):
            d.ellipse([8 - r, 8 - r, 7 + r, 7 + r], outline=col)
        d.line([8, 8, 11, 5], fill=(120, 70, 30, 255))
        d.line([8, 8, 5, 11], fill=(120, 70, 30, 255))
    elif name == "p58z_fuse":
        d.rectangle([4, 3, 11, 12], fill=(190, 220, 230, 200), outline=(130, 150, 160, 255))
        d.rectangle([4, 1, 11, 3], fill=(170, 176, 184, 255))
        d.rectangle([4, 12, 11, 14], fill=(170, 176, 184, 255))
        d.line([6, 8, 8, 8], fill=(210, 70, 60, 255))
        d.line([8, 8, 10, 10], fill=(210, 70, 60, 255))
        d.line([6, 8, 7, 6], fill=(210, 70, 60, 255))
    elif name == "p58z_bulb":
        d.ellipse([4, 2, 11, 9], fill=(255, 232, 120, 255), outline=(190, 150, 50, 255))
        d.ellipse([6, 4, 8, 6], fill=(255, 252, 214, 255))
        d.rectangle([6, 10, 9, 13], fill=(140, 140, 148, 255))
        d.line([6, 11, 9, 11], fill=(90, 90, 98, 255))
        d.line([6, 13, 9, 13], fill=(90, 90, 98, 255))
    return im


def write_json(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def variants_for(bid):
    props = PROPS.get(bid)
    if not props:
        return {"": {"model": f"starcoretech:block/{bid}"}}
    import itertools
    out = {}
    for combo in itertools.product([False, True], repeat=len(props)):
        key = ",".join(f"{p}={str(v).lower()}" for p, v in zip(props, combo))
        out[key] = {"model": f"starcoretech:block/{bid}"}
    return out


def main():
    for sub in ("blockstates", "models/block", "models/item", "textures/block", "textures/item"):
        os.makedirs(os.path.join(AST, sub), exist_ok=True)
    os.makedirs(DATA, exist_ok=True)

    # 1) block textures + blockstates + models
    for bid, zh, en, kind in BLOCKS:
        draw_block(kind).save(os.path.join(AST, f"textures/block/{bid}.png"))
        write_json(os.path.join(AST, f"blockstates/{bid}.json"), {"variants": variants_for(bid)})
        write_json(os.path.join(AST, f"models/block/{bid}.json"), {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"starcoretech:block/{bid}"},
        })
        write_json(os.path.join(AST, f"models/item/{bid}.json"), {
            "parent": f"starcoretech:block/{bid}",
        })

    # 2) item textures + models
    for iid, zh, en in ITEMS:
        draw_item(iid).save(os.path.join(AST, f"textures/item/{iid}.png"))
        write_json(os.path.join(AST, f"models/item/{iid}.json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"starcoretech:item/{iid}"},
        })

    # 3) recipes (validated)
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

    # 4) languages
    block_ids = [b[0] for b in BLOCKS]
    item_ids = [i[0] for i in ITEMS]
    for lang, names in LANGS.items():
        assert len(names) == len(block_ids) + len(item_ids), lang
        p = os.path.join(AST, f"lang/{lang}.json")
        d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
        for bid, name in zip(block_ids, names[:len(block_ids)]):
            d[f"block.starcoretech.{bid}"] = name
        for iid, name in zip(item_ids, names[len(block_ids):]):
            d[f"item.starcoretech.{iid}"] = name
        write_json(p, d)

    print(f"generated {len(BLOCKS)} blocks, {len(ITEMS)} items, {len(RECIPES)} recipes, {len(LANGS)} languages")


if __name__ == "__main__":
    main()
