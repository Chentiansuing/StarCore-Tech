#!/usr/bin/env python3
"""Resources for 1.3 Beta 2: 12 blocks + 8 items + 20 recipes + 8 langs."""
import json
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "fabric-1.20.1/src/main/resources")
AST = os.path.join(RES, "assets/starcoretech")
DATA = os.path.join(RES, "data/starcoretech/recipes")

BLOCKS = [
    ("b2t_twin_server", "数字孪生主控服务器", "Digital Twin Server", 0),
    ("b2t_vibration_sensor", "三轴振动监测仪", "3-Axis Vibration Sensor", 1),
    ("b2t_thermal_camera", "红外热像仪", "Infrared Thermal Camera", 2),
    ("b2t_fft_analyzer", "轴承频谱分析仪", "Bearing Spectrum Analyzer", 3),
    ("b2t_ultrasonic_probe", "超声探伤仪", "Ultrasonic Flaw Probe", 4),
    ("b2t_oil_analyzer", "油液铁谱分析仪", "Oil Ferrography Analyzer", 5),
    ("b2t_pid_controller", "PID 闭环控制器", "PID Loop Controller", 6),
    ("b2t_predictive_scheduler", "预测性维护调度器", "Predictive Maintenance Scheduler", 7),
    ("b2t_spares_crane", "备件立体库", "Spare Parts AS/RS Crane", 8),
    ("b2t_batch_tracer", "批次追溯终端", "Batch Genealogy Terminal", 9),
    ("b2t_spc_station", "六西格玛 SPC 工位", "Six Sigma SPC Station", 10),
    ("b2t_opcua_gateway", "OPC UA 实时网关", "OPC UA Real-Time Gateway", 11),
]

ITEMS = [
    ("b2t_mems_accel", "MEMS 三轴加速度计", "MEMS 3-Axis Accelerometer", 20),
    ("b2t_ir_thermopile", "红外热电堆传感器", "Infrared Thermopile Sensor", 21),
    ("b2t_piezo_transducer", "压电超声换能器", "Piezoelectric Ultrasonic Transducer", 22),
    ("b2t_adc_module", "24 位 Δ-Σ ADC 模块", "24-bit Delta-Sigma ADC Module", 23),
    ("b2t_rubidium_clock", "铷原子钟授时模块", "Rubidium Clock Timing Module", 24),
    ("b2t_proportional_valve", "精密比例伺服阀", "Precision Proportional Servo Valve", 25),
    ("b2t_rfid_reader", "工业 RFID 读写头", "Industrial RFID Reader Head", 26),
    ("b2t_industrial_ssd", "工业级固态存储阵列", "Industrial SSD Array", 27),
]

P = "starcoretech:"
M = "minecraft:"

