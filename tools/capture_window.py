#!/usr/bin/env python3
"""Capture a window (or full screen) to PNG using pure Python ctypes + stdlib.

No third-party libs, no runtime .NET compilation. Finds a window by title
substring, grabs its on-screen pixels via BitBlt, decodes DIB BGRA, writes PNG.

Usage: python tools/capture_window.py [title_substring] [output.png]
"""
import ctypes, struct, zlib, sys
from ctypes import wintypes

title_match = sys.argv[1] if len(sys.argv) > 1 else "Minecraft"
out_path = sys.argv[2] if len(sys.argv) > 2 else "assets/gallery/gameplay-runclient.png"

u32 = ctypes.windll.user32
g32 = ctypes.windll.gdi32

class RECT(ctypes.Structure):
    _fields_ = [("left", wintypes.LONG), ("top", wintypes.LONG),
                ("right", wintypes.LONG), ("bottom", wintypes.LONG)]

class BITMAPINFOHEADER(ctypes.Structure):
    _fields_ = [("biSize", wintypes.DWORD), ("biWidth", wintypes.LONG),
                ("biHeight", wintypes.LONG), ("biPlanes", wintypes.WORD),
                ("biBitCount", wintypes.WORD), ("biCompression", wintypes.DWORD),
                ("biSizeImage", wintypes.DWORD), ("biXPelsPerMeter", wintypes.LONG),
                ("biYPelsPerMeter", wintypes.LONG), ("biClrUsed", wintypes.DWORD),
                ("biClrImportant", wintypes.DWORD)]

class BITMAPINFO(ctypes.Structure):
    _fields_ = [("bmiHeader", BITMAPINFOHEADER), ("bmiColors", wintypes.DWORD * 3)]

found = []
WNDENUMPROC = ctypes.WINFUNCTYPE(wintypes.BOOL, wintypes.HWND, wintypes.LPARAM)
def enum_cb(hwnd, lparam):
    n = u32.GetWindowTextLengthW(hwnd)
    if n:
        buf = ctypes.create_unicode_buffer(n + 1)
        u32.GetWindowTextW(hwnd, buf, n + 1)
        txt = buf.value
        if title_match.lower() in txt.lower():
            found.append((hwnd, txt))
    return True
u32.EnumWindows(WNDENUMPROC(enum_cb), 0)

if not found:
    print("No window matching:", title_match)
    sys.exit(1)
hwnd, title = found[0]
print("Found window:", title)

rect = RECT()
u32.GetWindowRect(hwnd, ctypes.byref(rect))
w, h = rect.right - rect.left, rect.bottom - rect.top
print(f"Window size: {w}x{h}")

# bring to foreground so BitBlt from screen captures it unobstructed
try:
    u32.ShowWindow(hwnd, 9)  # SW_RESTORE
    u32.SetForegroundWindow(hwnd)
except Exception:
    pass

screen_dc = u32.GetDC(0)
mem_dc = g32.CreateCompatibleDC(screen_dc)
bmp = g32.CreateCompatibleBitmap(screen_dc, w, h)
g32.SelectObject(mem_dc, bmp)
SRCCOPY = 0x00CC0020
g32.BitBlt(mem_dc, 0, 0, w, h, screen_dc, rect.left, rect.top, SRCCOPY)

bi = BITMAPINFO()
bi.bmiHeader.biSize = ctypes.sizeof(BITMAPINFOHEADER)
bi.bmiHeader.biWidth = w
bi.bmiHeader.biHeight = -h  # top-down
bi.bmiHeader.biPlanes = 1
bi.bmiHeader.biBitCount = 32
bi.bmiHeader.biCompression = 0  # BI_RGB
buf = (ctypes.c_ubyte * (w * h * 4))()
g32.GetDIBits(mem_dc, bmp, 0, h, buf, ctypes.byref(bi), 0)

# BGRA -> RGBA rows
rows = []
for y in range(h):
    row = []
    base = y * w * 4
    for x in range(w):
        b, g, r = buf[base + x * 4], buf[base + x * 4 + 1], buf[base + x * 4 + 2]
        row.append((r, g, b, 255))
    rows.append(row)

def ch(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d) & 0xffffffff)
raw = b"".join(b"\x00" + b"".join(bytes(px) for px in row) for row in rows)
png = (b"\x89PNG\r\n\x1a\n" + ch(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
       + ch(b"IDAT", zlib.compress(raw, 9)) + ch(b"IEND", b""))

import os
os.makedirs(os.path.dirname(out_path) or ".", exist_ok=True)
open(out_path, "wb").write(png)
print(f"saved {out_path} ({len(png):,} bytes)")

g32.DeleteObject(bmp)
g32.DeleteDC(mem_dc)
u32.ReleaseDC(0, screen_dc)
