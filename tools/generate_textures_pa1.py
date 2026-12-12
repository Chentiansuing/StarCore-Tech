#!/usr/bin/env python3
"""Pre-Alpha 1 textures for StarCore Tech. Pure stdlib PNG writer."""
import os
import struct
import zlib

SIZE = 16


def png(path, pixels):
    raw = b""
    for y in range(SIZE):
        raw += b"\x00"
        for x in range(SIZE):
            raw += bytes(pixels[y * SIZE + x])

    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    header = struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0)
    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(out)


def blank(r=0, g=0, b=0, a=255):
    return [(r, g, b, a)] * (SIZE * SIZE)


def setp(px, x, y, c):
    if 0 <= x < SIZE and 0 <= y < SIZE:
        px[y * SIZE + x] = c


def rect(px, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            setp(px, x, y, c)


IRON=(120,126,132,255); IRON_LT=(168,174,180,255); IRON_DK=(78,84,90,255)
STEEL=(96,104,112,255); COPPER=(184,112,64,255); GOLD=(220,180,72,255)
RED=(190,56,52,255); GREEN=(72,176,88,255); BLUE=(64,132,196,255)
CYAN=(80,208,216,255); DARK=(40,44,48,255); RUBBER=(36,38,40,255)
YELLOW=(230,200,60,255); ORANGE=(220,120,40,255); WHITE=(240,240,240,255)


def item_viewer():
    px=blank(*DARK); rect(px,1,1,14,14,STEEL); rect(px,2,2,13,13,(24,28,36,255))
    rect(px,3,3,12,10,(56,72,88,255))     # screen
    rect(px,4,4,7,5,GREEN); rect(px,4,7,10,8,CYAN); rect(px,4,10,8,11,GOLD)
    rect(px,5,13,10,13,IRON_LT)           # stand
    return px


def advanced_furnace():
    px=blank(*STEEL)
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%5==0: setp(px,x,y,IRON_DK)
    rect(px,2,3,13,11,DARK)
    rect(px,3,7,12,11,ORANGE); rect(px,4,8,11,10,YELLOW)  # fire
    rect(px,2,12,13,13,IRON_LT)
    rect(px,11,1,14,2,CYAN)                # power indicator
    rect(px,1,1,2,2,GOLD)
    return px


def explosion_generator():
    px=blank(*DARK); rect(px,2,2,13,13,IRON_DK)
    for y in range(SIZE):
        for x in range(SIZE):
            dx,dy=x-7.5,y-7.5
            if dx*dx+dy*dy<30: setp(px,x,y,RED)
    rect(px,6,6,9,9,YELLOW); rect(px,7,7,8,8,WHITE)
    for cx,cy in ((2,2),(13,2),(2,13),(13,13)): setp(px,cx,cy,GOLD)
    return px


def mid_pc_case():
    px=blank(*DARK); rect(px,1,1,14,14,STEEL); rect(px,2,2,13,13,IRON_DK)
    for y in range(3,12,2): rect(px,3,y,9,y,DARK)
    rect(px,11,3,13,5,BLUE); setp(px,12,4,CYAN)
    rect(px,11,8,13,12,IRON_LT); rect(px,11,9,13,9,DARK); rect(px,11,11,13,11,DARK)
    rect(px,2,13,13,14,COPPER)
    return px


def cable():
    px=blank(*(0,0,0,0))
    rect(px,6,0,9,15,COPPER)               # vertical wire
    rect(px,0,6,15,9,COPPER)               # horizontal wire
    rect(px,7,0,8,15,GOLD); rect(px,0,7,15,8,GOLD)
    rect(px,6,6,9,9,IRON_LT)               # junction
    return px


def pipe():
    px=blank(*(0,0,0,0))
    rect(px,5,0,10,15,IRON_DK)
    rect(px,0,5,15,10,IRON_DK)
    rect(px,6,0,9,15,IRON); rect(px,0,6,15,9,IRON)
    rect(px,7,0,8,15,CYAN); rect(px,0,7,15,8,CYAN)  # fluid glow
    return px


def lamp():
    px=blank(*IRON_DK)
    rect(px,5,5,10,10,YELLOW)
    rect(px,6,6,9,9,WHITE); setp(px,7,7,(255,255,220,255)); setp(px,8,8,(255,255,220,255))
    rect(px,4,4,11,4,IRON_LT); rect(px,4,11,11,11,IRON_LT)
    rect(px,4,4,4,11,IRON_LT); rect(px,11,4,11,11,IRON_LT)
    return px


def parking_space():
    px=blank(*(70,72,75,255))
    rect(px,1,1,14,14,YELLOW)
    rect(px,2,2,13,13,(70,72,75,255))
    rect(px,3,3,7,12,WHITE); rect(px,5,3,7,5,WHITE)  # "P"-ish marking
    rect(px,9,3,9,12,WHITE); rect(px,9,3,12,5,WHITE); rect(px,9,7,11,7,WHITE)
    return px


def bicycle():
    px=blank(*(0,0,0,0))
    # two wheels
    for cx in (4,11):
        for y in range(SIZE):
            for x in range(SIZE):
                dx,dy=x-cx,y-9
                r=dx*dx+dy*dy
                if 4<r<12: setp(px,x,y,DARK)
                elif r<=4: setp(px,x,y,IRON_LT)
    rect(px,4,9,7,5,RED)      # frame
    rect(px,7,5,11,9,RED)
    rect(px,6,5,9,5,IRON_LT)  # seat/handle
    return px


def mega_shared_chest():
    px=blank(*(120,76,40,255))
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%4==0: setp(px,x,y,(100,62,32,255))
    rect(px,0,0,15,2,(80,48,24,255)); rect(px,0,3,15,3,GOLD)
    rect(px,0,13,15,15,(80,48,24,255))
    rect(px,6,6,9,9,IRON_LT); setp(px,7,7,CYAN); setp(px,8,8,CYAN)
    for x in (1,5,10,14): rect(px,x,4,x,12,GOLD)
    return px


def lock():
    px=blank(*(0,0,0,0))
    rect(px,4,7,11,13,GOLD)             # body
    rect(px,5,8,10,12,(180,140,40,255))
    rect(px,6,3,9,7,IRON_LT)            # shackle
    rect(px,6,3,9,3,WHITE)
    setp(px,7,10,DARK); setp(px,8,10,DARK)  # keyhole
    return px


def power_station():
    px=blank(*DARK); rect(px,0,0,15,15,STEEL)
    rect(px,1,1,14,14,IRON_DK)
    for x in (2,6,10,13): rect(px,x,2,x,13,COPPER)
    rect(px,2,2,13,3,GOLD); rect(px,2,12,13,13,GOLD)
    rect(px,6,6,9,9,CYAN); setp(px,7,7,WHITE); setp(px,8,8,WHITE)
    return px


def fast_redstone_repeater():
    px=blank(*(110,50,45,255))
    rect(px,1,2,14,13,(90,40,36,255))
    rect(px,2,3,6,12,DARK); rect(px,9,3,13,12,DARK)
    rect(px,3,4,5,11,RED); rect(px,10,4,12,11,RED)
    rect(px,7,5,8,10,GOLD)              # torch/lever
    setp(px,7,5,YELLOW); setp(px,8,5,YELLOW)
    return px


def block_heater():
    px=blank(*IRON_DK); rect(px,1,1,14,14,STEEL)
    for y in range(2,14):
        for x in range(2,14):
            if (x+y)%3==0: setp(px,x,y,RED)
            elif (x+y)%3==1: setp(px,x,y,ORANGE)
            else: setp(px,x,y,YELLOW)
    rect(px,6,6,9,9,WHITE)
    return px


def gear():
    px=blank(*(0,0,0,0))
    for y in range(SIZE):
        for x in range(SIZE):
            dx,dy=x-7.5,y-7.5
            r=dx*dx+dy*dy
            if 20<r<50: setp(px,x,y,IRON)
            elif 6<r<=20: setp(px,x,y,IRON_DK)
    for a in range(0,8):
        import math
        x=7+int(6*math.cos(a*math.pi/4)); y=7+int(6*math.sin(a*math.pi/4))
        rect(px,x-1,y-1,x+1,y+1,IRON_LT)
    setp(px,7,7,DARK); setp(px,8,8,DARK)
    return px


def max_tnt():
    px=blank(*(150,40,38,255))
    rect(px,0,0,15,2,IRON_DK); rect(px,0,13,15,15,IRON_DK)
    rect(px,1,3,14,12,RED)
    rect(px,3,5,12,10,WHITE)            # "MAX" band
    rect(px,4,6,11,9,YELLOW)
    rect(px,7,7,8,8,DARK)
    return px


def explosion_suppressor():
    px=blank(*DARK); rect(px,2,2,13,13,STEEL)
    for y in range(SIZE):
        for x in range(SIZE):
            dx,dy=x-7.5,y-7.5
            r=dx*dx+dy*dy
            if 18<r<40: setp(px,x,y,CYAN)
            elif r<=10: setp(px,x,y,BLUE)
    rect(px,7,7,8,8,WHITE)
    for cx,cy in ((2,2),(13,2),(2,13),(13,13)): setp(px,cx,cy,GOLD)
    return px


def pull_rope():
    px=blank(*(0,0,0,0))
    rect(px,7,0,8,15,(160,130,80,255))   # rope
    for y in (0,1,14,15): rect(px,6,y,9,y,IRON_LT)  # anchors
    rect(px,6,7,9,8,COPPER)
    return px


def portable_teleporter():
    px=blank(*(0,0,0,0))
    for y in range(SIZE):
        for x in range(SIZE):
            dx,dy=x-7.5,y-7.5
            r=dx*dx+dy*dy
            if 16<r<42: setp(px,x,y,CYAN)
            elif 4<r<=16: setp(px,x,y,BLUE)
            elif r<=4: setp(px,x,y,WHITE)
    rect(px,0,0,2,2,GOLD); rect(px,13,0,15,2,GOLD)
    return px


TEXTURES = {
    "item_viewer": item_viewer,
    "advanced_furnace": advanced_furnace,
    "explosion_generator": explosion_generator,
    "mid_pc_case": mid_pc_case,
    "cable": cable,
    "pipe": pipe,
    "lamp": lamp,
    "parking_space": parking_space,
    "bicycle": bicycle,
    "mega_shared_chest": mega_shared_chest,
    "lock": lock,
    "power_station": power_station,
    "fast_redstone_repeater": fast_redstone_repeater,
    "block_heater": block_heater,
    "gear": gear,
    "max_tnt": max_tnt,
    "explosion_suppressor": explosion_suppressor,
    "pull_rope": pull_rope,
    "portable_teleporter": portable_teleporter,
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
    print(f"Generated {count} PA1 textures ({len(TEXTURES)} x 2 versions)")


if __name__ == "__main__":
    main()
