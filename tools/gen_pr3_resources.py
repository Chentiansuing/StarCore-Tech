#!/usr/bin/env python3
"""1.3 Prerelease 3 资源：52 个 Create 风格实用机械方块 + 52 配方 + 8 语言（32x32 高清）。"""
import json
import pathlib
import sys
from PIL import Image

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art
import hd_upgrade_textures as hd

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
P = "starcoretech:"
M = "minecraft:"

# (id, 中文, English, RGB, motif)
BLOCKS = [
    ("pr3_zipline", "滑索", "Zipline", (138, 148, 162), "shaft"),
    ("pr3_zipline_anchor", "滑索锚点", "Zipline Anchor", (142, 112, 82), "bearing"),
    ("pr3_pulley_fixed", "定滑轮", "Fixed Pulley", (198, 156, 78), "gear"),
    ("pr3_pulley_movable", "动滑轮", "Movable Pulley", (212, 134, 72), "gear"),
    ("pr3_crushing_wheel", "粉碎轮", "Crushing Wheel", (132, 140, 152), "gear"),
    ("pr3_display", "显示器", "Industrial Display", (84, 166, 188), "optic"),
    ("pr3_loading_funnel", "装载漏斗", "Loading Funnel", (124, 134, 148), "pipe"),
    ("pr3_brush", "笔刷", "Rotary Brush", (214, 172, 58), "belt"),
    ("pr3_press", "压制器", "Hydraulic Press", (146, 156, 172), "bearing"),
    ("pr3_workshop_manager", "车间管理器", "Workshop Manager", (86, 132, 186), "circuit"),
    ("pr3_elevator_car", "电梯轿厢", "Elevator Car", (158, 168, 180), "casing"),
    ("pr3_elevator_rail", "电梯导轨", "Elevator Rail", (114, 124, 138), "shaft"),
    ("pr3_elevator_drive", "电梯驱动主机", "Elevator Traction Drive", (196, 116, 68), "gear"),
    ("pr3_elevator_counterweight", "电梯配重", "Elevator Counterweight", (78, 84, 94), "casing"),
    ("pr3_elevator_call_panel", "电梯呼叫面板", "Elevator Call Panel", (84, 158, 184), "circuit"),
    ("pr3_elevator_door", "电梯门", "Elevator Door", (144, 156, 170), "casing"),
    ("pr3_hook", "钩子", "Rope Hook", (146, 154, 166), "shaft"),
    ("pr3_rope", "系绳", "Tether Rope", (166, 138, 96), "belt"),
    ("pr3_doorbell_intercom", "门铃对讲器", "Doorbell Intercom", (206, 160, 72), "circuit"),
    ("pr3_sound_sensor", "声响感应器", "Sound Sensor", (88, 168, 190), "optic"),
    ("pr3_peephole", "猫眼", "Door Peephole", (112, 120, 132), "optic"),
    ("pr3_rope_winch", "绳索绞盘", "Rope Winch", (154, 118, 82), "bearing"),
    ("pr3_rope_coil", "绳索卷筒", "Rope Coil", (172, 142, 98), "belt"),
    ("pr3_counterweight_block", "铸铁配重块", "Cast Iron Counterweight", (84, 90, 100), "casing"),
    ("pr3_pulley_block", "滑轮组", "Pulley Block", (202, 160, 82), "gear"),
    ("pr3_crane_hook", "吊钩", "Crane Hook", (196, 88, 76), "shaft"),
    ("pr3_belt_funnel", "传送带漏斗", "Belt Funnel", (126, 136, 148), "pipe"),
    ("pr3_drawer", "抽屉", "Industrial Drawer", (150, 122, 88), "casing"),
    ("pr3_tool_rack", "工具架", "Tool Rack", (146, 118, 84), "casing"),
    ("pr3_blueprint_board", "蓝图板", "Blueprint Board", (88, 126, 182), "circuit"),
    ("pr3_mechanical_arm", "机械摆臂", "Mechanical Arm", (204, 128, 68), "shaft"),
    ("pr3_folding_ladder", "折叠梯", "Folding Ladder", (158, 128, 90), "casing"),
    ("pr3_inspection_gauge", "检修仪表", "Inspection Gauge", (96, 166, 186), "gauge"),
    ("pr3_tachometer", "转速表", "Tachometer", (86, 162, 186), "gauge"),
    ("pr3_pressure_gauge", "压力表", "Pressure Gauge", (92, 158, 184), "gauge"),
    ("pr3_load_cell", "称重传感器", "Load Cell", (132, 142, 154), "gauge"),
    ("pr3_pull_switch", "拉绳开关", "Pull Cord Switch", (198, 88, 74), "shaft"),
    ("pr3_switch_box", "配电开关盒", "Switch Box", (118, 130, 144), "electric"),
    ("pr3_indicator_lamp", "工业指示灯", "Indicator Lamp", (96, 206, 132), "optic"),
    ("pr3_warning_beacon", "警示灯", "Warning Beacon", (224, 92, 74), "optic"),
    ("pr3_air_horn", "气压喇叭", "Air Horn", (204, 158, 72), "pipe"),
    ("pr3_exhaust_fan", "排气扇", "Exhaust Fan", (112, 124, 138), "turbine"),
    ("pr3_shop_vacuum", "工业吸尘器", "Industrial Vacuum", (102, 114, 128), "turbine"),
    ("pr3_item_sorter", "物品分拣器", "Item Sorter", (92, 136, 182), "belt"),
    ("pr3_mechanical_counter", "机械计数器", "Mechanical Counter", (152, 162, 174), "gauge"),
    ("pr3_auto_door", "自动门", "Automatic Door", (138, 150, 164), "casing"),
    ("pr3_safety_gate", "安全联锁门", "Safety Interlock Gate", (214, 168, 58), "casing"),
    ("pr3_floor_scale", "地台秤", "Floor Scale", (128, 138, 150), "gauge"),
    ("pr3_workbench_lamp", "车间台灯", "Workbench Lamp", (224, 186, 92), "optic"),
    ("pr3_conveyor_roller", "无动力滚筒", "Gravity Roller", (124, 134, 146), "bearing"),
    ("pr3_chute", "滑槽", "Gravity Chute", (118, 128, 140), "pipe"),
    ("pr3_rope_ladder", "绳梯", "Rope Ladder", (168, 140, 98), "belt"),
]

