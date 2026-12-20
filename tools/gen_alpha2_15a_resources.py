#!/usr/bin/env python3
"""Alpha2 build15a resources: 33 power grid blocks, single version."""
import os, struct, zlib, json, sys, math
root = sys.argv[1] if len(sys.argv) > 1 else "."
assets = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech"
data = f"{root}/fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
tdir = f"{assets}/textures/block"
SIZE = 16

def png(path, px):
    raw = b""
    for y in range(SIZE): raw += b"\x00" + b"".join(bytes(px[y*SIZE+x]) for x in range(SIZE))
    def ch(t,d): return struct.pack(">I",len(d))+t+d+struct.pack(">I",zlib.crc32(t+d)&0xffffffff)
    out = b"\x89PNG\r\n\x1a\n"+ch(b"IHDR",struct.pack(">IIBBBBB",SIZE,SIZE,8,6,0,0,0))+ch(b"IDAT",zlib.compress(raw,9))+ch(b"IEND",b"")
    os.makedirs(os.path.dirname(path),exist_ok=True); open(path,"wb").write(out)

def blank(c): return [c]*(SIZE*SIZE)
def sp(px,x,y,c):
    if 0<=x<SIZE and 0<=y<SIZE: px[y*SIZE+x]=c
def rect(px,x0,y0,x1,y1,c):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): sp(px,x,y,c)

DARK=(22,20,26,255); RED=(210,55,50,255); ORANGE=(235,140,45,255)
GOLD=(240,200,80,255); CYAN=(75,215,230,255); BLUE=(65,115,225,255)
LIME=(125,220,100,255); PURPLE=(155,75,205,255); MAGENTA=(210,85,180,255)
GRAY=(115,120,130,255); STEEL=(165,170,180,255); WHITE=(240,242,248,255)
YELLOW=(240,225,90,255); LIGHTBLUE=(135,195,245,255)

NAMES={
 'gas_turbine_gen2':'燃气轮机MK2','solar_array_gen2':'太阳能阵列MK2','grid_transformer':'电网变压器',
 'grid_distributor':'电网分配器','grid_meter':'智能电表','grid_breaker':'断路器',
 'grid_battery_bank':'电池组','grid_controller':'电网控制器','energy_storage_core':'能源存储核心',
 'grid_monitor':'电网监视器','wind_turbine_gen2':'风力涡轮机MK2','hydro_turbine_gen2':'水力涡轮机MK2',
 'geothermal_generator':'地热发电机','fusion_generator_mk4':'聚变发电机MK4','turbine_housing_gen2':'涡轮机外壳MK2',
 'generator_frame':'发电机框架','coolant_loop':'冷却回路','fuel_injector':'燃料喷射器',
 'exhaust_stack':'排气烟囱','efficiency_module':'效率模块','grid_pylon':'高压电塔',
 'grid_substation':'变电所','grid_capacitor_bank':'电容组','grid_inverter':'逆变器',
 'grid_rectifier':'整流器','grid_converter':'变流器','grid_stabilizer':'稳压器',
 'grid_relay_station':'中继变电站','power_line_adv':'高级输电线','power_junction_adv':'高级电力节点',
 'power_sensor':'电力传感器','energy_amplifier':'能量放大器','energy_router':'能量路由器',
}
ACC={
 'gas_turbine_gen2':ORANGE,'solar_array_gen2':YELLOW,'grid_transformer':GOLD,'grid_distributor':CYAN,
 'grid_meter':LIME,'grid_breaker':RED,'grid_battery_bank':BLUE,'grid_controller':PURPLE,
 'energy_storage_core':CYAN,'grid_monitor':LIME,'wind_turbine_gen2':WHITE,'hydro_turbine_gen2':BLUE,
 'geothermal_generator':ORANGE,'fusion_generator_mk4':CYAN,'turbine_housing_gen2':STEEL,
 'generator_frame':GRAY,'coolant_loop':CYAN,'fuel_injector':ORANGE,'exhaust_stack':GRAY,
 'efficiency_module':GOLD,'grid_pylon':STEEL,'grid_substation':STEEL,'grid_capacitor_bank':PURPLE,
 'grid_inverter':BLUE,'grid_rectifier':RED,'grid_converter':MAGENTA,'grid_stabilizer':CYAN,
 'grid_relay_station':LIME,'power_line_adv':GOLD,'power_junction_adv':ORANGE,'power_sensor':LIGHTBLUE,
 'energy_amplifier':MAGENTA,'energy_router':PURPLE,
}
PAT={
 'gas_turbine_gen2':'turbine','solar_array_gen2':'solar','grid_transformer':'coil','grid_distributor':'split',
 'grid_meter':'screen','grid_breaker':'breaker','grid_battery_bank':'cell','grid_controller':'core',
 'energy_storage_core':'core','grid_monitor':'screen','wind_turbine_gen2':'turbine','hydro_turbine_gen2':'turbine',
 'geothermal_generator':'turbine','fusion_generator_mk4':'core','turbine_housing_gen2':'frame',
 'generator_frame':'frame','coolant_loop':'coil','fuel_injector':'arrow','exhaust_stack':'frame',
 'efficiency_module':'chip','grid_pylon':'pylon','grid_substation':'frame','grid_capacitor_bank':'cell',
 'grid_inverter':'wave','grid_rectifier':'wave','grid_converter':'wave','grid_stabilizer':'wave',
 'grid_relay_station':'signal','power_line_adv':'line','power_junction_adv':'node','power_sensor':'screen',
 'energy_amplifier':'core','energy_router':'split',
}

