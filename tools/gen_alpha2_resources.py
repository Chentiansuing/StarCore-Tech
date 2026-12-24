#!/usr/bin/env python3
"""Resources for 1.3 Alpha 2: 8 factory control blocks + 3 items (textures, models, blockstates, 11 recipes, 8 langs)."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("a2f_bus", "工厂总线", "Factory Bus", 0),
    ("a2f_dispatcher", "生产调度器", "Production Dispatcher", 1),
    ("a2f_telemetry", "四网遥测台", "Quad-Grid Telemetry", 2),
    ("a2f_relay", "优先继电器", "Priority Relay", 3),
    ("a2f_stock", "出货仓", "Outbound Depot", 4),
    ("a2f_order", "订单终端", "Order Terminal", 5),
    ("a2f_payroll", "自动结算台", "Auto Payroll", 6),
    ("a2f_safety", "安全联锁器", "Safety Interlock", 7),
]

ITEMS = [
    ("a2f_chip", "总控芯片", "Control Chip", 20),
    ("a2f_bus_module", "总线模块", "Bus Module", 21),
    ("a2f_contract", "电子合同", "E-Contract", 22),
]

RECIPES = {
    "a2f_chip": ([" R ", "GCG", " R "], {"R": "minecraft:redstone", "G": "minecraft:gold_ingot", "C": "starcoretech:t301a_thermocouple"}, 2),
    "a2f_bus_module": ([" C ", "CBC", " C "], {"C": "minecraft:copper_ingot", "B": "starcoretech:t301a_alloy_plate"}, 2),
    "a2f_contract": ([" G ", "PCP", " G "], {"G": "minecraft:gold_ingot", "P": "minecraft:paper", "C": "minecraft:redstone"}, 2),
    "a2f_bus": ([" I ", "BMB", " I "], {"I": "minecraft:iron_ingot", "B": "starcoretech:a2f_bus_module", "M": "minecraft:copper_ingot"}, 4),
    "a2f_dispatcher": ([" I ", "BCB", " I "], {"I": "minecraft:iron_ingot", "B": "starcoretech:a2f_bus_module", "C": "starcoretech:a2f_chip"}, 1),
    "a2f_telemetry": ([" G ", "GCG", " B "], {"G": "minecraft:glass", "C": "starcoretech:a2f_chip", "B": "starcoretech:a2f_bus_module"}, 1),
    "a2f_relay": ([" C ", "FCF", " C "], {"C": "minecraft:copper_ingot", "F": "starcoretech:p58z_fuse"}, 2),
    "a2f_stock": (["IBI", "ICI", "III"], {"I": "minecraft:iron_ingot", "B": "starcoretech:a2f_bus_module", "C": "minecraft:chest"}, 1),
    "a2f_order": ([" G ", "DCP", " G "], {"G": "minecraft:gold_ingot", "D": "starcoretech:a2f_contract", "C": "starcoretech:a2f_chip", "P": "starcoretech:a2f_bus_module"}, 1),
    "a2f_payroll": ([" G ", "ICI", " B "], {"G": "minecraft:gold_ingot", "I": "minecraft:iron_ingot", "C": "starcoretech:a2f_chip", "B": "starcoretech:a2f_bus_module"}, 1),
    "a2f_safety": ([" R ", "ICI", " R "], {"R": "minecraft:redstone", "I": "minecraft:iron_ingot", "C": "starcoretech:a2f_chip"}, 1),
}

LANGS = {
    "zh_cn": ("工厂总线", "生产调度器", "四网遥测台", "优先继电器", "出货仓", "订单终端", "自动结算台", "安全联锁器", "总控芯片", "总线模块", "电子合同"),
    "en_us": ("Factory Bus", "Production Dispatcher", "Quad-Grid Telemetry", "Priority Relay", "Outbound Depot", "Order Terminal", "Auto Payroll", "Safety Interlock", "Control Chip", "Bus Module", "E-Contract"),
    "ja_jp": ("ファクトリーバス", "生産ディスパッチャー", "四網テレメトリ", "優先リレー", "出荷倉庫", "注文端末", "自動精算台", "安全インターロック", "制御チップ", "バスモジュール", "電子契約"),
    "ko_kr": ("공장 버스", "생산 디스패처", "4망 텔레메트리", "우선 릴레이", "출하 창고", "주문 단말", "자동 정산대", "안전 인터록", "제어 칩", "버스 모듈", "전자 계약서"),
    "fr_fr": ("Bus d'usine", "Répartiteur de production", "Télémétrie quadruple réseau", "Relais prioritaire", "Entrepôt d'expédition", "Terminal de commande", "Paie automatique", "Verrouillage de sécurité", "Puce de contrôle", "Module de bus", "Contrat électronique"),
    "de_de": ("Fabrikbus", "Produktionsdisponent", "Viernetz-Telemetrie", "Prioritätsrelais", "Versandlager", "Auftragsterminal", "Automatische Abrechnung", "Sicherheitsverriegelung", "Steuerchip", "Busmodul", "Elektronischer Vertrag"),
    "ru_ru": ("Заводская шина", "Диспетчер производства", "Телеметрия четырёх сетей", "Приоритетное реле", "Склад отгрузки", "Терминал заказов", "Авторасчёт", "Безопасностная блокировка", "Контрольный чип", "Модуль шины", "Электронный контракт"),
    "es_es": ("Bus de fábrica", "Despachador de producción", "Telemetría de cuatro redes", "Relé prioritario", "Almacén de salida", "Terminal de pedidos", "Nómina automática", "Enclavamiento de seguridad", "Chip de control", "Módulo de bus", "Contrato electrónico"),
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
        im, d = new_tex((70, 122, 168))
        for x in (0, 5, 10, 15):
            d.line([x, 0, x, 15], fill=(168, 216, 246, 255))
        d.line([0, 7, 15, 7], fill=(250, 210, 90, 255))
        d.line([0, 8, 15, 8], fill=(40, 66, 96, 255))
        return im
    if kind == 1:
        im, d = new_tex((56, 108, 132))
        d.rectangle([2, 2, 13, 13], fill=(20, 32, 44, 255))
        for y in (4, 7, 10):
            d.line([4, y, 11, y], fill=(110, 230, 240, 255))
        d.point((11, 12), fill=(250, 210, 80, 255))
        return im
    if kind == 2:
        im, d = new_tex((52, 86, 156))
        d.rectangle([2, 3, 13, 12], fill=(18, 28, 54, 255))
        for i, x in enumerate((4, 7, 10)):
            d.rectangle([x, 5 + (i % 2), x + 1, 10], fill=(120, 220, 255, 255))
        return im
    if kind == 3:
        im, d = new_tex((192, 122, 54))
        d.rectangle([2, 2, 13, 13], fill=(76, 66, 60, 255))
        d.line([4, 11, 11, 4], fill=(250, 214, 96, 255))
        d.line([11, 11, 4, 4], fill=(120, 210, 240, 255))
        d.ellipse([6, 6, 9, 9], fill=(240, 244, 248, 255))
        return im
    if kind == 4:
        im, d = new_tex((132, 138, 146))
        d.rectangle([2, 4, 13, 13], fill=(108, 78, 48, 255))
        d.line([2, 8, 13, 8], fill=(210, 180, 130, 255))
        d.line([7, 4, 7, 13], fill=(74, 52, 34, 255))
        d.rectangle([5, 1, 10, 3], fill=(92, 214, 196, 255))
        return im
    if kind == 5:
        im, d = new_tex((196, 166, 74))
        d.rectangle([2, 2, 13, 13], fill=(46, 42, 44, 255))
        for y in (4, 7, 10):
            d.line([4, y, 11, y], fill=(238, 224, 160, 255))
        d.rectangle([9, 11, 12, 13], fill=(120, 230, 150, 255))
        return im
    if kind == 6:
        im, d = new_tex((104, 162, 96))
        d.rectangle([3, 2, 12, 13], fill=(52, 70, 56, 255))
        for y in (4, 7, 10):
            d.ellipse([5, y, 10, y + 2], fill=(180, 240, 170, 255))
        d.line([2, 13, 13, 13], fill=(220, 190, 90, 255))
        return im
    if kind == 7:
        im, d = new_tex((182, 68, 62))
        d.rectangle([2, 2, 13, 13], fill=(56, 48, 48, 255))
        d.polygon([(8, 4), (12, 11), (4, 11)], fill=(250, 206, 70, 255))
        d.line([8, 6, 8, 9], fill=(50, 40, 36, 255))
        d.point((8, 10), fill=(50, 40, 36, 255))
        return im
    return draw_item(kind)


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == 20:
        d.rectangle([3, 3, 12, 12], fill=(36, 42, 52, 255), outline=(120, 210, 240, 255))
        for x in (5, 8, 11):
            d.line([x, 5, x, 10], fill=(220, 190, 90, 255))
        return im
    if kind == 21:
        d.rectangle([1, 6, 14, 9], fill=(90, 172, 220, 255), outline=(40, 82, 118, 255))
        d.rectangle([6, 4, 9, 11], fill=(220, 180, 80, 255))
        return im
    if kind == 22:
        d.rectangle([3, 2, 12, 13], fill=(238, 232, 210, 255), outline=(140, 124, 90, 255))
        for y in (5, 7, 9):
            d.line([5, y, 10, y], fill=(100, 108, 120, 255))
        d.ellipse([9, 10, 12, 13], fill=(210, 70, 60, 255))
        return im
    raise ValueError(kind)


def write_json(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def main():
    for sub in ("blockstates", "models/block", "models/item", "textures/block", "textures/item"):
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
