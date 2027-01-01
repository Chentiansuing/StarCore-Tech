#!/usr/bin/env python3
"""1.3 正式版 — 高精度重写全模组 3D 图标模型。

- 不新增、不升级任何纹理分辨率（完全复用现有 64x64 工业纹理）
- 所有 models/item/*.json 重写为 12~16 个立体部件的精细 JSON 模型
  （主体机械造型 + 四角沉头螺栓 + 散热片 + 序列铭牌 + 提手/阀杆 + 分区 UV 映射）
- 按名称哈希分配 12 种机械造型，方块物品保留六面纹理映射并叠加立体附件
"""
import hashlib
import json
import pathlib
import random

ROOT = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/resources/assets/starcoretech")
ITEMS = ROOT / "models/item"
BLOCK_MODELS = ROOT / "models/block"
MOD = "starcoretech:"
FACES = ("north", "south", "east", "west", "up", "down")

DISPLAY = {
    "gui": {"rotation": [28, 225, 0], "translation": [0, 0, 0], "scale": [0.68, 0.68, 0.68]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "head": {"rotation": [0, 180, 0], "translation": [0, 13, -7], "scale": [1.0, 1.0, 1.0]},
    "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    "hand": {"rotation": [15, -45, 0], "translation": [0, 0, 0], "scale": [0.48, 0.48, 0.48]},
}


def faces(tex, uv=None):
    if uv is None:
        return {f: {"texture": tex} for f in FACES}
    u0, v0, u1, v1 = uv
    return {f: {"texture": tex, "uv": [u0, v0, u1, v1]} for f in FACES}


def elem(frm, to, tex, rot=None, shade=True, uv=None):
    d = {"from": list(frm), "to": list(to), "faces": faces(tex, uv), "shade": shade}
    if rot:
        d["rotation"] = rot
    return d


def rot(angle, axis="y", origin=(8, 8, 8)):
    return {"origin": list(origin), "axis": axis, "angle": angle, "rescale": False}


def uv_window(rng, size=16):
    x = rng.randint(0, 64 - size)
    y = rng.randint(0, 64 - size)
    return [x, y, x + size, y + size]


def detail_elements(tex, seed):
    """高精度立体细节：四角沉头螺栓 + 散热片 + 序列铭牌 + 提手 + 加强筋 + 指示点。"""
    rng = random.Random(seed ^ 0x5C7103)
    out = []
    for x, z in ((2, 2), (12, 2), (2, 12), (12, 12)):
        out.append(elem((x, 0, z), (x + 2, 2, z + 2), tex,
                        shade=False, uv=uv_window(rng, 8)))
    for i in range(3):
        y = 4 + i * 3
        out.append(elem((15, y, 4), (16, y + 1, 12), tex,
                        uv=uv_window(rng, 16)))
    out.append(elem((4, 7, 15), (12, 10, 16), tex, shade=False, uv=uv_window(rng, 24)))
    out.append(elem((7, 15, 7), (9, 16, 9), tex, uv=uv_window(rng, 8)))
    out.append(elem((1, 6, 1), (3, 10, 3), tex, rot(45, "y"), uv=uv_window(rng, 12)))
    out.append(elem((11, 11, 15), (13, 13, 16), tex, shade=False, uv=uv_window(rng, 8)))
    # 二次精修：四边倒角压条、侧散热孔阵列、顶部读数刻度、底部安装法兰
    out.append(elem((2, 14, 2), (14, 15, 3), tex, shade=False, uv=uv_window(rng, 8)))
    out.append(elem((2, 14, 13), (14, 15, 14), tex, shade=False, uv=uv_window(rng, 8)))
    for i in range(3):
        out.append(elem((2, 5 + i * 2, 15), (4, 6 + i * 2, 16), tex,
                        shade=False, uv=uv_window(rng, 8)))
    out.append(elem((6, 15, 10), (10, 16, 12), tex, uv=uv_window(rng, 12)))
    out.append(elem((5, 0, 5), (11, 1, 11), tex, shade=False, uv=uv_window(rng, 16)))
    return out


def shapes(tex, v, seed):
    """12 种立体机械造型，全部复用同一纹理。"""
    s = v % 12
    if s == 0:  # 齿轮箱
        core = [
            elem((4, 4, 4), (12, 12, 12), tex),
            elem((2, 7, 7), (14, 9, 9), tex),
            elem((7, 7, 2), (9, 9, 14), tex),
            elem((7, 2, 7), (9, 14, 9), tex),
            elem((6, 6, 13), (10, 10, 16), tex, rot(45, "y")),
        ]
    elif s == 1:  # 立式罐体
        core = [
            elem((4, 2, 4), (12, 12, 12), tex),
            elem((3, 12, 3), (13, 13, 13), tex),
            elem((3, 1, 3), (13, 2, 13), tex),
            elem((7, 13, 7), (9, 16, 9), tex),
            elem((12, 7, 7), (15, 9, 9), tex),
        ]
    elif s == 2:  # 仪表盘
        core = [
            elem((2, 3, 5), (14, 13, 11), tex),
            elem((4, 5, 11), (12, 11, 12), tex, rot(22.5, "x")),
            elem((7, 7, 12), (9, 11, 13), tex, rot(45, "z", (8, 8, 12))),
            elem((5, 1, 6), (11, 3, 10), tex),
        ]
    elif s == 3:  # 刀闸/开关
        core = [
            elem((2, 1, 4), (14, 3, 12), tex),
            elem((3, 3, 6), (5, 10, 10), tex),
            elem((11, 3, 6), (13, 10, 10), tex),
            elem((4, 9, 7), (13, 11, 9), tex, rot(-30, "z", (4, 9, 8))),
            elem((12, 9, 7), (15, 13, 9), tex),
        ]
    elif s == 4:  # 阀门管道
        core = [
            elem((1, 6, 7), (15, 10, 9), tex),
            elem((7, 6, 7), (9, 15, 9), tex),
            elem((4, 14, 4), (12, 15, 12), tex, rot(45, "y")),
            elem((1, 5, 5), (3, 11, 11), tex),
            elem((13, 5, 5), (15, 11, 11), tex),
        ]
    elif s == 5:  # 工具
        core = [
            elem((7, 1, 7), (9, 12, 9), tex),
            elem((4, 11, 6), (12, 14, 10), tex),
            elem((5, 14, 7), (7, 16, 9), tex),
            elem((10, 14, 7), (12, 16, 9), tex),
        ]
    elif s == 6:  # 叠层板材
        core = [
            elem((2, 2, 2), (14, 4, 14), tex),
            elem((3, 5, 3), (13, 7, 13), tex, rot(11.25, "y")),
            elem((2, 8, 2), (14, 10, 14), tex),
            elem((4, 11, 4), (12, 12, 12), tex),
        ]
    elif s == 7:  # 试剂瓶
        core = [
            elem((4, 1, 4), (12, 10, 12), tex),
            elem((6, 10, 6), (10, 13, 10), tex),
            elem((5, 13, 5), (11, 15, 11), tex),
            elem((4, 4, 11), (12, 8, 13), tex),
        ]
    elif s == 8:  # 电路模块
        core = [
            elem((2, 1, 2), (14, 3, 14), tex),
            elem((5, 3, 5), (11, 6, 11), tex),
            elem((2, 3, 6), (5, 4, 10), tex),
            elem((11, 3, 6), (14, 4, 10), tex),
            elem((11, 3, 11), (13, 8, 13), tex),
        ]
    elif s == 9:  # 电机
        core = [
            elem((3, 4, 4), (13, 12, 12), tex),
            elem((2, 5, 3), (3, 11, 13), tex),
            elem((13, 5, 3), (14, 11, 13), tex),
            elem((13, 7, 7), (16, 9, 9), tex),
            elem((4, 12, 5), (12, 13, 11), tex),
        ]
    elif s == 10:  # 矿石/晶体
        core = [
            elem((3, 1, 3), (9, 9, 9), tex, rot(22.5, "y")),
            elem((8, 3, 6), (14, 12, 12), tex, rot(-22.5, "z")),
            elem((5, 9, 4), (11, 15, 10), tex, rot(45, "y")),
        ]
    else:  # 线圈/绕组
        core = [
            elem((2, 5, 2), (14, 11, 5), tex),
            elem((2, 5, 11), (14, 11, 14), tex),
            elem((2, 5, 5), (5, 11, 11), tex),
            elem((11, 5, 5), (14, 11, 11), tex),
            elem((6, 2, 6), (10, 14, 10), tex),
        ]
    return core + detail_elements(tex, seed)


def block_icon(ident, bm, seed):
    """方块物品：保留六面纹理映射 + 立体附件与精细部件。"""
    textures = bm.get("textures", {})
    up = textures.get("up", textures.get("north", MOD + "block/" + ident))
    down = textures.get("down", up)
    north = textures.get("north", up)
    south = textures.get("south", north)
    east = textures.get("east", north)
    west = textures.get("west", north)
    custom = {f: {"texture": "#" + k} for f, k in
              (("up", "up"), ("down", "down"), ("north", "north"), ("south", "south"), ("east", "east"), ("west", "west"))}
    elements = [{"from": [1, 1, 1], "to": [15, 15, 15], "faces": custom, "shade": True}]
    accent = "#north"
    add = seed % 4
    if add == 0:
        elements.extend([
            elem((3, 15, 3), (13, 16, 5), accent),
            elem((3, 15, 11), (13, 16, 13), accent),
            elem((3, 0, 3), (13, 1, 13), accent),
        ])
    elif add == 1:
        elements.extend([
            elem((5, 5, 15), (11, 11, 16), accent),
            elem((15, 7, 7), (16, 9, 9), accent),
            elem((7, 15, 7), (9, 16, 9), accent),
        ])
    elif add == 2:
        elements.extend([
            elem((2, 2, 15), (14, 3, 16), accent),
            elem((2, 13, 15), (14, 14, 16), accent),
            elem((6, 7, 15), (10, 9, 16), accent),
        ])
    else:
        elements.extend([
            elem((7, 15, 7), (9, 16, 9), accent),
            elem((5, 13, 5), (11, 14, 11), accent),
            elem((1, 1, 1), (3, 3, 3), accent),
            elem((13, 1, 13), (15, 3, 15), accent),
        ])
    # 方块物品也叠加精细部件（使用现有纹理分区 UV）
    elements.extend(detail_elements("#north", seed ^ 0xA51C))
    return {
        "parent": "minecraft:block",
        "textures": {"up": up, "down": down, "north": north, "south": south, "east": east, "west": west},
        "elements": elements,
        "display": DISPLAY,
    }


def main():
    done = 0
    for p in sorted(ITEMS.glob("*.json")):
        ident = p.stem
        seed = int(hashlib.md5(ident.encode("utf-8")).hexdigest()[:8], 16)
        bm_path = BLOCK_MODELS / (ident + ".json")
        if bm_path.exists():
            bm = json.loads(bm_path.read_text(encoding="utf-8"))
            if bm.get("parent") == "minecraft:block/cube" and "textures" in bm:
                model = block_icon(ident, bm, seed)
            else:
                model = {
                    "parent": "minecraft:block",
                    "textures": {"0": MOD + "block/" + ident},
                    "elements": shapes("#0", seed, seed),
                    "display": DISPLAY,
                }
        else:
            model = {
                "parent": "minecraft:block",
                "textures": {"0": MOD + "item/" + ident},
                "elements": shapes("#0", seed, seed),
                "display": DISPLAY,
            }
        p.write_text(json.dumps(model, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        done += 1
    print("rewritten high-detail 3D item models:", done)


if __name__ == "__main__":
    main()
