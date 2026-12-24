#!/usr/bin/env python3
"""Resources for build 301a: 12 thermal/metallurgy blocks + 7 items (textures, blockstates, models, 16 recipes, 8 langs)."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("t301a_heat_pipe", "导热管", "Heat Pipe", 0),
    ("t301a_heat_valve", "热闸阀", "Heat Valve", 1),
    ("t301a_heat_reservoir", "蓄热器", "Heat Reservoir", 2),
    ("t301a_pyrometer", "高温计", "Pyrometer", 3),
    ("t301a_arc_furnace", "电弧炉", "Arc Furnace", 4),
    ("t301a_induction_furnace", "感应炉", "Induction Furnace", 5),
    ("t301a_heat_exchanger", "热交换器", "Heat Exchanger", 6),
    ("t301a_thermoelectric", "热电发电机", "Thermoelectric Generator", 7),
    ("t301a_quench_furnace", "淬火炉", "Quench Furnace", 8),
    ("t301a_refinery", "合金精炼炉", "Alloy Refinery", 9),
    ("t301a_chemical_reactor", "化工反应釜", "Chemical Reactor", 10),
    ("t301a_distillation_tower", "蒸馏塔", "Distillation Tower", 11),
]

ITEMS = [
    ("t301a_refractory_brick", "耐火砖", "Refractory Brick", 20),
    ("t301a_heating_coil", "加热线圈", "Heating Coil", 21),
    ("t301a_thermocouple", "热电偶", "Thermocouple", 22),
    ("t301a_catalyst", "催化剂", "Catalyst", 23),
    ("t301a_steel_ingot", "淬火钢锭", "Quenched Steel Ingot", 24),
    ("t301a_alloy_plate", "热工合金板", "Thermal Alloy Plate", 25),
    ("t301a_polymer", "聚合物颗粒", "Polymer Pellet", 26),
]

BOOL_PROPS = {"t301a_heat_valve": ("open",)}
FACING_PROPS = {"t301a_arc_furnace", "t301a_induction_furnace", "t301a_heat_exchanger",
                "t301a_quench_furnace", "t301a_refinery", "t301a_chemical_reactor",
                "t301a_distillation_tower"}

RECIPES = {
    "t301a_refractory_brick": ([" B ", "BMB", " B "], {"B": "minecraft:bricks", "M": "minecraft:magma_cream"}, 2),
    "t301a_heating_coil": ([" C ", "CBC", " C "], {"C": "minecraft:copper_ingot", "B": "minecraft:blaze_rod"}, 2),
    "t301a_thermocouple": ([" G ", "GCG", " G "], {"G": "minecraft:gold_ingot", "C": "minecraft:copper_ingot"}, 2),
    "t301a_catalyst": ([" I ", "IRI", " I "], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, 2),
    "t301a_heat_pipe": (["   ", "III", "   "], {"I": "minecraft:copper_ingot"}, 6),
    "t301a_heat_valve": ([" I ", "RIR", " I "], {"I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, 2),
    "t301a_heat_reservoir": (["III", "BRB", "III"], {"I": "minecraft:iron_ingot", "B": "starcoretech:t301a_refractory_brick", "R": "minecraft:redstone"}, 1),
    "t301a_pyrometer": ([" G ", "GTG", " G "], {"G": "minecraft:gold_ingot", "T": "starcoretech:t301a_thermocouple"}, 2),
    "t301a_arc_furnace": (["RRR", "IHI", "IFI"], {"R": "starcoretech:t301a_refractory_brick", "I": "minecraft:iron_ingot", "H": "starcoretech:t301a_heating_coil", "F": "starcoretech:p58z_fuse"}, 1),
    "t301a_induction_furnace": (["RRR", "ICI", "IFI"], {"R": "starcoretech:t301a_refractory_brick", "I": "minecraft:iron_ingot", "C": "starcoretech:t301a_heating_coil", "F": "starcoretech:p58z_fuse"}, 1),
    "t301a_heat_exchanger": (["HHH", "SPS", "HHH"], {"H": "starcoretech:f220b_heat_core", "S": "starcoretech:f220b_seal", "P": "starcoretech:f220b_pipe"}, 1),
    "t301a_thermoelectric": ([" T ", "TIT", " T "], {"T": "starcoretech:t301a_thermocouple", "I": "minecraft:copper_ingot"}, 1),
    "t301a_quench_furnace": (["RRR", "IHI", "ISI"], {"R": "starcoretech:t301a_refractory_brick", "I": "minecraft:iron_ingot", "H": "starcoretech:t301a_heating_coil", "S": "starcoretech:f220b_seal"}, 1),
    "t301a_refinery": (["RRR", "HCH", "RRR"], {"R": "starcoretech:t301a_refractory_brick", "H": "starcoretech:t301a_heating_coil", "C": "minecraft:cauldron"}, 1),
    "t301a_chemical_reactor": ([" G ", "CMC", " G "], {"G": "minecraft:glass", "C": "minecraft:copper_ingot", "M": "starcoretech:t301a_catalyst"}, 1),
    "t301a_distillation_tower": (["III", "GCG", "III"], {"I": "minecraft:iron_ingot", "G": "minecraft:glass", "C": "minecraft:copper_ingot"}, 1),
}

LANGS = {
    "zh_cn": ("导热管", "热闸阀", "蓄热器", "高温计", "电弧炉", "感应炉", "热交换器", "热电发电机", "淬火炉", "合金精炼炉", "化工反应釜", "蒸馏塔", "耐火砖", "加热线圈", "热电偶", "催化剂", "淬火钢锭", "热工合金板", "聚合物颗粒"),
    "en_us": ("Heat Pipe", "Heat Valve", "Heat Reservoir", "Pyrometer", "Arc Furnace", "Induction Furnace", "Heat Exchanger", "Thermoelectric Generator", "Quench Furnace", "Alloy Refinery", "Chemical Reactor", "Distillation Tower", "Refractory Brick", "Heating Coil", "Thermocouple", "Catalyst", "Quenched Steel Ingot", "Thermal Alloy Plate", "Polymer Pellet"),
    "ja_jp": ("伝熱管", "熱バルブ", "蓄熱器", "高温計", "アーク炉", "誘導炉", "熱交換器", "熱電発電機", "焼入れ炉", "合金精錬炉", "化学反応釜", "蒸留塔", "耐火レンガ", "加熱コイル", "熱電対", "触媒", "焼入れ鋼インゴット", "熱工合金板", "ポリマーペレット"),
    "ko_kr": ("전열관", "열 밸브", "축열기", "고온계", "아크로", "유도로", "열교환기", "열전 발전기", "담금질로", "합금 정련로", "화학 반응기", "증류탑", "내화 벽돌", "가열 코일", "열전대", "촉매", "담금질 강괴", "열공 합금판", "폴리머 펠릿"),
    "fr_fr": ("Caloduc", "Vanne thermique", "Accumulateur de chaleur", "Pyromètre", "Four à arc", "Four à induction", "Échangeur de chaleur", "Générateur thermoélectrique", "Four de trempe", "Raffinerie d'alliage", "Réacteur chimique", "Colonne de distillation", "Brique réfractaire", "Bobine chauffante", "Thermocouple", "Catalyseur", "Lingot d'acier trempé", "Plaque d'alliage thermique", "Granulé de polymère"),
    "de_de": ("Wärmerohr", "Wärmeventil", "Wärmespeicher", "Pyrometer", "Lichtbogenofen", "Induktionsofen", "Wärmetauscher", "Thermoelektrischer Generator", "Abschreckofen", "Legierungsraffinerie", "Chemiereaktor", "Destillationsturm", "Schamottstein", "Heizspule", "Thermoelement", "Katalysator", "Gehärteter Stahlbarren", "Thermische Legierungsplatte", "Polymerpellet"),
    "ru_ru": ("Тепловая труба", "Тепловой клапан", "Теплоаккумулятор", "Пирометр", "Дуговая печь", "Индукционная печь", "Теплообменник", "Термоэлектрогенератор", "Закалочная печь", "Рафинировочная печь", "Химический реактор", "Ректификационная колонна", "Огнеупорный кирпич", "Нагревательная спираль", "Термопара", "Катализатор", "Закалённый стальной слиток", "Термическая плита сплава", "Полимерные гранулы"),
    "es_es": ("Tubo de calor", "Válvula térmica", "Acumulador de calor", "Pirómetro", "Horno de arco", "Horno de inducción", "Intercambiador de calor", "Generador termoeléctrico", "Horno de temple", "Refinería de aleaciones", "Reactor químico", "Torre de destilación", "Ladrillo refractario", "Bobina calefactora", "Termopar", "Catalizador", "Lingote de acero templado", "Placa de aleación térmica", "Gránulo de polímero"),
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
        im, d = new_tex((122, 128, 136))
        d.rectangle([0, 5, 15, 10], fill=(196, 96, 40, 255))
        d.line([0, 7, 15, 7], fill=(250, 190, 90, 255))
        for x in (0, 5, 10, 15):
            d.line([x, 4, x, 11], fill=(210, 216, 224, 255))
        return im
    if kind == 1:
        im, d = new_tex((178, 74, 52))
        d.rectangle([0, 6, 15, 9], fill=(96, 102, 110, 255))
        d.line([4, 4, 11, 11], fill=(250, 226, 190, 255))
        d.line([4, 11, 11, 4], fill=(250, 226, 190, 255))
        return im
    if kind == 2:
        im, d = new_tex((150, 154, 160))
        for y in (2, 13):
            d.line([1, y, 14, y], fill=(90, 94, 100, 255))
        d.rectangle([4, 4, 11, 12], fill=(52, 46, 44, 255))
        for y in (5, 7, 9, 11):
            d.line([5, y, 10, y], fill=(255, 140, 40, 255))
        return im
    if kind == 3:
        im, d = new_tex((186, 178, 150))
        d.ellipse([3, 3, 12, 12], fill=(240, 238, 228, 255), outline=(80, 74, 62, 255))
        d.line([8, 8, 11, 5], fill=(210, 60, 50, 255))
        d.point((8, 8), fill=(40, 40, 44, 255))
        return im
    if kind == 4:
        im, d = new_tex((78, 74, 72))
        d.rectangle([2, 5, 13, 13], fill=(44, 40, 38, 255))
        d.rectangle([7, 1, 8, 6], fill=(200, 196, 190, 255))
        d.line([4, 8, 11, 8], fill=(255, 210, 80, 255))
        d.line([5, 10, 10, 10], fill=(255, 140, 40, 255))
        d.point((7, 8), fill=(255, 255, 230, 255))
        return im
    if kind == 5:
        im, d = new_tex((160, 96, 64))
        d.rectangle([2, 3, 13, 13], fill=(70, 54, 44, 255))
        for y in (5, 8, 11):
            d.line([3, y, 12, y], fill=(250, 190, 70, 255))
        d.line([7, 2, 7, 13], fill=(210, 150, 60, 255))
        return im
    im = draw_block_b(kind)
    return im


def draw_block_b(kind):
    if kind == 6:
        im, d = new_tex((88, 128, 168))
        for x in range(2, 14, 3):
            d.rectangle([x, 3, x + 1, 12], fill=(230, 150, 70, 255))
            d.point((x + 1, 6), fill=(160, 214, 250, 255))
        d.line([1, 13, 14, 13], fill=(50, 70, 96, 255))
        return im
    if kind == 7:
        im, d = new_tex((118, 84, 156))
        d.rectangle([3, 3, 7, 12], fill=(80, 96, 160, 255))
        d.rectangle([8, 3, 12, 12], fill=(176, 96, 86, 255))
        d.line([7, 4, 7, 11], fill=(240, 230, 180, 255))
        d.line([8, 4, 8, 11], fill=(240, 230, 180, 255))
        return im
    if kind == 8:
        im, d = new_tex((92, 156, 168))
        d.rectangle([2, 7, 13, 13], fill=(40, 98, 140, 255))
        for x in (4, 7, 10):
            d.line([x, 3, x, 6], fill=(232, 240, 244, 255))
        d.line([2, 7, 13, 7], fill=(220, 230, 236, 255))
        return im
    if kind == 9:
        im, d = new_tex((148, 62, 58))
        d.rectangle([3, 4, 12, 12], fill=(58, 48, 46, 255))
        d.rectangle([4, 5, 11, 7], fill=(190, 200, 212, 255))
        d.point((5, 6), fill=(255, 255, 255, 255))
        d.line([4, 10, 11, 10], fill=(255, 160, 70, 255))
        return im
    if kind == 10:
        im, d = new_tex((110, 158, 92))
        d.rectangle([2, 3, 13, 13], fill=(38, 58, 44, 255))
        for x, y in ((5, 7), (8, 10), (10, 6), (6, 11)):
            d.ellipse([x, y, x + 2, y + 2], fill=(140, 230, 170, 255))
        return im
    if kind == 11:
        im, d = new_tex((196, 200, 204))
        d.rectangle([4, 1, 11, 14], fill=(120, 128, 138, 255))
        for y in (3, 6, 9, 12):
            d.line([5, y, 10, y], fill=(160, 210, 240, 255))
        d.point((7, 2), fill=(240, 180, 80, 255))
        return im
    return draw_item(kind)


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == 20:
        d.rectangle([2, 4, 13, 10], fill=(170, 96, 74, 255), outline=(110, 60, 46, 255))
        d.line([2, 7, 13, 7], fill=(214, 150, 120, 255))
        return im
    if kind == 21:
        for y in (3, 6, 9, 12):
            d.ellipse([4, y - 1, 11, y + 2], outline=(210, 130, 60, 255))
        d.line([8, 2, 8, 14], fill=(170, 176, 186, 255))
        return im
    if kind == 22:
        d.line([3, 12, 8, 4], fill=(200, 170, 70, 255))
        d.line([8, 4, 13, 12], fill=(190, 90, 80, 255))
        d.ellipse([6, 6, 9, 9], fill=(60, 60, 66, 255))
        return im
    if kind == 23:
        d.ellipse([4, 4, 11, 11], fill=(120, 210, 130, 255), outline=(60, 120, 80, 255))
        d.point((6, 6), fill=(240, 255, 240, 255))
        d.point((9, 9), fill=(50, 90, 60, 255))
        return im
    if kind == 24:
        d.polygon([(2, 9), (6, 5), (13, 5), (14, 9), (10, 13), (3, 13)], fill=(176, 184, 196, 255), outline=(96, 104, 116, 255))
        d.line([5, 7, 11, 7], fill=(240, 244, 250, 255))
        d.line([4, 11, 10, 11], fill=(128, 136, 148, 255))
        return im
    if kind == 25:
        d.rectangle([2, 4, 13, 11], fill=(150, 170, 196, 255), outline=(84, 102, 126, 255))
        d.line([3, 5, 12, 5], fill=(250, 210, 120, 255))
        d.line([3, 10, 12, 10], fill=(90, 108, 132, 255))
        return im
    if kind == 26:
        for x, y in ((4, 4), (9, 5), (6, 9), (10, 10)):
            d.ellipse([x, y, x + 3, y + 3], fill=(150, 226, 170, 255), outline=(84, 150, 104, 255))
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
