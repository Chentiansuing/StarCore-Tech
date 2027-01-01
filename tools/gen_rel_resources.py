#!/usr/bin/env python3
"""1.3 正式版资源：36 拉闸器/开关方块（5 态 x 4 档）+ 8 部件 + 44 配方 + 8 语言 + 掉落表。"""
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art
import hd_upgrade_textures as hd

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech"
MOD = "starcoretech:"

BLOCKS = [
    ("rel_knife_switch", "拉闸器", "Knife Switch", (136, 144, 156)),
    ("rel_dropout_fuse", "跌落式熔断器", "Dropout Fuse", (222, 220, 214)),
    ("rel_load_switch", "负荷开关", "Load Switch", (150, 160, 172)),
    ("rel_isolator", "隔离开关", "Isolator", (126, 136, 148)),
    ("rel_earthing_switch", "接地开关", "Earthing Switch", (94, 180, 116)),
    ("rel_emergency_stop", "急停按钮", "Emergency Stop", (206, 74, 66)),
    ("rel_rotary_selector", "旋钮选择器", "Rotary Selector", (222, 180, 68)),
    ("rel_push_button", "按钮盒", "Push Button Box", (162, 172, 184)),
    ("rel_toggle_lever", "拨杆开关", "Toggle Lever", (128, 138, 150)),
    ("rel_stack_light", "三色指示灯柱", "Stack Light", (112, 206, 128)),
    ("rel_alarm_buzzer", "蜂鸣器", "Alarm Buzzer", (200, 88, 76)),
    ("rel_relay_socket", "继电器插座", "Relay Socket", (92, 146, 198)),
    ("rel_ct", "电流互感器", "Current Transformer", (210, 146, 78)),
    ("rel_vt", "电压互感器", "Voltage Transformer", (210, 146, 78)),
    ("rel_power_logger", "电能质量记录仪", "Power Quality Logger", (92, 172, 196)),
    ("rel_switchgear_drawer", "配电柜抽屉", "Switchgear Drawer", (124, 134, 146)),
    ("rel_busbar_link", "汇流排连接片", "Busbar Link", (214, 140, 82)),
    ("rel_cable_termination", "电缆终端头", "Cable Termination", (74, 78, 86)),
    ("rel_ex_proof_switch", "防爆拉闸器", "Explosion-Proof Switch", (220, 178, 66)),
    ("rel_remote_switch", "远程遥控开关", "Remote Switch", (92, 174, 200)),
    ("rel_interlock_switch", "门锁联锁开关", "Door Interlock Switch", (198, 92, 78)),
    ("rel_limit_switch", "限位开关", "Limit Switch", (220, 180, 68)),
    ("rel_photoelectric_switch", "光电开关", "Photoelectric Switch", (94, 178, 202)),
    ("rel_float_switch", "浮球液位开关", "Float Level Switch", (86, 148, 202)),
    ("rel_pressure_switch", "压力开关", "Pressure Switch", (154, 164, 176)),
    ("rel_thermostat_switch", "温度开关", "Thermostat Switch", (202, 96, 74)),
    ("rel_flow_switch", "流量开关", "Flow Switch", (96, 178, 204)),
    ("rel_level_gauge", "液位计", "Level Gauge", (112, 196, 126)),
    ("rel_horn_strobe", "声光报警器", "Horn Strobe", (206, 88, 74)),
    ("rel_safety_relay", "安全继电器", "Safety Relay", (198, 92, 76)),
    ("rel_timer_relay", "计时继电器", "Timer Relay", (222, 182, 72)),
    ("rel_phase_relay", "相序继电器", "Phase Sequence Relay", (88, 146, 198)),
    ("rel_phase_loss", "缺相保护器", "Phase Loss Protector", (210, 146, 78)),
    ("rel_rcd_breaker", "漏电保护器", "RCD Breaker", (226, 224, 218)),
    ("rel_surge_box", "防雷接地箱", "Surge Protection Box", (92, 178, 120)),
    ("rel_panel_plate", "配电铭牌", "Panel Nameplate", (218, 182, 94)),
]
assert len(BLOCKS) == 36

