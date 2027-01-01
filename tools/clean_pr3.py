#!/usr/bin/env python3
"""1.3 Prerelease 3 — 删除升级卡、升级站与 40 个无用公司装饰/家具建筑方块。"""
import json
import pathlib
import re

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
JAVA = ROOT / "fabric-1.20.1/src/main/java/com/owner/techdemo"
RES = ROOT / "fabric-1.20.1/src/main/resources/assets/starcoretech"
DATA = ROOT / "fabric-1.20.1/src/main/resources/data/starcoretech"

DELETE_BLOCKS = [
    # 升级站
    "upgrade_station",
    # 公司办公家具/装饰（纯建筑摆设，无工程功能）
    "corp_desk", "corp_chair", "corp_cabinet", "corp_bookshelf", "corp_clock",
    "corp_whiteboard", "corp_printer", "corp_scanner", "corp_shredder", "corp_stapler",
    "corp_lamp", "corp_carpet", "corp_partition", "corp_plant", "corp_water_cooler",
    "corp_nameplate",
    "corp_logo_block", "corp_neon_sign", "corp_floor_tile", "corp_ceiling_light",
    "corp_glass_wall", "corp_marble_column", "corp_reception_desk", "corp_lounge_sofa",
    "corp_coffee_machine", "corp_vending_machine", "corp_billboard", "corp_banner",
    "corp_potted_plant", "corp_fountain", "corp_statue", "corp_roof_beacon",
    "corp_boss_office", "corp_meeting_table", "corp_conference_room",
    "corp_executive_chair", "corp_strategy_map", "corp_security_desk",
    "corp_announcement_system", "corp_performance_board",
]
DELETE_ITEMS = ["speed_upgrade", "energy_upgrade", "range_upgrade"]
ALL = set(DELETE_BLOCKS) | set(DELETE_ITEMS)


def unlink(p: pathlib.Path):
    if p.exists():
        p.unlink()
        return 1
    return 0


def main():
    removed = {"blockstates": 0, "models": 0, "textures": 0, "recipes": 0, "lang": 0}
    for bid in DELETE_BLOCKS:
        removed["blockstates"] += unlink(RES / "blockstates" / (bid + ".json"))
        removed["models"] += unlink(RES / "models/block" / (bid + ".json"))
        removed["models"] += unlink(RES / "models/item" / (bid + ".json"))
        for p in (RES / "textures/block").glob(bid + "*.png"):
            removed["textures"] += unlink(p)
        removed["recipes"] += unlink(DATA / "recipes" / (bid + ".json"))
    for iid in DELETE_ITEMS:
        removed["textures"] += unlink(RES / "textures/item" / (iid + ".png"))
        removed["models"] += unlink(RES / "models/item" / (iid + ".json"))
        removed["recipes"] += unlink(DATA / "recipes" / (iid + ".json"))

    # 清理所有引用被删物品的配方
    prefix = "starcoretech:"
    for rp in (DATA / "recipes").glob("*.json"):
        txt = rp.read_text(encoding="utf-8")
        hits = [i for i in ALL if (prefix + i + '"') in txt]
        if hits:
            rp.unlink()
            removed["recipes"] += 1

    # 清理语言项（8 语言）
    for lp in (RES / "lang").glob("*.json"):
        d = json.loads(lp.read_text(encoding="utf-8"))
        for k in list(d.keys()):
            m = re.match(r"^(?:block|item)\.starcoretech\.(.+)$", k)
            if m and m.group(1) in ALL:
                del d[k]
                removed["lang"] += 1
        lp.write_text(json.dumps(d, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    # Beta3Blocks.CORP_NAMES 移除条目
    p = JAVA / "beta3/Beta3Blocks.java"
    s = p.read_text(encoding="utf-8")
    for bid in DELETE_BLOCKS:
        s = re.sub(r'\s*"' + re.escape(bid) + r'"', '', s)
    p.write_text(s, encoding="utf-8")

    # Beta1Items：移除 3 张升级卡
    p = JAVA / "beta1/Beta1Items.java"
    s = p.read_text(encoding="utf-8")
    s = re.sub(r'^\s*public static final Item (?:SPEED|ENERGY|RANGE)_UPGRADE.*\n', '', s, flags=re.M)
    s = re.sub(r'^\s*Registry\.register\(Registries\.ITEM, TechDemo\.id\("(?:speed|energy|range)_upgrade"\).*\n', '', s, flags=re.M)
    s = s.replace('entries.add(SPEED_UPGRADE); entries.add(ENERGY_UPGRADE); entries.add(RANGE_UPGRADE);', '')
    p.write_text(s, encoding="utf-8")

    # Beta1Blocks：移除 UPGRADE_STATION
    p = JAVA / "beta1/Beta1Blocks.java"
    s = p.read_text(encoding="utf-8")
    s = re.sub(r'^\s*public static final Block UPGRADE_STATION.*\n', '', s, flags=re.M)
    s = s.replace('reg("upgrade_station", UPGRADE_STATION); ', '')
    s = re.sub(r'^\s*public static final class UpgradeStation extends MachineBlock<UpgradeBlockEntity> \{.*?\n    \}\n', '', s, flags=re.S | re.M)
    p.write_text(s, encoding="utf-8")

    # Beta1BlockEntities：移除 UPGRADE_STATION
    p = JAVA / "beta1/Beta1BlockEntities.java"
    s = p.read_text(encoding="utf-8")
    s = re.sub(r'^\s*public static final BlockEntityType<UpgradeBlockEntity> UPGRADE_STATION =.*?\.build\(null\);\n', '', s, flags=re.S | re.M)
    s = re.sub(r'^\s*reg\("upgrade_station", UPGRADE_STATION\);\n', '', s, flags=re.M)
    p.write_text(s, encoding="utf-8")

    # Beta1Events：移除升级卡右击提示
    p = JAVA / "beta1/Beta1Events.java"
    s = p.read_text(encoding="utf-8")
    s = re.sub(r'^\s*if \(stack\.isOf\(Beta1Items\.SPEED_UPGRADE\).*?\n\s*\}\n', '', s, flags=re.S | re.M)
    s = s.replace('        // 升级卡右击提示\n', '')
    p.write_text(s, encoding="utf-8")

    # audit_prerelease.py 孤儿白名单同步移除
    p = ROOT / "tools/audit_prerelease.py"
    s = p.read_text(encoding="utf-8")
    for bid in ("speed_upgrade", "energy_upgrade", "range_upgrade"):
        s = s.replace('"' + bid + '",', '')
    p.write_text(s, encoding="utf-8")

    print("deleted blocks:", len(DELETE_BLOCKS), "items:", len(DELETE_ITEMS))
    print("removed files/lang:", removed)


if __name__ == "__main__":
    main()
