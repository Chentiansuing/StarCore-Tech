#!/usr/bin/env python3
"""1.3 Prerelease 5 — 16 张 128x128 纯科技工业实景相片 PNG（供相机/相框/相册/幻灯机使用）。"""
import math
import pathlib
import random
from PIL import Image, ImageDraw

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
OUT = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech/textures/photo"
OUT.mkdir(parents=True, exist_ok=True)
S = 128

# (caption, sky_top, sky_bottom, ground, accent, kind)
SCENES = [
    ("PLANT 01", (92, 138, 184), (196, 208, 214), (68, 74, 82), (220, 180, 72), "plant"),
    ("MINE 02", (128, 152, 174), (196, 182, 156), (120, 96, 74), (206, 162, 56), "mine"),
    ("FURNACE 03", (42, 32, 40), (112, 62, 44), (58, 50, 52), (252, 184, 72), "furnace"),
    ("GEAR 04", (48, 56, 68), (86, 96, 110), (46, 52, 62), (198, 156, 76), "gear"),
    ("LAB 05", (196, 214, 224), (224, 232, 236), (142, 152, 162), (74, 190, 214), "lab"),
    ("RAIL 06", (96, 130, 174), (182, 198, 210), (118, 108, 96), (198, 156, 60), "rail"),
    ("FAB 07", (204, 222, 232), (228, 236, 240), (112, 126, 142), (74, 210, 232), "fab"),
    ("GREENSTONE 08", (24, 46, 36), (40, 88, 64), (28, 56, 42), (96, 228, 140), "greenstone"),
    ("REACTOR 09", (118, 148, 176), (198, 212, 220), (78, 86, 96), (224, 128, 66), "reactor"),
    ("DISTILL 10", (152, 178, 196), (214, 226, 232), (92, 102, 114), (86, 168, 210), "distill"),
    ("ASRS 11", (86, 104, 128), (146, 164, 182), (58, 66, 78), (226, 180, 68), "asrs"),
    ("SORTER 12", (112, 134, 156), (186, 202, 214), (74, 84, 96), (84, 190, 208), "sorter"),
    ("SUBSTATION 13", (88, 120, 158), (176, 196, 214), (72, 80, 90), (214, 158, 72), "substation"),
    ("DIESEL 14", (116, 138, 158), (192, 202, 208), (76, 82, 88), (222, 178, 66), "diesel"),
    ("COOLING 15", (132, 166, 196), (212, 226, 236), (96, 106, 116), (92, 180, 214), "cooling"),
    ("AGV 16", (144, 162, 176), (208, 218, 224), (84, 92, 102), (102, 196, 132), "agv"),
]


def sky(top, bottom):
    im = Image.new("RGB", (S, S), top)
    d = ImageDraw.Draw(im)
    for y in range(S):
        t = y / (S - 1)
        d.line((0, y, S, y), fill=tuple(int(top[i] * (1 - t) + bottom[i] * t) for i in range(3)))
    return im, d


def frame(d, caption, accent):
    d.rectangle((0, 0, S - 1, S - 1), outline=(230, 228, 218), width=2)
    d.rectangle((0, S - 18, S - 1, S - 1), fill=(234, 230, 220))
    d.rectangle((4, 4, 46, 16), fill=(24, 28, 36))
    d.text((7, 7), "f/2.8 1/125", fill=(120, 230, 180))
    d.rectangle((S - 40, 4, S - 4, 16), fill=(24, 28, 36))
    d.text((S - 36, 7), "ISO 100", fill=(*accent,))
    d.text((7, S - 15), caption + "  |  SCT 64mm", fill=(38, 42, 50))
    d.line((4, S - 19, S - 4, S - 19), fill=(170, 166, 156))


