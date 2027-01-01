#!/usr/bin/env python3
"""1.3 Prerelease 2 资源：36 方块 + 19 物品 + 55 配方 + 8 语言（纯科技重工业产线）。"""
import json
import pathlib
import sys
from PIL import Image
sys.path.insert(0, str(pathlib.Path(__file__).parent))
import industrial_art as art

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech/recipes"
P = "starcoretech:"
M = "minecraft:"

# (id, 中文, English, RGB, motif)
BLOCKS = [
    ("pr2m_rock_drill", "凿岩台车", "Rock Drill Rig", (142, 152, 166), "shaft"),
    ("pr2m_bucket_excavator", "斗轮挖掘机", "Bucket Wheel Excavator", (214, 170, 56), "gear"),
    ("pr2m_jaw_crusher", "颚式破碎机", "Jaw Crusher", (148, 108, 76), "gear"),
    ("pr2m_cone_crusher", "圆锥破碎机", "Cone Crusher", (186, 116, 72), "gear"),
    ("pr2m_vibrating_screen", "振动筛", "Vibrating Screen", (132, 144, 156), "belt"),
    ("pr2m_magnetic_separator", "磁选机", "Magnetic Separator", (176, 88, 76), "circuit"),
    ("pr2m_flotation_cell", "浮选槽", "Flotation Cell", (86, 136, 184), "pipe"),
    ("pr2m_ore_washer", "矿石洗选机", "Ore Washer", (92, 158, 176), "pipe"),
    ("pr2m_belt_conveyor", "带式输送机", "Belt Conveyor", (76, 82, 94), "belt"),
    ("pr2m_stack_reclaimer", "堆料机", "Stacker Reclaimer", (206, 160, 62), "shaft"),
    ("pr2m_ore_silo", "矿仓", "Ore Silo", (154, 162, 172), "casing"),
    ("pr2m_dust_collector", "布袋除尘器", "Baghouse Dust Collector", (118, 128, 140), "factory"),
    ("pr2f_blast_furnace", "高炉", "Blast Furnace", (172, 78, 62), "thermal"),
    ("pr2f_hot_blast_stove", "热风炉", "Hot Blast Stove", (204, 118, 66), "thermal"),
    ("pr2f_basic_oxygen_furnace", "转炉", "Basic Oxygen Furnace", (182, 86, 68), "thermal"),
    ("pr2f_continuous_caster", "连铸机", "Continuous Caster", (186, 156, 92), "shaft"),
    ("pr2f_slab_reheat_furnace", "板坯加热炉", "Slab Reheat Furnace", (208, 126, 72), "thermal"),
    ("pr2f_roughing_mill", "粗轧机", "Roughing Mill", (124, 134, 148), "gear"),
    ("pr2f_finishing_mill", "精轧机", "Finishing Mill", (158, 170, 184), "gear"),
    ("pr2f_coil_reel", "卷取机", "Coil Reel", (96, 156, 178), "bearing"),
    ("pr2f_annealing_furnace", "退火炉", "Annealing Furnace", (146, 112, 84), "thermal"),
    ("pr2f_quench_tank", "淬火槽", "Quench Tank", (76, 134, 184), "pipe"),
    ("pr2f_temper_furnace", "回火炉", "Tempering Furnace", (196, 116, 74), "thermal"),
    ("pr2f_hardness_tester", "硬度计", "Hardness Tester", (90, 164, 184), "optic"),
    ("pr2p_concrete_mixer", "混凝土搅拌站", "Concrete Batch Plant", (152, 158, 162), "bearing"),
    ("pr2p_precast_mold", "预制构件模具", "Precast Concrete Mold", (132, 138, 144), "casing"),
    ("pr2p_steel_column", "钢结构立柱", "Structural Steel Column", (112, 122, 136), "casing"),
    ("pr2p_steel_truss", "钢桁架", "Steel Truss", (126, 136, 150), "casing"),
    ("pr2p_overhead_crane", "桥式起重机", "Overhead Bridge Crane", (214, 168, 50), "gear"),
    ("pr2p_gantry_crane", "龙门吊", "Gantry Crane", (204, 142, 56), "gear"),
    ("pr2p_forklift", "叉车", "Industrial Forklift", (216, 172, 54), "shaft"),
    ("pr2p_rail_loader", "铁路装车楼", "Rail Car Loading Station", (142, 112, 84), "pipe"),
    ("pr2p_weighbridge", "地磅", "Industrial Weighbridge", (112, 124, 138), "optic"),
    ("pr2p_pallet_rack", "托盘货架", "Pallet Racking", (88, 122, 164), "casing"),
    ("pr2p_cable_tray", "电缆桥架", "Cable Tray", (128, 140, 152), "circuit"),
    ("pr2p_fire_suppression", "消防喷淋", "Fire Suppression Head", (198, 78, 70), "pipe"),
]

