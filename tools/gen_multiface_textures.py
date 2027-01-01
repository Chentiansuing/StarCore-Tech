"""为全部 cube_all 方块生成多面细节纹理（侧面 + 顶/底检修盖板），提升观感、零学习成本。"""
import json
import pathlib
from PIL import Image, ImageDraw

A = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/resources/assets/starcoretech")
TEX = A / "textures/block"
MOD = A / "models/block"


def dominant(im):
    r = g = b = n = 0
    for px in im.convert("RGBA").get_flattened_data():
        if px[3] < 128:
            continue
        lum = px[0] + px[1] + px[2]
        if lum < 90:
            continue
        r += px[0]; g += px[1]; b += px[2]; n += 1
    if n == 0:
        return (96, 104, 116)
    return (r // n, g // n, b // n)


def mix(c, k, dark=False):
    if dark:
        return tuple(max(0, int(v * k)) for v in c)
    return tuple(min(255, int(v + (255 - v) * k)) for v in c)


def make_side(c):
    im = Image.new("RGBA", (16, 16), (44, 50, 60, 255))
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 0), fill=mix(c, 0.25) + (255,))
    d.rectangle((0, 15, 15, 15), fill=(28, 32, 40, 255))
    d.rectangle((0, 1, 0, 14), fill=(104, 114, 128, 255))
    d.rectangle((15, 1, 15, 14), fill=(84, 92, 104, 255))
    d.rectangle((1, 3, 14, 11), fill=c + (255,))
    d.rectangle((1, 3, 14, 3), fill=mix(c, 0.25) + (255,))
    for y in (5, 7, 9):
        d.rectangle((3, y, 12, y), fill=mix(c, 0.55, True) + (255,))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        d.point((x, y), fill=(188, 196, 208, 255))
    return im


def make_top(c):
    im = Image.new("RGBA", (16, 16), c + (255,))
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 0), fill=mix(c, 0.30) + (255,))
    d.rectangle((0, 15, 15, 15), fill=mix(c, 0.55, True) + (255,))
    d.rectangle((0, 0, 0, 15), fill=mix(c, 0.20) + (255,))
    d.rectangle((15, 0, 15, 15), fill=mix(c, 0.45, True) + (255,))
    d.rectangle((3, 3, 12, 12), fill=(52, 58, 68, 255))
    d.rectangle((4, 4, 11, 11), outline=(124, 134, 148, 255), width=1)
    d.rectangle((7, 5, 8, 10), fill=(86, 96, 110, 255))
    d.rectangle((5, 7, 10, 8), fill=(86, 96, 110, 255))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        d.point((x, y), fill=(196, 204, 216, 255))
    return im


def main():
    done = 0
    for mp in sorted(MOD.glob("*.json")):
        m = json.loads(mp.read_text(encoding="utf-8"))
        if m.get("parent") != "minecraft:block/cube_all":
            continue
        tex = m.get("textures", {}).get("all")
        if not isinstance(tex, str) or not tex.startswith("starcoretech:block/"):
            continue
        name = tex.split(":", 1)[1].split("/")[-1]
        src = TEX / (name + ".png")
        if not src.exists():
            continue
        c = dominant(Image.open(src))
        make_side(c).save(TEX / (name + "_side.png"))
        make_top(c).save(TEX / (name + "_top.png"))
        m["parent"] = "minecraft:block/cube"
        m["textures"] = {
            "down": "starcoretech:block/" + name + "_top",
            "up": "starcoretech:block/" + name + "_top",
            "north": "starcoretech:block/" + name + "_side",
            "south": tex,
            "west": "starcoretech:block/" + name + "_side",
            "east": "starcoretech:block/" + name + "_side",
        }
        mp.write_text(json.dumps(m, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        done += 1
    print("upgraded multi-face models:", done, "new textures:", done * 2)


if __name__ == "__main__":
    main()