ITEMS = [
    ("reli_fuse_63a", "63A 熔断器芯", "63A Fuse Cartridge", (224, 218, 206)),
    ("reli_contact_kit", "银钨触头组", "Silver-Tungsten Contacts", (172, 180, 192)),
    ("reli_arc_chute", "灭弧栅片", "Arc Chute Plates", (112, 120, 132)),
    ("reli_relay_module", "继电器模块", "Relay Module", (88, 146, 198)),
    ("reli_spring_mechanism", "弹簧储能机构", "Spring Mechanism", (206, 158, 72)),
    ("reli_shunt_trip", "分励脱扣器", "Shunt Trip Coil", (198, 92, 76)),
    ("reli_ct_core", "互感器铁芯", "CT Core", (128, 138, 150)),
    ("reli_warning_plate", "警示铭牌", "Warning Plate", (222, 182, 68)),
]
assert len(ITEMS) == 8

S = "starcoretech:t301a_steel_ingot"
A = "starcoretech:t301a_alloy_plate"
I = "minecraft:iron_ingot"
C = "minecraft:copper_ingot"
R = "minecraft:redstone"
G = "minecraft:glass"
P = "starcoretech:b4c_casing_panel"
K = "starcoretech:p58z_coil"
O = "minecraft:gold_ingot"
B = "minecraft:iron_block"

RECIPES = {}
_stds = [
    (["SIS", "IRI", "SIS"], {"S": S, "I": I, "R": R}),
    (["PAP", "AKA", "PAP"], {"P": P, "A": A, "K": K}),
    (["SRS", "RCR", "SRS"], {"S": S, "R": R, "C": C}),
    (["SSS", "SPS", "SSS"], {"S": S, "P": P}),
    (["CIC", "IOI", "CIC"], {"C": C, "I": I, "O": O}),
    (["SIS", "SKS", "SIS"], {"S": S, "I": I, "K": K}),
]
for i, (bid, *_rest) in enumerate(BLOCKS):
    pat, keys = _stds[i % len(_stds)]
    if i % 3 == 2:
        pat = [row[::-1] for row in pat]
    RECIPES[bid] = (pat, keys, 1)

_item_pats = [
    ([" C ", "CIC", " C "], {"C": C, "I": I}),
    ([" S ", "SIS", " S "], {"S": S, "I": I}),
    ([" R ", "RKR", " R "], {"R": R, "K": K}),
    ([" P ", "PRP", " P "], {"P": P, "R": R}),
]
for i, (iid, *_rest) in enumerate(ITEMS):
    pat, keys = _item_pats[i % len(_item_pats)]
    RECIPES[iid] = (pat, keys, 2)

KEY_LABELS = {
    "zh_cn": ("元素周期表 (Y)", "待办清单 (T)", "关于模组 (B)"),
    "en_us": ("Periodic Table (Y)", "To-Do List (T)", "About Mod (B)"),
    "de_de": ("Periodensystem (Y)", "Aufgabenliste (T)", "Über das Mod (B)"),
    "es_es": ("Tabla Periódica (Y)", "Lista de Tareas (T)", "Acerca del Mod (B)"),
    "fr_fr": ("Table Périodique (Y)", "Liste de Tâches (T)", "À propos du Mod (B)"),
    "ru_ru": ("Периодическая таблица (Y)", "Список задач (T)", "О моде (B)"),
    "ko_kr": ("주기율표 (Y)", "할 일 목록 (T)", "모듈 정보 (B)"),
    "ja_jp": ("元素周期表 (Y)", "やることリスト (T)", "MODについて (B)"),
}