RECIPES = {
    "b2t_twin_server": (["GAG", "TCT", "SSS"], {"G": M + "gold_ingot", "A": P + "b2t_adc_module",
                                                "T": P + "b1i_edge_node", "C": P + "a6s_logic_chip",
                                                "S": P + "t301a_alloy_plate"}, 1),
    "b2t_vibration_sensor": ([" M ", "CAC", "SSS"], {"M": P + "b2t_mems_accel", "C": M + "copper_ingot",
                                                     "A": P + "b2t_adc_module", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_thermal_camera": ([" I ", "CGC", "SSS"], {"I": P + "b2t_ir_thermopile", "C": M + "copper_ingot",
                                                   "G": M + "gold_ingot", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_fft_analyzer": (["AAA", "ECT", "SSS"], {"A": P + "b2t_adc_module", "E": P + "b1i_edge_node",
                                                 "C": P + "a2f_chip", "T": P + "pa1x_transistor",
                                                 "S": P + "t301a_steel_ingot"}, 1),
    "b2t_ultrasonic_probe": ([" P ", "GCG", "SSS"], {"P": P + "b2t_piezo_transducer", "G": M + "glass",
                                                     "C": M + "copper_ingot", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_oil_analyzer": ([" Q ", "CFC", "SSS"], {"Q": M + "quartz", "C": M + "copper_ingot",
                                                 "F": P + "f220b_seal", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_pid_controller": ([" V ", "CTC", "SSS"], {"V": P + "b2t_proportional_valve", "C": P + "a2f_chip",
                                                   "T": P + "pa1x_transistor", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_predictive_scheduler": (["R R", "ECE", "SSS"], {"R": P + "b2t_rubidium_clock", "E": P + "b1i_edge_node",
                                                         "C": P + "a6s_logic_chip", "S": P + "t301a_alloy_plate"}, 1),
    "b2t_spares_crane": (["S S", "VAV", "SSS"], {"S": P + "t301a_steel_ingot", "V": P + "b2t_proportional_valve",
                                                 "A": P + "b2t_adc_module"}, 1),
    "b2t_batch_tracer": ([" R ", "FEF", "SSS"], {"R": P + "b2t_rfid_reader", "F": P + "b1i_fiber_patch",
                                                 "E": P + "b1i_edge_node", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_spc_station": ([" V ", "CQC", "SSS"], {"V": P + "b1i_vision_camera", "C": P + "a2f_chip",
                                                "Q": M + "quartz", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_opcua_gateway": ([" F ", "DCD", "SSS"], {"F": P + "b1i_fiber_patch", "D": P + "b2t_industrial_ssd",
                                                  "C": P + "a6s_logic_chip", "S": P + "t301a_alloy_plate"}, 1),
    "b2t_mems_accel": ([" Q ", "TCT", " S "], {"Q": M + "quartz", "T": P + "pa1x_transistor",
                                               "C": M + "copper_ingot", "S": P + "t301a_steel_ingot"}, 2),
    "b2t_ir_thermopile": ([" G ", "TCT", " S "], {"G": M + "gold_ingot", "T": P + "pa1x_transistor",
                                                  "C": P + "t301a_thermocouple", "S": P + "t301a_steel_ingot"}, 2),
    "b2t_piezo_transducer": ([" Q ", "CQC", " S "], {"Q": M + "quartz", "C": M + "copper_ingot",
                                                     "S": P + "t301a_steel_ingot"}, 2),
    "b2t_adc_module": ([" C ", "TCT", " S "], {"C": M + "copper_ingot", "T": P + "pa1x_transistor",
                                               "S": P + "a5d_superconductor"}, 2),
    "b2t_rubidium_clock": ([" G ", "QRQ", "SSS"], {"G": M + "gold_ingot", "Q": M + "quartz",
                                                   "R": P + "b2t_rfid_reader", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_proportional_valve": ([" C ", "SFS", " C "], {"C": M + "copper_ingot", "S": P + "t301a_steel_ingot",
                                                       "F": P + "f220b_seal"}, 2),
    "b2t_rfid_reader": ([" C ", "TAT", " S "], {"C": M + "copper_ingot", "T": P + "pa1x_transistor",
                                                "A": P + "b2t_adc_module", "S": P + "t301a_steel_ingot"}, 1),
    "b2t_industrial_ssd": (["SSS", "CFC", "SSS"], {"S": P + "a6s_logic_chip", "C": M + "copper_ingot",
                                                   "F": P + "b1i_fiber_patch"}, 1),
}

