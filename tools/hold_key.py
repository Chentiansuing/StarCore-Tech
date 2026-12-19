#!/usr/bin/env python3
"""Hold a key for N ms via Windows SendInput (pure ctypes).

Usage: python tools/hold_key.py <VK_CODE> <ms>
  e.g. python tools/hold_key.py 0x55 700   (U key, 700ms)
"""
import ctypes, sys, time

VK = int(sys.argv[1], 16) if sys.argv[1].lower().startswith("0x") else int(sys.argv[1])
MS = int(sys.argv[2]) if len(sys.argv) > 2 else 700

u32 = ctypes.windll.user32

# KEYBDINPUT/INPUT unions for SendInput
ULONG_PTR = ctypes.c_ulonglong if ctypes.sizeof(ctypes.c_void_p) == 8 else ctypes.c_ulong

class KEYBDINPUT(ctypes.Structure):
    _fields_ = [("wVk", ctypes.c_ushort), ("wScan", ctypes.c_ushort),
                ("dwFlags", ctypes.c_ulong), ("time", ctypes.c_ulong),
                ("dwExtraInfo", ULONG_PTR)]

class _IU(ctypes.Union):
    _fields_ = [("ki", KEYBDINPUT)]

class INPUT(ctypes.Structure):
    _anonymous_ = ("u",)
    _fields_ = [("type", ctypes.c_ulong), ("u", _IU)]

INPUT_KEYBOARD = 1
KEYEVENTF_KEYUP = 0x0002

def send(vk, up):
    inp = INPUT()
    inp.type = INPUT_KEYBOARD
    inp.ki = KEYBDINPUT(vk, 0, KEYEVENTF_KEYUP if up else 0, 0, 0)
    u32.SendInput(1, ctypes.byref(inp), ctypes.sizeof(INPUT))

print(f"holding VK {VK:#x} for {MS}ms")
send(VK, False)
time.sleep(MS / 1000.0)
send(VK, True)
print("released")
