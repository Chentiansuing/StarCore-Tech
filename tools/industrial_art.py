#!/usr/bin/env python3
"""统一工业美术绘制器（16x16 像素工艺，宣传片级可读性）。

设计语言参考 Create / Immersive Engineering / Mekanism 的写实重工业：
  - 统一 1px 深色描边 + 左上高光 + 右下阴影（三次元倒角）
  - 四角铆钉、面板分缝、散热栅、警示斜纹、压力表、状态指示灯
  - 按方块/物品语义选配机械母题：齿轮、轴、带、链、管、叶片、晶圆、电路
  - 所有颜色由原图主色派生，保证 963 个方块整体风格统一又不失辨识度
"""
from PIL import Image, ImageDraw
import math
import hashlib

SIZE = 16
OUTLINE = (24, 28, 36, 255)
SHADOW = (34, 40, 50, 255)
STEEL_HI = (206, 216, 228, 255)
STEEL_MID = (132, 144, 160, 255)
BRASS = (206, 158, 72, 255)
BRASS_HI = (244, 204, 116, 255)
COPPER = (194, 108, 62, 255)
HAZARD = (236, 174, 48, 255)
LED_GREEN = (82, 226, 140, 255)
LED_CYAN = (74, 210, 232, 255)
LED_RED = (232, 86, 78, 255)


def clamp(v):
    return max(0, min(255, int(v)))


def mix(c, k, dark=False):
    """k>0 提亮，dark=True 则压暗。"""
    r, g, b = c[:3]
    if dark:
        return (clamp(r * (1 - k)), clamp(g * (1 - k)), clamp(b * (1 - k)), 255)
    return (clamp(r + (255 - r) * k), clamp(g + (255 - g) * k), clamp(b + (255 - b) * k), 255)


def dominant(im):
    """取不透明、非过暗像素的主色，并做饱和度收敛以避免脏色。"""
    r = g = b = n = 0
    for px in im.convert("RGBA").getdata():
        if px[3] < 128:
            continue
        lum = px[0] + px[1] + px[2]
        if lum < 110:
            continue
        r += px[0]; g += px[1]; b += px[2]; n += 1
    if n == 0:
        return (110, 122, 138)
    c = (r // n, g // n, b // n)
    # 向中性钢灰收敛一点，保留识别色但避免高饱和荧光
    avg = sum(c) / 3
    return tuple(clamp(v * 0.78 + avg * 0.22) for v in c)


def seed_of(name):
    return int(hashlib.md5(name.encode("utf-8")).hexdigest()[:8], 16)


def base_plate(c, bevel=True):
    """带倒角与 1px 外框的金属底板。"""
    im = Image.new("RGBA", (SIZE, SIZE), c + (255,))
    d = ImageDraw.Draw(im)
    if bevel:
        d.rectangle((0, 0, 15, 15), outline=OUTLINE)
        d.line((1, 1, 14, 1), fill=mix(c, 0.34))
        d.line((1, 1, 1, 14), fill=mix(c, 0.22))
        d.line((1, 14, 14, 14), fill=mix(c, 0.52, True))
        d.line((14, 1, 14, 14), fill=mix(c, 0.40, True))
    return im, d


def rivets(d, positions=None, color=STEEL_HI):
    for x, y in positions or ((2, 2), (13, 2), (2, 13), (13, 13)):
        d.point((x, y), fill=color)
        d.point((x, y + 1), fill=SHADOW)


def seam(d, y=5, c=None):
    col = c or mix((70, 80, 94), 0.0)
    d.line((1, y, 14, y), fill=col)
    d.line((1, y + 1, 14, y + 1), fill=STEEL_HI)


def louver(d, x0, y0, x1, y1, c=None):
    dark = c or (34, 40, 50, 255)
    d.rectangle((x0, y0, x1, y1), fill=dark, outline=OUTLINE)
    for y in range(y0 + 1, y1, 2):
        d.line((x0 + 1, y, x1 - 1, y), fill=STEEL_MID)


def hazard(d, x0, y0, x1, y1):
    d.rectangle((x0, y0, x1, y1), fill=(34, 38, 44, 255), outline=OUTLINE)
    for x in range(x0 + 1, x1):
        for y in range(y0 + 1, y1):
            if ((x - x0) + (y - y0)) % 4 < 2:
                d.point((x, y), fill=HAZARD)


def led(d, x, y, color=LED_CYAN):
    d.point((x, y), fill=OUTLINE)
    d.rectangle((x - 1, y, x + 1, y + 1), fill=color)
    d.point((x, y), fill=mix(color[:3], 0.55))


def gear(d, cx, cy, r, color=BRASS):
    """16x16 可读性齿轮：齿 + 轮缘 + 轮毂 + 中心孔。"""
    for a in range(0, 360, 45):
        rad = math.radians(a)
        tx = cx + int(round((r + 1) * math.cos(rad)))
        ty = cy + int(round((r + 1) * math.sin(rad)))
        d.rectangle((tx - 1, ty - 1, tx + 1, ty + 1), fill=color)
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=color, outline=OUTLINE)
    d.ellipse((cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1), outline=mix(color[:3], 0.35))
    d.ellipse((cx - 2, cy - 2, cx + 2, cy + 2), fill=SHADOW, outline=STEEL_HI)
    d.point((cx, cy), fill=OUTLINE)