S = P + "t301a_steel_ingot"
A = P + "t301a_alloy_plate"
SH = P + "b4t_steel_shaft"
G = P + "b4t_helical_gear"
B = P + "b4t_ball_bearing"
I = M + "iron_ingot"
C = M + "copper_ingot"
R = M + "redstone"
ST = M + "stone"
IB = M + "iron_bars"
HO = M + "hopper"
PI = M + "piston"
CH = M + "chain"
LE = M + "leather"
GL = M + "glass"
LEN = M + "lantern"
NO = M + "note_block"
TR = M + "tripwire_hook"
CO = M + "comparator"
OB = M + "observer"

RECIPES = {
    "pr3_zipline": (["  S", " RR", "S  "], {"S": S, "R": P + "pr3_rope"}, 2),
    "pr3_zipline_anchor": (["SSS", "SBS", "CCC"], {"S": S, "B": B, "C": C}, 1),
    "pr3_pulley_fixed": ([" S ", "SBS", " C "], {"S": S, "B": B, "C": C}, 2),
    "pr3_pulley_movable": (["CCC", "CBC", " S "], {"C": C, "B": B, "S": S}, 2),
    "pr3_crushing_wheel": (["SSS", "SGS", "SSS"], {"S": S, "G": G}, 1),
    "pr3_display": (["SGS", "GRG", "SGS"], {"S": S, "R": R, "G": GL}, 1),
    "pr3_loading_funnel": (["S S", "S S", " H "], {"S": S, "H": HO}, 2),
    "pr3_brush": (["LLL", "SGS", " S "], {"L": LE, "S": S, "G": G}, 1),
    "pr3_press": (["AAA", "SPS", "AAA"], {"A": A, "S": S, "P": PI}, 1),
    "pr3_workshop_manager": (["CRC", "RIR", "CRC"], {"C": CO, "R": R, "I": I}, 1),
    "pr3_elevator_car": (["S S", "SSS", "S S"], {"S": S}, 1),
    "pr3_elevator_rail": ([" S ", " S ", " S "], {"S": S}, 4),
    "pr3_elevator_drive": (["GGG", "SCS", "BBB"], {"G": G, "S": S, "C": C, "B": B}, 1),
    "pr3_elevator_counterweight": (["SSS", "SIS", "SSS"], {"S": S, "I": I}, 2),
    "pr3_elevator_call_panel": (["SSS", "SRS", "SSS"], {"S": S, "R": R}, 2),
    "pr3_elevator_door": (["S S", "S S", "S S"], {"S": S}, 2),
    "pr3_hook": ([" S ", " S ", "CCC"], {"S": S, "C": C}, 2),
    "pr3_rope": (["LLL", " L ", "LLL"], {"L": LE}, 8),
    "pr3_doorbell_intercom": ([" N ", "SRS", " S "], {"N": NO, "S": S, "R": R}, 1),
    "pr3_sound_sensor": ([" N ", "SRS", " S "], {"N": NO, "S": S, "R": OB}, 1),
    "pr3_peephole": ([" G ", "S S", " S "], {"G": GL, "S": S}, 2),
    "pr3_rope_winch": (["SRS", "SBS", "SSS"], {"S": S, "R": P + "pr3_rope", "B": B}, 1),
    "pr3_rope_coil": (["RRR", "RSR", "RRR"], {"R": P + "pr3_rope", "S": S}, 2),
    "pr3_counterweight_block": (["III", "III", "III"], {"I": I}, 2),
    "pr3_pulley_block": (["GGG", "SBS", "CCC"], {"G": G, "S": S, "B": B, "C": C}, 1),
    "pr3_crane_hook": ([" S ", "SHS", " C "], {"S": S, "H": P + "pr3_hook", "C": C}, 1),
    "pr3_belt_funnel": (["S S", "SHS", " S "], {"S": S, "H": HO}, 2),
    "pr3_drawer": (["SSS", "S S", "SSS"], {"S": S}, 2),
    "pr3_tool_rack": (["S S", "S S", "S S"], {"S": S}, 2),
    "pr3_blueprint_board": (["PPP", "PSP", "PPP"], {"P": M + "paper", "S": S}, 1),
    "pr3_mechanical_arm": ([" S ", "SBS", " S "], {"S": S, "B": B}, 1),
    "pr3_folding_ladder": (["S S", "S S", "S S"], {"S": S}, 2),
    "pr3_inspection_gauge": (["SSS", "SGS", "S S"], {"S": S, "G": GL}, 1),
    "pr3_tachometer": (["SSS", "SGS", "S S"], {"S": S, "G": GL}, 1),
    "pr3_pressure_gauge": (["CCC", "CGC", "C C"], {"C": C, "G": GL}, 1),
    "pr3_load_cell": (["SSS", "SRS", "SSS"], {"S": S, "R": R}, 1),
    "pr3_pull_switch": ([" S ", "SRS", " S "], {"S": S, "R": R}, 2),
    "pr3_switch_box": (["SSS", "SRS", "SSS"], {"S": S, "R": R}, 1),
    "pr3_indicator_lamp": (["GGG", "GLG", "SSS"], {"G": M + "green_dye", "L": LEN, "S": S}, 2),
    "pr3_warning_beacon": (["RRR", "RLR", "SSS"], {"R": M + "red_dye", "L": LEN, "S": S}, 2),
    "pr3_air_horn": (["CC ", "CCC", " S "], {"C": C, "S": S}, 1),
    "pr3_exhaust_fan": (["SSS", "SGS", "SSS"], {"S": S, "G": G}, 1),
    "pr3_shop_vacuum": (["SSS", "SGS", "S S"], {"S": S, "G": G}, 1),
    "pr3_item_sorter": (["SSS", "SHS", "CCC"], {"S": S, "H": HO, "C": CO}, 1),
    "pr3_mechanical_counter": (["SSS", "SGS", "SSS"], {"S": S, "G": GL}, 1),
    "pr3_auto_door": (["S S", "SRS", "S S"], {"S": S, "R": R}, 1),
    "pr3_safety_gate": (["S S", "SRS", "S S"], {"S": S, "R": OB}, 1),
    "pr3_floor_scale": (["SSS", "SRS", "SSS"], {"S": S, "R": R}, 1),
    "pr3_workbench_lamp": ([" L ", " S ", "SSS"], {"L": LEN, "S": S}, 1),
    "pr3_conveyor_roller": (["BBB", "SSS", "BBB"], {"B": B, "S": S}, 4),
    "pr3_chute": (["S S", "S S", "S S"], {"S": S}, 4),
    "pr3_rope_ladder": (["R R", " R ", "R R"], {"R": P + "pr3_rope"}, 2),
}

