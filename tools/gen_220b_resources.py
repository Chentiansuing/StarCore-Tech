#!/usr/bin/env python3
"""Resources for build 220b: 12 fluid/steam blocks + 4 items (textures, blockstates, models, recipes, 8 langs)."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("f220b_pipe", "流体管道", "Fluid Pipe", 0),
    ("f220b_tank", "储液罐", "Fluid Tank", 1),
    ("f220b_valve", "阀门", "Valve", 2),
    ("f220b_pump", "电动泵", "Electric Pump", 3),
    ("f220b_gauge", "压力表", "Pressure Gauge", 4),
    ("f220b_filter", "流体过滤器", "Fluid Filter", 5),
    ("f220b_boiler", "蒸汽锅炉", "Steam Boiler", 6),
    ("f220b_turbine", "蒸汽轮机", "Steam Turbine", 7),
    ("f220b_condenser", "冷凝器", "Condenser", 8),
    ("f220b_mixer", "电解混合器", "Electrolytic Mixer", 9),
    ("f220b_cooler", "冷却塔", "Cooling Tower", 10),
    ("f220b_dispenser", "灌装机", "Fluid Dispenser", 11),
]

ITEMS = [
    ("f220b_seal", "密封件", "Seal", 20),
    ("f220b_impeller", "叶轮", "Impeller", 21),
    ("f220b_heat_core", "换热芯", "Heat Exchanger Core", 22),
    ("f220b_gauge_glass", "表盘玻璃", "Gauge Glass", 23),
]

BOOL_PROPS = {"f220b_valve": ("open",)}
FACING_PROPS = {"f220b_boiler", "f220b_turbine", "f220b_condenser", "f220b_mixer", "f220b_cooler"}

RECIPES = {
    "f220b_seal": ([" R ", "ICI", " R "], {"R": "minecraft:redstone", "I": "minecraft:iron_nugget", "C": "minecraft:copper_ingot"}, 2),
    "f220b_impeller": ([" I ", "ICI", " I "], {"I": "minecraft:iron_ingot", "C": "minecraft:copper_ingot"}, 2),
    "f220b_heat_core": (["OOO", "CFC", "OOO"], {"O": "starcoretech:p58z_coil", "C": "minecraft:copper_ingot", "F": "starcoretech:p58z_fuse"}, 1),
    "f220b_gauge_glass": ([" G ", "GRG", " G "], {"G": "minecraft:glass", "R": "minecraft:redstone"}, 2),
    "f220b_pipe": (["   ", "SSS", "   "], {"S": "starcoretech:f220b_seal"}, 6),
    "f220b_tank": (["III", "SIS", "III"], {"I": "minecraft:iron_ingot", "S": "starcoretech:f220b_seal"}, 1),
    "f220b_valve": ([" I ", "SIS", " I "], {"I": "minecraft:iron_ingot", "S": "starcoretech:f220b_seal"}, 2),
    "f220b_pump": ([" I ", "IMI", "S S"], {"I": "minecraft:iron_ingot", "M": "starcoretech:m113a_motor", "S": "starcoretech:f220b_seal"}, 1),
    "f220b_gauge": ([" I ", "IGI", " I "], {"I": "minecraft:iron_ingot", "G": "starcoretech:f220b_gauge_glass"}, 2),
    "f220b_filter": ([" S ", "GCG", " S "], {"S": "starcoretech:f220b_seal", "G": "minecraft:glass", "C": "minecraft:copper_ingot"}, 1),
    "f220b_boiler": (["HHH", "IHI", "IFI"], {"H": "starcoretech:f220b_heat_core", "I": "minecraft:iron_ingot", "F": "starcoretech:p58z_fuse"}, 1),
    "f220b_turbine": (["III", "IMI", "III"], {"I": "minecraft:iron_ingot", "M": "starcoretech:m113a_motor"}, 1),
    "f220b_condenser": (["HHH", "SIS", "III"], {"H": "starcoretech:f220b_heat_core", "S": "starcoretech:f220b_seal", "I": "minecraft:iron_ingot"}, 1),
    "f220b_mixer": ([" G ", "CMI", " S "], {"G": "starcoretech:f220b_gauge_glass", "C": "minecraft:copper_ingot", "M": "starcoretech:m113a_motor", "I": "minecraft:iron_ingot", "S": "starcoretech:f220b_seal"}, 1),
    "f220b_cooler": ([" I ", "HMH", " S "], {"I": "minecraft:iron_ingot", "H": "starcoretech:f220b_heat_core", "M": "starcoretech:m113a_motor", "S": "starcoretech:f220b_seal"}, 1),
    "f220b_dispenser": ([" I ", "GIG", " S "], {"I": "minecraft:iron_ingot", "G": "starcoretech:f220b_gauge_glass", "S": "starcoretech:f220b_seal"}, 1),
}

LANGS = {
    "zh_cn": ("流体管道", "储液罐", "阀门", "电动泵", "压力表", "流体过滤器", "蒸汽锅炉", "蒸汽轮机", "冷凝器", "电解混合器", "冷却塔", "灌装机", "密封件", "叶轮", "换热芯", "表盘玻璃"),
    "en_us": ("Fluid Pipe", "Fluid Tank", "Valve", "Electric Pump", "Pressure Gauge", "Fluid Filter", "Steam Boiler", "Steam Turbine", "Condenser", "Electrolytic Mixer", "Cooling Tower", "Fluid Dispenser", "Seal", "Impeller", "Heat Exchanger Core", "Gauge Glass"),
    "ja_jp": ("流体パイプ", "貯液タンク", "バルブ", "電動ポンプ", "圧力計", "流体フィルター", "蒸気ボイラー", "蒸気タービン", "復水器", "電解ミキサー", "冷却塔", "充填機", "シール", "インペラ", "熱交換コア", "計器ガラス"),
    "ko_kr": ("유체 파이프", "저액 탱크", "밸브", "전동 펌프", "압력계", "유체 필터", "증기 보일러", "증기 터빈", "응축기", "전해 혼합기", "냉각탑", "충전기", "씰", "임펠러", "열교환 코어", "계기 유리"),
    "fr_fr": ("Tuyau de fluide", "Réservoir", "Vanne", "Pompe électrique", "Manomètre", "Filtre à fluide", "Chaudière à vapeur", "Turbine à vapeur", "Condenseur", "Mélangeur électrolytique", "Tour de refroidissement", "Distributeur", "Joint", "Rotor", "Noyau d'échange", "Verre de jauge"),
    "de_de": ("Fluidrohr", "Vorratstank", "Ventil", "Elektropumpe", "Druckmesser", "Fluidfilter", "Dampfkessel", "Dampfturbine", "Kondensator", "Elektromischer", "Kühlturm", "Abfüllmaschine", "Dichtung", "Laufrad", "Wärmetauscherkern", "Messglas"),
    "ru_ru": ("Трубопровод", "Бак для жидкости", "Клапан", "Электронасос", "Манометр", "Фильтр жидкости", "Паровой котёл", "Паровая турбина", "Конденсатор", "Электролитный смеситель", "Градирня", "Розливочная машина", "Уплотнение", "Крыльчатка", "Теплообменник", "Стекло манометра"),
    "es_es": ("Tubería de fluido", "Depósito", "Válvula", "Bomba eléctrica", "Manómetro", "Filtro de fluido", "Caldera de vapor", "Turbina de vapor", "Condensador", "Mezclador electrolítico", "Torre de refrigeración", "Dispensador", "Junta", "Rodete", "Núcleo térmico", "Cristal de manómetro"),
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
        im, d = new_tex((126, 132, 140))
        d.rectangle([0, 5, 15, 10], fill=(74, 128, 190, 255))
        for x in (0, 5, 10, 15):
            d.line([x, 4, x, 11], fill=(190, 196, 204, 255))
        return im
    if kind == 1:
        im, d = new_tex((168, 174, 182))
        for y in (3, 8, 13):
            d.line([2, y, 13, y], fill=(110, 116, 124, 255))
        d.rectangle([4, 4, 11, 12], fill=(60, 130, 200, 255))
        d.line([5, 5, 5, 11], fill=(150, 205, 245, 255))
        return im
    if kind == 2:
        im, d = new_tex((172, 66, 58))
        d.rectangle([0, 5, 15, 10], fill=(90, 96, 104, 255))
        d.line([3, 4, 12, 11], fill=(230, 230, 224, 255))
        d.line([3, 11, 12, 4], fill=(230, 230, 224, 255))
        return im
    if kind == 3:
        im, d = new_tex((64, 108, 176))
        d.ellipse([3, 4, 12, 13], fill=(28, 48, 74, 255))
        for pt in ((8, 5), (11, 8), (8, 11), (5, 8)):
            d.line([8, 8, pt[0], pt[1]], fill=(160, 210, 245, 255))
        d.point((1, 2), fill=(240, 210, 70, 255))
        return im
    if kind == 4:
        im, d = new_tex((152, 176, 138))
        d.ellipse([3, 3, 12, 12], fill=(236, 236, 230, 255), outline=(80, 90, 78, 255))
        d.line([8, 8, 11, 5], fill=(210, 70, 60, 255))
        d.point((8, 8), fill=(40, 44, 48, 255))
        return im
    if kind == 5:
        im, d = new_tex((124, 84, 156))
        d.rectangle([1, 5, 14, 10], fill=(60, 64, 72, 255))
        for x in (3, 6, 9, 12):
            d.line([x, 6, x, 9], fill=(150, 220, 240, 255))
        return im
    return draw_block_b(kind)


def draw_block_b(kind):
    if kind == 6:
        im, d = new_tex((176, 88, 42))
        d.rectangle([2, 3, 13, 13], fill=(64, 52, 46, 255))
        for y in (5, 8, 11):
            d.line([4, y, 11, y], fill=(255, 140, 50, 255))
        d.rectangle([6, 1, 9, 3], fill=(220, 220, 226, 255))
        return im
    if kind == 7:
        im, d = new_tex((132, 54, 48))
        d.ellipse([2, 4, 13, 13], fill=(52, 52, 58, 255), outline=(200, 180, 90, 255))
        for pt in ((8, 5), (12, 8), (8, 12), (4, 8)):
            d.line([8, 8, pt[0], pt[1]], fill=(230, 200, 110, 255))
        d.point((8, 8), fill=(240, 240, 240, 255))
        return im
    if kind == 8:
        im, d = new_tex((96, 134, 178))
        for x in (2, 5, 8, 11, 14):
            d.line([x, 2, x, 13], fill=(210, 232, 248, 255))
            d.point((x + 1, 4), fill=(120, 200, 240, 255))
        d.rectangle([2, 13, 13, 14], fill=(50, 74, 100, 255))
        return im
    if kind == 9:
        im, d = new_tex((186, 168, 62))
        d.rectangle([2, 3, 13, 12], fill=(44, 48, 52, 255))
        d.ellipse([4, 5, 11, 10], fill=(110, 220, 180, 255))
        d.point((6, 7), fill=(240, 250, 240, 255))
        d.point((9, 8), fill=(240, 250, 240, 255))
        return im
    if kind == 10:
        im, d = new_tex((140, 178, 194))
        for y in (3, 6, 9, 12):
            d.line([2, y, 13, y], fill=(230, 242, 248, 255))
        d.rectangle([6, 2, 9, 13], fill=(70, 110, 150, 255))
        d.point((7, 4), fill=(220, 240, 255, 255))
        return im
    if kind == 11:
        im, d = new_tex((222, 224, 220))
        d.rectangle([3, 3, 12, 12], fill=(56, 62, 70, 255))
        d.rectangle([6, 5, 9, 11], fill=(90, 160, 220, 255))
        d.rectangle([12, 6, 13, 9], fill=(210, 180, 70, 255))
        return im
    return draw_item(kind)


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == 20:
        d.ellipse([3, 3, 12, 12], outline=(110, 116, 124, 255), width=3)
        d.ellipse([5, 5, 10, 10], fill=(190, 196, 204, 255))
        return im
    if kind == 21:
        d.line([8, 8, 3, 3], fill=(170, 176, 184, 255))
        d.line([8, 8, 13, 3], fill=(170, 176, 184, 255))
        d.line([8, 8, 3, 13], fill=(170, 176, 184, 255))
        d.line([8, 8, 13, 13], fill=(170, 176, 184, 255))
        d.ellipse([5, 5, 10, 10], fill=(220, 160, 70, 255))
        return im
    if kind == 22:
        d.rectangle([3, 4, 12, 11], fill=(180, 110, 50, 255))
        for y in (5, 7, 9):
            d.line([4, y, 11, y], fill=(250, 180, 90, 255))
        return im
    if kind == 23:
        d.ellipse([4, 4, 11, 11], fill=(210, 236, 248, 220), outline=(120, 132, 140, 255))
        d.line([8, 8, 10, 6], fill=(210, 70, 60, 255))
        return im
    raise ValueError(kind)


def write_json(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def variants_for(bid):
    if bid in FACING_PROPS:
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
