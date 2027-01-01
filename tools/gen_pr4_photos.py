#!/usr/bin/env python3
"""1.3 Prerelease 4 — 生成 8 张 64x64 纯科技工业实景相片 PNG（供相片/相框/幻灯机使用）。"""
import pathlib
import random
from PIL import Image, ImageDraw

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
OUT = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech/textures/photo"
OUT.mkdir(parents=True, exist_ok=True)
S = 64


def base_sky(top, bottom):
    im = Image.new("RGB", (S, S), top)
    d = ImageDraw.Draw(im)
    for y in range(S):
        t = y / (S - 1)
        c = tuple(int(top[i] * (1 - t) + bottom[i] * t) for i in range(3))
        d.line((0, y, S, y), fill=c)
    return im, d


def frame(d, caption):
    # 相片白边 + 底部标注条 + 左上角曝光标记
    d.rectangle((0, 0, S - 1, S - 1), outline=(228, 226, 216))
    d.rectangle((0, S - 10, S - 1, S - 1), fill=(232, 228, 216))
    d.rectangle((2, 2, 22, 9), fill=(24, 28, 36))
    d.text((4, 3), "f/2.8", fill=(120, 230, 180))
    d.text((4, S - 9), caption, fill=(38, 42, 50))


def scene_factory():
    im, d = base_sky((92, 138, 184), (196, 208, 214))
    d.rectangle((0, 38, 64, 54), fill=(96, 104, 114))
    for x in (6, 20, 38, 52):
        d.rectangle((x, 24, x + 9, 46), fill=(118, 128, 140), outline=(48, 54, 64))
        d.rectangle((x + 2, 28, x + 4, 32), fill=(220, 180, 72))
    d.rectangle((10, 14, 13, 24), fill=(92, 98, 108))
    d.rectangle((44, 10, 47, 24), fill=(92, 98, 108))
    d.rectangle((0, 54, 64, 64), fill=(68, 74, 82))
    for x in range(0, 64, 8):
        d.rectangle((x, 56, x + 5, 60), fill=(142, 150, 160))
    frame(d, "PLANT 01")
    return im


