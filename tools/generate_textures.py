#!/usr/bin/env python3
"""Generate 16x16 Minecraft-style pixel textures for StarCore Tech blocks.
Uses only Python standard library (zlib + struct) - no Pillow required.
"""
import os
import struct
import zlib

SIZE = 16


def png(path, pixels):
    """Write a 16x16 RGBA PNG from a list of (r,g,b,a) tuples."""
    raw = b""
    for y in range(SIZE):
        raw += b"\x00"  # filter: none
        for x in range(SIZE):
            raw += bytes(pixels[y * SIZE + x])

    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    header = struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0)  # 8-bit RGBA
    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(out)


def blank(r=0, g=0, b=0, a=255):
    return [(r, g, b, a)] * (SIZE * SIZE)


def setp(px, x, y, color):
    if 0 <= x < SIZE and 0 <= y < SIZE:
        px[y * SIZE + x] = color


def rect(px, x0, y0, x1, y1, color):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            setp(px, x, y, color)


# ---------- Palettes ----------
IRON = (120, 126, 132, 255)
IRON_LT = (168, 174, 180, 255)
IRON_DK = (78, 84, 90, 255)
STEEL = (96, 104, 112, 255)
COPPER = (184, 112, 64, 255)
GOLD = (220, 180, 72, 255)
RED = (190, 56, 52, 255)
GREEN = (72, 176, 88, 255)
BLUE = (64, 132, 196, 255)
CYAN = (80, 208, 216, 255)
DARK = (40, 44, 48, 255)
CARD = (196, 168, 120, 255)
CARD_DK = (160, 132, 88, 255)
RUBBER = (36, 38, 40, 255)
GLASS = (148, 212, 224, 255)


def advanced_hopper():
    px = blank(*IRON)
    # Body gradient
    for y in range(SIZE):
        for x in range(SIZE):
            shade = IRON_LT if (x + y) % 7 == 0 else IRON
            setp(px, x, y, shade)
    rect(px, 0, 0, 15, 1, IRON_LT)       # top rim
    rect(px, 0, 14, 15, 15, IRON_DK)     # bottom rim
    rect(px, 2, 3, 13, 12, STEEL)        # inner plate
    rect(px, 6, 4, 9, 11, IRON_DK)       # central funnel neck
    rect(px, 7, 5, 8, 10, DARK)          # funnel hole
    for x in (2, 13):
        for y in (3, 12):
            setp(px, x, y, COPPER)       # rivets
    return px


def fan():
    px = blank(*DARK)
    rect(px, 1, 1, 14, 14, STEEL)        # frame
    rect(px, 2, 2, 13, 13, IRON_DK)      # inner ring
    # 4 diagonal blades
    for t in range(5):
        setp(px, 7 + t, 7 + t, IRON_LT)
        setp(px, 7 - t, 7 + t, IRON_LT)
        setp(px, 7 + t, 7 - t, IRON_LT)
        setp(px, 7 - t, 7 - t, IRON_LT)
    rect(px, 6, 6, 9, 9, COPPER)         # hub
    setp(px, 7, 7, GOLD)
    setp(px, 8, 8, GOLD)
    return px


