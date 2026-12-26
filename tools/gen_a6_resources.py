#!/usr/bin/env python3
"""Resources for 1.3 Alpha 6: 12 blocks + 8 items + 19 recipes + 8 langs."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("a6s_lithography", "EUV 极紫外光刻机", "EUV Lithography Scanner", 0),
    ("a6s_cleanroom", "ISO 洁净室模块", "ISO Cleanroom Module", 1),
    ("a6s_wafer_furnace", "晶圆热处理炉", "Wafer Annealing Furnace", 2),
    ("a6s_etcher", "等离子刻蚀机", "Plasma Etcher", 3),
    ("a6s_deposition", "薄膜沉积台", "Thin-Film Deposition Bench", 4),
    ("a6s_cmp", "化学机械抛光台", "CMP Polisher", 5),
    ("a6s_die_tester", "晶圆测试分选机", "Wafer Die Tester", 6),
    ("a6s_chip_packager", "先进封装台", "Advanced Packaging Bench", 7),
    ("a6s_hpc_rack", "液冷超算机柜", "Liquid-Cooled HPC Rack", 8),
    ("a6s_cooling_manifold", "液冷分配歧管", "Liquid Cooling Manifold", 9),
    ("a6s_network_fabric", "高速互连交换矩阵", "High-Speed Interconnect Fabric", 10),
    ("a6s_eda_terminal", "EDA 设计终端", "EDA Design Terminal", 11),
]

ITEMS = [
    ("a6s_silicon_wafer", "300 mm 单晶硅晶圆", "300 mm Silicon Wafer", 20),
    ("a6s_photoresist", "EUV 光刻胶", "EUV Photoresist", 21),
    ("a6s_euv_mask", "EUV 反射掩模", "EUV Reflective Mask", 22),
    ("a6s_processed_wafer", "工艺中晶圆", "In-Process Wafer", 23),
    ("a6s_die_good", "良品裸片", "Known-Good Die", 24),
    ("a6s_logic_chip", "先进逻辑芯片", "Advanced Logic Chip", 25),
    ("a6s_ulpa_filter", "ULPA 超高效滤芯", "ULPA Filter Cartridge", 26),
    ("a6s_thermal_interface", "导热界面材料", "Thermal Interface Material", 27),
]

P = "starcoretech:"
M = "minecraft:"

RECIPES = {
    "a6s_lithography": (["GMG", "MTM", "SSS"], {"G": M + "gold_ingot", "M": P + "a2f_chip", "T": P + "pa1x_transistor", "S": P + "t301a_steel_ingot"}, 1),
    "a6s_cleanroom": (["Q Q", "FHF", "QSQ"], {"Q": M + "quartz", "F": P + "a6s_ulpa_filter", "H": P + "f220b_seal", "S": P + "t301a_steel_ingot"}, 1),
    "a6s_wafer_furnace": (["TTT", "SHS", "CCC"], {"T": P + "t301a_alloy_plate", "S": P + "t301a_steel_ingot", "H": P + "f220b_heat_core", "C": M + "copper_ingot"}, 1),
    "a6s_etcher": ([" G ", "PCP", " S "], {"G": M + "glass", "P": P + "pa1x_transistor", "C": P + "a2f_chip", "S": P + "t301a_steel_ingot"}, 1),
    "a6s_deposition": ([" Q ", "GCG", " S "], {"Q": M + "quartz", "G": M + "gold_ingot", "C": P + "f220b_heat_core", "S": P + "t301a_steel_ingot"}, 1),
    "a6s_cmp": ([" W ", "SQS", "TTT"], {"W": M + "water_bucket", "S": P + "t301a_steel_ingot", "Q": M + "quartz", "T": P + "pa1x_transistor"}, 1),
    "a6s_die_tester": ([" T ", "CQC", " S "], {"T": P + "pa1x_transistor", "C": P + "a2f_chip", "Q": M + "quartz", "S": P + "t301a_steel_ingot"}, 1),
    "a6s_chip_packager": ([" G ", "CTC", " S "], {"G": M + "gold_ingot", "C": P + "a2f_chip", "T": P + "pa1x_transistor", "S": P + "t301a_alloy_plate"}, 1),
    "a6s_hpc_rack": (["S S", "CTC", "S S"], {"S": P + "t301a_steel_ingot", "C": P + "a2f_chip", "T": P + "pa1x_transistor"}, 1),
    "a6s_cooling_manifold": (["P P", "SCS", "P P"], {"P": P + "f220b_seal", "S": P + "t301a_steel_ingot", "C": P + "f220b_cooler"}, 1),
    "a6s_network_fabric": ([" T ", "CSC", " T "], {"T": P + "pa1x_transistor", "C": P + "a2f_chip", "S": P + "a5d_superconductor"}, 1),
    "a6s_eda_terminal": ([" G ", "TCT", " S "], {"G": M + "glass", "T": P + "pa1x_transistor", "C": P + "a2f_chip", "S": P + "t301a_steel_ingot"}, 1),
    "a6s_silicon_wafer": (["QQQ", "QCQ", "QQQ"], {"Q": M + "quartz", "C": M + "coal"}, 2),
    "a6s_photoresist": ([" R ", "GSG", " R "], {"R": M + "redstone", "G": M + "glass", "S": P + "f220b_seal"}, 4),
    "a6s_euv_mask": (["GGG", "MQM", "GGG"], {"G": M + "gold_ingot", "M": P + "a5d_superconductor", "Q": M + "quartz"}, 1),
    "a6s_ulpa_filter": ([" Q ", "SFS", " Q "], {"Q": M + "quartz", "S": P + "f220b_seal", "F": P + "f220b_filter"}, 2),
    "a6s_thermal_interface": ([" C ", "GSG", " C "], {"C": M + "copper_ingot", "G": M + "slime_ball", "S": P + "t301a_alloy_plate"}, 4),
}

LANGS = {
    "zh_cn": ["EUV 极紫外光刻机", "ISO 洁净室模块", "晶圆热处理炉", "等离子刻蚀机", "薄膜沉积台",
              "化学机械抛光台", "晶圆测试分选机", "先进封装台", "液冷超算机柜", "液冷分配歧管",
              "高速互连交换矩阵", "EDA 设计终端", "300 mm 单晶硅晶圆", "EUV 光刻胶",
              "EUV 反射掩模", "工艺中晶圆", "良品裸片", "先进逻辑芯片", "ULPA 超高效滤芯", "导热界面材料"],
    "en_us": ["EUV Lithography Scanner", "ISO Cleanroom Module", "Wafer Annealing Furnace", "Plasma Etcher",
              "Thin-Film Deposition Bench", "CMP Polisher", "Wafer Die Tester", "Advanced Packaging Bench",
              "Liquid-Cooled HPC Rack", "Liquid Cooling Manifold", "High-Speed Interconnect Fabric",
              "EDA Design Terminal", "300 mm Silicon Wafer", "EUV Photoresist", "EUV Reflective Mask",
              "In-Process Wafer", "Known-Good Die", "Advanced Logic Chip", "ULPA Filter Cartridge",
              "Thermal Interface Material"],
    "ja_jp": ["EUV 極紫外線露光装置", "ISO クリーンルーム module", "ウェハ熱処理炉", "プラズマエッチャ",
              "薄膜堆積装置", "化学機械研磨装置", "ウェハ試験選別機", "先進パッケージング台",
              "液冷スーパーコンピュータラック", "液冷分配マニホールド", "高速インタコネクト交換機",
              "EDA 設計端末", "300 mm シリコンウェハ", "EUV フォトレジスト", "EUV 反射マスク",
              "工程中ウェハ", "良品ダイ", "先進論理チップ", "ULPA フィルタ", "熱界面材料"],
    "ko_kr": ["EUV 극자외선 노광장비", "ISO 클린룸 모듈", "웨이퍼 열처리로", "플라즈마 식각기",
              "박막 증착대", "화학기계연마기", "웨이퍼 테스트 선별기", "첨단 패키징대",
              "액랭 슈퍼컴퓨터 랙", "액랭 분배 매니폴드", "고속 상호연결 스위치", "EDA 설계 단말",
              "300 mm 실리콘 웨이퍼", "EUV 포토레지스트", "EUV 반사 마스크", "가공중 웨이퍼",
              "양품 다이", "첨단 논리 칩", "ULPA 필터", "열계면 재료"],
    "fr_fr": ["Scanneur lithographique EUV", "Module de salle propre ISO", "Four de recuit de wafers",
              "Graveuse au plasma", "Banc de dépôt de couches minces", "Polisseuse CMP",
              "Testeur et trieur de puces", "Banc de packaging avancé", "Baie HPC à refroidissement liquide",
              "Collecteur de refroidissement liquide", "Matrice d'interconnexion haute vitesse",
              "Terminal EDA", "Wafer de silicium 300 mm", "Résine photosensible EUV",
              "Masque réfléchissant EUV", "Wafer en cours", "Puces bonnes", "Puce logique avancée",
              "Filtre ULPA", "Matériau d'interface thermique"],
    "de_de": ["EUV-Lithografie-Scanner", "ISO-Reinraummodul", "Wafer-Temperofen", "Plasma-Ätzer",
              "Dünnschicht-Beschichtungsbank", "CMP-Poliermaschine", "Wafer-Test- und Sortiermaschine",
              "Advanced-Packaging-Bank", "Flüssigkeitsgekühltes HPC-Rack", "Kühlflüssigkeits-Verteiler",
              "Hochgeschwindigkeits-Interconnect-Matrix", "EDA-Designterminal", "300-mm-Siliziumwafer",
              "EUV-Fotolack", "EUV-Reflektionsmaske", "Wafer in Bearbeitung", "Gute Dies",
              "Fortschrittlicher Logikchip", "ULPA-Filter", "Wärmeleitpaste"],
    "ru_ru": ["EUV-сканер литографии", "Модуль чистого помещения ISO", "Печь отжига пластин",
              "Плазменный травитель", "Установка осаждения плёнок", "Полировальная установка CMP",
              "Тестер и сортировщик кристаллов", "Стол передовой упаковки", "Жидкостный HPC-шкаф",
              "Коллектор жидкостного охлаждения", "Матрица высокоскоростной связности", "EDA-терминал",
              "Кремниевая пластина 300 мм", "EUV-фоторезист", "EUV-отражающая маска",
              "Пластина в обработке", "Годные кристаллы", "Передовая логическая микросхема",
              "ULPA-фильтр", "Теплопроводящий интерфейс"],
    "es_es": ["Escáner de litografía EUV", "Módulo de sala limpia ISO", "Horno de recocido de obleas",
              "Grabador de plasma", "Banco de deposición de películas", "Pulidora CMP",
              "Probador y clasificador de dados", "Banco de empaquetado avanzado",
              "Rack HPC con refrigeración líquida", "Colector de refrigeración líquida",
              "Matriz de interconexión de alta velocidad", "Terminal de diseño EDA",
              "Oblea de silicio de 300 mm", "Fotorresina EUV", "Máscara reflectante EUV",
              "Oblea en proceso", "Dados buenos", "Chip lógico avanzado", "Filtro ULPA",
              "Material de interfaz térmica"],
}


def draw_block(kind):
    im = Image.new("RGBA", (16, 16), (34, 38, 52, 255))
    d = ImageDraw.Draw(im)
    if kind == 0:  # EUV 光刻机
        d.rectangle([1, 2, 14, 13], fill=(72, 52, 105, 255), outline=(195, 150, 245, 255))
        d.ellipse([3, 4, 8, 9], fill=(125, 225, 255, 255), outline=(240, 250, 255, 255))
        d.polygon([(9, 4), (13, 6), (13, 10), (9, 12)], fill=(225, 195, 90, 255))
    elif kind == 1:  # 洁净室
        d.rectangle([1, 1, 14, 14], fill=(225, 232, 240, 255), outline=(120, 195, 235, 255))
        d.rectangle([3, 3, 12, 12], fill=(250, 252, 255, 255), outline=(150, 165, 180, 255))
        for y in (5, 8, 11):
            d.line([4, y, 11, y], fill=(135, 205, 240, 255))
        d.ellipse([6, 6, 9, 9], fill=(95, 225, 175, 255))
    elif kind == 2:  # 热处理炉
        d.rectangle([2, 2, 13, 13], fill=(110, 65, 45, 255), outline=(240, 170, 95, 255))
        d.ellipse([5, 5, 10, 10], fill=(245, 145, 55, 255), outline=(255, 225, 130, 255))
        d.line([2, 13, 13, 13], fill=(240, 170, 95, 255), width=2)
    elif kind == 3:  # 等离子刻蚀
        d.rectangle([2, 2, 13, 13], fill=(42, 62, 95, 255), outline=(130, 210, 250, 255))
        d.polygon([(8, 3), (11, 8), (8, 13), (5, 8)], fill=(155, 125, 245, 255))
        d.line([3, 8, 5, 8], fill=(120, 240, 255, 255))
        d.line([11, 8, 13, 8], fill=(120, 240, 255, 255))
    elif kind == 4:  # 薄膜沉积
        d.rectangle([2, 2, 13, 13], fill=(35, 75, 90, 255), outline=(110, 225, 225, 255))
        for y in (4, 7, 10, 13):
            d.line([3, y, 12, y], fill=(125, 235, 225, 255))
        d.ellipse([6, 5, 9, 8], fill=(230, 205, 105, 255))
    elif kind == 5:  # CMP
        d.rectangle([1, 4, 14, 12], fill=(95, 100, 110, 255), outline=(205, 210, 220, 255))
        d.ellipse([4, 3, 11, 10], fill=(180, 190, 205, 255), outline=(240, 245, 250, 255))
        d.line([8, 1, 8, 6], fill=(110, 215, 245, 255), width=2)
    elif kind == 6:  # 测试分选
        d.rectangle([2, 2, 13, 13], fill=(48, 88, 62, 255), outline=(145, 240, 165, 255))
        d.rectangle([4, 4, 11, 9], fill=(120, 235, 155, 255))
        d.line([5, 7, 7, 5], fill=(255, 255, 255, 255))
        d.line([7, 5, 10, 8], fill=(255, 255, 255, 255))
        d.rectangle([5, 11, 10, 12], fill=(230, 195, 90, 255))
    elif kind == 7:  # 先进封装
        d.rectangle([2, 2, 13, 13], fill=(105, 85, 45, 255), outline=(240, 205, 95, 255))
        d.rectangle([5, 5, 10, 10], fill=(60, 110, 155, 255), outline=(240, 245, 255, 255))
        for x in (3, 12):
            for y in (4, 8, 12):
                d.rectangle([x, y, x + 1, y + 1], fill=(245, 215, 110, 255))
    elif kind == 8:  # 液冷超算机柜
        d.rectangle([2, 1, 13, 14], fill=(35, 48, 78, 255), outline=(110, 165, 240, 255))
        for y in (3, 6, 9, 12):
            d.rectangle([4, y, 11, y + 1], fill=(90, 205, 245, 255))
        d.ellipse([11, 2, 13, 4], fill=(120, 245, 170, 255))
    elif kind == 9:  # 液冷歧管
        d.rectangle([2, 3, 13, 12], fill=(65, 95, 125, 255), outline=(155, 220, 245, 255))
        d.line([3, 7, 12, 7], fill=(100, 225, 250, 255), width=2)
        for x in (4, 8, 12):
            d.line([x, 3, x, 7], fill=(100, 225, 250, 255), width=2)
            d.line([x, 7, x, 12], fill=(100, 225, 250, 255), width=2)
    elif kind == 10:  # 互连矩阵
        d.rectangle([2, 2, 13, 13], fill=(35, 45, 75, 255), outline=(130, 170, 245, 255))
        for x in (4, 8, 12):
            for y in (4, 8, 12):
                d.ellipse([x - 1, y - 1, x + 1, y + 1], fill=(105, 225, 250, 255))
        d.line([4, 4, 12, 12], fill=(235, 195, 95, 255))
        d.line([12, 4, 4, 12], fill=(235, 195, 95, 255))
    else:  # EDA 终端
        d.rectangle([2, 2, 13, 12], fill=(55, 58, 68, 255), outline=(180, 185, 200, 255))
        d.rectangle([4, 4, 11, 9], fill=(110, 215, 245, 255))
        d.line([5, 8, 7, 6], fill=(245, 235, 130, 255))
        d.line([7, 6, 10, 7], fill=(245, 235, 130, 255))
        d.rectangle([4, 13, 11, 14], fill=(150, 155, 165, 255))
    return im


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind in (20, 23):  # 晶圆
        d.ellipse([1, 1, 14, 14], fill=(170, 190, 215, 255), outline=(235, 245, 255, 255))
        if kind == 20:
            d.line([8, 1, 8, 14], fill=(120, 140, 165, 255))
            d.line([1, 8, 14, 8], fill=(120, 140, 165, 255))
            d.ellipse([6, 6, 9, 9], fill=(240, 245, 255, 255))
        else:
            for x in (4, 7, 10):
                for y in (4, 7, 10):
                    d.rectangle([x, y, x + 2, y + 2], fill=(95, 215, 240, 255) if (x + y) % 2 else (185, 130, 235, 255))
    elif kind == 21:  # 光刻胶
        d.rounded_rectangle([5, 2, 10, 14], radius=2, fill=(205, 95, 135, 255), outline=(245, 210, 225, 255))
        d.rectangle([6, 1, 9, 3], fill=(235, 235, 245, 255))
    elif kind == 22:  # EUV 掩模
        d.rectangle([1, 4, 14, 12], fill=(185, 190, 205, 255), outline=(245, 245, 255, 255))
        for x in (3, 6, 9, 12):
            d.line([x, 5, x, 11], fill=(70, 85, 105, 255), width=2)
    elif kind == 24:  # 良品裸片
        d.rectangle([3, 3, 12, 12], fill=(55, 105, 155, 255), outline=(120, 240, 175, 255))
        d.rectangle([5, 5, 10, 10], fill=(115, 215, 245, 255))
    elif kind == 25:  # 逻辑芯片
        d.rectangle([2, 2, 13, 13], fill=(35, 42, 55, 255), outline=(235, 200, 95, 255))
        d.rectangle([5, 5, 10, 10], fill=(90, 165, 225, 255), outline=(245, 245, 255, 255))
        for x in (3, 7, 11):
            d.rectangle([x, 0, x + 1, 2], fill=(235, 200, 95, 255))
            d.rectangle([x, 13, x + 1, 15], fill=(235, 200, 95, 255))
    elif kind == 26:  # ULPA 滤芯
        d.rounded_rectangle([4, 2, 11, 14], radius=2, fill=(230, 235, 240, 255), outline=(120, 195, 235, 255))
        for y in (4, 6, 8, 10, 12):
            d.line([5, y, 10, y], fill=(145, 200, 230, 255))
    else:  # 导热界面材料
        d.rounded_rectangle([3, 5, 12, 11], radius=2, fill=(175, 180, 190, 255), outline=(235, 240, 245, 255))
        d.line([5, 8, 10, 8], fill=(100, 215, 245, 255), width=2)
    return im


def write_json(path, obj):
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")


def main():
    for sub in ("blockstates", "models/block", "models/item", "textures/block", "textures/item"):
        os.makedirs(os.path.join(AST, sub), exist_ok=True)
    os.makedirs(DATA, exist_ok=True)
    for bid, zh, en, kind in BLOCKS:
        draw_block(kind).save(os.path.join(AST, f"textures/block/{bid}.png"))
        write_json(os.path.join(AST, f"blockstates/{bid}.json"), {"variants": {"": {"model": f"starcoretech:block/{bid}"}}})
        write_json(os.path.join(AST, f"models/block/{bid}.json"), {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"starcoretech:block/{bid}"},
        })
        write_json(os.path.join(AST, f"models/item/{bid}.json"), {"parent": f"starcoretech:block/{bid}"})
    for iid, zh, en, kind in ITEMS:
        draw_item(kind).save(os.path.join(AST, f"textures/item/{iid}.png"))
        write_json(os.path.join(AST, f"models/item/{iid}.json"), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"starcoretech:item/{iid}"},
        })
    for rid, (pattern, key, count) in RECIPES.items():
        assert len(pattern) == 3 and all(len(r) == 3 for r in pattern), f"bad pattern {rid}"
        used = {ch for row in pattern for ch in row if ch != " "}
        assert used == set(key), f"key mismatch {rid}: {used} vs {set(key)}"
        write_json(os.path.join(DATA, f"{rid}.json"), {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": {k: {"item": v} for k, v in key.items()},
            "result": {"item": f"starcoretech:{rid}", "count": count},
        })
    block_ids = {b[0] for b in BLOCKS}
    ids = [b[0] for b in BLOCKS] + [i[0] for i in ITEMS]
    for lang, names in LANGS.items():
        assert len(names) == len(ids), f"{lang}: {len(names)} vs {len(ids)}"
        p = os.path.join(AST, f"lang/{lang}.json")
        d = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
        for rid, name in zip(ids, names):
            d[f"block.starcoretech.{rid}" if rid in block_ids else f"item.starcoretech.{rid}"] = name
        write_json(p, d)
    print(f"generated {len(BLOCKS)} blocks, {len(ITEMS)} items, {len(RECIPES)} recipes, {len(LANGS)} languages")


if __name__ == "__main__":
    main()
