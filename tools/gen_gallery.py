#!/usr/bin/env python3
"""Generate Modrinth gallery showcase boards from in-mod block textures.

Pure stdlib PNG decoder/encoder (no Pillow). Produces large, crisp pixel-art
showcase boards under assets/gallery/ ready to upload to the Modrinth gallery.
"""
import os, struct, zlib, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
TEX = f"{root}/fabric-1.20.1/src/main/resources/assets/starcoretech/textures/block"
OUT = f"{root}/assets/gallery"
os.makedirs(OUT, exist_ok=True)


def read_png(path):
    d = open(path, "rb").read()
    assert d[:8] == b"\x89PNG\r\n\x1a\n", path
    pos, idat = 8, b""
    w = h = ct = None
    while pos < len(d):
        ln = struct.unpack(">I", d[pos:pos + 4])[0]
        typ = d[pos + 4:pos + 8]
        data = d[pos + 8:pos + 8 + ln]
        pos += 12 + ln
        if typ == b"IHDR":
            w, h, bd, ct, cm, fl, il = struct.unpack(">IIBBBBB", data)
            assert bd == 8 and il == 0, (path, bd, il)
        elif typ == b"IDAT":
            idat += data
        elif typ == b"IEND":
            break
    raw = zlib.decompress(idat)
    bpp = 4 if ct == 6 else (3 if ct == 2 else 1)
    stride = w * bpp
    rows, prev, p = [], bytearray(stride), 0
    for _ in range(h):
        f = raw[p]; p += 1
        cur = bytearray(raw[p:p + stride]); p += stride
        for i in range(stride):
            a = cur[i - bpp] if i >= bpp else 0
            b = prev[i]
            c = prev[i - bpp] if i >= bpp else 0
            if f == 1: cur[i] = (cur[i] + a) & 255
            elif f == 2: cur[i] = (cur[i] + b) & 255
            elif f == 3: cur[i] = (cur[i] + ((a + b) // 2)) & 255
            elif f == 4:
                pp = a + b - c
                pa, pb, pc = abs(pp - a), abs(pp - b), abs(pp - c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                cur[i] = (cur[i] + pr) & 255
        rows.append(bytes(cur)); prev = cur
    out = []
    for row in rows:
        px = []
        for x in range(w):
            px.append(tuple(row[x * bpp:x * bpp + bpp]) + (255,) if bpp < 4 else tuple(row[x * 4:x * 4 + 4]))
        out.append(px)
    return w, h, out


def write_png(path, px, w, h):
    raw = b""
    for y in range(h):
        raw += b"\x00" + b"".join(bytes(px[y][x]) for x in range(w))

    def ch(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
    out = b"\x89PNG\r\n\x1a\n" + ch(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)) + \
        ch(b"IDAT", zlib.compress(raw, 9)) + ch(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "wb").write(out)
    print("  wrote", os.path.basename(path), f"{w}x{h}", f"{len(out):,} bytes")


def load_tex(name):
    p = f"{TEX}/{name}.png"
    if not os.path.exists(p):
        return None
    return read_png(p)[2]  # 16x16 px grid


BG = (16, 18, 28, 255)
FRAME = (52, 58, 78, 255)
SHADOW = (8, 9, 14, 255)
ACCENT = (27, 217, 106, 255)


def board(filename, names, cols, scale, title_band=0):
    """Lay out textures in a grid, nearest-neighbour scaled, with frames."""
    cell = 16 * scale
    pad = scale
    rows = (len(names) + cols - 1) // cols
    W = pad + cols * (cell + pad)
    H = title_band + pad + rows * (cell + pad)
    px = [[BG for _ in range(W)] for _ in range(H)]
    # title band accent stripe
    if title_band:
        for y in range(title_band - 4, title_band):
            for x in range(W):
                px[y][x] = ACCENT if (y == title_band - 4) else SHADOW
    for i, name in enumerate(names):
        tex = load_tex(name)
        if tex is None:
            continue
        r, c = divmod(i, cols)
        x0 = pad + c * (cell + pad)
        y0 = title_band + pad + r * (cell + pad)
        # drop shadow + frame
        for yy in range(cell + 2):
            for xx in range(cell + 2):
                X, Y = x0 + xx - 1, y0 + yy - 1
                if 0 <= X < W and 0 <= Y < H:
                    px[Y][X] = FRAME if (xx in (1, cell) or yy in (1, cell)) else SHADOW
        for ty in range(16):
            for tx in range(16):
                col = tex[ty][tx]
                for sy in range(scale):
                    for sx in range(scale):
                        px[y0 + ty * scale + sy][x0 + tx * scale + sx] = col
    write_png(f"{OUT}/{filename}", px, W, H)


FUSION = """tokamak_reactor particle_accelerator particle_collider fusion_generator plasma_containment
synchrotron neutron_beam antimatter_containment magnetic_coil particle_detector fusion_fuel_tank
deuterium_tank tritium_tank vacuum_chamber superconducting_magnet energy_extractor plasma_coolant_loop
fusion_radiation_shield particle_source focusing_lens deflector_magnet beam_pipe detector_array
forcefield_generator resonant_cavity rf_cavity cryo_pump fusion_heat_exchanger fusion_turbine
voltage_regulator particle_filter decay_pool annihilation_chamber""".split()

QUANTUM = """quantum_storage_core quantum_drive quantum_entangler matter_compressor void_compressor
dimensional_silo singularity_core spatial_anchor phase_regulator quantum_terminal quantum_cell_1m
quantum_cell_4m quantum_cell_16m compression_chamber compression_matrix singularity_generator
infinite_chest infinite_tank phase_shift_core mainframe_core""".split()

COMPUTE = """compute_core compute_cpu compute_gpu compute_memory program_encoder data_processor
data_analyzer automata_core robot_brain quantum_processor net_storage_core storage_drive net_controller
net_craft_core net_terminal net_energy_cell nuclear_reactor_mk2 gas_turbine_gen2 solar_array_gen2 grid_transformer""".split()

print("Generating Modrinth gallery boards...")
board("01-fusion-particles-152a.png", FUSION, cols=6, scale=10, title_band=16)
board("02-quantum-storage-103a.png", QUANTUM, cols=6, scale=10, title_band=16)
board("03-computing-network.png", COMPUTE, cols=6, scale=10, title_band=16)
print("gallery boards done:", OUT)