def draw_scene(cfg, idx):
    caption, top, bot, ground, accent, kind = cfg
    im, d = sky(top, bot)
    rng = random.Random(100 + idx)
    d.rectangle((0, 96, S, 110), fill=ground)
    d.rectangle((0, 110, S, S - 18), fill=tuple(max(0, c - 18) for c in ground))

    if kind == "plant":
        for x in (10, 36, 66, 94):
            d.rectangle((x, 42, x + 18, 98), fill=(118, 128, 140), outline=(48, 54, 64))
            d.rectangle((x + 3, 48, x + 7, 55), fill=accent)
            d.rectangle((x + 11, 48, x + 15, 55), fill=accent)
        for x in (20, 88):
            d.rectangle((x, 18, x + 5, 42), fill=(92, 98, 108))
        d.line((0, 64, S, 64), fill=(198, 156, 60), width=3)
    elif kind == "mine":
        for y in range(44, 96, 14):
            d.rectangle((0, y, S, y + 14), fill=(146 + (y - 44) // 2, 118, 92))
        d.rectangle((28, 56, 92, 88), fill=accent, outline=(52, 46, 40))
        d.ellipse((30, 48, 62, 80), fill=(90, 96, 104), outline=(36, 40, 46))
        for k in range(8):
            a = k * math.pi / 4
            d.line((46, 64, 46 + int(15 * math.cos(a)), 64 + int(15 * math.sin(a))), fill=(48, 54, 62), width=2)
        d.rectangle((92, 68, 118, 88), fill=(120, 130, 142), outline=(40, 44, 50))
    elif kind == "furnace":
        d.rectangle((34, 26, 94, 100), fill=(82, 74, 78), outline=(32, 28, 34), width=2)
        d.rectangle((44, 40, 84, 84), fill=(196, 92, 48))
        d.rectangle((52, 84, 76, 100), fill=accent)
        for _ in range(60):
            d.point((rng.randint(20, 108), rng.randint(14, 96)), fill=(255, 214, 110))
        d.rectangle((104, 40, 112, 100), fill=(72, 66, 70))
    elif kind == "gear":
        for cx, cy, r, col in ((42, 58, 28, accent), (88, 66, 20, (150, 164, 180)), (70, 26, 12, (186, 146, 90))):
            d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=col, outline=(30, 34, 42), width=2)
            d.ellipse((cx - r // 3, cy - r // 3, cx + r // 3, cy + r // 3), fill=(52, 58, 68))
            for k in range(12):
                a = k * math.pi / 6
                x = int(cx + (r + 3) * math.cos(a))
                y = int(cy + (r + 3) * math.sin(a))
                d.rectangle((x - 3, y - 3, x + 3, y + 3), fill=col)
    elif kind == "lab":
        for x, col in ((18, (74, 190, 214)), (48, (120, 216, 148)), (78, (214, 168, 78))):
            d.rectangle((x, 52, x + 20, 96), fill=(226, 234, 240), outline=(76, 92, 108))
            d.rectangle((x + 2, 70, x + 18, 94), fill=col)
            d.line((x + 4, 58, x + 16, 58), fill=(80, 96, 112), width=2)
        d.rectangle((104, 34, 120, 96), fill=(96, 110, 128), outline=(40, 48, 60))
        d.rectangle((107, 40, 117, 50), fill=(82, 230, 150))
    elif kind == "rail":
        d.line((0, 96, S, 86), fill=(70, 74, 80), width=4)
        for x in range(6, 124, 14):
            d.rectangle((x, 86, x + 10, 96), fill=(136, 144, 156), outline=(48, 54, 62))
        d.rectangle((18, 30, 22, 86), fill=accent)
        d.rectangle((104, 30, 108, 86), fill=accent)
        d.rectangle((18, 30, 108, 34), fill=accent)
        d.rectangle((54, 34, 58, 62), fill=(92, 100, 112))
    elif kind == "fab":
        d.rectangle((14, 30, 114, 96), fill=(112, 126, 142), outline=(48, 58, 72), width=2)
        d.rectangle((24, 40, 104, 88), fill=(42, 54, 72))
        d.ellipse((44, 44, 84, 84), fill=(168, 192, 214), outline=(82, 106, 134), width=2)
        for i in range(6):
            d.line((48, 50 + i * 5, 80, 50 + i * 5), fill=(96 + i * 18, 130, 160))
        d.rectangle((30, 88, 98, 93), fill=accent)
    elif kind == "greenstone":
        for y in range(28, 92, 16):
            d.line((8, y, 120, y), fill=(96, 228, 140), width=3)
        for x in (28, 62, 96):
            d.rectangle((x - 8, 58, x + 8, 74), fill=(64, 186, 112), outline=(150, 246, 176))
        pts = [(8 + i * 4, 44 + int(12 * math.sin(i * 0.5))) for i in range(28)]
        d.line(pts, fill=(226, 252, 186), width=2)
    elif kind == "reactor":
        d.rectangle((40, 24, 88, 96), fill=(132, 142, 154), outline=(44, 50, 60), width=2)
        d.ellipse((40, 16, 88, 32), fill=(158, 168, 180), outline=(44, 50, 60))
        d.rectangle((48, 40, 80, 78), fill=(196, 92, 48), outline=(60, 42, 38))
        d.line((88, 44, 116, 44), fill=accent, width=4)
        d.line((12, 68, 40, 68), fill=(92, 178, 206), width=4)
        d.rectangle((94, 24, 112, 38), fill=(34, 40, 50), outline=accent)
    elif kind == "distill":
        d.rectangle((50, 14, 78, 100), fill=(128, 142, 158), outline=(44, 50, 62), width=2)
        for y in range(26, 92, 12):
            d.line((51, y, 77, y), fill=(86, 164, 206), width=2)
        d.line((78, 30, 112, 30), fill=accent, width=4)
        d.line((16, 76, 50, 76), fill=(196, 132, 70), width=4)
        d.rectangle((16, 76, 30, 96), fill=(96, 108, 122))
    elif kind == "asrs":
        for x in (12, 42, 72, 102):
            d.rectangle((x, 20, x + 4, 100), fill=(78, 128, 184))
        for y in (30, 50, 70, 90):
            d.line((12, y, 116, y), fill=(78, 128, 184), width=3)
            for x in (16, 46, 76):
                d.rectangle((x, y - 12, x + 22, y - 2), fill=accent, outline=(68, 54, 38))
        d.rectangle((56, 20, 66, 98), fill=(224, 172, 66), outline=(48, 44, 40))
    elif kind == "sorter":
        d.rectangle((10, 72, 118, 92), fill=(92, 104, 118), outline=(40, 46, 56))
        for x in range(14, 116, 10):
            d.ellipse((x, 82, x + 6, 88), fill=(160, 170, 182))
        for x, col in ((22, accent), (56, (224, 168, 68)), (90, (120, 210, 148))):
            d.rectangle((x, 58, x + 14, 72), fill=col, outline=(48, 54, 62))
        d.rectangle((46, 28, 82, 48), fill=(34, 40, 50), outline=accent)
        d.text((52, 35), "SORT 97%", fill=(120, 230, 180))
    elif kind == "substation":
        for x in (20, 56, 92):
            d.rectangle((x, 44, x + 16, 96), fill=(132, 142, 154), outline=(44, 50, 60))
            d.line((x + 8, 18, x + 8, 44), fill=(206, 146, 78), width=3)
        d.line((8, 24, 120, 24), fill=(214, 158, 72), width=3)
        d.line((8, 32, 120, 32), fill=(214, 158, 72), width=3)
        d.rectangle((100, 62, 118, 78), fill=(34, 40, 50), outline=accent)
    elif kind == "diesel":
        d.rectangle((16, 46, 104, 94), fill=(128, 138, 150), outline=(40, 46, 56), width=2)
        d.rectangle((24, 54, 62, 84), fill=accent, outline=(68, 54, 38))
        d.rectangle((68, 54, 96, 84), fill=(90, 100, 112), outline=(40, 46, 56))
        d.rectangle((104, 20, 114, 46), fill=(92, 98, 108))
        for i in range(4):
            d.line((22, 88, 98, 88), fill=(60, 68, 78), width=1)
    elif kind == "cooling":
        d.polygon([(24, 96), (38, 24), (90, 24), (104, 96)], fill=(154, 166, 178), outline=(48, 54, 64))
        for y in range(34, 92, 10):
            d.line((36 - (y - 24) // 6, y, 92 + (y - 24) // 6, y), fill=(92, 180, 214), width=2)
        for x in (42, 64, 86):
            for y in (16, 20):
                d.ellipse((x - 4, y - 4, x + 4, y + 4), fill=(220, 232, 240))
    elif kind == "agv":
        d.rectangle((12, 84, 116, 96), fill=(76, 84, 94))
        for x in (28, 64, 100):
            d.rectangle((x, 62, x + 22, 84), fill=accent, outline=(44, 52, 60))
            d.rectangle((x + 4, 86, x + 8, 92), fill=(40, 44, 50))
            d.rectangle((x + 14, 86, x + 18, 92), fill=(40, 44, 50))
        d.rectangle((46, 26, 82, 48), fill=(34, 40, 50), outline=(102, 196, 132))
        d.text((52, 34), "AGV 01", fill=(120, 230, 180))

    frame(d, caption, accent)
    return im


def main():
    sheet = Image.new("RGB", (4 * S, 4 * S), (16, 20, 28))
    for i, cfg in enumerate(SCENES):
        im = draw_scene(cfg, i)
        im.save(OUT / f"photo_{i}.png")
        sheet.paste(im, ((i % 4) * S, (i // 4) * S))
    sheet.save(ROOT / "tools/pr5_photos_preview.png")
    print("generated", len(SCENES), "photo textures 128x128 + preview")


if __name__ == "__main__":
    main()