LANGS = {
    "zh_cn": [b[1] for b in BLOCKS],
    "en_us": [b[2] for b in BLOCKS],
    "ja_jp": ["ジップライン", "ジップライン錨点", "固定プーリー", "可動プーリー", "粉砕ホイール",
              "産業ディスプレイ", "積載ホッパー", "回転ブラシ", "油圧プレス", "工房マネージャー",
              "エレベーター籠", "エレベーターガイドレール", "エレベーター巻上機", "エレベーター釣り合い重り",
              "エレベーター呼出盤", "エレベータードア", "ロープフック", "係留ロープ", "インターホン",
              "音響センサー", "ドアスコープ", "ロープウィンチ", "ロープコイル", "鋳鉄カウンターウェイト",
              "プーリーブロック", "クレーンフック", "ベルトホッパー", "引き出し", "道具ラック",
              "設計図ボード", "メカニカルアーム", "折りたたみ梯子", "点検計器", "タコメーター",
              "圧力計", "ロードセル", "引き紐スイッチ", "配電スイッチボックス", "産業表示灯",
              "警告ビーコン", "エアホーン", "排気ファン", "産業用掃除機", "アイテムソーター",
              "メカニカルカウンター", "自動ドア", "安全インターロックゲート", "床秤", "作業台ランプ",
              "無動力ローラー", "重力シュート", "ロープ梯子"],
    "de_de": ["Seilbahn", "Seilbahn-Anker", "Festrolle", "Losrolle", "Zermalmungsrad",
              "Industrieanzeige", "Ladetrichter", "Rotationsbürste", "Hydraulikpresse", "Werkstattmanager",
              "Aufzugskabine", "Aufzugsschiene", "Aufzugsantrieb", "Aufzugsgegengewicht",
              "Aufzugsrufpanel", "Aufzugstür", "Seilhaken", "Ankerseil", "Türklingel-Gegensprechanlage",
              "Geräuschsensor", "Türguckloch", "Seilwinde", "Seilrolle", "Gusseisen-Gegengewicht",
              "Flaschenzug", "Kranhaken", "Bandtrichter", "Schublade", "Werkzeugregal",
              "Bauplanbrett", "Mechanischer Arm", "Klappleiter", "Prüfanzeige", "Drehzahlmesser",
              "Druckmesser", "Wägezelle", "Zugschalter", "Schaltkasten", "Signalleuchte",
              "Warnleuchte", "Druckluftsignalhorn", "Abluftventilator", "Industriesauger", "Artikelsorterer",
              "Mechanischer Zähler", "Automatiktür", "Sicherheitsschleuse", "Bodenwaage", "Werkbanklampe",
              "Schwerkraftrolle", "Rutsche", "Seilleiter"],
    "fr_fr": ["Tyrolienne", "Ancre de tyrolienne", "Poulie fixe", "Poulie mobile", "Roue broyeuse",
              "Écran industriel", "Trémie de chargement", "Brosse rotative", "Presse hydraulique", "Gestionnaire d'atelier",
              "Cabine d'ascenseur", "Rail d'ascenseur", "Treuil d'ascenseur", "Contrepoids d'ascenseur",
              "Panneau d'appel", "Porte d'ascenseur", "Crochet de corde", "Corde d'amarrage", "Interphone de porte",
              "Capteur sonore", "Judas", "Treuil à câble", "Bobine de corde", "Contrepoids en fonte",
              "Palan", "Crochet de grue", "Trémie à convoyeur", "Tiroir", "Porte-outils",
              "Tableau de plans", "Bras mécanique", "Échelle pliante", "Jauge d'inspection", "Compte-tours",
              "Manomètre", "Cellule de charge", "Interrupteur à tirette", "Boîtier de commutation", "Voyant industriel",
              "Balise d'alerte", "Corne à air", "Ventilateur d'extraction", "Aspirateur industriel", "Trieur d'objets",
              "Compteur mécanique", "Porte automatique", "Sas de sécurité", "Pèse-personne industriel", "Lampe d'établi",
              "Rouleau gravitaire", "Goulotte", "Échelle de corde"],
    "es_es": ["Tirolesa", "Anclaje de tirolesa", "Polea fija", "Polea móvil", "Rueda trituradora",
              "Pantalla industrial", "Tolva de carga", "Cepillo rotativo", "Prensa hidráulica", "Gestor de taller",
              "Cabina de ascensor", "Raíl de ascensor", "Motor de tracción", "Contrapeso de ascensor",
              "Panel de llamada", "Puerta de ascensor", "Gancho de cuerda", "Cuerda de amarre", "Timbre interfono",
              "Sensor acústico", "Mirilla", "Cabrestante", "Bobina de cuerda", "Contrapeso de hierro",
              "Polipasto", "Gancho de grúa", "Tolva de cinta", "Cajón", "Estante de herramientas",
              "Tablero de planos", "Brazo mecánico", "Escalera plegable", "Indicador de inspección", "Tacómetro",
              "Manómetro", "Célula de carga", "Interruptor de tirador", "Caja de conmutación", "Lámpara indicadora",
              "Baliza de aviso", "Bocina neumática", "Ventilador de extracción", "Aspirador industrial", "Clasificador",
              "Contador mecánico", "Puerta automática", "Puerta de seguridad", "Báscula de suelo", "Lámpara de banco",
              "Rodillo por gravedad", "Conducto deslizante", "Escalera de cuerda"],
    "ru_ru": ["Зиплайн", "Якорь зиплайна", "Неподвижный блок", "Подвижный блок", "Дробящее колесо",
              "Промышленный дисплей", "Загрузочная воронка", "Вращающаяся щётка", "Гидравлический пресс", "Менеджер цеха",
              "Кабина лифта", "Направляющая лифта", "Тяговый привод лифта", "Противовес лифта",
              "Панель вызова", "Дверь лифта", "Крюк", "Привязной канат", "Домофон",
              "Акустический датчик", "Глазок", "Лебёдка", "Бухта каната", "Чугунный противовес",
              "Полиспаст", "Крюк крана", "Воронка конвейера", "Ящик", "Стеллаж для инструментов",
              "Доска чертежей", "Механическая рука", "Складная лестница", "Контрольный прибор", "Тахометр",
              "Манометр", "Тензодатчик", "Выключатель за трос", "Коммутационная коробка", "Сигнальная лампа",
              "Предупредительный маяк", "Пневматический горн", "Вытяжной вентилятор", "Промышленный пылесос", "Сортировщик",
              "Механический счётчик", "Автоматическая дверь", "Предохранительная калитка", "Напольные весы", "Лампа верстака",
              "Гравитационный ролик", "Спускной жёлоб", "Верёвочная лестница"],
    "ko_kr": ["짚라인", "짚라인 앵커", "고정 도르래", "이동 도르래", "분쇄 휠",
              "산업용 디스플레이", "적재 깔때기", "회전 브러시", "유압 프레스", "작업장 관리자",
              "엘리베이터 카", "엘리베이터 레일", "엘리베이터 구동기", "엘리베이터 균형추",
              "호출 패널", "엘리베이터 문", "로프 훅", "계류 로프", "초인종 인터폰",
              "음향 센서", "문 구경창", "로프 윈치", "로프 코일", "주철 균형추",
              "도르래 블록", "크레인 훅", "컨베이어 깔때기", "서랍", "공구 거치대",
              "설계도 게시판", "기계 팔", "접이식 사다리", "점검 계기", "타코미터",
              "압력계", "로드셀", "당김 스위치", "배전 스위치 박스", "산업 표시등",
              "경고 비콘", "공기 경적", "배기 팬", "산업용 진공청소기", "아이템 분류기",
              "기계식 카운터", "자동문", "안전 인터록 게이트", "바닥 저울", "작업대 조명",
              "무동력 롤러", "중력 슈트", "로프 사다리"],
}


