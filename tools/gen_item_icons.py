#!/usr/bin/env python3
"""Alpha2 build171a — draw distinct, readable 32x32 item icons for ALL pure Items.

Root cause of "items rendered as wrong blocks": these were registered as plain
Item (not BlockItem) but their models pointed at starcoretech:block/<name>,
so Minecraft rendered a flat cube using the block texture. This script:
  1) generates hand-drawn, shape-recognisable 32x32 icons in textures/item/
  2) rewrites models/item/<name>.json to parent item/generated with layer0

Pure stdlib PNG writer. Safe to re-run.
"""
import json, os, struct, zlib, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
AST = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
ITEX = f"{AST}/textures/item"
IMOD = f"{AST}/models/item"
os.makedirs(ITEX, exist_ok=True)

S = 32
T = lambda r, g, b, a=255: (r, g, b, a)
CLEAR = T(0, 0, 0, 0)
BLACK = T(20, 20, 24)
DARK = T(38, 38, 44)
GRAY = T(110, 112, 120)
SILVER = T(180, 184, 192)
WHITE = T(238, 240, 245)
GOLD = T(240, 195, 60)
GOLDD = T(170, 125, 30)
RED = T(200, 55, 50)
ORANGE = T(230, 135, 45)
CYAN = T(70, 210, 225)
BLUE = T(70, 120, 220)
PURPLE = T(160, 80, 210)
GREEN = T(80, 195, 100)
BROWN = T(130, 88, 48)


def blank(): return [[CLEAR for _ in range(S)] for _ in range(S)]
def px(p, x, y, c):
    if 0 <= x < S and 0 <= y < S: p[y][x] = c
def rect(p, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1): px(p, x, y, c)
def disc(p, cx, cy, r, c):
    for y in range(cy - r, cy + r + 1):
        for x in range(cx - r, cx + r + 1):
            if (x - cx) ** 2 + (y - cy) ** 2 <= r * r: px(p, x, y, c)
def ring(p, cx, cy, ro, ri, c):
    for y in range(cy - ro, cy + ro + 1):
        for x in range(cx - ro, cx + ro + 1):
            d2 = (x - cx) ** 2 + (y - cy) ** 2
            if ri * ri <= d2 <= ro * ro: px(p, x, y, c)
def line(p, x0, y0, x1, y1, c, w=1):
    dx, dy = x1 - x0, y1 - y0
    n = max(abs(dx), abs(dy), 1)
    for i in range(n + 1):
        x, y = x0 + dx * i // n, y0 + dy * i // n
        for oy in range(w):
            for ox in range(w): px(p, x + ox, y + oy, c)
def outline_disc(p, cx, cy, r, edge):
    for y in range(cy - r - 1, cy + r + 2):
        for x in range(cx - r - 1, cx + r + 2):
            d2 = (x - cx) ** 2 + (y - cy) ** 2
            if r * r <= d2 <= (r + 1) * (r + 1): px(p, x, y, edge)


def icon_record(label):
    p = blank()
    disc(p, 16, 16, 13, BLACK)
    ring(p, 16, 16, 12, 10, DARK)
    ring(p, 16, 16, 8, 7, T(60, 60, 66))
    disc(p, 16, 16, 6, label)
    disc(p, 16, 16, 2, WHITE)
    for a in range(0, 360, 45):
        import math
        x, y = 16 + int(10 * math.cos(math.radians(a))), 16 + int(10 * math.sin(math.radians(a)))
        px(p, x, y, T(90, 90, 96))
    outline_disc(p, 16, 16, 13, T(12, 12, 16))
    return p


def icon_gear(color):
    p = blank()
    import math
    # teeth
    for a in range(0, 360, 45):
        x, y = 16 + int(12 * math.cos(math.radians(a))), 16 + int(12 * math.sin(math.radians(a)))
        disc(p, x, y, 3, color)
    disc(p, 16, 16, 11, color)
    ring(p, 16, 16, 10, 8, GOLDD if color == GOLD else DARK)
    disc(p, 16, 16, 4, DARK)
    disc(p, 16, 16, 2, WHITE)
    return p


def icon_bicycle():
    p = blank()
    for cx in (9, 23):
        ring(p, cx, 21, 6, 4, DARK)
        ring(p, cx, 21, 3, 2, SILVER)
        line(p, cx, 21, cx, 21, GOLD)
    line(p, 9, 21, 15, 13, RED, 2)
    line(p, 15, 13, 23, 21, RED, 2)
    line(p, 9, 21, 19, 21, RED, 2)
    line(p, 15, 13, 19, 21, RED, 2)
    line(p, 19, 11, 22, 11, BLACK, 2)
    line(p, 19, 11, 17, 13, SILVER)
    return p