def shaft(d, horizontal=True, color=(168, 180, 196, 255)):
    if horizontal:
        d.rectangle((1, 6, 14, 9), fill=color, outline=OUTLINE)
        d.line((2, 6, 13, 6), fill=mix(color[:3], 0.4))
        d.line((2, 9, 13, 9), fill=mix(color[:3], 0.45, True))
        d.rectangle((3, 5, 4, 10), fill=STEEL_MID, outline=OUTLINE)
        d.rectangle((11, 5, 12, 10), fill=STEEL_MID, outline=OUTLINE)
        d.point((7, 7), fill=OUTLINE)
    else:
        d.rectangle((6, 1, 9, 14), fill=color, outline=OUTLINE)
        d.line((6, 2, 6, 13), fill=mix(color[:3], 0.4))
        d.rectangle((5, 3, 10, 4), fill=STEEL_MID, outline=OUTLINE)
        d.rectangle((5, 11, 10, 12), fill=STEEL_MID, outline=OUTLINE)


def gauge(d, cx, cy, color=LED_GREEN):
    d.ellipse((cx - 3, cy - 3, cx + 3, cy + 3), fill=(226, 228, 218, 255), outline=OUTLINE)
    d.line((cx, cy, cx + 2, cy - 2), fill=(194, 56, 48, 255))
    d.point((cx, cy), fill=OUTLINE)
    d.point((cx + 2, cy - 2), fill=color)


def pipe(d, vertical=True, color=COPPER):
    if vertical:
        d.rectangle((6, 0, 9, 15), fill=color, outline=OUTLINE)
        d.line((7, 1, 7, 14), fill=mix(color[:3], 0.35))
        d.rectangle((5, 3, 10, 4), fill=STEEL_MID, outline=OUTLINE)
        d.rectangle((5, 11, 10, 12), fill=STEEL_MID, outline=OUTLINE)
    else:
        d.rectangle((0, 6, 15, 9), fill=color, outline=OUTLINE)
        d.line((1, 7, 14, 7), fill=mix(color[:3], 0.35))
        d.rectangle((3, 5, 4, 10), fill=STEEL_MID, outline=OUTLINE)
        d.rectangle((11, 5, 12, 10), fill=STEEL_MID, outline=OUTLINE)


def circuit(d, c):
    hi = mix(c[:3], 0.4)
    for x in (3, 7, 11):
        d.line((x, 2, x, 13), fill=hi)
    for y in (4, 8, 12):
        d.line((2, y, 13, y), fill=hi)
    for x, y in ((3, 4), (7, 8), (11, 12), (11, 4), (3, 12)):
        d.rectangle((x - 1, y - 1, x + 1, y + 1), fill=OUTLINE)
        d.point((x, y), fill=LED_CYAN)


def crystal_lattice(d, c):
    hi = mix(c[:3], 0.45)
    for x, y in ((4, 4), (10, 4), (7, 7), (4, 10), (10, 10)):
        d.rectangle((x - 1, y - 1, x + 1, y + 1), fill=hi, outline=OUTLINE)
        d.point((x, y), fill=mix(c[:3], 0.7))
    d.line((4, 4, 10, 10), fill=STEEL_MID)
    d.line((10, 4, 4, 10), fill=STEEL_MID)


