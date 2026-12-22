#!/usr/bin/env python3
"""Resources for build 177a: 10 economy blocks (textures, blockstates, models, recipes, 8 langs)."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("e177a_bank", "银行终端", "Bank Terminal", 0),
    ("e177a_market", "交易所终端", "Market Terminal", 1),
    ("e177a_vendor", "自动贩卖机", "Vending Machine", 2),
    ("e177a_lender", "信贷终端", "Loan Terminal", 3),
    ("e177a_tax", "税务终端", "Tax Office", 4),
    ("e177a_vault", "金库", "Vault", 5),
    ("e177a_price_board", "行情板", "Price Board", 6),
    ("e177a_payroll", "工资终端", "Payroll Terminal", 7),
    ("e177a_auction", "拍卖行", "Auction House", 8),
    ("e177a_mint", "铸币机", "Mint", 9),
]

BOOL_PROPS = {"e177a_price_board": ("rising",)}

RECIPES = {
    "e177a_bank": (["III", "CGC", "III"], {"I": "minecraft:iron_ingot", "C": "starcoretech:corp_coin", "G": "minecraft:gold_ingot"}, 1),
    "e177a_market": ([" R ", "GIG", " I "], {"R": "minecraft:redstone", "G": "minecraft:glass", "I": "minecraft:iron_ingot"}, 1),
    "e177a_vendor": (["III", "IGI", "ICI"], {"I": "minecraft:iron_ingot", "G": "minecraft:glass", "C": "starcoretech:corp_coin"}, 1),
    "e177a_lender": ([" C ", "I I", "IPI"], {"C": "starcoretech:corp_coin", "I": "minecraft:iron_ingot", "P": "minecraft:paper"}, 1),
    "e177a_tax": ([" G ", "ICI", " I "], {"G": "minecraft:gold_ingot", "I": "minecraft:iron_ingot", "C": "starcoretech:corp_coin"}, 1),
    "e177a_vault": (["III", "ICI", "III"], {"I": "minecraft:iron_ingot", "C": "starcoretech:corp_coin"}, 1),
    "e177a_price_board": (["GGG", "IRI", " I "], {"G": "minecraft:glass", "I": "minecraft:iron_ingot", "R": "minecraft:redstone"}, 1),
    "e177a_payroll": (["I I", "ICI", "III"], {"I": "minecraft:iron_ingot", "C": "starcoretech:corp_coin"}, 1),
    "e177a_auction": ([" C ", "IGI", "IPI"], {"I": "minecraft:iron_ingot", "G": "minecraft:glass", "C": "starcoretech:corp_coin", "P": "minecraft:paper"}, 1),
    "e177a_mint": (["G G", "IFI", "III"], {"G": "minecraft:gold_ingot", "I": "minecraft:iron_ingot", "F": "starcoretech:p58z_fuse"}, 1),
}

LANGS = {
    "zh_cn": ("银行终端", "交易所终端", "自动贩卖机", "信贷终端", "税务终端", "金库", "行情板", "工资终端", "拍卖行", "铸币机"),
    "en_us": ("Bank Terminal", "Market Terminal", "Vending Machine", "Loan Terminal", "Tax Office", "Vault", "Price Board", "Payroll Terminal", "Auction House", "Mint"),
    "ja_jp": ("銀行端末", "取引所端末", "自動販売機", "ローン端末", "税務署", "金庫", "相場板", "給与端末", "オークションハウス", "造幣局"),
    "ko_kr": ("은행 단말기", "거래소 단말기", "자판기", "대출 단말기", "세무소", "금고", "시세판", "급여 단말기", "경매장", "조폐국"),
    "fr_fr": ("Terminal bancaire", "Terminal de marché", "Distributeur", "Terminal de prêt", "Bureau des impôts", "Coffre-fort", "Tableau des cours", "Terminal de paie", "Maison de ventes", "Hôtel des monnaies"),
    "de_de": ("Bankterminal", "Marktterminal", "Verkaufsautomat", "Kreditterminal", "Steueramt", "Tresor", "Kurstafel", "Lohnterminal", "Auktionshaus", "Münzprägeanstalt"),
    "ru_ru": ("Банковский терминал", "Биржевой терминал", "Торговый автомат", "Кредитный терминал", "Налоговая", "Сейф", "Табло цен", "Терминал зарплаты", "Аукционный дом", "Монетный двор"),
    "es_es": ("Terminal bancario", "Terminal de mercado", "Máquina expendedora", "Terminal de préstamos", "Oficina tributaria", "Bóveda", "Tablero de precios", "Terminal de nóminas", "Casa de subastas", "Casa de moneda"),
}


def new_tex(base):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    r, g, b = base
    d.rectangle([0, 0, 15, 15], fill=(r, g, b, 255))
    d.line([0, 0, 15, 0], fill=(min(255, r + 28), min(255, g + 28), min(255, b + 28), 255))
    d.line([0, 0, 0, 15], fill=(min(255, r + 28), min(255, g + 28), min(255, b + 28), 255))
    d.line([0, 15, 15, 15], fill=(max(0, r - 34), max(0, g - 34), max(0, b - 34), 255))
    d.line([15, 0, 15, 15], fill=(max(0, r - 34), max(0, g - 34), max(0, b - 34), 255))
    return im, d


def draw_block(kind):
    if kind == 0:
        im, d = new_tex((54, 116, 78))
        d.rectangle([2, 3, 13, 10], fill=(24, 34, 28, 255))
        d.line([4, 6, 11, 6], fill=(120, 230, 150, 255))
        d.line([8, 4, 8, 9], fill=(120, 230, 150, 255))
        d.rectangle([4, 12, 11, 13], fill=(220, 190, 70, 255))
        return im
    if kind == 1:
        im, d = new_tex((58, 96, 150))
        for i in range(9):
            x = 2 + i
            y = int(9 - 4 * (0.5 + 0.5 * (i % 3)))
            d.line([x, 10, x, y], fill=(120, 220, 240, 255))
            d.point((x, y), fill=(240, 120, 100, 255))
        d.rectangle([1, 12, 14, 14], fill=(30, 50, 76, 255))
        return im
    if kind == 2:
        im, d = new_tex((198, 118, 52))
        d.rectangle([3, 2, 12, 7], fill=(40, 44, 48, 255))
        d.line([5, 4, 10, 4], fill=(230, 220, 180, 255))
        d.rectangle([4, 8, 11, 13], fill=(230, 230, 226, 255))
        d.point((6, 10), fill=(210, 70, 60, 255))
        d.point((9, 10), fill=(210, 70, 60, 255))
        return im
    if kind == 3:
        im, d = new_tex((196, 170, 60))
        d.rectangle([2, 3, 13, 12], fill=(44, 42, 34, 255))
        d.line([4, 5, 11, 5], fill=(240, 230, 170, 255))
        d.line([4, 9, 11, 9], fill=(240, 230, 170, 255))
        d.ellipse([5, 6, 10, 11], fill=(180, 150, 50, 255))
        return im
    if kind == 4:
        im, d = new_tex((156, 60, 52))
        d.rectangle([2, 2, 13, 13], fill=(238, 232, 220, 255))
        d.line([4, 5, 11, 5], fill=(60, 60, 64, 255))
        d.line([4, 8, 11, 8], fill=(60, 60, 64, 255))
        d.line([4, 11, 9, 11], fill=(60, 60, 64, 255))
        d.rectangle([11, 10, 13, 12], fill=(200, 60, 50, 255))
        return im
    return draw_block_b(kind)


def draw_block_b(kind):
    if kind == 5:
        im, d = new_tex((98, 102, 112))
        d.rectangle([2, 2, 13, 13], fill=(58, 62, 70, 255), outline=(180, 186, 196, 255))
        d.ellipse([6, 6, 9, 9], fill=(210, 180, 70, 255))
        d.line([7, 3, 7, 5], fill=(220, 220, 226, 255))
        d.line([8, 3, 8, 5], fill=(220, 220, 226, 255))
        return im
    if kind == 6:
        im, d = new_tex((40, 60, 48))
        d.rectangle([1, 2, 14, 13], fill=(16, 28, 20, 255))
        d.line([2, 4, 13, 4], fill=(70, 220, 100, 255))
        d.line([2, 8, 13, 8], fill=(70, 220, 100, 255))
        d.line([2, 11, 8, 11], fill=(220, 80, 70, 255))
        return im
    if kind == 7:
        im, d = new_tex((210, 210, 204))
        d.rectangle([2, 3, 13, 12], fill=(48, 52, 58, 255))
        for i in range(4):
            d.rectangle([3 + i * 3, 5, 4 + i * 3, 8], fill=(120, 220, 150, 255))
        d.rectangle([3, 10, 12, 10], fill=(220, 190, 70, 255))
        return im
    if kind == 8:
        im, d = new_tex((118, 72, 148))
        d.rectangle([3, 2, 12, 13], fill=(46, 30, 60, 255))
        d.ellipse([5, 4, 10, 9], fill=(230, 190, 70, 255))
        d.line([8, 9, 8, 12], fill=(230, 190, 70, 255))
        d.point((3, 6), fill=(240, 220, 140, 255))
        d.point((12, 6), fill=(240, 220, 140, 255))
        return im
    if kind == 9:
        im, d = new_tex((180, 130, 50))
        d.rectangle([2, 3, 13, 12], fill=(70, 60, 36, 255))
        for x in (4, 7, 10):
            d.ellipse([x - 1, 5, x + 1, 7], fill=(250, 220, 90, 255))
            d.line([x, 8, x, 10], fill=(240, 180, 60, 255))
        d.rectangle([3, 13, 12, 13], fill=(190, 150, 60, 255))
        return im
    raise ValueError(kind)


def write_json(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def variants_for(bid):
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
    for sub in ("blockstates", "models/block", "models/item", "textures/block"):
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
    ids = [b[0] for b in BLOCKS]
    for lang, names in LANGS.items():
        assert len(names) == len(ids), lang
        p = os.path.join(AST, f"lang/{lang}.json")
        d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
        for bid, name in zip(ids, names):
            d[f"block.starcoretech.{bid}"] = name
        write_json(p, d)
    print(f"generated {len(BLOCKS)} blocks, {len(RECIPES)} recipes, {len(LANGS)} languages")


if __name__ == "__main__":
    main()