def conveyor():
    px = blank(*IRON_DK)
    for y in range(SIZE):
        for x in range(SIZE):
            c = STEEL if (x // 4) % 2 == 0 else IRON
            setp(px, x, y, c)
    for x in range(0, SIZE, 4):
        rect(px, x, 0, x, 15, IRON_LT)   # rollers
    rect(px, 0, 0, 15, 0, IRON_DK)
    rect(px, 0, 15, 15, 15, IRON_DK)
    for x in (2, 6, 10, 14):
        setp(px, x, 7, RED)              # direction marks
        setp(px, x, 8, RED)
    return px


def cardboard():
    px = blank(*CARD)
    # Corrugated stripes
    for y in range(0, SIZE, 3):
        rect(px, 0, y, 15, y, CARD_DK)
    rect(px, 0, 0, 15, 0, CARD_DK)
    rect(px, 0, 15, 15, 15, CARD_DK)
    rect(px, 0, 0, 0, 15, CARD_DK)
    rect(px, 15, 0, 15, 15, CARD_DK)
    # Tape stripe
    rect(px, 7, 0, 8, 15, (172, 144, 96, 255))
    return px


def pc_case():
    px = blank(*DARK)
    rect(px, 1, 1, 14, 14, STEEL)        # case panel
    rect(px, 2, 2, 13, 13, IRON_DK)
    # Ventilation grille
    for y in range(3, 13, 2):
        rect(px, 3, y, 9, y, DARK)
    # Power button + LED
    rect(px, 11, 3, 13, 5, GREEN)
    setp(px, 12, 4, CYAN)
    rect(px, 11, 8, 13, 12, IRON_LT)     # drive bay
    rect(px, 11, 9, 13, 9, DARK)
    rect(px, 11, 11, 13, 11, DARK)
    return px


def wheel():
    px = blank(*RUBBER)
    # Round tire
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = x - 7.5, y - 7.5
            r = dx * dx + dy * dy
            if r > 56:
                setp(px, x, y, (0, 0, 0, 0))  # transparent corners
            elif r < 20:
                setp(px, x, y, IRON)         # hub
            elif r < 30:
                setp(px, x, y, STEEL)        # rim
            elif r > 48 and (x + y) % 3 == 0:
                setp(px, x, y, (60, 62, 64, 255))  # tread pattern
    # Hub bolts
    for dx, dy in ((-3, 0), (3, 0), (0, -3), (0, 3)):
        setp(px, 7 + dx, 7 + dy, IRON_DK)
    setp(px, 7, 7, GOLD)
    return px


def super_motor():
    px = blank(*IRON_DK)
    rect(px, 2, 2, 13, 13, COPPER)       # copper winding body
    for x in range(3, 13, 3):
        rect(px, x, 2, x, 13, GOLD)      # winding bands
    rect(px, 5, 5, 10, 10, STEEL)        # center
    rect(px, 6, 0, 9, 15, IRON_LT)       # output shaft
    rect(px, 0, 6, 15, 9, IRON_LT)       # cross shaft
    rect(px, 7, 7, 8, 8, CYAN)           # power indicator
    return px


def shared_chest():
    px = blank(*(132, 88, 48, 255))      # wood base
    for y in range(SIZE):
        for x in range(SIZE):
            if (x + y) % 5 == 0:
                setp(px, x, y, (112, 72, 40, 255))
    rect(px, 0, 0, 15, 2, (96, 60, 32, 255))   # lid
    rect(px, 0, 3, 15, 3, GOLD)                # gold trim
    rect(px, 0, 13, 15, 15, (96, 60, 32, 255))
    rect(px, 6, 6, 9, 9, IRON_LT)              # lock
    setp(px, 7, 7, CYAN)                       # shared glow
    setp(px, 8, 8, CYAN)
    rect(px, 2, 6, 4, 9, GOLD)                 # side bands
    rect(px, 11, 6, 13, 9, GOLD)
    return px


def teleporter():
    px = blank(*DARK)
    rect(px, 1, 1, 14, 14, STEEL)
    rect(px, 2, 2, 13, 13, (24, 28, 36, 255))
    # Glowing ring
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = x - 7.5, y - 7.5
            r = dx * dx + dy * dy
            if 24 < r < 42:
                setp(px, x, y, CYAN)
            elif 10 < r < 20:
                setp(px, x, y, BLUE)
    setp(px, 7, 7, (255, 255, 255, 255))
    setp(px, 8, 8, (255, 255, 255, 255))
    # Corner accents
    for cx, cy in ((1, 1), (14, 1), (1, 14), (14, 14)):
        setp(px, cx, cy, GOLD)
    return px


def axle():
    px = blank(*IRON)
    # Horizontal shaft with metallic highlight
    rect(px, 0, 6, 15, 9, STEEL)
    rect(px, 0, 6, 15, 6, IRON_LT)
    rect(px, 0, 9, 15, 9, IRON_DK)
    # Gear collars
    for x in (2, 7, 12):
        rect(px, x, 4, x + 1, 11, IRON_DK)
        rect(px, x, 4, x + 1, 4, GOLD)
        rect(px, x, 11, x + 1, 11, GOLD)
    return px


def large_chest():
    px = blank(*(132, 88, 48, 255))
    for y in range(SIZE):
        for x in range(SIZE):
            if (x + y) % 4 == 0:
                setp(px, x, y, (112, 72, 40, 255))
    rect(px, 0, 0, 15, 2, (96, 60, 32, 255))
    rect(px, 0, 3, 15, 3, GOLD)
    rect(px, 0, 13, 15, 15, (96, 60, 32, 255))
    rect(px, 6, 6, 9, 9, IRON_LT)          # lock
    setp(px, 7, 7, CYAN)
    setp(px, 8, 8, CYAN)
    for x in (1, 7, 13):                     # triple bands (54 slots)
        rect(px, x, 4, x, 12, GOLD)
    return px


def battery(tier_color):
    px = blank(*DARK)
    rect(px, 2, 1, 13, 14, STEEL)
    rect(px, 3, 2, 12, 13, (28, 32, 36, 255))
    rect(px, 4, 3, 11, 4, tier_color)       # charge bar top
    rect(px, 4, 11, 11, 12, tier_color)     # charge bar bottom
    rect(px, 6, 5, 9, 10, tier_color)       # core glow
    setp(px, 7, 6, (255, 255, 255, 255))
    setp(px, 8, 7, (255, 255, 255, 255))
    rect(px, 0, 6, 1, 9, IRON_LT)           # terminals
    rect(px, 14, 6, 15, 9, IRON_LT)
    return px


def battery_basic():
    return battery(GREEN)


def battery_advanced():
    return battery(BLUE)


def battery_ultimate():
    return battery((200, 80, 220, 255))


def fluid_tank():
    px = blank(*STEEL)
    rect(px, 2, 0, 13, 15, (48, 60, 72, 255))    # glass body
    rect(px, 4, 6, 11, 14, (64, 140, 200, 255))  # fluid level
    rect(px, 4, 6, 11, 6, CYAN)                   # surface
    rect(px, 0, 0, 15, 1, IRON_LT)                # metal rims
    rect(px, 0, 14, 15, 15, IRON_LT)
    rect(px, 0, 0, 1, 15, IRON_LT)
    rect(px, 14, 0, 15, 15, IRON_LT)
    for y in (3, 9):
        setp(px, 3, y, IRON_LT)
        setp(px, 12, y, IRON_LT)
    return px


def auto_furnace():
    px = blank(*(110, 110, 114, 255))
    for y in range(SIZE):
        for x in range(SIZE):
            if (x + y) % 6 == 0:
                setp(px, x, y, (96, 96, 100, 255))
    rect(px, 1, 1, 14, 14, (88, 88, 92, 255))
    rect(px, 3, 4, 12, 10, DARK)                   # furnace mouth
    rect(px, 4, 7, 11, 10, (220, 96, 32, 255))     # fire
    rect(px, 5, 8, 10, 9, (255, 180, 48, 255))
    rect(px, 3, 12, 12, 13, IRON_LT)               # energy slot
    rect(px, 11, 2, 13, 3, GREEN)                  # power LED
    return px


TEXTURES = {
    "advanced_hopper": advanced_hopper,
    "fan": fan,
    "conveyor": conveyor,
    "cardboard": cardboard,
    "pc_case": pc_case,
    "wheel": wheel,
    "super_motor": super_motor,
    "shared_chest": shared_chest,
    "teleporter": teleporter,
    "axle": axle,
    "large_chest": large_chest,
    "battery_basic": battery_basic,
    "battery_advanced": battery_advanced,
    "battery_ultimate": battery_ultimate,
    "fluid_tank": fluid_tank,
    "auto_furnace": auto_furnace,
}


def main():
    import sys
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    count = 0
    for version in ("fabric-1.20.1", "fabric-1.20.4"):
        tex_dir = os.path.join(root, version, "src/main/resources/assets/starcoretech/textures/block")
        for name, gen in TEXTURES.items():
            png(os.path.join(tex_dir, name + ".png"), gen())
            count += 1
    print(f"Generated {count} textures ({len(TEXTURES)} blocks x 2 versions)")


if __name__ == "__main__":
    main()