def classify(name):
    """按 ID 关键词判定工艺母题。"""
    n = name.lower()
    if "transmission_casing" in n: return "shaft"
    if "gear_casing" in n: return "gear"
    if any(k in n for k in ("gear", "cog", "sprocket", "transmission")): return "gear"
    if any(k in n for k in ("shaft", "axle", "drive", "rotor", "spindle")): return "shaft"
    if any(k in n for k in ("belt", "chain", "pulley")): return "belt"
    if any(k in n for k in ("clutch", "disc", "flywheel", "bearing", "coupling", "flange")): return "bearing"
    if any(k in n for k in ("turbine", "fan", "impeller", "propeller", "compressor")): return "turbine"
    if any(k in n for k in ("boiler", "furnace", "heat", "thermal", "radiator", "cooling", "cdu", "exchanger")): return "thermal"
    if any(k in n for k in ("pipe", "fluid", "valve", "pump", "coolant", "tank", "reservoir")): return "pipe"
    if any(k in n for k in ("casing", "hull", "plate", "frame", "panel", "block", "wall", "scaffold")): return "casing"
    if any(k in n for k in ("wafer", "litho", "chip", "circuit", "transistor", "cpu", "eda", "silicon", "semicond")): return "circuit"
    if any(k in n for k in ("laser", "euv", "optical", "sensor", "camera", "radar", "lens", "spectrum")): return "optic"
    if any(k in n for k in ("motor", "generator", "dynamo", "grid", "solar", "battery", "capacitor", "wire", "cable")): return "electric"
    if any(k in n for k in ("rocket", "satellite", "orbital", "space", "probe", "fusion", "reactor", "elevator")): return "aero"
    if any(k in n for k in ("conveyor", "arm", "cnc", "assembler", "press", "crane", "agv", "oht", "asrs", "mes")): return "factory"
    return "machine"