ITEMS = [
    ("pr2m_crushed_stone", "碎石", "Crushed Stone", (140, 142, 146), "gear"),
    ("pr2m_iron_ore_concentrate", "铁精粉", "Iron Ore Concentrate", (146, 102, 84), "circuit"),
    ("pr2m_gravel", "机制砂砾", "Manufactured Gravel", (152, 150, 144), "gear"),
    ("pr2m_coal_lump", "块煤", "Lump Coal", (64, 66, 72), "casing"),
    ("pr2m_conveyor_belt", "橡胶输送带", "Rubber Conveyor Belt", (62, 66, 74), "belt"),
    ("pr2m_bearing_roller", "托辊", "Conveyor Idler Roller", (164, 176, 190), "bearing"),
    ("pr2f_pig_iron", "生铁锭", "Pig Iron Ingot", (112, 116, 126), "casing"),
    ("pr2f_steel_billet", "钢坯", "Steel Billet", (152, 162, 176), "shaft"),
    ("pr2f_heated_billet", "加热板坯", "Heated Slab", (226, 134, 76), "shaft"),
    ("pr2f_hot_rolled_plate", "热轧钢板", "Hot-Rolled Steel Plate", (138, 146, 158), "casing"),
    ("pr2f_cold_rolled_coil", "冷轧钢卷", "Cold-Rolled Steel Coil", (170, 182, 196), "bearing"),
    ("pr2f_tool_steel", "工具钢", "Tool Steel", (96, 128, 168), "shaft"),
    ("pr2f_slag", "炉渣", "Blast Furnace Slag", (104, 100, 98), "casing"),
    ("pr2p_cement", "硅酸盐水泥", "Portland Cement", (182, 184, 180), "casing"),
    ("pr2p_concrete_block", "混凝土预制块", "Precast Concrete Block", (148, 150, 150), "casing"),
    ("pr2p_prismatic_beam", "工字钢梁", "I-Section Steel Beam", (128, 138, 152), "shaft"),
    ("pr2p_steel_cable", "钢丝绳", "Steel Wire Rope", (160, 170, 184), "belt"),
    ("pr2p_pallet", "钢托盘", "Steel Pallet", (116, 132, 148), "casing"),
    ("pr2p_shipping_manifest", "出货单", "Shipping Manifest", (218, 206, 168), "circuit"),
]

S = P + "t301a_steel_ingot"
A = P + "t301a_alloy_plate"
SH = P + "b4t_steel_shaft"
G = P + "b4t_helical_gear"
B = P + "b4t_ball_bearing"
CP = P + "b4c_casing_panel"
SEAL = P + "f220b_seal"
I = M + "iron_ingot"
C = M + "copper_ingot"
CO = M + "coal"
R = M + "redstone"
ST = M + "stone"
CB = M + "cobblestone"
GL = M + "glass"
IB = M + "iron_bars"
HO = M + "hopper"
PI = M + "piston"
AN = M + "anvil"
BA = M + "barrel"
PA = M + "paper"
LEN = M + "lantern"
GR = M + "gravel"
SD = M + "sand"