def tex(a,p,i):
    px=blank(DARK)
    for y in range(1,15):
        for x in range(1,15):
            if (x+y)%4==0: sp(px,x,y,(33,30,40,255))
    rect(px,0,0,15,0,STEEL); rect(px,0,15,15,15,(62,58,68,255))
    rect(px,0,0,0,15,STEEL); rect(px,15,0,15,15,(62,58,68,255))
    if p=='turbine':
        sp(px,7,7,WHITE)
        for k in range(6):
            ang=k*3.14159/3
            for r in range(2,6): sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
    elif p=='solar':
        rect(px,2,2,13,13,BLUE)
        for y in (4,7,10): rect(px,3,y,12,y,CYAN)
        for x in (5,9): rect(px,x,3,x,12,STEEL)
    elif p=='coil':
        rect(px,4,2,11,13,STEEL)
        for y in range(3,13,2): rect(px,5,y,10,y,a)
    elif p=='split':
        rect(px,6,2,9,7,a); rect(px,2,8,5,13,a); rect(px,10,8,13,13,a); sp(px,7,7,WHITE)
    elif p=='screen':
        rect(px,2,2,13,13,DARK); rect(px,3,3,12,11,a)
        for y in (5,8): rect(px,4,y,11,y,DARK)
        rect(px,5,12,10,13,STEEL)
    elif p=='breaker':
        rect(px,4,2,11,13,DARK); rect(px,5,4,10,6,a)
        rect(px,7,7,8,11,WHITE); sp(px,7,12,RED)
    elif p=='cell':
        rect(px,4,2,11,13,STEEL); rect(px,5,4,10,11,a)
        for y in (5,7,9): rect(px,6,y,9,y,WHITE)
    elif p=='core':
        for r in (3,5):
            for k in range(20):
                ang=k*3.14159/10; sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
        rect(px,5,5,10,10,DARK); sp(px,7,7,WHITE)
    elif p=='frame':
        rect(px,2,2,13,13,a); rect(px,4,4,11,11,DARK)
        for x in (3,12):
            for y in (3,12): sp(px,x,y,STEEL)
    elif p=='arrow':
        rect(px,3,7,12,8,a)
        for k in range(4): sp(px,10-k//2,7-k,WHITE); sp(px,10-k//2,7+k,WHITE)
    elif p=='chip':
        rect(px,3,3,12,12,a); rect(px,5,5,10,10,DARK); sp(px,7,7,WHITE)
    elif p=='pylon':
        rect(px,6,2,9,13,STEEL); rect(px,3,5,12,6,a); rect(px,2,9,13,10,a)
    elif p=='wave':
        for x in range(2,14): sp(px,x,7+int(3*math.sin(x*0.8)),a)
        rect(px,2,7,13,7,DARK)
    elif p=='signal':
        sp(px,7,9,WHITE)
        for r in (3,5):
            for k in range(10):
                ang=k*3.14159/5; sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
    elif p=='line':
        rect(px,2,7,13,8,a);
        for x in (4,8,12): rect(px,x,7,x,8,WHITE)
    elif p=='node':
        sp(px,7,7,WHITE)
        for r in (3,5):
            for k in range(8):
                ang=k*3.14159/4; sp(px,7+int(r*math.cos(ang)),7+int(r*math.sin(ang)),a)
    return px

for i,(name,cn) in enumerate(NAMES.items()):
    png(f"{tdir}/{name}.png",tex(ACC[name],PAT[name],i))
    json.dump({"variants":{"":{"model":f"starcoretech:block/{name}"}}},open(f"{assets}/blockstates/{name}.json","w"),indent=2)
    json.dump({"parent":"minecraft:block/cube_all","textures":{"all":f"starcoretech:block/{name}"}},open(f"{assets}/models/block/{name}.json","w"),indent=2)
    json.dump({"parent":f"starcoretech:block/{name}"},open(f"{assets}/models/item/{name}.json","w"),indent=2)
    json.dump({"type":"minecraft:crafting_shapeless","ingredients":[{"item":"minecraft:iron_ingot"},{"item":"minecraft:redstone"}],"result":{"item":f"starcoretech:{name}"}},open(f"{data}/{name}.json","w"),indent=2)
zh={f'block.starcoretech.{k}':cn for k,cn in NAMES.items()}; zh.update({f'item.starcoretech.{k}':cn for k,cn in NAMES.items()})
en={f'block.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES}; en.update({f'item.starcoretech.{k}':k.replace('_',' ').title() for k in NAMES})
for lang,dm in [('zh_cn',zh),('en_us',en)]:
    p=f"{assets}/lang/{lang}.json"; d=json.load(open(p,encoding='utf-8')); d.update(dm)
    json.dump(d,open(p,'w',encoding='utf-8'),indent=2,ensure_ascii=False); open(p,'a').write('\n')
print(f"15a resources: {len(NAMES)} blocks")