def draw_face(name, variant, c, motif=None):
    """绘制方块某一面：front / side / top / bottom 各自不同构图。"""
    motif = motif or classify(name)
    im, d = base_plate(c)
    s = seed_of(name + variant)
    hi = mix(c[:3], 0.30)
    lo = mix(c[:3], 0.55, True)
    dark = mix(c[:3], 0.72, True)

    if variant == "top":
        # 顶盖：内嵌检修盖板 + 十字槽 + 四角螺栓
        d.rectangle((2, 2, 13, 13), fill=lo, outline=OUTLINE)
        d.rectangle((3, 3, 12, 12), outline=hi)
        d.line((7, 4, 7, 11), fill=STEEL_MID)
        d.line((4, 7, 11, 7), fill=STEEL_MID)
        d.rectangle((6, 6, 9, 9), fill=mix(c[:3], 0.35), outline=OUTLINE)
        rivets(d, color=STEEL_HI)
        if motif in ("gear", "bearing", "turbine"):
            gear(d, 8, 8, 3, BRASS)
        elif motif == "pipe":
            d.ellipse((5, 5, 10, 10), fill=COPPER, outline=OUTLINE)
            d.point((8, 8), fill=OUTLINE)
        elif motif == "electric":
            led(d, 8, 8, LED_CYAN)
        return im

    if variant == "bottom":
        d.rectangle((2, 2, 13, 13), fill=dark, outline=OUTLINE)
        for x in (4, 8, 12):
            d.line((x, 3, x, 12), fill=lo)
        rivets(d, color=STEEL_MID)
        return im

    if variant == "side":
        # 侧面：散热栅 + 竖向加强筋 + 主色铭牌
        d.rectangle((2, 3, 13, 12), fill=lo, outline=OUTLINE)
        louver(d, 3, 5, 8, 11)
        d.rectangle((10, 5, 12, 11), fill=mix(c[:3], 0.22), outline=OUTLINE)
        d.line((10, 6, 12, 6), fill=hi)
        rivets(d, color=STEEL_HI)
        if s % 3 == 0:
            led(d, 11, 4, LED_GREEN if s % 2 else LED_CYAN)
        return im

    # front：正面主面板（辨识度最高的一面）
    d.rectangle((1, 2, 14, 13), fill=lo, outline=OUTLINE)
    d.line((2, 3, 13, 3), fill=hi)
    d.line((2, 12, 13, 12), fill=dark)
    if "casing" in name.lower() and motif in ("gear", "shaft", "belt", "bearing", "turbine"):
        # 机壳家族：铆钉面板 + 铭牌式小徽记，与全尺寸机械本体一眼区分
        d.rectangle((2, 4, 13, 11), fill=mix(c[:3], 0.14), outline=OUTLINE)
        d.line((2, 8, 13, 8), fill=dark)
        d.line((2, 9, 13, 9), fill=hi)
        louver(d, 3, 5, 7, 7)
        if motif == "gear":
            gear(d, 11, 8, 2, BRASS)
        elif motif == "shaft":
            shaft(d, True, STEEL_MID)
        elif motif == "turbine":
            d.ellipse((9, 5, 13, 10), fill=STEEL_MID, outline=OUTLINE)
            d.point((11, 7), fill=BRASS)
        else:
            gauge(d, 11, 7)
        led(d, 12, 3, LED_CYAN)
    elif motif == "gear":
        d.rectangle((3, 4, 12, 11), fill=dark, outline=OUTLINE)
        gear(d, 6, 8, 3, BRASS)
        gear(d, 11, 8, 2, mix(BRASS[:3], 0.25))
        led(d, 12, 3, LED_CYAN)
    elif motif == "shaft":
        d.rectangle((2, 4, 13, 11), fill=dark, outline=OUTLINE)
        shaft(d, True)
        d.rectangle((2, 4, 3, 11), fill=STEEL_MID, outline=OUTLINE)
        d.rectangle((12, 4, 13, 11), fill=STEEL_MID, outline=OUTLINE)
        gauge(d, 12, 12)
    elif motif == "belt":
        d.rectangle((3, 4, 12, 11), fill=dark, outline=OUTLINE)
        d.ellipse((3, 5, 8, 10), fill=STEEL_MID, outline=OUTLINE)
        d.ellipse((8, 5, 13, 10), fill=STEEL_MID, outline=OUTLINE)
        d.line((5, 5, 11, 5), fill=(34, 36, 42, 255))
        d.line((5, 10, 11, 10), fill=(34, 36, 42, 255))
        d.point((5, 7), fill=OUTLINE); d.point((11, 7), fill=OUTLINE)
    elif motif == "bearing":
        d.rectangle((3, 3, 12, 12), fill=dark, outline=OUTLINE)
        d.ellipse((3, 3, 12, 12), fill=STEEL_MID, outline=OUTLINE)
        d.ellipse((5, 5, 10, 10), fill=lo, outline=OUTLINE)
        for a in range(0, 360, 60):
            rad = math.radians(a)
            d.point((7 + int(2 * math.cos(rad)), 7 + int(2 * math.sin(rad))), fill=STEEL_HI)
        d.ellipse((6, 6, 9, 9), fill=OUTLINE)
    elif motif == "turbine":
        d.rectangle((2, 3, 13, 12), fill=dark, outline=OUTLINE)
        d.ellipse((3, 3, 12, 12), fill=STEEL_MID, outline=OUTLINE)
        for a in range(0, 360, 45):
            rad = math.radians(a)
            d.line((7, 7, 7 + int(4 * math.cos(rad)), 7 + int(4 * math.sin(rad))), fill=hi)
        d.ellipse((6, 6, 9, 9), fill=BRASS, outline=OUTLINE)
    elif motif == "thermal":
        d.rectangle((3, 3, 12, 12), fill=dark, outline=OUTLINE)
        for x in (4, 6, 8, 10, 12):
            d.line((x, 4, x, 11), fill=COPPER if x % 4 == 0 else BRASS)
        gauge(d, 12, 4, LED_RED)
        led(d, 4, 12, LED_RED)
    elif motif == "pipe":
        d.rectangle((2, 3, 13, 12), fill=dark, outline=OUTLINE)
        pipe(d, False, COPPER)
        pipe(d, True, mix(COPPER[:3], 0.2))
        led(d, 12, 4, LED_GREEN)
    elif motif == "casing":
        d.rectangle((2, 3, 13, 12), fill=mix(c[:3], 0.15), outline=OUTLINE)
        d.line((2, 8, 13, 8), fill=dark)
        d.line((2, 9, 13, 9), fill=hi)
        louver(d, 4, 4, 11, 7)
        if s % 4 == 0:
            hazard(d, 3, 10, 12, 12)
        else:
            d.rectangle((4, 10, 11, 12), fill=dark, outline=OUTLINE)
            led(d, 10, 11, LED_CYAN)
    elif motif == "circuit":
        circuit(d, c)
        led(d, 12, 4, LED_CYAN)
    elif motif == "optic":
        d.rectangle((3, 3, 12, 12), fill=dark, outline=OUTLINE)
        d.ellipse((4, 4, 11, 11), fill=(58, 96, 124, 255), outline=STEEL_HI)
        d.ellipse((6, 6, 9, 9), fill=LED_CYAN, outline=OUTLINE)
        d.point((7, 7), fill=(235, 250, 255, 255))
    elif motif == "electric":
        d.rectangle((3, 3, 12, 12), fill=dark, outline=OUTLINE)
        for x in (5, 8, 11):
            d.rectangle((x, 4, x + 1, 11), fill=BRASS, outline=OUTLINE)
        led(d, 3, 12, LED_GREEN)
        led(d, 12, 12, LED_RED)
    elif motif == "aero":
        d.rectangle((3, 3, 12, 12), fill=dark, outline=OUTLINE)
        crystal_lattice(d, c)
        led(d, 12, 4, LED_CYAN)
    elif motif == "factory":
        d.rectangle((3, 3, 12, 12), fill=dark, outline=OUTLINE)
        shaft(d, True, STEEL_MID)
        gear(d, 6, 11, 2, BRASS)
        hazard(d, 3, 3, 12, 4)
    else:
        louver(d, 3, 4, 7, 11)
        gauge(d, 11, 6)
        led(d, 11, 10, LED_GREEN)
        d.rectangle((3, 12, 12, 12), fill=hi)
    # 少量确定性工业标识：警示条 / 仪表，让同系列方块也各有辨识度
    if s % 11 == 0:
        hazard(d, 3, 12, 11, 13)
    elif s % 13 == 0:
        gauge(d, 12, 11, LED_GREEN)
    rivets(d, color=STEEL_HI)
    return im


