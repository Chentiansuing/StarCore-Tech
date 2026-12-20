#!/usr/bin/env python3
"""build203a resources: 27 pure-tech control blocks, single version 1.20.1."""
import os, struct, zlib, json, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
assets = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
data = f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
tdir = f"{assets}/textures/block"
SIZE = 16

def png(path, px):
    raw=b""
    for y in range(SIZE): raw+=b"\x00"+b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def ch(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    out=b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw,9))+ch(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True); open(path,"wb").write(out)

def blank(c): return [c]*(SIZE*SIZE)
def sp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): sp(px,x,y,c)

DARK=(28,30,36,255); RED=(200,48,44,255); ORANGE=(228,128,40,255)
GOLD=(236,190,70,255); CYAN=(70,200,215,255); BLUE=(52,110,210,255)
LIME=(120,210,90,255); PURPLE=(150,70,195,255); MAGENTA=(210,80,170,255)
GRAY=(110,116,124,255); STEEL=(160,166,174,255); WHITE=(240,242,246,255)
LIGHT=(205,210,216,255); DGRAY=(60,64,70,255)

NAMES={
 'item_threshold_switch':'物品阈值开关','sequencer':'红石序列器','item_counter':'物品计数器',
 'flow_valve':'流量阀','pulse_encoder':'脉冲编码器','cycle_timer':'循环计时器',
 'stock_monitor':'库存监视器','item_request_terminal':'物品请求终端','stress_gauge':'应力/转速表',
 'priority_merger':'优先合并器','filter_pipe':'过滤管道','precision_hopper':'精密漏斗',
 'rate_limiter':'速率限制器','timed_dispenser':'定时配给器','delay_relay':'延迟继电器',
 'pulse_counter':'脉冲计数器','torque_converter':'扭矩转换器','servo_valve':'伺服阀',
 'logic_cable':'逻辑线缆','mechanical_and_gate':'机械与门','signal_converter':'信号转换器',
 'timing_crystal':'计时晶振','control_panel_advanced':'高级控制面板','readout_display':'读数显示器',
 'data_server_adv':'高级数据服务器','diagnostic_terminal':'诊断终端',
}
ACC={
 'item_threshold_switch':RED,'sequencer':GOLD,'item_counter':LIME,'flow_valve':ORANGE,
 'pulse_encoder':MAGENTA,'cycle_timer':YELLOW if (YELLOW:=(238,222,80,255)) else GOLD,
 'stock_monitor':CYAN,'item_request_terminal':BLUE,'stress_gauge':LIGHT,
 'priority_merger':RED,'filter_pipe':LIGHT,'precision_hopper':STEEL,'rate_limiter':ORANGE,
 'timed_dispenser':GOLD,'delay_relay':YELLOW,'pulse_counter':LIME,'torque_converter':GRAY,
 'servo_valve':CYAN,'logic_cable':PURPLE,'mechanical_and_gate':BLUE,'signal_converter':MAGENTA,
 'timing_crystal':CYAN,'control_panel_advanced':DGRAY,'readout_display':LIME,
 'data_server_adv':BLUE,'diagnostic_terminal':GRAY,
}
PAT={
 'item_threshold_switch':'bar7','sequencer':'steps','item_counter':'digits','flow_valve':'valve',
 'pulse_encoder':'bars','cycle_timer':'arc','stock_monitor':'bar7','item_request_terminal':'signal',
 'stress_gauge':'gauge','priority_merger':'merge','filter_pipe':'filter','precision_hopper':'hopper',
 'rate_limiter':'valve','timed_dispenser':'clock','delay_relay':'wire','pulse_counter':'digits',
 'torque_converter':'gear','servo_valve':'valve','logic_cable':'wire','mechanical_and_gate':'gate',
 'signal_converter':'convert','timing_crystal':'crystal','control_panel_advanced':'panel',
 'readout_display':'digits','data_server_adv':'server','diagnostic_terminal':'panel',
}

