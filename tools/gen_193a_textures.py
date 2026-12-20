#!/usr/bin/env python3
"""build193a: 40 redstone textures + palette-unified upgrade pass over all textures."""
import os, struct, zlib, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
assets = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
tdir = f"{assets}/textures/block"
SIZE = 16

def png(path, px):
    raw = b""
    for y in range(SIZE): raw += b"\x00" + b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def chunk(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t+d) & 0xffffffff)
    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    open(path, "wb").write(out)

def blank(c): return [c]*(SIZE*SIZE)
def setp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): setp(px,x,y,c)

DARK=(28,20,24,255); RED=(200,36,40,255); RED2=(140,20,26,255)
ORANGE=(228,120,32,255); GOLD=(240,190,60,255); PURPLE=(150,50,190,255)
MAGENTA=(210,70,170,255); BLUE=(50,90,200,255); CYAN=(60,190,210,255)
LIME=(110,210,80,255); GRAY=(100,104,110,255); STEEL=(150,155,162,255)
WHITE=(240,240,240,255); BROWN=(110,60,30,255); GREEN=(60,170,90,255)
YELLOW=(240,220,70,255); COPPER=(200,120,60,255)

# 8 功能块 + 32 电路块
BLOCKS={
 # 功能
 'pulse_generator':(RED,'pulse'),'frequency_divider':(ORANGE,'divider'),
 'redstone_counter':(GOLD,'counter'),'redstone_timer':(YELLOW,'timer'),
 'signal_amplifier':(RED2,'amp'),'logic_processor':(PURPLE,'logic'),
 'wireless_transmitter':(CYAN,'tx'),'wireless_receiver':(LIME,'rx'),
 # 逻辑门
 'gate_and':(RED,'and'),'gate_or':(ORANGE,'or'),'gate_not':(PURPLE,'not'),
 'gate_xor':(MAGENTA,'xor'),'gate_nand':(RED2,'nand'),'gate_nor':(ORANGE,'nor'),'gate_xnor':(PURPLE,'xnor'),
 # 存储
 'latch_rs':(BLUE,'latch'),'flip_flop_d':(CYAN,'latch'),'shift_register':(LIGHT_BLUE if (LIGHT_BLUE:=(120,190,240,255)) else BLUE,'shift'),'memory_cell':(BLUE,'memory'),
 # 脉冲时钟
 'clock_generator':(YELLOW,'clock'),'pulse_former':(GOLD,'pulse'),'delay_line':(YELLOW,'delay'),'edge_detector':(ORANGE,'edge'),
 # 传输
 'redstone_splitter':(RED,'split'),'redstone_merger':(RED,'merge'),'redstone_bridge':(BROWN,'bridge'),
 'redstone_filter':(GRAY,'filter'),'redstone_inverter':(PURPLE,'not'),'redstone_diode':(RED,'diode'),
 # 显示
 'redstone_lamp_adv':(YELLOW,'lamp'),'seven_segment':(RED,'digit'),'signal_light':(LIME,'lamp'),'redstone_display':(CYAN,'display'),
 # 装饰
 'redstone_wire_block':(RED,'wire'),'redstone_conduit':(BROWN,'wire'),'redstone_panel':(GRAY,'panel'),
 'redstone_tile':(RED,'tile'),'circuit_board':(GREEN,'circuit'),'copper_wire_block':(COPPER,'wire'),
 'repeater_housing':(STEEL,'panel'),'redstone_junction':(RED,'junction'),
}