def icon_lock():
    p = blank()
    ring(p, 16, 12, 7, 5, GOLD)
    rect(p, 8, 12, 24, 12, GOLD)
    rect(p, 7, 13, 25, 27, GOLDD)
    rect(p, 8, 14, 24, 26, GOLD)
    disc(p, 16, 19, 3, DARK)
    rect(p, 15, 19, 17, 24, DARK)
    return p


def icon_coin():
    p = blank()
    disc(p, 16, 16, 13, GOLDD)
    disc(p, 16, 16, 11, GOLD)
    ring(p, 16, 16, 9, 8, T(255, 225, 110))
    rect(p, 15, 9, 17, 23, GOLDD)
    rect(p, 9, 15, 23, 17, GOLDD)
    return p


def icon_paper(base, mark):
    p = blank()
    rect(p, 7, 4, 25, 28, DARK)
    rect(p, 8, 5, 24, 27, base)
    for y in (10, 14, 18, 22):
        rect(p, 11, y, 21, y, GRAY)
    rect(p, 11, 6, 18, 8, mark)
    disc(p, 21, 23, 3, RED)
    return p


def icon_badge():
    p = blank()
    disc(p, 16, 16, 12, GOLDD)
    disc(p, 16, 16, 10, GOLD)
    for a in range(0, 360, 60):
        import math
        x, y = 16 + int(11 * math.cos(math.radians(a))), 16 + int(11 * math.sin(math.radians(a)))
        px(p, x, y, WHITE)
    rect(p, 13, 10, 19, 22, RED)
    disc(p, 16, 9, 2, WHITE)
    return p


def icon_briefcase():
    p = blank()
    rect(p, 4, 11, 28, 27, BROWN)
    rect(p, 5, 12, 27, 26, T(165, 115, 65))
    rect(p, 12, 7, 20, 11, DARK)
    rect(p, 13, 8, 19, 11, GOLD)
    rect(p, 14, 17, 18, 20, GOLD)
    return p


