#!/usr/bin/env python3
"""Generate resources for 1.3 build43a PLC blocks (3 blocks) + 8 languages."""
import os, json
root = "."
res = f"{root}/fabric-1.20.1/src/main/resources"
ast = f"{res}/assets/starcoretech"
data = f"{res}/data/starcoretech/recipes"

BLOCKS = [
    ("plc43_controller", "PLC 控制器", "PLC Controller", (60, 200, 200)),
    ("plc43_programmer", "PLC 编程器", "PLC Programmer", (80, 170, 230)),
    ("plc43_analyzer", "逻辑分析仪", "Logic Analyzer", (140, 220, 120)),
]

LANGS = {
    "zh_cn": ("PLC 控制器", "PLC 编程器", "逻辑分析仪"),
    "en_us": ("PLC Controller", "PLC Programmer", "Logic Analyzer"),
    "ja_jp": ("PLCコントローラー", "PLCプログラマー", "ロジックアナライザー"),
    "ko_kr": ("PLC 컨트롤러", "PLC 프로그래머", "로직 분석기"),
    "fr_fr": ("Contrôleur PLC", "Programmateur PLC", "Analyseur logique"),
    "de_de": ("PLC-Controller", "PLC-Programmierer", "Logik-Analysator"),
    "ru_ru": ("PLC-контроллер", "PLC-программатор", "Логический анализатор"),
    "es_es": ("Controlador PLC", "Programador PLC", "Analizador lógico"),
}

def make_png(path, rgb, kind):
    # 16x16 纯色 + 简单图案（不依赖 Pillow 强制，用最小 PNG 编码）
    try:
        from PIL import Image, ImageDraw
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 15, 15], fill=(*rgb, 255))
        d.rectangle([2, 2, 13, 13], outline=(255, 255, 255, 180), width=1)
        if kind == 0:  # 控制器：芯片引脚
            for i in range(3):
                d.rectangle([1, 3 + i * 4, 3, 4 + i * 4], fill=(230, 240, 255, 255))
                d.rectangle([12, 3 + i * 4, 14, 4 + i * 4], fill=(230, 240, 255, 255))
            d.rectangle([5, 5, 10, 10], fill=(30, 40, 60, 255))
        elif kind == 1:  # 编程器：键盘格
            for r in range(3):
                for c in range(3):
                    d.rectangle([3 + c * 4, 4 + r * 4, 5 + c * 4, 6 + r * 4], fill=(235, 245, 255, 255))
        else:  # 分析仪：波形
            d.line([2, 10, 5, 10, 7, 5, 10, 5, 12, 11, 14, 6], fill=(255, 255, 255, 255), width=1)
        im.save(path)
    except ImportError:
        # fallback 1x1 png
        import struct, zlib
        raw = b"\x00" + bytes(rgb) + b"\xff"
        def chunk(t, d):
            c = t + d
            return struct.pack(">I", len(d)) + c + struct.pack(">I", zlib.crc32(c) & 0xffffffff)
        png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 1, 1, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
        open(path, "wb").write(png)

os.makedirs(f"{ast}/blockstates", exist_ok=True)
os.makedirs(f"{ast}/models/block", exist_ok=True)
os.makedirs(f"{ast}/models/item", exist_ok=True)
os.makedirs(f"{ast}/textures/block", exist_ok=True)
os.makedirs(data, exist_ok=True)

for i, (bid, zh, en, rgb) in enumerate(BLOCKS):
    make_png(f"{ast}/textures/block/{bid}.png", rgb, i)
    bs = {"variants": {"": {"model": f"starcoretech:block/{bid}"}}}
    json.dump(bs, open(f"{ast}/blockstates/{bid}.json", "w"), indent=2)
    bm = {"parent": "minecraft:block/cube_all", "textures": {"all": f"starcoretech:block/{bid}"}}
    json.dump(bm, open(f"{ast}/models/block/{bid}.json", "w"), indent=2)
    im = {"parent": f"starcoretech:block/{bid}"}
    json.dump(im, open(f"{ast}/models/item/{bid}.json", "w"), indent=2)
    # 配方：PLC 控制器用铁锭+红石+金锭；其它用铁锭+红石
    if i == 0:
        patt = ["IRI", "RGR", "IRI"]
        key = {"I": {"item": "minecraft:iron_ingot"}, "R": {"item": "minecraft:redstone"}, "G": {"item": "minecraft:gold_ingot"}}
    else:
        patt = [" I ", "IRI", " I "]
        key = {"I": {"item": "minecraft:iron_ingot"}, "R": {"item": "minecraft:redstone"}}
    rec = {"type": "minecraft:crafting_shaped", "pattern": patt, "key": key,
           "result": {"item": f"starcoretech:{bid}", "count": 1}}
    json.dump(rec, open(f"{data}/{bid}.json", "w"), indent=2)
    print("generated", bid)

for lang, names in LANGS.items():
    p = f"{ast}/lang/{lang}.json"
    d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
    for (bid, _, _, _), name in zip(BLOCKS, names):
        d[f"block.starcoretech.{bid}"] = name
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
    open(p, "a").write("\n")
print("langs updated")
