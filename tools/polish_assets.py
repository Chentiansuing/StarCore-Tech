"""打磨纹理：补齐缺失纹理、统一 16x16 像素规格、检查空白占位纹理。"""
import math
import pathlib
from PIL import Image, ImageDraw

A = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/resources/assets/starcoretech")


def cleanup_orphans():
    """清理未被任何方块/物品注册的孤儿模型与纹理（disc_sun 唱片遗留）。"""
    removed = 0
    for rel in ("models/block/disc_sun.json", "models/item/disc_sun.json",
                "textures/block/disc_sun.png", "textures/item/disc_sun.png"):
        p = A / rel
        if p.exists():
            p.unlink()
            removed += 1
    return removed


def normalize_sizes():
    changed = []
    for p in sorted((A / "textures").rglob("*.png")):
        im = Image.open(p)
        if im.size != (16, 16):
            im.convert("RGBA").resize((16, 16), Image.Resampling.LANCZOS).save(p)
            changed.append(str(p.relative_to(A)))
    return changed


def check_flat():
    """找出几乎纯色（方差极低）的占位纹理。"""
    flat = []
    for p in sorted((A / "textures").rglob("*.png")):
        im = Image.open(p).convert("RGB")
        cols = set(im.get_flattened_data() if hasattr(im, "get_flattened_data") else im.getdata())
        if len(cols) <= 2:
            flat.append((str(p.relative_to(A)), sorted(cols)))
    return flat


def _new():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def upgrade_flat_textures():
    """把 11 个纯色/全白占位贴图重画为有细节的 16x16 工业纹理。"""
    art = {}

    # 传送带：金属框架 + 滚轴 + 深色胶带纹
    im = _new(); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), fill=(54, 60, 70, 255))
    d.rectangle((1, 3, 14, 12), fill=(36, 40, 48, 255))
    for x in range(1, 15, 3):
        d.rectangle((x, 3, x + 1, 12), fill=(92, 102, 116, 255))
    d.rectangle((0, 0, 15, 2), fill=(132, 142, 156, 255))
    d.rectangle((0, 13, 15, 15), fill=(132, 142, 156, 255))
    art["textures/block/frontier_conveyor.png"] = im

    # 能量管道：金属管 + 蓝色导流芯 + 法兰
    im = _new(); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), fill=(62, 68, 78, 255))
    d.rectangle((0, 5, 15, 10), fill=(28, 34, 44, 255))
    d.rectangle((0, 7, 15, 8), fill=(70, 178, 240, 255))
    d.rectangle((0, 0, 2, 15), fill=(124, 134, 148, 255))
    d.rectangle((13, 0, 15, 15), fill=(124, 134, 148, 255))
    d.point((5, 7), fill=(190, 232, 255, 255)); d.point((10, 8), fill=(190, 232, 255, 255))
    art["textures/block/frontier_energy_pipe.png"] = im

    # 采矿机：金属壳 + 橙色警示条 + 钻口
    im = _new(); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), fill=(78, 84, 94, 255))
    d.rectangle((1, 1, 14, 5), fill=(122, 130, 142, 255))
    for x in range(1, 15, 4): d.rectangle((x, 6, x + 1, 8), fill=(230, 140, 60, 255))
    d.rectangle((4, 9, 11, 14), fill=(34, 38, 46, 255))
    d.rectangle((6, 10, 9, 13), fill=(170, 178, 190, 255))
    d.rectangle((1, 1, 14, 1), fill=(160, 168, 180, 255))
    art["textures/block/frontier_extractor.png"] = im

    # 旋转轴：金属轴身 + 黄铜轴环
    im = _new(); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), fill=(92, 100, 112, 255))
    d.rectangle((0, 4, 15, 11), fill=(136, 146, 158, 255))
    d.rectangle((0, 7, 15, 8), fill=(62, 70, 82, 255))
    for x in (3, 11):
        d.rectangle((x, 2, x + 1, 13), fill=(220, 180, 70, 255))
    art["textures/block/frontier_rotary_shaft.png"] = im

    # 分析仪：机箱 + 绿色显示屏 + 指示灯
    im = _new(); d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 15), fill=(64, 72, 82, 255))
    d.rectangle((1, 2, 10, 9), fill=(24, 42, 30, 255))
    for x in range(2, 10, 2):
        d.line((x, 8, x, 8 - (x % 4) - 1), fill=(140, 220, 120, 255))
    d.rectangle((12, 2, 14, 3), fill=(235, 90, 70, 255))
    d.rectangle((12, 5, 14, 6), fill=(110, 220, 130, 255))
    d.rectangle((1, 11, 14, 14), fill=(46, 52, 62, 255))
    for x in (3, 6, 9, 12): d.point((x, 12), fill=(150, 160, 172, 255))
    art["textures/block/plc43_analyzer.png"] = im

    # 车辆实体贴图（汽车 / 飞行器）：车身、车窗、轮
    for name, body, accent in (
        ("textures/entity/a3i_vehicle.png", (196, 74, 62), (255, 208, 120)),
        ("textures/entity/a4i_vehicle.png", (72, 128, 196), (170, 224, 255)),
    ):
        im = _new(); d = ImageDraw.Draw(im)
        d.rectangle((0, 0, 15, 15), fill=(44, 50, 60, 255))
        d.rectangle((1, 5, 14, 11), fill=body + (255,))
        d.rectangle((4, 2, 11, 5), fill=body + (255,))
        d.rectangle((5, 3, 10, 5), fill=(120, 190, 220, 255))
        d.rectangle((1, 7, 14, 7), fill=accent + (255,))
        d.rectangle((2, 11, 4, 13), fill=(28, 30, 34, 255))
        d.rectangle((11, 11, 13, 13), fill=(28, 30, 34, 255))
        d.point((14, 8), fill=(255, 240, 180, 255))
        art[name] = im

    # 钥匙物品：金属柄 + 齿 + 识别色
    for name, tint in (
        ("textures/item/a3i_car_key.png", (220, 180, 80)),
        ("textures/item/a3i_plane_key.png", (150, 210, 250)),
        ("textures/item/a4s_rocket_key.png", (240, 200, 80)),
        ("textures/item/a5d_station_key.png", (240, 205, 90)),
    ):
        im = _new(); d = ImageDraw.Draw(im)
        d.ellipse((2, 2, 7, 7), outline=tint + (255,), width=2)
        d.rectangle((6, 6, 8, 13), fill=(190, 198, 208, 255))
        d.rectangle((8, 9, 10, 10), fill=(190, 198, 208, 255))
        d.rectangle((8, 12, 11, 13), fill=(190, 198, 208, 255))
        d.point((4, 4), fill=(255, 245, 200, 255))
        art[name] = im

    for rel, im in art.items():
        im.save(A / rel)
    return sorted(art.keys())


if __name__ == "__main__":
    print("removed orphan files:", cleanup_orphans())
    changed = normalize_sizes()
    print("normalized to 16x16:", len(changed))
    upgraded = upgrade_flat_textures()
    print("upgraded placeholder textures:", len(upgraded))
    flat = check_flat()
    print("remaining flat textures:", len(flat))
