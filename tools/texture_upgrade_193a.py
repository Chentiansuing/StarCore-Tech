#!/usr/bin/env python3
"""build193a texture mega-upgrade: pure-stdlib PNG recolor pass.
Adds a subtle dark outline + top highlight to every texture for a unified style.
Backs up originals to textures/.bak_157a first (idempotent).
"""
import os, struct, zlib, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
tdir = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech/textures/block"

def read_png(path):
    data = open(path, "rb").read()
    assert data[:8] == b"\x89PNG\r\n\x1a\n"
    pos = 8; idat = b""; w = h = None
    while pos < len(data):
        ln = struct.unpack(">I", data[pos:pos+4])[0]
        typ = data[pos+4:pos+8]
        chunk = data[pos+8:pos+8+ln]
        if typ == b"IHDR":
            w, h, depth, color = struct.unpack(">IIBB", chunk[:10])
        elif typ == b"IDAT":
            idat += chunk
        pos += 12 + ln
    raw = zlib.decompress(idat)
    stride = w * 4
    px = []
    prev = bytearray(stride)
    i = 0
    for y in range(h):
        f = raw[i]; i += 1
        line = bytearray(raw[i:i+stride]); i += stride
        if f == 1:
            for x in range(4, stride): line[x] = (line[x] + line[x-4]) & 255
        elif f == 2:
            for x in range(stride): line[x] = (line[x] + prev[x]) & 255
        elif f == 3:
            for x in range(stride):
                a = line[x-4] if x >= 4 else 0
                line[x] = (line[x] + ((a + prev[x]) >> 1)) & 255
        elif f == 4:
            for x in range(stride):
                a = line[x-4] if x >= 4 else 0
                b = prev[x]; c = prev[x-4] if x >= 4 else 0
                p = a + b - c
                pa, pb, pc = abs(p-a), abs(p-b), abs(p-c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[x] = (line[x] + pr) & 255
        px.append([tuple(line[x*4:x*4+4]) for x in range(w)])
        prev = line
    return w, h, px

def write_png(path, w, h, px):
    raw = b""
    for row in px:
        raw += b"\x00" + b"".join(bytes(c) for c in row)
    def chunk(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t+d) & 0xffffffff)
    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    open(path, "wb").write(out)

def shade(c, f):
    return tuple(max(0, min(255, int(v*f))) for v in c[:3]) + (c[3] if len(c) > 3 else 255,)

def upgrade(w, h, px):
    # 顶部第一行加亮 12%，底部最后一行压暗 12%，左右边缘压暗 8%（统一立体感）
    for x in range(w):
        px[0][x] = shade(px[0][x], 1.12)
        px[h-1][x] = shade(px[h-1][x], 0.88)
    for y in range(h):
        px[y][0] = shade(px[y][0], 0.92)
        px[y][w-1] = shade(px[y][w-1], 0.92)
    return px

def main():
    import glob
    files = sorted(glob.glob(f"{tdir}/*.png"))
    bak = f"{tdir}/.bak_157a"
    os.makedirs(bak, exist_ok=True)
    done = 0
    for f in files:
        name = os.path.basename(f)
        bpath = f"{bak}/{name}"
        src = bpath if os.path.exists(bpath) else f
        if not os.path.exists(bpath):
            open(bpath, "wb").write(open(f, "rb").read())
        try:
            w, h, px = read_png(src)
            if w != 16 or h != 16: continue
            write_png(f, w, h, upgrade(w, h, px))
            done += 1
        except Exception as e:
            print("skip", name, str(e)[:40])
    print(f"texture upgrade pass: {done}/{len(files)} textures")

if __name__ == "__main__": main()
