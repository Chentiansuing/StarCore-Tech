#!/usr/bin/env python3
"""Alpha 1 textures for StarCore Tech. Pure stdlib PNG writer."""
import os, struct, zlib, math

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
    with open(path, "wb") as f: f.write(out)

def blank(r=0,g=0,b=0,a=255): return [(r,g,b,a)]*(SIZE*SIZE)
def setp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): setp(px,x,y,c)

IRON=(120,126,132,255); IRON_LT=(168,174,180,255); IRON_DK=(78,84,90,255)
STEEL=(96,104,112,255); COPPER=(184,112,64,255); GOLD=(220,180,72,255)
RED=(190,56,52,255); GREEN=(72,176,88,255); BLUE=(64,132,196,255)
CYAN=(80,208,216,255); DARK=(40,44,48,255); YELLOW=(230,200,60,255)
ORANGE=(220,120,40,255); WHITE=(240,240,240,255); BROWN=(120,76,40,255)

def battery(color, bars):
    px=blank(*DARK); rect(px,2,1,13,14,STEEL); rect(px,3,2,12,13,(28,32,36,255))
    for i in range(bars): rect(px,4,4+i*2,11,5+i*2,color)
    rect(px,6,13,9,14,IRON_LT)
    rect(px,0,6,1,9,IRON_LT); rect(px,14,6,15,9,IRON_LT)
    return px

def battery_tier1(): return battery(GREEN,2)
def battery_tier2(): return battery(BLUE,4)

def charger():
    px=blank(*STEEL); rect(px,2,2,13,13,DARK)
    rect(px,4,4,11,10,CYAN); rect(px,5,5,10,9,BLUE)
    rect(px,6,11,9,13,GOLD)  # prongs
    setp(px,7,12,YELLOW); setp(px,8,12,YELLOW)
    return px

def ponder():
    px=blank(*(60,52,90,255))
    for y in range(SIZE):
        for x in range(SIZE):
            if (x+y)%5==0: setp(px,x,y,(80,68,120,255))
    rect(px,4,4,11,11,(200,190,240,255))
    rect(px,6,6,9,9,WHITE)
    rect(px,7,3,8,12,(120,100,180,255))  # thought line
    return px

def steel_cable():
    px=blank(*(0,0,0,0))
    rect(px,6,0,9,15,IRON_DK); rect(px,0,6,15,9,IRON_DK)
    rect(px,7,0,8,15,IRON_LT); rect(px,0,7,15,8,IRON_LT)
    rect(px,6,6,9,9,COPPER)
    return px

def cart():
    px=blank(*(0,0,0,0))
    rect(px,2,6,13,12,BROWN); rect(px,2,6,13,7,IRON_DK)
    for x in (3,11):
        for y in range(11,14):
            if (x-7)**2+(y-12)**2<5: setp(px,x,y,IRON_LT)
    rect(px,3,4,12,5,IRON)
    return px

def snowplow():
    px=blank(*STEEL)
    rect(px,2,4,13,12,(220,230,240,255))
    rect(px,2,9,13,13,IRON_LT)
    rect(px,3,5,12,8,BLUE)
    for x in (4,8,12): setp(px,x,7,WHITE)
    rect(px,1,3,2,13,RED)
    return px

def music_disc(color1, color2, symbol):
    px=blank(*(0,0,0,0))
    for y in range(SIZE):
        for x in range(SIZE):
            dx,dy=x-7.5,y-7.5; r=dx*dx+dy*dy
            if r<50: setp(px,x,y,color1)
            if 6<r<12: setp(px,x,y,color2)
            if r<3: setp(px,x,y,(20,20,20,255))
    if symbol=='note':
        rect(px,6,5,7,10,WHITE); rect(px,7,9,10,10,WHITE)
    elif symbol=='star':
        for dx,dy in [(0,-3),(0,3),(-3,0),(3,0)]: setp(px,7+dx,7+dy,WHITE)
    else:
        rect(px,5,6,10,9,WHITE)
    return px

