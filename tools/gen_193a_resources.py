#!/usr/bin/env python3
"""build193a: models + recipes + lang for 40 redstone blocks, single version."""
import os, json, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
v = f"{root}/fabric-1.20.1"
assets = f"{v}/src/main/resources/assets/starcoretech"
data = f"{v}/src/main/resources/data/starcoretech/recipes"

zh_names = {
 'pulse_generator':'脉冲发生器','frequency_divider':'分频器','redstone_counter':'红石计数器',
 'redstone_timer':'红石定时器','signal_amplifier':'信号放大器','logic_processor':'逻辑处理器',
 'wireless_transmitter':'无线红石发射器','wireless_receiver':'无线红石接收器',
 'gate_and':'与门','gate_or':'或门','gate_not':'非门','gate_xor':'异或门','gate_nand':'与非门','gate_nor':'或非门','gate_xnor':'同或门',
 'latch_rs':'RS锁存器','flip_flop_d':'D触发器','shift_register':'移位寄存器','memory_cell':'存储单元',
 'clock_generator':'时钟发生器','pulse_former':'脉冲整形器','delay_line':'延迟线','edge_detector':'边沿检测器',
 'redstone_splitter':'红石分配器','redstone_merger':'红石合并器','redstone_bridge':'红石桥',
 'redstone_filter':'红石过滤器','redstone_inverter':'红石反相器','redstone_diode':'红石二极管',
 'redstone_lamp_adv':'高级红石灯','seven_segment':'七段数码管','signal_light':'信号灯','redstone_display':'红石显示屏',
 'redstone_wire_block':'红石线方块','redstone_conduit':'红石导管','redstone_panel':'红石面板',
 'redstone_tile':'红石地砖','circuit_board':'电路板','copper_wire_block':'铜线方块',
 'repeater_housing':'中继器外壳','redstone_junction':'红石节点',
}

def wj(p, obj):
    json.dump(obj, open(p, "w"), indent=2)

for name in zh_names:
    wj(f"{assets}/blockstates/{name}.json", {"variants": {"": {"model": f"starcoretech:block/{name}"}}})
    wj(f"{assets}/models/block/{name}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"starcoretech:block/{name}"}})
    wj(f"{assets}/models/item/{name}.json", {"parent": f"starcoretech:block/{name}"})
    wj(f"{data}/{name}.json", {"type": "minecraft:crafting_shapeless",
       "ingredients": [{"item": "minecraft:redstone"}, {"item": "minecraft:repeater"}],
       "result": {"item": f"starcoretech:{name}"}})

zh = {}; en = {}
for k, cn in zh_names.items():
    zh[f"block.starcoretech.{k}"] = cn; zh[f"item.starcoretech.{k}"] = cn
    en[f"block.starcoretech.{k}"] = k.replace("_"," ").title()
    en[f"item.starcoretech.{k}"] = k.replace("_"," ").title()
for lang, m in [('zh_cn', zh), ('en_us', en)]:
    p = f"{assets}/lang/{lang}.json"
    d = json.load(open(p, encoding='utf-8')); d.update(m)
    json.dump(d, open(p, 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
    open(p, 'a').write('\n')
print(f"resources: {len(zh_names)} blocks x (state+model+item+recipe) + lang")