LANGS = {
    "zh_cn": ["数字孪生主控服务器", "三轴振动监测仪", "红外热像仪", "轴承频谱分析仪",
              "超声探伤仪", "油液铁谱分析仪", "PID 闭环控制器", "预测性维护调度器",
              "备件立体库", "批次追溯终端", "六西格玛 SPC 工位", "OPC UA 实时网关",
              "MEMS 三轴加速度计", "红外热电堆传感器", "压电超声换能器", "24 位 Δ-Σ ADC 模块",
              "铷原子钟授时模块", "精密比例伺服阀", "工业 RFID 读写头", "工业级固态存储阵列"],
    "en_us": ["Digital Twin Server", "3-Axis Vibration Sensor", "Infrared Thermal Camera", "Bearing Spectrum Analyzer",
              "Ultrasonic Flaw Probe", "Oil Ferrography Analyzer", "PID Loop Controller", "Predictive Maintenance Scheduler",
              "Spare Parts AS/RS Crane", "Batch Genealogy Terminal", "Six Sigma SPC Station", "OPC UA Real-Time Gateway",
              "MEMS 3-Axis Accelerometer", "Infrared Thermopile Sensor", "Piezoelectric Ultrasonic Transducer",
              "24-bit Delta-Sigma ADC Module", "Rubidium Clock Timing Module", "Precision Proportional Servo Valve",
              "Industrial RFID Reader Head", "Industrial SSD Array"],
    "ja_jp": ["デジタルツイン主控サーバ", "3軸振動センサ", "赤外線熱像カメラ", "軸受スペクトルアナライザ",
              "超音波探傷プローブ", "油液鉄譜アナライザ", "PID ループコントローラ", "予測保全スケジューラ",
              "予備品立体的倉庫", "ロット追跡端末", "シックスシグマ SPC ステーション", "OPC UA リアルタイムゲートウェイ",
              "MEMS 3軸加速度計", "赤外線熱電堆センサ", "圧電超音波トランスデューサ", "24-bit Δ-Σ ADC モジュール",
              "ルビジウム原子時計モジュール", "精密比例サーボバルブ", "工業用 RFID リーダ", "工業用 SSD アレイ"],
    "ko_kr": ["디지털 트윈 마스터 서버", "3축 진동 센서", "적외선 열화상 카메라", "베어링 스펙트럼 분석기",
              "초음파 탐상 프로브", "유철분석기", "PID 루프 컨트롤러", "예지 보전 스케줄러",
              "예비 부품 입체 창고", "배추적 단말기", "식스시그마 SPC 스테이션", "OPC UA 실시간 게이트웨이",
              "MEMS 3축 가속도계", "적외선 열전대 센서", "압전 초음파 변환기", "24비트 델타-시그마 ADC 모듈",
              "루비듐 원자시계 모듈", "정밀 비례 서보 밸브", "산업용 RFID 리더", "산업용 SSD 어레이"],
    "fr_fr": ["Serveur maître de jumeau numérique", "Capteur de vibration 3 axes", "Caméra thermique infrarouge",
              "Analyseur de spectre de roulement", "Sonde de contrôle ultrasonore", "Analyseur ferrographique d'huile",
              "Contrôleur de boucle PID", "Ordonnanceur de maintenance prédictive", "Entrepôt automatique de pièces",
              "Terminal de traçabilité de lots", "Poste SPC Six Sigma", "Passerelle temps réel OPC UA",
              "Accéléromètre MEMS 3 axes", "Thermopile infrarouge", "Transducteur ultrasonore piézoélectrique",
              "Module ADC Delta-Sigma 24 bits", "Module d'horloge au rubidium", "Vanne servo proportionnelle",
              "Tête de lecture RFID industrielle", "Baie SSD industrielle"],
    "de_de": ["Digitaler-Zwilling-Hauptserver", "3-Achsen-Schwingungssensor", "Infrarot-Thermalkamera",
              "Lager-Spektrumanalysator", "Ultraschall-Prüfsonde", "Öl-Ferrographie-Analysator",
              "PID-Regler", "Prädiktiver Wartungsplaner", "Ersatzteil-Hochregallager",
              "Chargen-Rückverfolgungsterminal", "Six-Sigma-SPC-Station", "OPC-UA-Echtzeit-Gateway",
              "MEMS-3-Achsen-Beschleunigungssensor", "Infrarot-Thermopile", "Piezoelektrischer Ultraschallwandler",
              "24-Bit-Delta-Sigma-ADC-Modul", "Rubidium-Uhr-Zeitmodul", "Proportional-Servoventil",
              "Industrieller RFID-Lesekopf", "Industrielles SSD-Array"],
    "ru_ru": ["Главный сервер цифрового двойника", "Трёхосевой вибродатчик", "Инфракрасная тепловизорная камера",
              "Анализатор спектра подшипников", "Ультразвуковой дефектоскоп", "Анализатор феррографии масла",
              "ПИД-регулятор", "Планировщик предиктивного обслуживания", "Склад запасных частей",
              "Терминал прослеживания партий", "Станция SPC Six Sigma", "Шлюз реального времени OPC UA",
              "МEMS трёхосевой акселерометр", "Инфракрасная термопара", "Пьезоэлектрический преобразователь",
              "24-битный дельта-сигма АЦП", "Рубидиевый часовой модуль", "Пропорциональный сервоклапан",
              "Промышленная RFID-головка", "Промышленный SSD-массив"],
    "es_es": ["Servidor maestro de gemelo digital", "Sensor de vibración de 3 ejes", "Cámara termográfica infrarroja",
              "Analizador de espectro de rodamientos", "Sonda de ensayos ultrasónicos", "Analizador ferrográfico de aceite",
              "Controlador de lazo PID", "Planificador de mantenimiento predictivo", "Almacén de repuestos",
              "Terminal de trazabilidad de lotes", "Estación SPC Seis Sigma", "Pasarela en tiempo real OPC UA",
              "Acelerómetro MEMS de 3 ejes", "Termopila infrarroja", "Transductor ultrasónico piezoeléctrico",
              "Módulo ADC Delta-Sigma de 24 bits", "Módulo de reloj de rubidio", "Válvula servo proporcional",
              "Cabezal lector RFID industrial", "Matriz SSD industrial"],
}