def icon_crystal():
    p = blank()
    pts = [(16, 3), (24, 12), (20, 27), (12, 27), (8, 12)]
    for i in range(len(pts)):
        line(p, *pts[i], *pts[(i + 1) % len(pts)], PURPLE, 2)
    for y in range(6, 26):
        w = min(7, (y - 3) // 2 + 2)
        rect(p, 16 - w, y, 16 + w, y, T(120, 60, 175) if y % 3 else T(180, 110, 230))
    line(p, 16, 4, 14, 25, WHITE)
    return p


def icon_ingot(color, edge):
    p = blank()
    for y in range(12, 23):
        rect(p, 7 + (y - 12) // 3, y, 25 - (y - 12) // 3, y, color)
    rect(p, 7, 12, 25, 12, edge)
    rect(p, 9, 21, 23, 22, edge)
    rect(p, 10, 13, 13, 15, WHITE)
    return p


def icon_ore(base, vein):
    p = blank()
    disc(p, 16, 16, 12, GRAY)
    for x in range(6, 27):
        for y in range(6, 27):
            if (x * 7 + y * 11) % 9 < 2 and (x - 16) ** 2 + (y - 16) ** 2 < 130:
                px(p, x, y, DARK)
    for cx, cy in ((12, 12), (20, 14), (15, 21), (23, 22)):
        disc(p, cx, cy, 3, vein)
        disc(p, cx - 1, cy - 1, 1, WHITE)
    return p


def icon_fuelrod():
    p = blank()
    rect(p, 13, 3, 19, 5, SILVER)
    rect(p, 14, 6, 18, 27, GREEN)
    rect(p, 15, 7, 17, 26, T(130, 235, 120))
    for y in range(9, 26, 4): rect(p, 14, y, 18, y, DARK)
    disc(p, 16, 16, 2, WHITE)
    return p


def icon_chip(color):
    p = blank()
    rect(p, 6, 6, 26, 26, DARK)
    rect(p, 8, 8, 24, 24, color)
    rect(p, 11, 11, 21, 21, DARK)
    rect(p, 13, 13, 19, 19, WHITE)
    for y in (3, 4, 28, 29):
        for x in range(10, 23, 4): rect(p, x, y, x + 1, y, SILVER)
    for x in (3, 4, 28, 29):
        for y in range(10, 23, 4): rect(p, x, y, x, y + 1, SILVER)
    return p


def icon_arrow(color):
    p = blank()
    rect(p, 8, 13, 20, 19, color)
    for i in range(8):
        rect(p, 19 - i, 13 - i, 22 - i, 19 + i, color) if i < 5 else None
    line(p, 19, 6, 28, 16, WHITE, 2)
    line(p, 28, 16, 19, 26, WHITE, 2)
    return p


def icon_cable():
    p = blank()
    for r in (9, 7):
        ring(p, 16, 16, r + 2, r, DARK)
    ring(p, 16, 16, 6, 4, CYAN)
    line(p, 20, 20, 28, 28, DARK, 3)
    line(p, 28, 28, 30, 26, SILVER, 2)
    return p


def icon_nanite():
    p = blank()
    for cx, cy in ((10, 10), (20, 8), (15, 17), (24, 20), (8, 23)):
        disc(p, cx, cy, 3, CYAN)
        disc(p, cx - 1, cy - 1, 1, WHITE)
        for dx in (-4, 4): px(p, cx + dx, cy, GRAY)
        for dy in (-4, 4): px(p, cx, cy + dy, GRAY)
    return p


def icon_key():
    p = blank()
    ring(p, 11, 11, 7, 4, GOLD)
    line(p, 16, 16, 27, 27, GOLD, 3)
    rect(p, 23, 23, 25, 25, GOLDD)
    rect(p, 27, 27, 29, 29, GOLDD)
    return p


def icon_flask(base):
    p = blank()
    rect(p, 13, 4, 19, 6, SILVER)
    rect(p, 14, 7, 18, 13, WHITE)
    for y in range(14, 28):
        rect(p, 9 + (y - 14) // 4, y, 23 - (y - 14) // 4, y, base)
    rect(p, 10, 26, 22, 27, DARK)
    disc(p, 13, 20, 1, WHITE)
    disc(p, 19, 24, 1, WHITE)
    return p


def icon_portal():
    p = blank()
    ring(p, 16, 16, 12, 8, PURPLE)
    ring(p, 16, 16, 7, 5, CYAN)
    disc(p, 16, 16, 4, DARK)
    for a in range(0, 360, 45):
        import math
        x, y = 16 + int(10 * math.cos(math.radians(a))), 16 + int(10 * math.sin(math.radians(a)))
        px(p, x, y, WHITE)
    return p


def icon_teleporter():
    p = blank()
    rect(p, 8, 6, 24, 26, DARK)
    rect(p, 10, 8, 22, 20, CYAN)
    rect(p, 12, 10, 20, 18, BLUE)
    disc(p, 16, 14, 2, WHITE)
    for y in (22, 24): rect(p, 11, y, 21, y, GRAY)
    return p


ICONS = {
    "disc_star": lambda: icon_record(GOLD),
    "disc_note": lambda: icon_record(CYAN),
    "disc_sun": lambda: icon_record(ORANGE),
    "gear_item": lambda: icon_gear(SILVER),
    "gear_item_a1": lambda: icon_gear(GOLD),
    "bicycle": icon_bicycle,
    "lock_item": icon_lock,
    "corp_coin": icon_coin,
    "corp_contract": lambda: icon_paper(WHITE, BLUE),
    "corp_bond": lambda: icon_paper(T(240, 230, 190), GOLD),
    "corp_stock": lambda: icon_paper(T(220, 240, 220), GREEN),
    "corp_badge": icon_badge,
    "corp_briefcase": icon_briefcase,
    "corp_seal": lambda: icon_record(RED),
    "crystal_shard": icon_crystal,
    "purified_ingot": lambda: icon_ingot(SILVER, WHITE),
    "enriched_uranium": lambda: icon_ingot(GREEN, DARK),
    "ore_concentrate": lambda: icon_ore(BROWN, ORANGE),
    "uranium_ore_item": lambda: icon_ore(GRAY, GREEN),
    "fuel_rod_item": icon_fuelrod,
    "energy_upgrade": lambda: icon_chip(CYAN),
    "speed_upgrade": lambda: icon_arrow(ORANGE),
    "range_upgrade": lambda: icon_arrow(BLUE),
    "cable_item": icon_cable,
    "nanite": icon_nanite,
    "portal_key": icon_key,
    "chemical_catalyst": lambda: icon_flask(PURPLE),
    "portable_teleporter": icon_teleporter,
}


def write_png(path, p):
    raw = b"".join(b"\x00" + b"".join(bytes(c) for c in row) for row in p)
    def ch(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    png = (b"\x89PNG\r\n\x1a\n" + ch(b"IHDR", struct.pack(">IIBBBBB", S, S, 8, 6, 0, 0, 0))
           + ch(b"IDAT", zlib.compress(raw, 9)) + ch(b"IEND", b""))
    open(path, "wb").write(png)
    return len(png)


def main():
    total = 0
    for name, fn in ICONS.items():
        icon = fn()
        n = write_png(f"{ITEX}/{name}.png", icon)
        total += n
        model = {"parent": "item/generated", "textures": {"layer0": f"starcoretech:item/{name}"}}
        json.dump(model, open(f"{IMOD}/{name}.json", "w", encoding="utf-8"), indent=2)
        print(f"  {name}: 32x32 icon ({n:,} B) + model fixed")
    print(f"item icons done: {len(ICONS)} pure items, {total:,} bytes")

if __name__ == "__main__":
    main()
