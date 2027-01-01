#!/usr/bin/env python3
"""Resources for 1.3 Beta 1: 12 blocks + 8 items + 20 recipes + 8 langs."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("b1i_mes_console", "MES 制造执行主控台", "MES Execution Console", 0),
    ("b1i_oht_hoist", "OHT 天车吊具", "OHT Overhead Hoist", 1),
    ("b1i_agv_dock", "AGV 自动导引车充电桩", "AGV Charging Dock", 2),
    ("b1i_robotic_arm", "六轴伺服机械臂", "6-Axis Servo Robotic Arm", 3),
    ("b1i_cnc_machine", "CNC 数控机床", "CNC Machining Center", 4),
    ("b1i_vision_qc", "机器视觉质检工位", "Machine Vision QC Bench", 5),
    ("b1i_asrs_rack", "自动化立体仓库", "AS/RS Automated Rack", 6),
    ("b1i_cluster_scheduler", "超算集群调度器", "HPC Cluster Scheduler", 7),
    ("b1i_cdu_unit", "液冷 CDU 分配单元", "Liquid Cooling CDU", 8),
    ("b1i_heat_recovery", "余热回收发电模块", "Waste Heat Recovery Generator", 9),
    ("b1i_energy_router", "全厂能源路由器", "Plant Energy Router", 10),
    ("b1i_industrial_gateway", "工业订单网关", "Industrial Order Gateway", 11),
]

ITEMS = [
    ("b1i_servo_drive", "伺服驱动器", "Servo Drive", 20),
    ("b1i_linear_rail", "精密线性导轨", "Precision Linear Rail", 21),
    ("b1i_vision_camera", "工业视觉相机", "Industrial Vision Camera", 22),
    ("b1i_agv_battery", "AGV 磷酸铁锂电池包", "AGV LiFePO4 Battery Pack", 23),
    ("b1i_oht_trolley", "OHT 悬挂吊具", "OHT Suspension Trolley", 24),
    ("b1i_edge_node", "边缘计算节点", "Edge Compute Node", 25),
    ("b1i_fiber_patch", "光纤跳线", "Fiber Optic Patch Cord", 26),
    ("b1i_harmonic_reducer", "谐波减速器", "Harmonic Drive Reducer", 27),
]

P = "starcoretech:"
M = "minecraft:"

RECIPES = {
    "b1i_mes_console": (["GEG", "TCT", "SSS"], {"G": M + "gold_ingot", "E": P + "b1i_edge_node",
                                                "T": P + "pa1x_transistor", "C": P + "a2f_chip",
                                                "S": P + "t301a_steel_ingot"}, 1),
    "b1i_oht_hoist": (["R R", "THT", "SSS"], {"R": P + "b1i_linear_rail", "T": P + "b1i_oht_trolley",
                                               "H": P + "b1i_harmonic_reducer", "S": P + "t301a_steel_ingot"}, 1),
    "b1i_agv_dock": (["C C", "BEB", "SSS"], {"C": M + "copper_ingot", "B": P + "b1i_agv_battery",
                                               "E": P + "b1i_edge_node", "S": P + "t301a_steel_ingot"}, 1),
    "b1i_robotic_arm": ([" H ", "RDH", "SBS"], {"H": P + "b1i_harmonic_reducer", "R": P + "b1i_linear_rail",
                                                 "D": P + "b1i_servo_drive", "S": P + "t301a_steel_ingot",
                                                 "B": P + "f220b_seal"}, 1),
    "b1i_cnc_machine": (["RRR", "CFC", "SSS"], {"R": P + "b1i_linear_rail", "C": P + "a2f_chip",
                                                 "F": P + "f220b_cooler", "S": P + "t301a_alloy_plate"}, 1),
    "b1i_vision_qc": ([" V ", "CQC", "SSS"], {"V": P + "b1i_vision_camera", "C": P + "a2f_chip",
                                               "Q": M + "quartz", "S": P + "t301a_steel_ingot"}, 1),
    "b1i_asrs_rack": (["S S", "FEF", "S S"], {"S": P + "t301a_steel_ingot", "F": P + "b1i_fiber_patch",
                                               "E": P + "b1i_edge_node"}, 1),
    "b1i_cluster_scheduler": (["F F", "ECE", "SSS"], {"F": P + "b1i_fiber_patch", "E": P + "b1i_edge_node",
                                                       "C": P + "a2f_chip", "S": P + "a5d_superconductor"}, 1),
    "b1i_cdu_unit": (["P P", "SCS", "P P"], {"P": P + "f220b_seal", "S": P + "t301a_steel_ingot",
                                               "C": P + "f220b_cooler"}, 1),
    "b1i_heat_recovery": (["C C", "THT", "SSS"], {"C": M + "copper_ingot", "T": P + "t301a_thermocouple",
                                                  "H": P + "f220b_heat_core", "S": P + "t301a_alloy_plate"}, 1),
    "b1i_energy_router": (["T T", "SCS", "T T"], {"T": P + "pa1x_transistor", "S": P + "t301a_steel_ingot",
                                                  "C": P + "a2f_chip"}, 1),
    "b1i_industrial_gateway": ([" F ", "CEC", "SSS"], {"F": P + "b1i_fiber_patch", "C": P + "a2f_chip",
                                                       "E": P + "b1i_edge_node", "S": P + "t301a_steel_ingot"}, 1),
    "b1i_servo_drive": ([" C ", "TCT", " S "], {"C": M + "copper_ingot", "T": P + "pa1x_transistor",
                                                 "S": P + "t301a_steel_ingot"}, 2),
    "b1i_linear_rail": (["SSS", " C ", "SSS"], {"S": P + "t301a_steel_ingot", "C": M + "copper_ingot"}, 2),
    "b1i_vision_camera": ([" Q ", "GTL", " S "], {"Q": M + "quartz", "G": M + "gold_ingot",
                                                  "T": P + "pa1x_transistor", "L": M + "redstone_lamp",
                                                  "S": P + "t301a_steel_ingot"}, 1),
    "b1i_agv_battery": (["RRR", "CGC", "RRR"], {"R": M + "redstone", "C": M + "copper_ingot",
                                                 "G": M + "gold_ingot"}, 1),
    "b1i_oht_trolley": (["SHS", "RCR", " S "], {"S": P + "t301a_steel_ingot", "H": P + "b1i_harmonic_reducer",
                                                  "R": P + "b1i_linear_rail", "C": M + "copper_ingot"}, 1),
    "b1i_edge_node": ([" C ", "CTC", " S "], {"C": M + "copper_ingot", "T": P + "pa1x_transistor",
                                               "S": P + "a5d_superconductor"}, 1),
    "b1i_fiber_patch": ([" G ", "Q G", "G  "], {"G": M + "glass", "Q": M + "quartz"}, 4),
    "b1i_harmonic_reducer": (["SSS", "SGS", "SSS"], {"S": P + "t301a_steel_ingot", "G": M + "gold_ingot"}, 2),
}

LANGS = {
    "zh_cn": ["MES 制造执行主控台", "OHT 天车吊具", "AGV 自动导引车充电桩", "六轴伺服机械臂",
              "CNC 数控机床", "机器视觉质检工位", "自动化立体仓库", "超算集群调度器",
              "液冷 CDU 分配单元", "余热回收发电模块", "全厂能源路由器", "工业订单网关",
              "伺服驱动器", "精密线性导轨", "工业视觉相机", "AGV 磷酸铁锂电池包",
              "OHT 悬挂吊具", "边缘计算节点", "光纤跳线", "谐波减速器"],
    "en_us": ["MES Execution Console", "OHT Overhead Hoist", "AGV Charging Dock", "6-Axis Servo Robotic Arm",
              "CNC Machining Center", "Machine Vision QC Bench", "AS/RS Automated Rack", "HPC Cluster Scheduler",
              "Liquid Cooling CDU", "Waste Heat Recovery Generator", "Plant Energy Router", "Industrial Order Gateway",
              "Servo Drive", "Precision Linear Rail", "Industrial Vision Camera", "AGV LiFePO4 Battery Pack",
              "OHT Suspension Trolley", "Edge Compute Node", "Fiber Optic Patch Cord", "Harmonic Drive Reducer"],
    "ja_jp": ["MES 製造実行コンソール", "OHT 天井搬送ホイスト", "AGV 充電ドック", "6軸サーボロボットアーム",
              "CNC 工作機械", "機械視覚検査台", "自動立体倉庫", "HPC クラスタスケジューラ",
              "液冷 CDU 分配ユニット", "排熱回収発電モジュール", "工場能源ルータ", "工業受注ゲートウェイ",
              "サーボドライバ", "精密リニアガイド", "工業用ビジョンカメラ", "AGV リン酸鉄リチウム電池",
              "OHT 吊りトロリ", "エッジ計算ノード", "光ファイバパッチコード", "ハーモニックドライブ減速機"],
    "ko_kr": ["MES 제조 실행 콘솔", "OHT 천장 호이스트", "AGV 충전 도크", "6축 서보 로봇 암",
              "CNC 공작 기계", "머신 비전 검사대", "자동 입체 창고", "HPC 클러스터 스케줄러",
              "액랭 CDU 분배 장치", "폐열 회수 발전 모듈", "공장 에너지 라우터", "산업 주문 게이트웨이",
              "서보 드라이브", "정밀 리니어 레일", "산업용 비전 카메라", "AGV 인산철 리튬 배터리",
              "OHT 현수 트롤리", "엣지 컴퓨팅 노드", "광섬유 패치 코드", "하모닉 드라이브 감속기"],
    "fr_fr": ["Console d'exécution MES", "Pont roulant OHT", "Station de charge AGV", "Bras robotisé servo 6 axes",
              "Centre d'usinage CNC", "Banc de contrôle vision", "Entrepôt automatique AS/RS",
              "Ordonnanceur de cluster HPC", "Unité de distribution CDU", "Générateur de récupération de chaleur",
              "Routeur d'énergie d'usine", "Passerelle de commandes industrielles",
              "Variateur servo", "Guide linéaire de précision", "Caméra de vision industrielle",
              "Batterie LiFePO4 AGV", "Chariot suspendu OHT", "Nœud de calcul périphérique", "Câble à fibre optique",
              "Réducteur harmonique"],
    "de_de": ["MES-Ausführungskonsole", "OHT-Deckenkran", "AGV-Ladestation", "6-Achsen-Servoroboterarm",
              "CNC-Bearbeitungszentrum", "Maschinelles Sichtprüfungsgerät", "Automatisiertes Hochregallager",
              "HPC-Cluster-Scheduler", "Flüssigkeitskühlungs-CDU", "Abwärmerückgewinnungsgenerator",
              "Werksenergie-Router", "Industrie-Auftragsgateway",
              "Servoantrieb", "Präzisionslinearführung", "Industrielle Kamera", "AGV-LiFePO4-Akku",
              "OHT-Hängetrolley", "Edge-Computing-Knoten", "Lichtwellenleiter-Patchkabel", "Harmonic-Drive-Getriebe"],
    "ru_ru": ["Консоль MES", "Подвесной кран OHT", "Зарядная станция AGV", "6-осевой серворобот",
              "Обрабатывающий центр CNC", "Стенд машинного зрения", "Автоматический склад AS/RS",
              "Планировщик HPC-кластера", "Жидкостный блок CDU", "Генератор рекуперации тепла",
              "Маршрутизатор энергии завода", "Промышленный шлюз заказов",
              "Сервопривод", "Прецизионная линейная направляющая", "Промышленная камера",
              "Литий-железо-фосфатная батарея AGV", "Подвесная тележка OHT", "Пограничный вычислительный узел",
              "Оптоволоконный патч-корд", "Гармонический редуктор"],
    "es_es": ["Consola de ejecución MES", "Polipasto aéreo OHT", "Estación de carga AGV", "Brazo robótico servo de 6 ejes",
              "Centro de mecanizado CNC", "Banco de inspección por visión", "Almacén automático AS/RS",
              "Planificador de clúster HPC", "Unidad de distribución de refrigeración CDU",
              "Generador de recuperación de calor residual", "Enrutador de energía de planta",
              "Pasarela de pedidos industriales", "Variador servo", "Guía lineal de precisión",
              "Cámara industrial de visión", "Batería LiFePO4 para AGV", "Carro suspendido OHT",
              "Nodo de computación perimetral", "Cable de parcheo de fibra óptica", "Reductor armónico"],
}


def draw_block(kind):
    im = Image.new("RGBA", (16, 16), (30, 36, 48, 255))
    d = ImageDraw.Draw(im)
    if kind == 0:  # MES 主控台
        d.rectangle([1, 2, 14, 13], fill=(25, 85, 90, 255), outline=(110, 240, 225, 255))
        for y in (4, 7, 10):
            d.rectangle([3, y, 8, y + 1], fill=(120, 245, 215, 255))
        d.rectangle([10, 4, 13, 11], fill=(55, 70, 85, 255), outline=(240, 205, 95, 255))
    elif kind == 1:  # OHT 天车
        d.rectangle([0, 2, 15, 4], fill=(130, 135, 145, 255))
        d.rectangle([5, 4, 10, 7], fill=(225, 195, 75, 255), outline=(255, 235, 145, 255))
        d.line([7, 7, 7, 12], fill=(215, 220, 230, 255), width=2)
        d.rectangle([4, 12, 11, 14], fill=(95, 180, 235, 255), outline=(235, 245, 255, 255))
    elif kind == 2:  # AGV 充电桩
        d.rectangle([2, 2, 13, 13], fill=(95, 65, 40, 255), outline=(245, 175, 95, 255))
        d.rectangle([5, 4, 10, 10], fill=(60, 185, 125, 255), outline=(200, 255, 215, 255))
        d.polygon([(8, 5), (6, 8), (8, 8), (7, 10), (10, 7), (8, 7)], fill=(255, 240, 120, 255))
    elif kind == 3:  # 六轴机械臂
        d.rectangle([3, 11, 12, 14], fill=(110, 85, 45, 255), outline=(240, 205, 95, 255))
        d.line([7, 11, 6, 6], fill=(240, 195, 85, 255), width=3)
        d.line([6, 6, 11, 4], fill=(240, 195, 85, 255), width=3)
        d.ellipse([5, 5, 8, 8], fill=(95, 215, 245, 255))
        d.rectangle([10, 3, 13, 6], fill=(160, 170, 185, 255))
    elif kind == 4:  # CNC
        d.rectangle([1, 2, 14, 13], fill=(45, 72, 105, 255), outline=(140, 210, 250, 255))
        d.rectangle([3, 4, 12, 10], fill=(25, 35, 50, 255), outline=(200, 225, 245, 255))
        d.line([8, 2, 8, 8], fill=(240, 205, 95, 255), width=2)
        d.ellipse([6, 7, 10, 11], fill=(180, 195, 210, 255))
    elif kind == 5:  # 视觉质检
        d.rectangle([2, 2, 13, 13], fill=(45, 95, 60, 255), outline=(150, 245, 170, 255))
        d.ellipse([4, 4, 11, 11], fill=(35, 45, 60, 255), outline=(120, 225, 255, 255))
        d.ellipse([6, 6, 9, 9], fill=(110, 235, 250, 255))
        d.line([11, 2, 13, 4], fill=(120, 245, 155, 255), width=2)
    elif kind == 6:  # AS/RS
        for x in (1, 5, 9, 13):
            d.line([x, 1, x, 14], fill=(130, 155, 185, 255), width=2)
        for y in (3, 7, 11):
            d.line([1, y, 14, y], fill=(130, 155, 185, 255), width=2)
        d.rectangle([5, 7, 9, 11], fill=(95, 195, 245, 255), outline=(235, 245, 255, 255))
    elif kind == 7:  # 集群调度器
        d.rectangle([2, 1, 13, 14], fill=(55, 42, 90, 255), outline=(190, 150, 250, 255))
        for y in (3, 6, 9, 12):
            d.rectangle([4, y, 11, y + 1], fill=(145, 120, 235, 255))
        d.ellipse([11, 2, 13, 4], fill=(120, 245, 170, 255))
    elif kind == 8:  # CDU
        d.rectangle([2, 3, 13, 12], fill=(35, 95, 115, 255), outline=(120, 235, 245, 255))
        d.line([3, 7, 12, 7], fill=(100, 225, 250, 255), width=2)
        for x in (4, 8, 12):
            d.line([x, 3, x, 7], fill=(100, 225, 250, 255), width=2)
            d.line([x, 7, x, 12], fill=(100, 225, 250, 255), width=2)
    elif kind == 9:  # 余热回收
        d.rectangle([2, 2, 13, 13], fill=(110, 45, 35, 255), outline=(250, 145, 95, 255))
        d.ellipse([5, 5, 10, 10], fill=(245, 155, 55, 255), outline=(255, 225, 130, 255))
        d.polygon([(8, 1), (10, 5), (6, 5)], fill=(245, 225, 110, 255))
    elif kind == 10:  # 能源路由器
        d.rectangle([2, 2, 13, 13], fill=(85, 90, 100, 255), outline=(210, 220, 230, 255))
        for x in (5, 8, 11):
            d.line([x, 3, x, 7], fill=(245, 205, 95, 255), width=2)
            d.line([x, 9, x, 13], fill=(110, 225, 245, 255), width=2)
        d.rectangle([4, 7, 12, 9], fill=(45, 55, 70, 255))
    else:  # 工业网关
        d.rectangle([2, 2, 13, 13], fill=(35, 75, 55, 255), outline=(130, 235, 165, 255))
        d.rectangle([4, 4, 11, 9], fill=(110, 215, 245, 255))
        d.line([5, 8, 7, 5], fill=(245, 235, 130, 255))
        d.line([7, 5, 10, 7], fill=(245, 235, 130, 255))
        d.rectangle([4, 11, 11, 12], fill=(140, 230, 160, 255))
    return im


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == 20:  # 伺服驱动器
        d.rectangle([2, 4, 13, 12], fill=(55, 65, 80, 255), outline=(240, 195, 95, 255))
        d.rectangle([4, 6, 9, 10], fill=(95, 215, 245, 255))
        d.rectangle([11, 6, 12, 10], fill=(120, 245, 165, 255))
    elif kind == 21:  # 线性导轨
        d.rectangle([1, 6, 14, 10], fill=(175, 185, 200, 255), outline=(240, 245, 255, 255))
        for x in (3, 7, 11):
            d.rectangle([x, 4, x + 2, 6], fill=(120, 135, 155, 255))
    elif kind == 22:  # 工业相机
        d.rectangle([3, 4, 12, 12], fill=(60, 68, 80, 255), outline=(180, 195, 210, 255))
        d.ellipse([5, 6, 10, 11], fill=(90, 205, 245, 255), outline=(240, 250, 255, 255))
        d.ellipse([7, 8, 8, 9], fill=(35, 45, 65, 255))
    elif kind == 23:  # 电池包
        d.rounded_rectangle([3, 3, 12, 13], radius=2, fill=(50, 135, 90, 255), outline=(170, 245, 190, 255))
        d.rectangle([6, 1, 9, 3], fill=(215, 220, 225, 255))
        d.rectangle([5, 6, 10, 10], fill=(245, 220, 95, 255))
    elif kind == 24:  # OHT 吊具
        d.rectangle([2, 2, 13, 4], fill=(150, 155, 170, 255))
        d.line([8, 4, 8, 9], fill=(210, 215, 225, 255), width=2)
        d.rectangle([4, 9, 12, 13], fill=(225, 190, 75, 255), outline=(250, 230, 145, 255))
    elif kind == 25:  # 边缘计算节点
        d.rectangle([2, 3, 13, 12], fill=(45, 50, 70, 255), outline=(175, 140, 240, 255))
        for y in (5, 8):
            d.line([4, y, 11, y], fill=(115, 225, 245, 255), width=2)
        d.ellipse([11, 10, 13, 12], fill=(120, 245, 165, 255))
    elif kind == 26:  # 光纤跳线
        d.arc([2, 3, 12, 13], 180, 360, fill=(105, 225, 250, 255), width=2)
        d.arc([4, 6, 14, 14], 0, 180, fill=(235, 195, 95, 255), width=2)
        d.rectangle([1, 7, 3, 10], fill=(220, 225, 235, 255))
        d.rectangle([13, 9, 15, 12], fill=(220, 225, 235, 255))
    else:  # 谐波减速器
        d.ellipse([2, 2, 13, 13], fill=(145, 150, 165, 255), outline=(235, 240, 245, 255))
        d.ellipse([5, 5, 10, 10], fill=(225, 190, 85, 255), outline=(255, 230, 140, 255))
        d.ellipse([7, 7, 8, 8], fill=(55, 65, 80, 255))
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