def write_block(id_, color, motif):
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        im = art.draw_face(key, variant, color, motif)
        hd.detail(im, key).save(ASSETS / "textures/block" / (key + ".png"))
    model = {
        "parent": "minecraft:block/cube",
        "textures": {
            "down": P + "block/" + id_ + "_bottom",
            "up": P + "block/" + id_ + "_top",
            "north": P + "block/" + id_ + "_side",
            "south": P + "block/" + id_,
            "west": P + "block/" + id_ + "_side",
            "east": P + "block/" + id_ + "_side",
        }
    }
    (ASSETS / "models/block" / (id_ + ".json")).write_text(json.dumps(model, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "blockstates" / (id_ + ".json")).write_text(
        json.dumps({"variants": {"": {"model": P + "block/" + id_}}}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (ASSETS / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": P + "block/" + id_}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    for id_, _, _, color, motif in BLOCKS:
        write_block(id_, color, motif)
    for id_, (pattern, keys, count) in RECIPES.items():
        used = set("".join(pattern)) - {" "}
        if used != set(keys.keys()):
            print("SYMBOL ISSUE", id_, "missing", used - set(keys.keys()), "unused", set(keys.keys()) - used)
            continue
        recipe = {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": {k: {"item": v} for k, v in keys.items()},
            "result": {"item": P + id_, "count": count},
        }
        (DATA / (id_ + ".json")).write_text(json.dumps(recipe, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    keys = [b[0] for b in BLOCKS]
    for lang, names in LANGS.items():
        assert len(names) == len(keys), (lang, len(names), len(keys))
        lp = ASSETS / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        for id_, name in zip(keys, names):
            d["block.starcoretech." + id_] = name
            d["item.starcoretech." + id_] = name
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(RECIPES), "recipes,", len(LANGS), "languages")


if __name__ == "__main__":
    main()
