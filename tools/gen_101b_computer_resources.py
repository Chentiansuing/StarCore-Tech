#!/usr/bin/env python3
"""Generate resources for 1.3 build101b computer system blocks (7 blocks) + 8 languages."""
import os, json
root = "."
res = f"{root}/fabric-1.20.1/src/main/resources"
ast = f"{res}/assets/starcoretech"
data = f"{res}/data/starcoretech/recipes"

BLOCKS = [
    ("comp101_core", "计算机主机", "Computer Core", (60, 200, 200)),
    ("comp101_adv_case", "高级机箱", "Advanced Case", (120, 130, 145)),
    ("comp101_cpu", "处理器 CPU", "Processor CPU", (100, 180, 230)),
    ("comp101_ram", "内存条", "RAM Module", (80, 220, 200)),
    ("comp101_disk", "硬盘", "Hard Disk", (70, 80, 95)),
    ("comp101_motherboard", "主板", "Motherboard", (80, 180, 100)),
    ("comp101_power", "电源", "Power Supply", (220, 200, 80)),
]

LANGS = {
    "zh_cn": ("计算机主机", "高级机箱", "处理器 CPU", "内存条", "硬盘", "主板", "电源"),
    "en_us": ("Computer Core", "Advanced Case", "Processor CPU", "RAM Module", "Hard Disk", "Motherboard", "Power Supply"),
    "ja_jp": ("コンピュータ", "アドバンスケース", "CPU", "RAMモジュール", "ハードディスク", "マザーボード", "電源"),
    "ko_kr": ("컴퓨터 코어", "고급 케이스", "CPU", "RAM 모듈", "하드 디스크", "메인보드", "전원 공급 장치"),
    "fr_fr": ("Unité centrale", "Boîtier avancé", "Processeur CPU", "Module RAM", "Disque dur", "Carte mère", "Alimentation"),
    "de_de": ("Computer-Kern", "Advanced Case", "CPU", "RAM-Modul", "Festplatte", "Mainboard", "Netzteil"),
    "ru_ru": ("Компьютер", "Продвинутый корпус", "Процессор CPU", "Модуль RAM", "Жёсткий диск", "Материнская плата", "Блок питания"),
    "es_es": ("Núcleo de ordenador", "Caja avanzada", "CPU", "Módulo RAM", "Disco duro", "Placa base", "Fuente de alimentación"),
}

def make_png(path, rgb, kind):
    try:
        from PIL import Image, ImageDraw
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
        d.rectangle([0, 0, 15, 15], fill=(*rgb, 255))
        d.rectangle([2, 2, 13, 13], outline=(255, 255, 255, 160), width=1)
        if kind == 0:  # core: screen
            d.rectangle([3, 3, 12, 10], fill=(20, 40, 60, 255)); d.line([4, 6, 11, 6], fill=(100, 255, 200, 255))
            d.rectangle([5, 12, 10, 13], fill=(230, 240, 255, 255))
        elif kind == 1:  # case: shelves
            for r in range(3): d.rectangle([3, 3+r*4, 12, 5+r*4], fill=(60, 70, 85, 255))
        elif kind == 2:  # cpu: pins
            d.rectangle([4, 4, 11, 11], fill=(230, 240, 255, 255))
            for i in range(4):
                d.rectangle([2, 4+i*2, 3, 5+i*2], fill=(255, 255, 255, 255))
                d.rectangle([12, 4+i*2, 13, 5+i*2], fill=(255, 255, 255, 255))
        elif kind == 3:  # ram: sticks
            for i in range(3): d.rectangle([2, 3+i*4, 13, 5+i*4], fill=(200, 255, 240, 255))
        elif kind == 4:  # disk: platter
            d.ellipse([3, 3, 12, 12], outline=(200, 210, 220, 255), width=1)
            d.rectangle([7, 7, 8, 8], fill=(255, 255, 255, 255))
        elif kind == 5:  # motherboard: traces
            for i in range(3): d.line([2, 3+i*4, 13, 3+i*4], fill=(200, 255, 200, 255))
            d.rectangle([6, 6, 10, 10], fill=(40, 60, 40, 255))
        else:  # power: fan
            d.ellipse([3, 3, 12, 12], outline=(255, 230, 100, 255), width=1)
            d.line([7, 7, 11, 7], fill=(255, 230, 100, 255)); d.line([7, 7, 5, 10], fill=(255, 230, 100, 255))
        im.save(path)
    except ImportError:
        import struct, zlib
        raw = b"\x00" + bytes(rgb) + b"\xff"
        def chunk(t, d):
            c = t + d; return struct.pack(">I", len(d)) + c + struct.pack(">I", zlib.crc32(c) & 0xffffffff)
        open(path, "wb").write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 1, 1, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b""))

for d in ["blockstates", "models/block", "models/item", "textures/block"]:
    os.makedirs(f"{ast}/{d}", exist_ok=True)
os.makedirs(data, exist_ok=True)

IRON = {"item": "minecraft:iron_ingot"}
GOLD = {"item": "minecraft:gold_ingot"}
RED = {"item": "minecraft:redstone"}
SILICON = {"item": "minecraft:quartz"}

for i, (bid, zh, en, rgb) in enumerate(BLOCKS):
    make_png(f"{ast}/textures/block/{bid}.png", rgb, i)
    json.dump({"variants": {"": {"model": f"starcoretech:block/{bid}"}}}, open(f"{ast}/blockstates/{bid}.json", "w"), indent=2)
    json.dump({"parent": "minecraft:block/cube_all", "textures": {"all": f"starcoretech:block/{bid}"}}, open(f"{ast}/models/block/{bid}.json", "w"), indent=2)
    json.dump({"parent": f"starcoretech:block/{bid}"}, open(f"{ast}/models/item/{bid}.json", "w"), indent=2)
    # 配方
    if i == 0:   # core
        patt = ["GIG", "IRI", "GIG"]; key = {"I": IRON, "R": RED, "G": GOLD}
    elif i == 1: # adv case
        patt = ["III", "ICI", "III"]; key = {"I": IRON, "C": {"item": "minecraft:chest"}}
    else:
        patt = [" I ", "ISI", " I "]; key = {"I": IRON, "S": SILICON}
    json.dump({"type": "minecraft:crafting_shaped", "pattern": patt, "key": key,
               "result": {"item": f"starcoretech:{bid}", "count": 1}}, open(f"{data}/{bid}.json", "w"), indent=2)
    print("generated", bid)

for lang, names in LANGS.items():
    p = f"{ast}/lang/{lang}.json"
    d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
    for (bid, _, _, _), name in zip(BLOCKS, names):
        d[f"block.starcoretech.{bid}"] = name
    json.dump(d, open(p, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
    open(p, "a").write("\n")
print("langs updated")