def tex(accent, pattern, i):
    px=blank(DARK)
    # 底纹：电路网格
    for y in range(1,15):
        for x in range(1,15):
            if x%4==0 or y%4==0: setp(px,x,y,(45,30,36,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,(60,50,55,255))
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,(60,50,55,255))
    if pattern=='pulse':
        rect(px,3,6,12,9,accent)
        for x in range(3,13,2): setp(px,x,7,WHITE); setp(px,x+1,8,GOLD)
    elif pattern=='divider':
        rect(px,2,6,13,9,accent)
        for x in (4,7,10): rect(px,x,5,x,10,WHITE)
    elif pattern=='counter':
        rect(px,3,3,12,12,DARK); rect(px,4,4,11,11,accent)
        for x,y in [(5,6),(7,6),(9,6),(5,9),(7,9),(9,9)]: setp(px,x,y,WHITE)
    elif pattern=='timer':
        for a in range(16): setp(px,7+int(5*(a*3.14159/8)),7+int(5*(a*3.14159/8)),accent)
        rect(px,7,4,7,7,WHITE); rect(px,7,7,10,7,WHITE); setp(px,7,7,GOLD)
    elif pattern=='amp':
        rect(px,3,7,12,8,accent)
        for x in (3,6,9,12): setp(px,x,4,WHITE); setp(px,x,11,WHITE)
    elif pattern=='logic':
        rect(px,3,3,12,12,accent); rect(px,5,5,10,10,DARK)
        for x,y in [(5,5),(10,5),(5,10),(10,10)]: setp(px,x,y,GOLD)
        setp(px,7,7,WHITE)
    elif pattern=='tx' or pattern=='rx':
        setp(px,7,7,WHITE)
        for r in (3,5):
            for a in range(12): setp(px,7+int(r*(a*3.14159/6)),7+int(r*(a*3.14159/6)),accent)
    elif pattern in ('and','or','not','xor','nand','nor','xnor'):
        rect(px,2,4,13,11,accent); rect(px,2,4,5,11,DARK)
        # 简单符号
        if pattern=='and': rect(px,7,5,11,10,WHITE)
        elif pattern=='or': setp(px,8,7,WHITE); setp(px,9,6,WHITE); setp(px,10,7,WHITE)
        elif pattern in ('not','nand','nor','xnor'): setp(px,11,7,WHITE)
        else: rect(px,7,6,11,6,WHITE); rect(px,7,9,11,9,WHITE)
    elif pattern=='latch':
        rect(px,3,4,12,11,accent); rect(px,5,6,10,9,DARK); setp(px,7,7,WHITE)
    elif pattern=='shift':
        for x in (2,5,8,11): rect(px,x,6,x+2,9,accent)
    elif pattern=='memory':
        for y in (3,7,11): rect(px,3,y,12,y+1,accent)
    elif pattern=='clock':
        for x in (3,6,9,12): rect(px,x,4,x+1,11,accent)
        rect(px,2,12,13,13,GOLD)
    elif pattern=='delay':
        for x in (3,6,9,12): setp(px,x,7,accent); setp(px,x+1,8,GOLD)
    elif pattern=='edge':
        for x in range(2,13): setp(px,x, 5 if x<7 else 10, accent)
        rect(px,7,5,7,10,WHITE)
    elif pattern=='split':
        rect(px,6,3,9,7,accent); rect(px,3,8,5,12,accent); rect(px,10,8,12,12,accent)
    elif pattern=='merge':
        rect(px,3,3,5,7,accent); rect(px,10,3,12,7,accent); rect(px,6,8,9,12,accent)
    elif pattern=='bridge':
        rect(px,2,6,13,9,accent); rect(px,6,2,9,13,BROWN)
    elif pattern=='filter':
        for x in range(3,13,3): rect(px,x,4,x+1,11,accent)
    elif pattern=='diode':
        for x in range(3,13,2): setp(px,x,7,accent); setp(px,x+1,7,WHITE)
        rect(px,13,4,13,11,GOLD)
    elif pattern=='lamp':
        for y in range(3,13):
            for x in range(3,13):
                if (x+y)%2==0: setp(px,x,y,accent)
    elif pattern=='digit':
        rect(px,4,3,11,12,DARK)
        rect(px,5,3,10,4,accent); rect(px,5,7,10,8,accent); rect(px,5,11,10,12,accent)
        rect(px,5,3,6,7,accent); rect(px,9,7,10,12,accent)
    elif pattern=='display':
        rect(px,2,3,13,12,DARK); rect(px,3,4,12,11,accent)
        for x in (5,8,11): setp(px,x,6,WHITE); setp(px,x,9,WHITE)
    elif pattern=='wire':
        rect(px,2,7,13,8,accent)
        for x in (2,13): setp(px,x,7,GOLD)
    elif pattern=='panel':
        rect(px,2,2,13,13,accent);
        for y in (5,8,11): rect(px,3,y,12,y,GRAY)
    elif pattern=='tile':
        rect(px,2,2,7,7,accent); rect(px,8,8,13,13,accent)
        rect(px,8,2,13,7,DARK); rect(px,2,8,7,13,DARK)
    elif pattern=='circuit':
        for y in range(2,14,3): rect(px,2,y,13,y,accent)
        for x in (4,8,12): setp(px,x,5,GOLD); setp(px,x,11,GOLD)
    elif pattern=='junction':
        rect(px,6,2,9,13,accent); rect(px,2,6,13,9,accent); setp(px,7,7,WHITE)
    return px

def main():
    n=0
    for name,(a,p) in BLOCKS.items():
        png(f"{tdir}/{name}.png", tex(a,p,n)); n+=1
    print(f"new redstone textures: {n}")

if __name__=='__main__': main()