def disc_star(): return music_disc((60,40,100,255),(200,80,200,255),'star')
def disc_note(): return music_disc((40,80,120,255),(80,200,240,255),'note')
def disc_sun(): return music_disc((120,70,30,255),(255,180,60,255),'sun')

def factory_power():
    px=blank(*DARK); rect(px,0,0,15,15,STEEL)
    for x in range(2,14,2): rect(px,x,2,x,13,COPPER)
    rect(px,0,0,15,2,IRON_LT); rect(px,0,13,15,15,IRON_LT)
    rect(px,5,6,10,10,CYAN); setp(px,7,7,WHITE); setp(px,8,8,WHITE)
    return px

def connector():
    px=blank(*(0,0,0,0))
    rect(px,2,6,13,9,IRON_DK); rect(px,6,2,9,13,IRON_DK)
    rect(px,3,7,12,8,COPPER); rect(px,7,3,8,12,COPPER)
    rect(px,6,6,9,9,GOLD)
    return px

def gear(big=False):
    px=blank(*(0,0,0,0)); cx,cy=7.5,7.5
    for y in range(SIZE):
        for x in range(SIZE):
            r=(x-cx)**2+(y-cy)**2
            lim = 55 if big else 42
            inner = 14 if big else 10
            if inner<r<lim: setp(px,x,y,IRON if not big else STEEL)
    for a in range(8):
        x=7+int((6 if big else 5)*math.cos(a*math.pi/4))
        y=7+int((6 if big else 5)*math.sin(a*math.pi/4))
        rect(px,x-1,y-1,x+1,y+1,IRON_LT)
    setp(px,7,7,DARK); setp(px,8,8,DARK)
    if big:
        for a in range(4):
            x=7+int(3*math.cos(a*math.pi/2)); y=7+int(3*math.sin(a*math.pi/2))
            setp(px,x,y,GOLD)
    return px

def large_gear(): return gear(True)
def gear_item(): return gear(False)

def excavator():
    px=blank(*STEEL); rect(px,2,2,13,13,IRON_DK)
    for x in range(4,13,3): rect(px,x,4,x,12,IRON_LT)
    rect(px,3,3,5,5,COPPER); rect(px,11,3,13,5,COPPER)
    rect(px,6,9,9,12,GOLD)
    return px

def vacuum_hopper():
    px=blank(*IRON)
    rect(px,0,0,15,2,IRON_LT); rect(px,0,14,15,15,IRON_DK)
    rect(px,2,3,13,12,STEEL)
    for x in (3,6,9,12): rect(px,x,4,x,11,IRON_DK)
    rect(px,6,6,9,9,CYAN)
    for c in [(2,3),(13,3),(2,12),(13,12)]: setp(px,*c,COPPER)
    return px

def fast_redstone():
    px=blank(*(0,0,0,0))
    rect(px,0,6,15,9,RED); rect(px,0,7,15,8,(255,80,60,255))
    for x in (3,7,11): rect(px,x,5,x,10,GOLD)
    return px

def oil_drum():
    px=blank(*IRON_DK)
    rect(px,2,1,13,14,(70,62,50,255))
    rect(px,2,4,13,4,IRON_LT); rect(px,2,11,13,11,IRON_LT)
    rect(px,5,6,10,9,(40,36,32,255))
    setp(px,7,7,YELLOW); setp(px,8,8,YELLOW)
    return px

def steam_engine():
    px=blank(*DARK); rect(px,1,1,14,14,STEEL)
    rect(px,2,2,7,13,COPPER); rect(px,9,2,14,13,COPPER)
    rect(px,3,4,6,11,IRON_DK); rect(px,10,4,13,11,IRON_DK)
    rect(px,6,0,9,15,IRON_LT)  # piston
    rect(px,0,7,15,8,IRON_LT)
    for x in (3,4,11,12): setp(px,x,2,WHITE)  # steam
    return px