# 55 条配方（19 物品 + 36 方块）
RECIPES = {
    # 采选物料
    "pr2m_crushed_stone": (["SSS", "S S", "SSS"], {"S": ST}, 4),
    "pr2m_iron_ore_concentrate": (["MMM", "MIM", "MMM"], {"M": M + "raw_iron", "I": I}, 2),
    "pr2m_gravel": (["SSS", "S S", "SSS"], {"S": GR}, 4),
    "pr2m_coal_lump": ([" C ", "CCC", " C "], {"C": CO}, 2),
    "pr2m_conveyor_belt": (["SSS", "SSS"], {"S": SEAL}, 3),
    "pr2m_bearing_roller": ([" S ", "SBS", " S "], {"S": S, "B": B}, 2),
    # 冶金物料
    "pr2f_pig_iron": ([" I ", "ICI", " I "], {"I": P + "pr2m_iron_ore_concentrate", "C": CO}, 2),
    "pr2f_steel_billet": (["SSS", " S ", "SSS"], {"S": S}, 2),
    "pr2f_heated_billet": ([" F ", "SBS", " F "], {"F": P + "pr2f_blast_furnace", "S": P + "pr2f_steel_billet", "B": P + "pr2f_slab_reheat_furnace"}, 2),
    "pr2f_hot_rolled_plate": (["GGG", "SSS", "GGG"], {"G": G, "S": P + "pr2f_heated_billet"}, 2),
    "pr2f_cold_rolled_coil": (["SSS", "SRS", "SSS"], {"S": P + "pr2f_hot_rolled_plate", "R": P + "pr2m_bearing_roller"}, 2),
    "pr2f_tool_steel": ([" A ", "ASC", " A "], {"A": A, "S": P + "pr2f_cold_rolled_coil", "C": CO}, 2),
    "pr2f_slag": (["S S", " S ", "S S"], {"S": ST}, 2),
    # 基建物料
    "pr2p_cement": (["SSS", "SCS", "SSS"], {"S": SD, "C": P + "pr2m_gravel"}, 2),
    "pr2p_concrete_block": (["CCC", "CSC", "CCC"], {"C": P + "pr2p_cement", "S": SD}, 2),
    "pr2p_prismatic_beam": ([" S ", " S ", " S "], {"S": S}, 3),
    "pr2p_steel_cable": (["SSS", " S ", "SSS"], {"S": S}, 2),
    "pr2p_pallet": (["SSS", "S S", "SSS"], {"S": S}, 2),
    "pr2p_shipping_manifest": (["PPP", "PIP", "PPP"], {"P": PA, "I": I}, 2),
    # 采选设备
    "pr2m_rock_drill": ([" S ", "SGS", "P P"], {"S": S, "G": G, "P": P + "pr2m_conveyor_belt"}, 1),
    "pr2m_bucket_excavator": (["GGG", "SGS", "P P"], {"G": G, "S": S, "P": P + "pr2m_conveyor_belt"}, 1),
    "pr2m_jaw_crusher": (["SGS", "SGS", "AAA"], {"S": S, "G": G, "A": A}, 1),
    "pr2m_cone_crusher": ([" G ", "SGS", "AAA"], {"G": G, "S": S, "A": A}, 1),
    "pr2m_vibrating_screen": (["SSS", " P ", "SSS"], {"S": S, "P": P + "pr2m_conveyor_belt"}, 1),
    "pr2m_magnetic_separator": (["CRC", "SGS", "AAA"], {"C": C, "R": R, "S": S, "G": G, "A": A}, 1),
    "pr2m_flotation_cell": (["BBB", "SBS", "CCC"], {"B": BA, "S": S, "C": C}, 1),
    "pr2m_ore_washer": (["BBB", "S S", "CCC"], {"B": BA, "S": S, "C": C}, 1),
    "pr2m_belt_conveyor": (["PPP", "SRS", "PPP"], {"P": P + "pr2m_conveyor_belt", "S": S, "R": P + "pr2m_bearing_roller"}, 2),
    "pr2m_stack_reclaimer": (["GSG", " P ", "S S"], {"G": G, "S": S, "P": P + "pr2m_conveyor_belt"}, 1),
    "pr2m_ore_silo": (["SSS", "S S", "SSS"], {"S": S}, 1),
    "pr2m_dust_collector": (["SSS", "SFS", "S S"], {"S": S, "F": P + "b4c_vent_casing"}, 1),
    # 冶金设备
    "pr2f_blast_furnace": (["AAA", "SFS", "CCC"], {"A": A, "S": S, "F": ST, "C": CO}, 1),
    "pr2f_hot_blast_stove": (["CCC", "SFS", "CCC"], {"C": CO, "S": S, "F": ST}, 1),
    "pr2f_basic_oxygen_furnace": (["AAA", "SFS", "AAA"], {"A": A, "S": S, "F": ST}, 1),
    "pr2f_continuous_caster": (["SSS", "SRS", "BBB"], {"S": S, "R": P + "pr2m_bearing_roller", "B": B}, 1),
    "pr2f_slab_reheat_furnace": (["SFS", "SRS", "AAA"], {"S": S, "F": ST, "R": R, "A": A}, 1),
    "pr2f_roughing_mill": (["GGG", "SGS", "AAA"], {"G": G, "S": S, "A": A}, 1),
    "pr2f_finishing_mill": (["BBB", "SGS", "AAA"], {"B": B, "S": S, "G": G, "A": A}, 1),
    "pr2f_coil_reel": ([" A ", "SBS", " A "], {"A": A, "S": S, "B": B}, 1),
    "pr2f_annealing_furnace": (["SFS", "S S", "AAA"], {"S": S, "F": ST, "A": A}, 1),
    "pr2f_quench_tank": (["BBB", "C C", "BBB"], {"B": BA, "C": C}, 1),
    "pr2f_temper_furnace": (["SFS", "SRS", "CCC"], {"S": S, "F": ST, "R": R, "C": C}, 1),
    "pr2f_hardness_tester": ([" S ", "GGG", "AAA"], {"S": S, "G": GL, "A": AN}, 1),
    # 厂房设备
    "pr2p_concrete_mixer": (["SSS", "SBS", "AAA"], {"S": S, "B": BA, "A": A}, 1),
    "pr2p_precast_mold": (["SSS", "S S", "SSS"], {"S": S}, 1),
    "pr2p_steel_column": ([" S ", " S ", "SSS"], {"S": S}, 2),
    "pr2p_steel_truss": (["SSS", "S S", "S S"], {"S": S}, 2),
    "pr2p_overhead_crane": (["GGG", " S ", "S S"], {"G": P + "pr2p_steel_cable", "S": S}, 1),
    "pr2p_gantry_crane": (["GGG", "SSS", "S S"], {"G": P + "pr2p_steel_cable", "S": S}, 1),
    "pr2p_forklift": ([" S ", "SGS", "P P"], {"S": S, "G": G, "P": P + "pr2p_pallet"}, 1),
    "pr2p_rail_loader": (["SSS", "SHS", "AAA"], {"S": S, "H": HO, "A": A}, 1),
    "pr2p_weighbridge": (["SSS", "SGS", "SSS"], {"S": S, "G": GL}, 1),
    "pr2p_pallet_rack": (["S S", "S S", "SSS"], {"S": S}, 2),
    "pr2p_cable_tray": (["S S", "S S", "S S"], {"S": S}, 4),
    "pr2p_fire_suppression": (["BBB", "CCC", "S S"], {"B": BA, "C": C, "S": S}, 1),
}