def scene_mine():
    im, d = base_sky((128, 152, 174), (196, 182, 156))
    for y in range(24, 56, 8):
        d.rectangle((0, y, 64, y + 8), fill=(146 + (y - 24) // 2, 118, 92))
    d.rectangle((16, 30, 46, 44), fill=(206, 162, 56), outline=(52, 46, 40))
    d.ellipse((18, 28, 30, 40), fill=(90, 96, 104), outline=(36, 40, 46))
    d.rectangle((44, 36, 58, 44), fill=(120, 130, 142), outline=(40, 44, 50))
    d.rectangle((46, 44, 48, 48), fill=(50, 52, 56))
    d.rectangle((54, 44, 56, 48), fill=(50, 52, 56))
    frame(d, "MINE 02")
    return im


def scene_blast():
    im, d = base_sky((42, 32, 40), (112, 62, 44))
    d.rectangle((18, 14, 46, 54), fill=(82, 74, 78), outline=(32, 28, 34))
    d.rectangle((24, 20, 40, 44), fill=(196, 92, 48))
    d.rectangle((28, 46, 36, 54), fill=(252, 184, 72))
    rng = random.Random(7)
    for _ in range(30):
        x, y = rng.randint(10, 54), rng.randint(8, 54)
        d.point((x, y), fill=(255, 214, 110))
    d.rectangle((0, 54, 64, 54), fill=(58, 50, 52))
    frame(d, "FURNACE 03")
    return im


def scene_gear():
    im, d = base_sky((48, 56, 68), (86, 96, 110))
    rng = random.Random(11)
    for cx, cy, r, col in ((22, 30, 14, (198, 156, 76)), (46, 34, 10, (150, 164, 180))):
        d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=col, outline=(30, 34, 42))
        d.ellipse((cx - r // 3, cy - r // 3, cx + r // 3, cy + r // 3), fill=(52, 58, 68))
        for k in range(12):
            import math
            a = k * math.pi / 6
            x = int(cx + (r + 2) * math.cos(a))
            y = int(cy + (r + 2) * math.sin(a))
            d.rectangle((x - 2, y - 2, x + 2, y + 2), fill=col)
    d.rectangle((0, 52, 64, 54), fill=(46, 52, 62))
    frame(d, "GEAR 04")
    return im


def scene_lab():
    im, d = base_sky((196, 214, 224), (224, 232, 236))
    d.rectangle((0, 48, 64, 54), fill=(142, 152, 162))
    for x, col in ((10, (74, 190, 214)), (26, (120, 216, 148)), (42, (214, 168, 78))):
        d.rectangle((x, 28, x + 10, 48), fill=(226, 234, 240), outline=(76, 92, 108))
        d.rectangle((x + 1, 36, x + 9, 47), fill=col)
    d.rectangle((52, 18, 60, 48), fill=(96, 110, 128), outline=(40, 48, 60))
    d.rectangle((54, 22, 58, 26), fill=(82, 230, 150))
    frame(d, "LAB 05")
    return im


def scene_rail():
    im, d = base_sky((96, 130, 174), (182, 198, 210))
    d.rectangle((0, 44, 64, 54), fill=(118, 108, 96))
    d.line((0, 52, 64, 48), fill=(70, 74, 80), width=2)
    for x in range(6, 60, 8):
        d.rectangle((x, 44, x + 6, 50), fill=(136, 144, 156), outline=(48, 54, 62))
    d.rectangle((10, 14, 12, 44), fill=(198, 156, 60))
    d.rectangle((50, 14, 52, 44), fill=(198, 156, 60))
    d.rectangle((10, 14, 52, 17), fill=(198, 156, 60))
    d.rectangle((30, 17, 32, 30), fill=(92, 100, 112))
    frame(d, "RAIL 06")
    return im


def scene_fab():
    im, d = base_sky((204, 222, 232), (228, 236, 240))
    d.rectangle((8, 18, 56, 50), fill=(112, 126, 142), outline=(48, 58, 72))
    d.rectangle((14, 24, 50, 44), fill=(42, 54, 72))
    d.ellipse((24, 26, 40, 42), fill=(168, 192, 214), outline=(82, 106, 134))
    for i in range(4):
        d.line((26, 28 + i * 3, 38, 28 + i * 3), fill=(96 + i * 20, 130, 160))
    d.rectangle((18, 46, 46, 48), fill=(74, 210, 232))
    frame(d, "FAB 07")
    return im


def scene_greenstone():
    im, d = base_sky((24, 46, 36), (40, 88, 64))
    for y in range(14, 48, 8):
        d.line((4, y, 60, y), fill=(96, 228, 140), width=2)
    for x in (14, 34, 52):
        d.rectangle((x - 4, 30, x + 4, 38), fill=(64, 186, 112), outline=(150, 246, 176))
    pts = [(4 + i * 2, 24 + int(6 * __import__("math").sin(i * 0.5))) for i in range(28)]
    d.line(pts, fill=(226, 252, 186), width=1)
    frame(d, "GREENSTONE 08")
    return im


SCENES = [scene_factory, scene_mine, scene_blast, scene_gear,
          scene_lab, scene_rail, scene_fab, scene_greenstone]


def main():
    sheet = Image.new("RGB", (4 * S, 2 * S), (16, 20, 28))
    for i, fn in enumerate(SCENES):
        im = fn()
        im.save(OUT / f"photo_{i}.png")
        sheet.paste(im, ((i % 4) * S, (i // 4) * S))
    sheet.save(ROOT / "tools/pr4_photos_preview.png")
    print("generated", len(SCENES), "photo textures 64x64 + preview")


if __name__ == "__main__":
    main()