def tex(a,p,i):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if x%4==0 or y%4==0: sp(px,x,y,(42,45,52,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,(62,66,72,255))
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,(62,66,72,255))
    if p=='bar7':
        rect(px,3,3,12,12,DGRAY)
        for k in range(7):
            y=4+k
            if k<4: sp(px,7,y,a)
        rect(px,4,11,11,12,a)
    elif p=='steps':
        for i in range(4):
            rect(px,2+i*3,4,4+i*3,7, a if i%2==0 else DGRAY)
            rect(px,2+i*3,9,4+i*3,12, DGRAY if i%2==0 else a)
    elif p=='digits':
        rect(px,3,3,12,12,DGRAY)
        rect(px,5,4,10,5,a); rect(px,5,7,10,8,a); rect(px,5,10,10,11,a)
        rect(px,5,4,6,8,a); rect(px,9,7,10,12,a)
    elif p=='valve':
        rect(px,3,7,12,8,STEEL)
        rect(px,6,3,9,12,a); sp(px,7,7,WHITE)
    elif p=='bars':
        for i in range(4): rect(px,3+i*3,4,4+i*3,11,a if i<2 else DGRAY)
    elif p=='arc':
        for k in range(16):
            ang=k*3.14159/8
            sp(px,7+int(5*__import__('math').cos(ang)),7+int(5*__import__('math').sin(ang)),a if k<10 else DGRAY)
        sp(px,7,7,WHITE)
    elif p=='signal':
        sp(px,7,9,WHITE)
        for r in (3,5):
            for k in range(10):
                ang=k*3.14159/5
                sp(px,7+int(r*__import__('math').cos(ang)),7+int(r*__import__('math').sin(ang)),a)
    elif p=='gauge':
        rect(px,2,2,13,13,DGRAY)
        for k in range(12):
            ang=k*3.14159/6
            sp(px,7+int(5*__import__('math').cos(ang)),7+int(5*__import__('math').sin(ang)),a if k<8 else GRAY)
        rect(px,7,4,7,7,WHITE)
    elif p=='merge':
        rect(px,3,3,5,7,a); rect(px,10,3,12,7,a); rect(px,6,8,9,12,a)
    elif p=='filter':
        for x in (4,7,10): rect(px,x,4,x+1,11,a)
    elif p=='hopper':
        rect(px,3,3,12,6,STEEL); rect(px,4,7,11,12,a); sp(px,7,12,WHITE)
    elif p=='clock':
        rect(px,4,3,11,12,DGRAY)
        for k in range(4): sp(px,6+k*2,5,a)
        rect(px,6,8,9,9,a)
    elif p=='wire':
        rect(px,2,7,13,8,a)
        for x in (3,7,11): sp(px,x,7,WHITE)
    elif p=='gear':
        for k in range(8):
            ang=k*3.14159/4
            sp(px,7+int(5*__import__('math').cos(ang)),7+int(5*__import__('math').sin(ang)),STEEL)
        rect(px,5,5,10,10,a); sp(px,7,7,DARK)
    elif p=='gate':
        rect(px,2,4,13,11,a); rect(px,2,4,5,11,DARK); rect(px,8,6,11,9,WHITE)
    elif p=='convert':
        rect(px,3,3,7,12,a); rect(px,8,3,12,12,STEEL); sp(px,7,7,WHITE)
    elif p=='crystal':
        for y in range(3,13):
            w=min(4,(y-2)//2+1)
            rect(px,7-w,y,7+w,y,a)
        sp(px,7,5,WHITE)
    elif p=='panel':
        rect(px,2,2,13,13,DGRAY); rect(px,3,3,12,12,a)
        for y in (6,9): rect(px,4,y,11,y,DARK)
    elif p=='server':
        rect(px,3,2,12,13,DGRAY)
        for y in (4,7,10): rect(px,4,y,11,y+1,a)
    return px

for i,name in enumerate(NAMES):
    png(f"{tdir}/{name}.png",tex(ACC[name],PAT[name],i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{assets}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{assets}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{assets}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:iron_ingot"},{"item":"minecraft:redstone"}],"result":{"item":f"starcoretech:{name}"}},open(f"{data}/{name}.json","w"),indent=2)

for lang,dm in [('zh_cn',{f'block.starcoretech.{k}':v for k,v in NAMES.items()}),('en_us',{f'block.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES})]:
    if lang=='zh_cn': dm.update({f'item.starcoretech.{k}':v for k,v in NAMES.items()})
    else: dm.update({f'item.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES})
    p=f"{assets}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8')); d.update(dm)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"203a resources: {len(NAMES)} blocks")