LANGS = {
    "zh_cn": [x[1] for x in BLOCKS] + [x[1] for x in ITEMS],
    "en_us": [x[2] for x in BLOCKS] + [x[2] for x in ITEMS],
    "ja_jp": ["削岩リグ", "バケットホイール掘削機", "ジョークラッシャー", "コーンクラッシャー", "振動スクリーン",
              "磁選機", "浮選槽", "鉱石洗浄機", "ベルトコンベヤ", "スタッカーリクレーマ",
              "鉱石サイロ", "バグフィルター集塵機", "高炉", "熱風炉", "転炉", "連続鋳造機",
              "スラブ加熱炉", "粗圧延機", "仕上げ圧延機", "コイルリール", "焼なまし炉",
              "焼入れ槽", "焼戻し炉", "硬度計", "コンクリートバッチプラント", "プレキャスト型枠",
              "鋼鉄柱", "鋼トラス", "天井クレーン", "ガントリークレーン", "フォークリフト",
              "鉄道積込塔", "トラックスケール", "パレットラック", "ケーブルラック", "消火散水設備",
              "砕石", "鉄鉱石精鉱", "製造砂利", "塊炭", "ゴムベルト", "ベアリングローラー",
              "銑鉄", "鋼片", "加熱スラブ", "熱間圧延鋼板", "冷間圧延コイル",
              "工具鋼", "スラグ", "セメント", "コンクリートブロック", "I形鋼",
              "鋼ワイヤーロープ", "鋼パレット", "出荷伝票"],
    "de_de": ["Felsbohrwagen", "Schaufelradbagger", "Backenbrecher", "Kegelbrecher", "Schwingsieb",
              "Magnetscheider", "Flotationszelle", "Erzwäscher", "Gurtförderer", "Absetzer",
              "Erzsilo", "Schlauchfilter", "Hochofen", "Winderhitzer", "Konverter", "Stranggießanlage",
              "Brammenwärmofen", "Vorwalzwerk", "Fertigwalzwerk", "Haspel", "Glühofen",
              "Härtebecken", "Anlassofen", "Härteprüfer", "Betonmischanlage", "Betonform",
              "Stahlstütze", "Stahlfachwerk", "Brückenkran", "Portalkran", "Gabelstapler",
              "Gleisverladung", "Waagebrücke", "Palettenregal", "Kabelrinne", "Feuerlöschanlage",
              "Schotter", "Eisenkonzentrat", "Kies", "Stückkohle", "Fördergurt", "Rollenträger",
              "Roheisen", "Stahlknüppel", "Vorgewärmte Bramme", "Warmgewalztes Blech", "Kaltgewalzte Rolle",
              "Werkzeugstahl", "Schlacke", "Zement", "Betonfertigteil", "I-Träger",
              "Stahldrahtseil", "Stahlpalette", "Versandpapier"],
    "fr_fr": ["Foreuse", "Excavatrice à godets", "Concasseur à mâchoires", "Concasseur conique",
              "Crible vibrant", "Séparateur magnétique", "Cellule de flottation", "Laveur de minerai",
              "Convoyeur à bande", "Stacker-reclaimer", "Silo à minerai", "Filtre à manches",
              "Haut fourneau", "Cowper", "Convertisseur", "Coulée continue",
              "Four de réchauffage", "Laminoir dégrossisseur", "Laminoir finisseur", "Bobineuse",
              "Four de recuit", "Bain de trempe", "Four de revenu", "Déuromètre",
              "Centrale à béton", "Moule de préfabriqué", "Poteau acier", "Poutre treillis",
              "Pont roulant", "Portique", "Chariot élévateur", "Quai de chargement ferroviaire",
              "Ponceuse-bascule", "Rack à palettes", "Chemin de câbles", "Extinction incendie",
              "Gravat", "Concentré de fer", "Gravier", "Morceaux de charbon", "Bande transporteuse", "Rouleau",
              "Fonte", "Billette d'acier", "Bramme chauffée", "Tôle laminée à chaud", "Bobine laminée à froid",
              "Acier à outils", "Laitier", "Ciment", "Bloc de béton", "Poutre en I",
              "Câble acier", "Palette acier", "Bon de livraison"],
    "es_es": ["Taladro de roca", "Excavadora de cangilones", "Trituradora de mandíbulas", "Trituradora cónica",
              "Criba vibratoria", "Separador magnético", "Celda de flotación", "Lavador de mineral",
              "Transportador de banda", "Apilador-recuperador", "Silo de mineral", "Filtro de mangas",
              "Alto horno", "Cowper", "Convertidor", "Colada continua",
              "Horno de recalentamiento", "Laminador desbaste", "Laminador acabado", "Bobinadora",
              "Horno de recocido", "Baño de templado", "Horno de revenido", "Durómetro",
              "Central de hormigón", "Molde prefabricado", "Pilar de acero", "Cercha de acero",
              "Puente grúa", "Grúa pórtico", "Carretilla elevadora", "Muelle de carga ferroviario",
              "Báscula puente", "Estantería de palets", "Bandeja de cables", "Extinción contra incendios",
              "Grava triturada", "Concentrado de hierro", "Gravilla", "Carbón en trozos", "Banda transportadora", "Rodillo",
              "Arrabio", "Palanquilla", "Desbaste caliente", "Chapa laminada en caliente", "Bobina laminada en frío",
              "Acero para herramientas", "Escoria", "Cemento", "Bloque prefabricado", "Viga IPN",
              "Cable de acero", "Palet de acero", "Albarán"],
    "ru_ru": ["Буровая установка", "Роторный экскаватор", "Щековая дробилка", "Конусная дробилка",
              "Вибрационное сито", "Магнитный сепаратор", "Флотационная ячейка", "Промывка руды",
              "Ленточный конвейер", "Штабелёр", "Рудный силос", "Рукавный фильтр",
              "Доменная печь", "Воздухонагреватель", "Конвертер", "Машина непрерывной разливки",
              "Нагревательная печь", "Черновой стан", "Чистовой стан", "Моталка",
              "Печь отжига", "Ванна закалки", "Печь отпуска", "Твёрдомер",
              "Бетонозавод", "Форма для изделий", "Стальная колонна", "Стальная ферма",
              "Мостовой кран", "Козловой кран", "Вилочный погрузчик", "Ж/Д погрузочный пункт",
              "Автовесы", "Паллетный стеллаж", "Кабельный лоток", "Пожарное орошение",
              "Щебень", "Железный концентрат", "Песчаный гравий", "Кусковой уголь", "Конвейерная лента", "Ролик",
              "Чугун", "Сляб", "Нагретый сляб", "Горячекатаный лист", "Холоднокатаная рулон",
              "Инструментальная сталь", "Шлак", "Цемент", "Бетонный блок", "Двутавр",
              "Стальной трос", "Стальной поддон", "Накладная"],
    "ko_kr": ["암반 천공기", "버킷휠 굴착기", "조 크러셔", "콘 크러셔", "진동 체",
              "자기 선별기", "부유선광조", "광석 세광기", "벨트 컨베이어", "스태커 리클레이터",
              "광석 사일로", "백필터 집진기", "고로", "열풍로", "전로", "연속 주조기",
              "슬래브 가열로", "조 압연기", "정 압연기", "코일 권취기", "어닐링로",
              "담금조", "템퍼링로", "경도계", "콘크리트 배합 플랜트", "프리캐스트 몰드",
              "강재 기둥", "강재 트러스", "천장 크레인", "갠트리 크레인", "지게차",
              "철도 적재 타워", "트럭 저울", "팔렛 랙", "케이블 트레이", "소방 스프링클러",
              "파쇄석", "철광석 정광", "인공 자갈", "덩이 석탄", "고무 컨베이어 벨트", "베어링 롤러",
              "선철", "강괴", "가열 슬래브", "열간 압연 강판", "냉간 압연 코일",
              "공구강", "슬래그", "시멘트", "콘크리트 블록", "I형 강재",
              "강재 와이어 로프", "강재 팔렛", "출하 명세서"],
}


