#!/usr/bin/env python3
"""补齐 Prerelease 4 中文/英文语言项，并把 Pr4Items 改为审计可识别的显式注册。"""
import json
import pathlib
import re

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
ASSETS = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
JAVA = ROOT / "fabric-1.20.1/src/main/java/com/owner/techdemo/pr4media"

BLOCKS_ZH = [
    "数码相机", "摄影棚", "暗房冲洗台", "相框", "相册", "照片墙", "幻灯机", "数码印相机",
    "相片扫描仪", "相片标注台", "光学实验台", "镜片研磨机", "照度计", "展厅屏",
    "光盘刻录机", "光盘读取器", "光盘复制机", "光盘库", "光盘贴标机", "光盘修复机",
    "激光拾取头", "光盘阵列柜", "数据校验台", "归档服务器",
    "电子公式计算器", "公式键盘", "公式显示屏", "单位换算台", "工程常数铭牌", "公式打印机",
    "铝土矿", "锂辉石矿", "钨锰铁矿", "钛铁矿", "铬铁矿", "镍黄铁矿", "闪锌矿",
    "磷块岩", "钾盐矿", "岩盐矿", "石英矿", "软锰矿", "稀土矿", "石墨矿",
    "绿石电容", "绿石蓄电池", "绿石发电机", "绿石涡轮", "绿石放大器", "绿石滤波器",
    "绿石振荡器", "绿石时钟分频器", "绿石算术逻辑单元", "绿石存储器", "绿石总线",
    "绿石导管", "绿石透镜", "绿石棱镜", "绿石晶体", "绿石电感", "绿石变压器", "绿石中继站",
    "运行状态监测仪", "状态信标",
]
BLOCKS_EN = [
    "Digital Camera", "Photo Studio", "Darkroom Developer", "Photo Frame", "Photo Album", "Photo Wall",
    "Slide Projector", "Digital Photo Printer", "Photo Scanner", "Photo Labeler", "Optical Bench",
    "Lens Grinder", "Light Meter", "Gallery Display",
    "Optical Disc Burner", "Optical Disc Reader", "Disc Duplicator", "Disc Archive", "Disc Labeler",
    "Disc Resurfacer", "Laser Pickup Head", "Optical Drive Rack", "Data Verifier", "Archive Server",
    "Electronic Formula Calculator", "Formula Keypad", "Formula Display", "Unit Converter",
    "Engineering Constant Table", "Formula Printer",
    "Bauxite Ore", "Lithium Ore", "Tungsten Ore", "Titanium Ore", "Chromium Ore", "Nickel Ore",
    "Zinc Ore", "Phosphorite Ore", "Potash Ore", "Rock Salt Ore", "Quartz Ore", "Manganese Ore",
    "Rare Earth Ore", "Graphite Ore",
    "Greenstone Capacitor", "Greenstone Battery", "Greenstone Generator", "Greenstone Turbine",
    "Greenstone Amplifier", "Greenstone Filter", "Greenstone Oscillator", "Greenstone Clock Divider",
    "Greenstone ALU", "Greenstone Memory", "Greenstone Bus", "Greenstone Conduit",
    "Greenstone Lens", "Greenstone Prism", "Greenstone Crystal", "Greenstone Inductor",
    "Greenstone Transformer", "Greenstone Relay Station",
    "Runtime State Monitor", "State Beacon",
]
ITEMS_ZH = [
    "相纸", "底片", "相片", "相机镜头", "印相墨水", "显影液", "存储卡", "相册装订夹",
    "空白 CD-R", "空白 DVD-R", "空白 BD-R", "已刻录光盘", "激光二极管", "光盘桶",
    "浮点运算芯片", "公式存储卡",
    "铝土矿原矿", "锂原矿", "钨原矿", "钛原矿", "铬原矿", "镍原矿", "锌原矿", "磷矿原矿",
    "钾盐原矿", "岩盐原矿", "石英原矿", "锰原矿", "稀土原矿", "石墨原矿",
    "绿石晶圆", "绿石线圈", "绿石镜片坯", "绿石核心", "精炼绿石粉", "绿石逻辑模块",
]
ITEMS_EN = [
    "Photo Paper", "Photo Negative", "Developed Photo", "Camera Lens", "Photo Ink", "Developer Fluid",
    "Memory Card", "Album Binder",
    "Blank CD-R", "Blank DVD-R", "Blank BD-R", "Burned Optical Disc", "Laser Diode", "Disc Spindle",
    "Floating-Point Chip", "Formula Card",
    "Raw Bauxite", "Raw Lithium", "Raw Tungsten", "Raw Titanium", "Raw Chromium", "Raw Nickel",
    "Raw Zinc", "Raw Phosphorite", "Raw Potash", "Raw Rock Salt", "Raw Quartz", "Raw Manganese",
    "Raw Rare Earth", "Raw Graphite",
    "Greenstone Wafer", "Greenstone Coil", "Greenstone Lens Blank", "Greenstone Core",
    "Refined Greenstone Dust", "Greenstone Logic Module",
]


def main():
    bsrc = (JAVA / "Pr4Blocks.java").read_text(encoding="utf-8")
    isrc = (JAVA / "Pr4Items.java").read_text(encoding="utf-8")
    bids = re.findall(r'reg\("(pr4_[^"]+)"', bsrc)
    iids = re.findall(r'"(pr4_[a-z0-9_]+)"', isrc)
    assert len(bids) == len(BLOCKS_ZH) == len(BLOCKS_EN) == 64, len(bids)
    assert len(iids) == len(ITEMS_ZH) == len(ITEMS_EN) == 36, len(iids)

    for lang, bnames, inames in (("zh_cn", BLOCKS_ZH, ITEMS_ZH), ("en_us", BLOCKS_EN, ITEMS_EN)):
        p = ASSETS / "lang" / (lang + ".json")
        d = json.loads(p.read_text(encoding="utf-8"))
        for bid, name in zip(bids, bnames):
            d["block.starcoretech." + bid] = name
            d["item.starcoretech." + bid] = name
        for iid, name in zip(iids, inames):
            d["item.starcoretech." + iid] = name
        p.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print("lang", lang, "+", len(bids) + len(iids))

    # Pr4Items：显式 reg("id", FIELD) 满足 audit_duplicate_ids.py
    pairs = re.findall(r'public static final Item (\w+) = new Item', isrc)
    assert len(pairs) == 36, len(pairs)
    start = isrc.index("    public static void register() {")
    end = isrc.index("    private Pr4Items() {}")
    new = "    public static void register() {\n"
    new += "".join(f'        reg("{iid}", {field});\n' for iid, field in zip(iids, pairs))
    new += "    }\n\n    private static void reg(String id, Item item) {\n"
    new += "        Registry.register(Registries.ITEM, TechDemo.id(id), item);\n    }\n\n"
    isrc = isrc[:start] + new + isrc[end:]
    (JAVA / "Pr4Items.java").write_text(isrc, encoding="utf-8")
    print("Pr4Items explicit registrations:", len(pairs))


if __name__ == "__main__":
    main()