def power_axle():
    px=blank(*IRON)
    rect(px,0,6,15,9,STEEL); rect(px,0,6,15,6,IRON_LT); rect(px,0,9,15,9,IRON_DK)
    rect(px,4,4,5,11,GOLD); rect(px,10,4,11,11,GOLD)
    rect(px,6,7,9,8,COPPER)
    return px

def crusher_wheel():
    px=blank(*(0,0,0,0))
    for y in range(SIZE):
        for x in range(SIZE):
            r=(x-7.5)**2+(y-7.5)**2
            if 12<r<52: setp(px,x,y,IRON)
    for a in range(12):
        x=7+int(6*math.cos(a*math.pi/6)); y=7+int(6*math.sin(a*math.pi/6))
        setp(px,x,y,IRON_DK)
    setp(px,7,7,GOLD); setp(px,8,8,GOLD)
    return px

def water_wheel():
    px=blank(*(0,0,0,0))
    for y in range(SIZE):
        for x in range(SIZE):
            r=(x-7.5)**2+(y-7.5)**2
            if 14<r<52: setp(px,x,y,BROWN)
            elif 6<r<=14: setp(px,x,y,IRON)
    for a in range(8):
        x=7+int(6*math.cos(a*math.pi/4)); y=7+int(6*math.sin(a*math.pi/4))
        rect(px,x-1,y-1,x+1,y+1,BROWN)
    for x in range(2,14,3): setp(px,x,3,BLUE)
    return px

def windmill_fan():
    px=blank(*DARK); rect(px,1,1,14,14,STEEL)
    for dx,dy in [(-4,-4),(4,-4),(-4,4),(4,4)]:
        x,y=7+dx,7+dy
        for t in range(3): setp(px,x+int(t*0.7),y,WHITE)
    rect(px,6,6,9,9,IRON_LT); setp(px,7,7,GOLD); setp(px,8,8,GOLD)
    return px

def npc_worker():
    px=blank(*(0,0,0,0))
    rect(px,5,2,10,5,(220,180,140,255))  # head
    setp(px,6,3,DARK); setp(px,9,3,DARK)
    rect(px,4,6,11,12,BLUE)  # body
    rect(px,5,9,6,13,IRON_LT); rect(px,9,9,10,13,IRON_LT)
    rect(px,2,7,4,9,(220,180,140,255))  # arms
    rect(px,11,7,13,9,(220,180,140,255))
    return px

TEXTURES = {
    "battery_tier1": battery_tier1, "battery_tier2": battery_tier2,
    "charger": charger, "ponder": ponder, "steel_cable": steel_cable,
    "cart": cart, "snowplow": snowplow,
    "disc_star": disc_star, "disc_note": disc_note, "disc_sun": disc_sun,
    "factory_power": factory_power, "connector": connector,
    "large_gear": large_gear, "gear_item": gear_item,
    "excavator": excavator, "vacuum_hopper": vacuum_hopper,
    "fast_redstone": fast_redstone, "oil_drum": oil_drum,
    "steam_engine": steam_engine, "power_axle": power_axle,
    "crusher_wheel": crusher_wheel, "water_wheel": water_wheel,
    "windmill_fan": windmill_fan, "npc_worker": npc_worker,
}

def main():
    import sys
    root = sys.argv[1] if len(sys.argv) > 1 else "."
    count = 0
    for version in ("fabric-1.20.1",):
        tex_dir = os.path.join(root, version, "src/main/resources/assets/starcoretech/textures/block")
        for name, gen in TEXTURES.items():
            png(os.path.join(tex_dir, name + ".png"), gen()); count += 1
    print(f"Generated {count} Alpha1 textures ({len(TEXTURES)} x 2 versions)")

if __name__ == "__main__": main()