def write_block(id_, color, motif):
    for variant, key in (("front", id_), ("side", id_ + "_side"), ("top", id_ + "_top"), ("bottom", id_ + "_bottom")):
        art.draw_face(key, variant, color, motif).save(ASSETS / "textures/block" / (key + ".png"))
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


def write_item(id_, color, motif):
    art.draw_item(id_, color, motif).save(ASSETS / "textures/item" / (id_ + ".png"))
    (ASSETS / "models/item" / (id_ + ".json")).write_text(
        json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": P + "item/" + id_}},
                   ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    for id_, _, _, color, motif in BLOCKS:
        write_block(id_, color, motif)
    for id_, _, _, color, motif in ITEMS:
        write_item(id_, color, motif)
    for id_, (pattern, keys, count) in RECIPES.items():
        used = set("".join(pattern)) - {" "}
        missing = used - set(keys.keys())
        if missing:
            raise ValueError(f"{id_}: missing pattern keys {missing}")
        extra = set(keys.keys()) - used
        if extra:
            raise ValueError(f"{id_}: unused keys {extra}")
        recipe = {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": {k: {"item": v} for k, v in keys.items()},
            "result": {"item": P + id_, "count": count},
        }
        (DATA / (id_ + ".json")).write_text(json.dumps(recipe, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    keys = [b[0] for b in BLOCKS] + [i[0] for i in ITEMS]
    item_ids = {i[0] for i in ITEMS}
    for lang, names in LANGS.items():
        assert len(names) == len(keys), (lang, len(names), len(keys))
        lp = ASSETS / "lang" / (lang + ".json")
        d = json.loads(lp.read_text(encoding="utf-8")) if lp.exists() else {}
        for id_, name in zip(keys, names):
            kind = "item" if id_ in item_ids else "block"
            d[kind + ".starcoretech." + id_] = name
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("generated", len(BLOCKS), "blocks,", len(ITEMS), "items,", len(RECIPES), "recipes,", len(LANGS), "languages")


if __name__ == "__main__":
    main()
