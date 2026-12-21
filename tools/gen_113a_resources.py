#!/usr/bin/env python3
"""Resources for build 113a: 12 blocks + 5 items (textures, blockstates, models, recipes, 8 langs)."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("m113a_hv_cable", "高压输电线", "High Voltage Cable", 0),
    ("m113a_busbar", "母线槽", "Busbar Trunking", 1),
    ("m113a_contactor", "交流接触器", "AC Contactor", 2),
    ("m113a_fuse_box", "熔断器盒", "Fuse Box", 3),
    ("m113a_variac", "自耦调压器", "Variac", 4),
    ("m113a_electric_furnace", "电炉", "Electric Furnace", 5),
    ("m113a_fan", "电风扇", "Electric Fan", 6),
    ("m113a_fridge", "电冰箱", "Electric Fridge", 7),
    ("m113a_pump", "电水泵", "Electric Pump", 8),
    ("m113a_welder", "电焊机", "Electric Welder", 9),
    ("m113a_crusher", "粉碎机", "Crusher", 10),
    ("m113a_alarm", "声光报警器", "Sound-Light Alarm", 11),
]

ITEMS = [
    ("m113a_insulator", "高压绝缘子", "HV Insulator", 20),
    ("m113a_copper_bus", "铜排", "Copper Busbar", 21),
    ("m113a_motor", "电动机", "Electric Motor", 22),
    ("m113a_heating_wire", "电热丝", "Heating Wire", 23),
    ("m113a_fuse_link", "熔断片", "Fuse Link", 24),
]

BOOL_PROPS = {
    "m113a_contactor": ("closed",),
    "m113a_fuse_box": ("blown",),
    "m113a_fridge": ("cooling",),
    "m113a_alarm": ("sounding",),
}

RECIPES = {
    "m113a_insulator": ([" C ", "G G", " C "], {"C": "minecraft:copper_ingot", "G": "minecraft:glass"}, 2),
    "m113a_copper_bus": (["   ", "CCC", "   "], {"C": "minecraft:copper_ingot"}, 3),
    "m113a_motor": (["OOO", "IRI", "OOO"], {"O": "starcoretech:p58z_coil", "I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, 1),
    "m113a_heating_wire": ([" C ", "IRI", " C "], {"C": "minecraft:copper_ingot", "I": "minecraft:iron_nugget", "R": "minecraft:redstone"}, 4),
    "m113a_fuse_link": ([" I ", "FRF", " I "], {"I": "minecraft:iron_nugget", "F": "starcoretech:p58z_fuse", "R": "minecraft:redstone"}, 2),
    "m113a_hv_cable": ([" I ", "ICI", " I "], {"I": "starcoretech:m113a_insulator", "C": "minecraft:copper_ingot"}, 3),
    "m113a_busbar": ([" I ", "CCC", " I "], {"I": "starcoretech:m113a_insulator", "C": "minecraft:copper_ingot"}, 4),
    "m113a_contactor": (["OIO", "IRI", "OIO"], {"O": "starcoretech:p58z_coil", "I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, 1),
    "m113a_fuse_box": (["III", "FNF", "III"], {"I": "minecraft:iron_ingot", "F": "starcoretech:m113a_fuse_link", "N": "starcoretech:m113a_copper_bus"}, 1),
    "m113a_variac": (["IOI", "ORO", "IOI"], {"I": "minecraft:iron_ingot", "O": "starcoretech:p58z_coil", "R": "starcoretech:p58z_meter"}, 1),
    "m113a_electric_furnace": (["III", "IHI", "IFI"], {"I": "minecraft:iron_ingot", "H": "starcoretech:m113a_heating_wire", "F": "starcoretech:p58z_fuse"}, 1),
    "m113a_fan": ([" I ", "OMO", " I "], {"I": "minecraft:iron_ingot", "O": "starcoretech:p58z_coil", "M": "starcoretech:m113a_motor"}, 1),
    "m113a_fridge": (["IOI", "OBO", "IOI"], {"I": "minecraft:iron_ingot", "O": "starcoretech:p58z_coil", "B": "starcoretech:p58z_battery"}, 1),
    "m113a_pump": (["I I", "OMO", "I I"], {"I": "minecraft:iron_ingot", "O": "starcoretech:p58z_coil", "M": "starcoretech:m113a_motor"}, 1),
    "m113a_welder": (["IOI", "OMO", "IFI"], {"I": "minecraft:iron_ingot", "O": "starcoretech:p58z_coil", "M": "starcoretech:m113a_motor", "F": "starcoretech:p58z_fuse"}, 1),
    "m113a_crusher": (["IOI", "I I", "IMI"], {"I": "minecraft:iron_ingot", "O": "starcoretech:p58z_coil", "M": "starcoretech:m113a_motor"}, 1),
    "m113a_alarm": (["IRI", "RBR", "IRI"], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "B": "starcoretech:p58z_bulb"}, 1),
}

LANGS = {
    "zh_cn": ("高压输电线", "母线槽", "交流接触器", "熔断器盒", "自耦调压器", "电炉", "电风扇", "电冰箱", "电水泵", "电焊机", "粉碎机", "声光报警器", "高压绝缘子", "铜排", "电动机", "电热丝", "熔断片"),
    "en_us": ("High Voltage Cable", "Busbar Trunking", "AC Contactor", "Fuse Box", "Variac", "Electric Furnace", "Electric Fan", "Electric Fridge", "Electric Pump", "Electric Welder", "Crusher", "Sound-Light Alarm", "HV Insulator", "Copper Busbar", "Electric Motor", "Heating Wire", "Fuse Link"),
    "ja_jp": ("高圧送電線", "バスバー", "交流接触器", "ヒューズボックス", "スライダック", "電気炉", "電気扇風機", "電気冷蔵庫", "電動ポンプ", "電気溶接機", "粉砕機", "音光警報器", "高圧碍子", "銅バー", "電動機", "電熱線", "ヒューズリンク"),
    "ko_kr": ("고압 송전선", "부스바", "교류 접촉기", "퓨즈 박스", "자동 전압 조정기", "전기로", "선풍기", "전기 냉장고", "전동 펌프", "전기 용접기", "분쇄기", "음향 경보기", "고압 애자", "구리 부스바", "전동기", "발열선", "퓨즈 링크"),
    "fr_fr": ("Câble haute tension", "Jeu de barres", "Contacteur AC", "Boîtier à fusibles", "Varia", "Four électrique", "Ventilateur électrique", "Réfrigérateur électrique", "Pompe électrique", "Poste à souder", "Broyeur", "Sirène", "Isolateur HT", "Barre de cuivre", "Moteur électrique", "Fil chauffant", "Fusible"),
    "de_de": ("Hochspannungskabel", "Sammelschiene", "Wechselstromschütz", "Sicherungskasten", "Stelltransformator", "Elektroofen", "Elektrolüfter", "Elektrokühlschrank", "Elektropumpe", "Elektroschweißgerät", "Zerkleinerer", "Signalgeber", "Hochspannungsisolator", "Kupferschiene", "Elektromotor", "Heizdraht", "Sicherungseinsatz"),
    "ru_ru": ("Высоковольтный кабель", "Шинопровод", "Контактор", "Блок предохранителей", "Латр", "Электропечь", "Электровентилятор", "Электрохолодильник", "Электронасос", "Электросварка", "Дробилка", "Светозвуковой сигнализатор", "Изолятор", "Медная шина", "Электродвигатель", "Нагревательный провод", "Плавкая вставка"),
    "es_es": ("Cable de alta tensión", "Embarrado", "Contactor de CA", "Caja de fusibles", "Variac", "Horno eléctrico", "Ventilador eléctrico", "Frigorífico eléctrico", "Bomba eléctrica", "Soldadora eléctrica", "Trituradora", "Alarma sonora", "Aislador de AT", "Barra de cobre", "Motor eléctrico", "Hilo calefactor", "Fusible"),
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
        im, d = new_tex((150, 44, 40))
        for x in (2, 6, 10, 14):
            d.line([x, 2, x, 13], fill=(240, 200, 60, 255))
        d.line([3, 7, 6, 4], fill=(255, 250, 200, 255))
        d.line([6, 4, 9, 8], fill=(255, 250, 200, 255))
        d.line([9, 8, 12, 5], fill=(255, 250, 200, 255))
        return im
    if kind == 1:
        im, d = new_tex((206, 118, 52))
        for y in (3, 6, 9, 12):
            d.line([1, y, 14, y], fill=(250, 170, 90, 255))
            d.point((3, y), fill=(70, 44, 24, 255))
            d.point((12, y), fill=(70, 44, 24, 255))
        return im
    if kind == 2:
        im, d = new_tex((104, 112, 122))
        d.rectangle([3, 3, 12, 7], fill=(48, 54, 60, 255))
        d.line([4, 5, 11, 5], fill=(220, 170, 70, 255))
        d.line([4, 6, 11, 6], fill=(220, 170, 70, 255))
        d.rectangle([5, 9, 10, 13], fill=(228, 228, 222, 255))
        d.rectangle([7, 10, 8, 12], fill=(60, 190, 90, 255))
        return im
    if kind == 3:
        im, d = new_tex((186, 190, 196))
        d.rectangle([3, 3, 12, 10], fill=(24, 26, 30, 255))
        d.rectangle([7, 4, 8, 9], fill=(230, 220, 180, 255))
        d.point((8, 6), fill=(220, 70, 60, 255))
        d.rectangle([3, 12, 12, 12], fill=(90, 94, 100, 255))
        return im
    if kind == 4:
        im, d = new_tex((96, 132, 104))
        d.ellipse([3, 3, 12, 12], fill=(30, 34, 32, 255), outline=(60, 86, 66, 255))
        d.line([8, 8, 11, 5], fill=(240, 220, 80, 255))
        d.point((8, 8), fill=(230, 240, 230, 255))
        d.rectangle([2, 14, 5, 14], fill=(230, 200, 70, 255))
        return im
    if kind == 5:
        im, d = new_tex((84, 84, 90))
        d.rectangle([2, 3, 13, 12], fill=(34, 34, 38, 255))
        for y in (5, 7, 9):
            d.line([4, y, 11, y], fill=(255, 130, 40, 255))
            d.line([5, y, 10, y], fill=(255, 210, 120, 255))
        d.rectangle([7, 2, 8, 3], fill=(180, 180, 186, 255))
        return im
    return draw_block_b(kind)


def draw_block_b(kind):
    if kind == 6:
        im, d = new_tex((150, 178, 196))
        d.ellipse([3, 3, 12, 12], fill=(46, 54, 62, 255))
        for pt in ((8, 3), (12, 8), (8, 12), (4, 8)):
            d.line([8, 8, pt[0], pt[1]], fill=(220, 230, 240, 255))
        d.ellipse([6, 6, 9, 9], fill=(190, 200, 210, 255))
        return im
    if kind == 7:
        im, d = new_tex((226, 234, 238))
        d.rectangle([2, 2, 13, 13], outline=(168, 186, 196, 255))
        d.line([2, 8, 13, 8], fill=(168, 186, 196, 255))
        d.rectangle([12, 5, 12, 6], fill=(90, 140, 190, 255))
        d.rectangle([12, 10, 12, 11], fill=(90, 140, 190, 255))
        d.line([6, 4, 6, 6], fill=(120, 180, 220, 255))
        d.line([4, 5, 8, 5], fill=(120, 180, 220, 255))
        return im
    if kind == 8:
        im, d = new_tex((70, 116, 176))
        d.ellipse([3, 4, 12, 13], fill=(28, 48, 74, 255))
        d.line([8, 8, 8, 5], fill=(160, 206, 240, 255))
        d.line([8, 8, 11, 8], fill=(160, 206, 240, 255))
        d.line([8, 8, 8, 11], fill=(160, 206, 240, 255))
        d.line([8, 8, 5, 8], fill=(160, 206, 240, 255))
        d.point((8, 8), fill=(230, 244, 255, 255))
        d.point((7, 2), fill=(150, 210, 250, 255))
        return im
    if kind == 9:
        im, d = new_tex((96, 70, 150))
        d.rectangle([2, 6, 9, 12], fill=(40, 32, 60, 255))
        d.line([10, 8, 13, 5], fill=(250, 240, 180, 255))
        d.point((12, 4), fill=(255, 220, 120, 255))
        d.point((13, 7), fill=(255, 220, 120, 255))
        d.line([4, 3, 7, 3], fill=(190, 170, 240, 255))
        return im
    if kind == 10:
        im, d = new_tex((128, 100, 70))
        for x in range(2, 14, 3):
            d.line([x, 4, x + 1, 7], fill=(56, 44, 30, 255))
            d.line([x + 1, 7, x, 11], fill=(56, 44, 30, 255))
        d.rectangle([1, 3, 14, 3], fill=(170, 140, 100, 255))
        d.rectangle([1, 12, 14, 12], fill=(70, 54, 36, 255))
        return im
    if kind == 11:
        im, d = new_tex((170, 44, 40))
        d.rectangle([2, 7, 13, 13], fill=(70, 18, 18, 255))
        d.ellipse([4, 2, 11, 9], fill=(250, 210, 80, 255), outline=(190, 140, 40, 255))
        d.line([1, 1, 3, 3], fill=(255, 240, 160, 255))
        d.line([14, 1, 12, 3], fill=(255, 240, 160, 255))
        return im
    return draw_item(kind)


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == 20:
        d.rectangle([6, 4, 9, 12], fill=(140, 190, 220, 255))
        for y in (4, 7, 10):
            d.rectangle([5, y, 10, y + 1], fill=(100, 150, 190, 255))
        d.rectangle([6, 2, 9, 3], fill=(214, 132, 60, 255))
        d.rectangle([6, 13, 9, 14], fill=(214, 132, 60, 255))
        return im
    if kind == 21:
        d.rectangle([2, 5, 13, 9], fill=(224, 140, 62, 255), outline=(140, 80, 30, 255))
        d.point((4, 7), fill=(110, 62, 24, 255))
        d.point((10, 7), fill=(110, 62, 24, 255))
        return im
    if kind == 22:
        d.rectangle([3, 4, 12, 11], fill=(120, 128, 138, 255), outline=(70, 76, 84, 255))
        d.line([4, 6, 11, 6], fill=(214, 132, 60, 255))
        d.line([4, 9, 11, 9], fill=(214, 132, 60, 255))
        d.rectangle([12, 7, 14, 8], fill=(190, 196, 204, 255))
        return im
    if kind == 23:
        for i in range(11):
            import math
            x = 2 + i
            y = 8 + int(round(3 * math.sin(i * 1.2)))
            d.point((x, y), fill=(255, 120, 50, 255))
            d.point((x, y + 1), fill=(200, 70, 30, 255))
        d.point((1, 8), fill=(190, 190, 196, 255))
        d.point((14, 8), fill=(190, 190, 196, 255))
        return im
    if kind == 24:
        d.rectangle([3, 5, 12, 10], fill=(190, 220, 230, 210), outline=(120, 140, 150, 255))
        d.rectangle([2, 6, 3, 9], fill=(170, 176, 184, 255))
        d.rectangle([12, 6, 13, 9], fill=(170, 176, 184, 255))
        d.line([5, 8, 7, 6], fill=(210, 70, 60, 255))
        d.line([7, 6, 9, 9], fill=(210, 70, 60, 255))
        return im
    raise ValueError(kind)


def write_json(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def variants_for(bid):
    if bid == "m113a_fan":
        return {
            "facing=north": {"model": f"starcoretech:block/{bid}"},
            "facing=east": {"model": f"starcoretech:block/{bid}", "y": 90},
            "facing=south": {"model": f"starcoretech:block/{bid}", "y": 180},
            "facing=west": {"model": f"starcoretech:block/{bid}", "y": 270},
        }
    props = BOOL_PROPS.get(bid)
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
    for iid, zh, en, kind in ITEMS:
        draw_item(kind).save(os.path.join(AST, f"textures/item/{iid}.png"))
        write_json(os.path.join(AST, f"models/item/{iid}.json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"starcoretech:item/{iid}"},
        })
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