def draw_block(kind):
    im = Image.new("RGBA", (16, 16), (28, 34, 46, 255))
    d = ImageDraw.Draw(im)
    if kind == 0:  # 数字孪生主控
        d.rectangle([1, 2, 14, 13], fill=(30, 85, 105, 255), outline=(120, 235, 250, 255))
        for x in (3, 7, 11):
            d.line([x, 4, x, 11], fill=(130, 240, 250, 255), width=2)
        d.line([3, 9, 7, 5], fill=(245, 220, 110, 255))
        d.line([7, 5, 12, 8], fill=(245, 220, 110, 255))
    elif kind == 1:  # 振动传感器
        d.rectangle([3, 2, 12, 13], fill=(105, 65, 35, 255), outline=(245, 170, 95, 255))
        d.line([5, 9, 7, 5], fill=(120, 240, 250, 255), width=2)
        d.line([7, 5, 9, 11], fill=(120, 240, 250, 255), width=2)
        d.line([9, 11, 11, 7], fill=(120, 240, 250, 255), width=2)
    elif kind == 2:  # 红外热像仪
        d.rectangle([2, 3, 13, 12], fill=(90, 35, 35, 255), outline=(250, 120, 95, 255))
        d.ellipse([5, 5, 11, 11], fill=(245, 145, 60, 255), outline=(255, 225, 130, 255))
        d.ellipse([7, 7, 9, 9], fill=(255, 245, 190, 255))
        d.rectangle([11, 4, 14, 6], fill=(245, 205, 95, 255))
    elif kind == 3:  # 频谱分析仪
        d.rectangle([1, 2, 14, 13], fill=(55, 40, 85, 255), outline=(185, 145, 245, 255))
        for x, h in zip((3, 5, 7, 9, 11), (5, 9, 4, 8, 3)):
            d.line([x, 11, x, 11 - h], fill=(130, 240, 250, 255), width=2)
        d.line([2, 11, 13, 11], fill=(245, 220, 110, 255))
    elif kind == 4:  # 超声探伤
        d.rectangle([2, 3, 13, 12], fill=(35, 70, 105, 255), outline=(130, 210, 250, 255))
        d.arc([3, 4, 8, 11], 270, 90, fill=(120, 235, 250, 255), width=2)
        d.arc([5, 5, 10, 10], 270, 90, fill=(120, 235, 250, 255), width=2)
        d.rectangle([10, 6, 13, 9], fill=(245, 205, 95, 255))
    elif kind == 5:  # 油液铁谱
        d.rectangle([2, 2, 13, 13], fill=(75, 55, 35, 255), outline=(195, 155, 95, 255))
        d.rectangle([4, 4, 11, 10], fill=(190, 150, 70, 255), outline=(240, 210, 140, 255))
        for x, y in ((5, 6), (8, 8), (10, 5)):
            d.rectangle([x, y, x + 1, y + 1], fill=(60, 55, 55, 255))
    elif kind == 6:  # PID 控制器
        d.rectangle([2, 2, 13, 13], fill=(95, 75, 35, 255), outline=(245, 210, 100, 255))
        d.line([4, 10, 7, 5], fill=(120, 245, 165, 255), width=2)
        d.line([7, 5, 12, 8], fill=(120, 245, 165, 255), width=2)
        d.line([4, 8, 12, 8], fill=(245, 130, 110, 255))
    elif kind == 7:  # 预测性维护调度器
        d.rectangle([2, 1, 13, 14], fill=(35, 85, 55, 255), outline=(130, 240, 165, 255))
        for y in (3, 6, 9, 12):
            d.rectangle([4, y, 11, y + 1], fill=(105, 225, 150, 255))
        d.ellipse([11, 2, 13, 4], fill=(245, 220, 110, 255))
    elif kind == 8:  # 备件立体库
        for x in (1, 5, 9, 13):
            d.line([x, 1, x, 14], fill=(120, 150, 200, 255), width=2)
        for y in (3, 7, 11):
            d.line([1, y, 14, y], fill=(120, 150, 200, 255), width=2)
        d.rectangle([5, 7, 9, 11], fill=(245, 205, 95, 255), outline=(255, 235, 150, 255))
    elif kind == 9:  # 批次追溯
        d.rectangle([2, 2, 13, 13], fill=(70, 78, 88, 255), outline=(200, 215, 230, 255))
        for y, widths in ((4, (3, 6, 5)), (7, (2, 4, 8)), (10, (6, 3, 4))):
            x = 3
            for w in widths:
                d.line([x, y, x + w, y], fill=(245, 245, 245, 255) if w % 2 else (45, 50, 60, 255), width=2)
                x += w + 1
    elif kind == 10:  # SPC 工位
        d.rectangle([1, 2, 14, 13], fill=(50, 95, 55, 255), outline=(155, 245, 165, 255))
        d.line([2, 5, 13, 5], fill=(245, 110, 110, 255))
        d.line([2, 11, 13, 11], fill=(245, 110, 110, 255))
        d.line([3, 8, 5, 7], fill=(120, 245, 250, 255), width=2)
        d.line([5, 7, 7, 9], fill=(120, 245, 250, 255), width=2)
        d.line([7, 9, 9, 6], fill=(120, 245, 250, 255), width=2)
        d.line([9, 6, 12, 8], fill=(120, 245, 250, 255), width=2)
    else:  # OPC UA 网关
        d.rectangle([2, 2, 13, 13], fill=(25, 80, 85, 255), outline=(120, 235, 220, 255))
        d.ellipse([5, 5, 10, 10], fill=(120, 235, 250, 255))
        d.line([3, 3, 5, 5], fill=(245, 220, 110, 255), width=2)
        d.line([12, 3, 10, 5], fill=(245, 220, 110, 255), width=2)
        d.line([3, 13, 5, 10], fill=(245, 220, 110, 255), width=2)
        d.line([12, 13, 10, 10], fill=(245, 220, 110, 255), width=2)
    return im