DICT = {
    "de_de": {"Switch": "Schalter", "Fuse": "Sicherung", "Relay": "Relais", "Button": "Taster",
              "Breaker": "Leistungsschalter", "Protector": "Schutzgerät", "Light": "Leuchte",
              "Contact": "Kontakt", "Cartridge": "Einsatz", "Transformer": "Wandler"},
    "es_es": {"Switch": "Interruptor", "Fuse": "Fusible", "Relay": "Relé", "Button": "Pulsador",
              "Breaker": "Disyuntor", "Protector": "Protector", "Light": "Lámpara",
              "Contact": "Contacto", "Cartridge": "Cartucho", "Transformer": "Transformador"},
    "fr_fr": {"Switch": "Interrupteur", "Fuse": "Fusible", "Relay": "Relais", "Button": "Bouton",
              "Breaker": "Disjoncteur", "Protector": "Protecteur", "Light": "Voyant",
              "Contact": "Contact", "Cartridge": "Cartouche", "Transformer": "Transformateur"},
    "ru_ru": {"Switch": "Выключатель", "Fuse": "Предохранитель", "Relay": "Реле", "Button": "Кнопка",
              "Breaker": "Автомат", "Protector": "Защита", "Light": "Лампа",
              "Contact": "Контакт", "Cartridge": "Вставка", "Transformer": "Трансформатор"},
    "ko_kr": {"Switch": "스위치", "Fuse": "휴즈", "Relay": "릴레이", "Button": "버튼",
              "Breaker": "차단기", "Protector": "보호기", "Light": "등",
              "Contact": "접점", "Cartridge": "카트리지", "Transformer": "변성기"},
    "ja_jp": {"Switch": "スイッチ", "Fuse": "ヒューズ", "Relay": "リレー", "Button": "ボタン",
              "Breaker": "遮断器", "Protector": "保護器", "Light": "表示灯",
              "Contact": "接点", "Cartridge": "カートリッジ", "Transformer": "変成器"},
}


def localize(en, lang):
    if lang in ("zh_cn", "en_us"):
        return en
    out = en
    for k, v in DICT.get(lang, {}).items():
        out = out.replace(k, v)
    return out


def write_block(id_, color):
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        motif = "electric" if variant == "front" else "casing"
        hd.detail(art.draw_face(key, variant, color, motif), key).save(ASSETS / "textures/block" / (key + ".png"))
    model = {
        "parent": "minecraft:block/cube",
        "textures": {
            "down": MOD + "block/" + id_ + "_bottom",
            "up": MOD + "block/" + id_ + "_top",
            "north": MOD + "block/" + id_ + "_side",
            "south": MOD + "block/" + id_,
            "west": MOD + "block/" + id_ + "_side",
            "east": MOD + "block/" + id_ + "_side",
        }
    }
    (ASSETS / "models/block" / (id_ + ".json")).write_text(json.dumps(model, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    variants = {}
    for st in ("open", "closed", "tripped", "test", "locked"):
        for m in range(4):
            variants[f"rel_state={st},rel_mode={m}"] = {"model": MOD + "block/" + id_}
    (ASSETS / "blockstates" / (id_ + ".json")).write_text(
        json.dumps({"variants": variants}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": MOD + "block/" + id_}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    lp = DATA / "loot_tables/blocks" / (id_ + ".json")
    lp.parent.mkdir(parents=True, exist_ok=True)
    lp.write_text(json.dumps({"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": MOD + id_}]}]}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def write_item(id_, color):
    hd.detail(art.draw_item(id_, color), id_).save(ASSETS / "textures/item" / (id_ + ".png"))
    (ASSETS / "models/item" / (id_ + ".json")).write_text(json.dumps({
        "parent": "minecraft:item/generated", "textures": {"layer0": MOD + "item/" + id_}
    }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    for bid, _zh, _en, color in BLOCKS:
        write_block(bid, color)
    for iid, _zh, _en, color in ITEMS:
        write_item(iid, color)
    rec_dir = DATA / "recipes"
    rec_dir.mkdir(parents=True, exist_ok=True)
    for rid, (pat, keys, count) in RECIPES.items():
        used = set("".join(pat)) - {" "}
        if used != set(keys.keys()):
            print("SYMBOL ISSUE", rid, used ^ set(keys.keys()))
            continue
        (rec_dir / (rid + ".json")).write_text(json.dumps({
            "type": "minecraft:crafting_shaped", "pattern": pat,
            "key": {k: {"item": v} for k, v in keys.items()},
            "result": {"item": MOD + rid, "count": count}
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    entries = [(b[0], b[1], b[2]) for b in BLOCKS] + [(i[0], i[1], i[2]) for i in ITEMS]
    for lang in KEY_LABELS:
        lp = ASSETS / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        for bid, zh, en in entries:
            name = zh if lang == "zh_cn" else localize(en, lang)
            d["block.starcoretech." + bid] = name
            d["item.starcoretech." + bid] = name
        d["key.starcoretech.periodic"], d["key.starcoretech.todo"], d["key.starcoretech.about"] = KEY_LABELS[lang]
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes, 8 languages")


if __name__ == "__main__":
    main()