def draw_item(name, c, motif=None):
    """物品图标：带 1px 描边与高光的独立机械零件剪影。"""
    motif = motif or classify(name)
    s = seed_of(name)
    im = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    hi = mix(c[:3], 0.38)
    lo = mix(c[:3], 0.45, True)
    main = c[:3] + (255,)

    if motif == "gear" or "gear" in name:
        gear(d, 8, 8, 5, main)
    elif motif == "shaft" or "shaft" in name:
        shaft(d, True, main)
        d.rectangle((3, 4, 4, 11), fill=BRASS, outline=OUTLINE)
        d.rectangle((11, 4, 12, 11), fill=BRASS, outline=OUTLINE)
    elif "belt" in name:
        d.ellipse((2, 4, 8, 11), fill=STEEL_MID, outline=OUTLINE)
        d.ellipse((8, 4, 14, 11), fill=STEEL_MID, outline=OUTLINE)
        d.rectangle((3, 3, 13, 4), fill=(36, 38, 44, 255), outline=OUTLINE)
        d.rectangle((3, 11, 13, 12), fill=(36, 38, 44, 255), outline=OUTLINE)
        d.ellipse((4, 6, 6, 9), fill=OUTLINE); d.ellipse((10, 6, 12, 9), fill=OUTLINE)
    elif "chain" in name:
        for y in (3, 7, 11):
            d.ellipse((2, y, 8, y + 3), fill=main, outline=OUTLINE)
            d.ellipse((8, y, 14, y + 3), fill=hi, outline=OUTLINE)
            d.point((5, y + 1), fill=OUTLINE); d.point((11, y + 1), fill=OUTLINE)
    elif "disc" in name:
        d.ellipse((2, 2, 13, 13), fill=main, outline=OUTLINE)
        d.ellipse((4, 4, 11, 11), outline=lo)
        d.ellipse((6, 6, 9, 9), fill=SHADOW, outline=STEEL_HI)
        for a in range(0, 360, 45):
            rad = math.radians(a)
            d.point((8 + int(4 * math.cos(rad)), 8 + int(4 * math.sin(rad))), fill=BRASS)
    elif "bearing" in name:
        d.ellipse((2, 2, 13, 13), fill=STEEL_MID, outline=OUTLINE)
        d.ellipse((4, 4, 11, 11), fill=lo, outline=OUTLINE)
        for a in range(0, 360, 60):
            rad = math.radians(a)
            x, y = 8 + int(3 * math.cos(rad)), 8 + int(3 * math.sin(rad))
            d.rectangle((x - 1, y - 1, x + 1, y + 1), fill=STEEL_HI, outline=OUTLINE)
        d.ellipse((6, 6, 10, 10), fill=SHADOW, outline=OUTLINE)
    elif "flange" in name:
        d.rectangle((4, 2, 11, 13), fill=main, outline=OUTLINE)
        d.rectangle((2, 4, 13, 11), fill=hi, outline=OUTLINE)
        d.rectangle((5, 5, 10, 10), fill=SHADOW, outline=OUTLINE)
        rivets(d, ((3, 5), (12, 5), (3, 10), (12, 10)), STEEL_HI)
    elif "panel" in name:
        d.rectangle((2, 2, 13, 13), fill=main, outline=OUTLINE)
        d.line((2, 8, 13, 8), fill=lo)
        louver(d, 4, 4, 11, 6)
        rivets(d)
    elif motif == "circuit" or "chip" in name or "transistor" in name:
        d.rectangle((3, 3, 12, 12), fill=(36, 44, 52, 255), outline=OUTLINE)
        d.rectangle((5, 5, 10, 10), fill=main, outline=STEEL_HI)
        for x in (4, 7, 10):
            d.point((x, 2), fill=BRASS); d.point((x, 13), fill=BRASS)
            d.point((2, x + 1), fill=BRASS); d.point((13, x + 1), fill=BRASS)
        d.point((8, 8), fill=LED_CYAN)
    elif "wafer" in name:
        d.ellipse((1, 2, 14, 13), fill=(120, 156, 186, 255), outline=OUTLINE)
        d.line((8, 3, 8, 12), fill=OUTLINE)
        d.line((2, 8, 13, 8), fill=OUTLINE)
        d.point((5, 5), fill=LED_CYAN); d.point((10, 10), fill=LED_CYAN)
    elif "ingot" in name or "plate" in name or "alloy" in name:
        d.polygon([(2, 6), (5, 3), (14, 3), (12, 12), (3, 12)], fill=main, outline=OUTLINE)
        d.line((5, 4, 13, 4), fill=hi)
        d.line((4, 11, 11, 11), fill=lo)
    elif "dust" in name or "powder" in name or "oxide" in name:
        s = seed_of(name)
        for i in range(18):
            x = 3 + (s * (i + 1) * 7) % 11
            y = 3 + (s * (i + 1) * 11 + i * 3) % 11
            d.point((x, y), fill=hi if i % 3 == 0 else main)
    elif "battery" in name:
        d.rectangle((3, 3, 12, 13), fill=main, outline=OUTLINE)
        d.rectangle((6, 1, 9, 3), fill=STEEL_HI, outline=OUTLINE)
        d.rectangle((4, 5, 11, 7), fill=LED_GREEN)
        d.rectangle((4, 9, 11, 11), fill=lo)
    elif "pipe" in name or "coolant" in name or "fluid" in name:
        pipe(d, True, main)
    elif "crystal" in name or "quartz" in name or "gem" in name:
        d.polygon([(8, 1), (13, 6), (8, 15), (3, 6)], fill=main, outline=OUTLINE)
        d.line((8, 2, 8, 14), fill=hi)
        d.line((4, 6, 12, 6), fill=lo)
    else:
        # 通用工业零件：六角外壳 + 中心孔 + 高光
        d.polygon([(4, 2), (12, 2), (14, 8), (12, 14), (4, 14), (2, 8)], fill=main, outline=OUTLINE)
        d.line((4, 3, 11, 3), fill=hi)
        d.rectangle((6, 6, 10, 10), fill=lo, outline=OUTLINE)
        d.point((8, 8), fill=LED_CYAN if s % 2 == 0 else STEEL_HI)
    return im