def draw_item(kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == 20:  # MEMS 加速度计
        d.rectangle([3, 4, 12, 12], fill=(55, 65, 80, 255), outline=(150, 210, 240, 255))
        d.rectangle([5, 6, 10, 10], fill=(120, 235, 250, 255))
        d.line([7, 2, 7, 5], fill=(245, 210, 100, 255), width=2)
    elif kind == 21:  # 红外热电堆
        d.rectangle([2, 5, 13, 11], fill=(85, 40, 40, 255), outline=(245, 140, 95, 255))
        for x in (4, 7, 10):
            d.rectangle([x, 6, x + 1, 10], fill=(245, 190, 95, 255))
    elif kind == 22:  # 压电换能器
        d.ellipse([3, 3, 12, 12], fill=(165, 175, 190, 255), outline=(235, 245, 255, 255))
        d.ellipse([5, 5, 10, 10], fill=(100, 205, 245, 255))
        d.line([7, 1, 7, 3], fill=(245, 210, 100, 255), width=2)
    elif kind == 23:  # ADC 模块
        d.rectangle([2, 3, 13, 12], fill=(45, 50, 70, 255), outline=(185, 150, 240, 255))
        for x in (4, 7, 10):
            d.line([x, 5, x, 10], fill=(120, 235, 250, 255), width=2)
        d.ellipse([11, 9, 13, 11], fill=(120, 245, 165, 255))
    elif kind == 24:  # 铷钟
        d.rectangle([4, 2, 11, 13], fill=(140, 120, 65, 255), outline=(245, 220, 130, 255))
        d.ellipse([5, 4, 10, 9], fill=(100, 225, 245, 255))
        d.line([6, 11, 9, 11], fill=(255, 245, 190, 255))
    elif kind == 25:  # 比例伺服阀
        d.rectangle([2, 5, 13, 11], fill=(120, 130, 145, 255), outline=(225, 235, 245, 255))
        d.rectangle([5, 3, 10, 13], fill=(210, 175, 85, 255), outline=(250, 230, 150, 255))
        d.ellipse([7, 6, 9, 8], fill=(55, 65, 80, 255))
    elif kind == 26:  # RFID 读写头
        d.rectangle([3, 4, 12, 12], fill=(55, 65, 80, 255), outline=(180, 210, 230, 255))
        d.arc([4, 2, 11, 8], 180, 360, fill=(120, 240, 250, 255), width=2)
        d.arc([5, 4, 10, 8], 180, 360, fill=(245, 220, 110, 255), width=2)
        d.ellipse([7, 9, 9, 11], fill=(120, 245, 165, 255))
    else:  # 工业 SSD
        d.rectangle([2, 3, 13, 12], fill=(45, 55, 65, 255), outline=(160, 210, 235, 255))
        for y in (5, 8, 10):
            d.rectangle([4, y, 11, y + 1], fill=(105, 205, 240, 255))
        d.rectangle([11, 4, 12, 5], fill=(120, 245, 165, 255))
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
