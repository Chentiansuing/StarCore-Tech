#!/usr/bin/env python3
"""1.3 Prerelease 5 — 全模组 64x64 高清工业纹理精修。

保留原画主色、轮廓与机械母题（最近邻升采样到 64x64），
再叠加 64x64 级微细节：双线面板分缝、2x2 沉头铆钉、拉丝金属微纹、
工业铭牌与序列条码、警示斜纹、磨损点与倒角高光。
"""
import hashlib
import pathlib
import random
import sys
from PIL import Image, ImageDraw

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
TEX = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech/textures"
S = 64


def detail(im: Image.Image, name: str) -> Image.Image:
    hd = im.convert("RGBA").resize((S, S), Image.NEAREST)
    seed = int(hashlib.md5(name.encode("utf-8")).hexdigest()[:8], 16)
    rng = random.Random(seed)
    c = art.dominant(im)
    hi = art.mix(c, 0.28)
    lo = art.mix(c, 0.30, dark=True)
    groove = (28, 33, 42, 255)
    d = ImageDraw.Draw(hd, "RGBA")

    # 1) 4 种工业面板布局按名称哈希分配，避免千篇一律的模板感
    layout = seed % 4
    if layout == 0:  # 横向分缝 + 铭牌
        d.line((2, 32, 61, 32), fill=(*lo[:3], 175), width=2)
        d.line((2, 34, 61, 34), fill=(*hi[:3], 110), width=1)
    elif layout == 1:  # 竖向分缝 + 双压筋
        d.line((32, 2, 32, 61), fill=(*lo[:3], 165), width=2)
        d.line((34, 2, 34, 61), fill=(*hi[:3], 95), width=1)
        d.line((10, 4, 10, 59), fill=(*lo[:3], 90), width=1)
        d.line((54, 4, 54, 59), fill=(*lo[:3], 90), width=1)
    elif layout == 2:  # 对角加强筋
        d.line((4, 8, 59, 59), fill=(*lo[:3], 125), width=2)
        d.line((5, 8, 60, 59), fill=(*hi[:3], 75), width=1)
        d.line((59, 8, 4, 59), fill=(*lo[:3], 90), width=1)
    else:  # 无主缝，局部检修盖板
        d.rectangle((10, 10, 53, 53), outline=(*lo[:3], 145), width=2)
        d.rectangle((11, 11, 52, 52), outline=(*hi[:3], 75), width=1)

    # 2) 四角 2x2 沉头铆钉（左上高光 + 右下阴影）
    for rx, ry in ((5, 5), (56, 5), (5, 56), (56, 56)):
        d.rectangle((rx, ry, rx + 2, ry + 2), fill=groove)
        d.point((rx, ry), fill=(*hi[:3], 255))
        d.point((rx + 2, ry + 2), fill=(*lo[:3], 220))

    # 3) 拉丝金属微纹：确定性细横纹，保留原主色
    for y in range(4, 60, 3):
        if rng.random() < 0.55:
            x0 = rng.randint(6, 24)
            x1 = rng.randint(40, 58)
            col = hi if rng.random() < 0.5 else lo
            d.line((x0, y, x1, y), fill=(*col[:3], 60), width=1)

    # 4) 工业铭牌与序列条码（按布局放到不同角落）
    if (seed // 4) % 3 != 0:
        bx, by = ((10, 44), (30, 8), (8, 8))[(seed // 4) % 3]
        d.rectangle((bx, by, bx + 24, by + 10), fill=(34, 40, 50, 205), outline=(*hi[:3], 180))
        for i in range(10):
            if rng.random() < 0.75:
                d.line((bx + 3 + i * 2, by + 3, bx + 3 + i * 2, by + 7), fill=(*hi[:3], 220), width=1)

    # 5) 警示斜纹（约 20% 面板底边）
    if (seed // 16) % 5 == 0:
        for x in range(4, 60, 7):
            d.line((x, 61, x + 4, 56), fill=(*art.HAZARD[:3], 210), width=2)

    # 6) 磨损与油污细点
    for _ in range(38):
        x, y = rng.randint(3, 60), rng.randint(3, 60)
        col = lo if rng.random() < 0.65 else hi
        d.point((x, y), fill=(*col[:3], rng.randint(50, 115)))

    # 7) 1px 深色外描边 + 左上倒角高光
    d.rectangle((0, 0, S - 1, S - 1), outline=(*art.OUTLINE[:3], 255), width=1)
    d.line((1, 1, S - 2, 1), fill=(*hi[:3], 125), width=1)
    d.line((1, 1, 1, S - 2), fill=(*hi[:3], 95), width=1)
    return hd


def main():
    done = 0
    for sub in ("block", "item"):
        folder = TEX / sub
        for p in sorted(folder.glob("*.png")):
            with Image.open(p) as im:
                if im.size == (S, S):
                    continue
                out = detail(im, p.stem)
                out.save(p)
            done += 1
    print("upgraded to 64x64 HD:", done, "textures")


if __name__ == "__main__":
    main()
