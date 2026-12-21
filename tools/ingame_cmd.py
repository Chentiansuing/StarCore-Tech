#!/usr/bin/env python3
"""Send chat commands to the running Minecraft client (Windows).

Usage: python tools/ingame_cmd.py "/mains status" "/setblock ~ ~ ~ ..." ...

Focuses the window whose title contains "Minecraft", opens chat with T,
types the command as Unicode key events (ASCII commands only — no clipboard
needed) and presses Enter.
"""
import ctypes
import sys
import time

u32 = ctypes.windll.user32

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
KEYEVENTF_UNICODE = 0x0004


def send(vk, scan, flags):
    inp = INPUT()
    inp.type = INPUT_KEYBOARD
    inp.ki = KEYBDINPUT(vk, scan, flags, 0, 0)
    u32.SendInput(1, ctypes.byref(inp), ctypes.sizeof(INPUT))


def tap(vk, hold=0.04):
    send(vk, 0, 0)
    time.sleep(hold)
    send(vk, 0, KEYEVENTF_KEYUP)


def type_text(text):
    for ch in text:
        code = ord(ch)
        send(0, code, KEYEVENTF_UNICODE)
        time.sleep(0.004)
        send(0, code, KEYEVENTF_UNICODE | KEYEVENTF_KEYUP)
        time.sleep(0.004)


def focus_minecraft():
    found = []
    EnumProc = ctypes.WINFUNCTYPE(ctypes.c_bool, ctypes.c_void_p, ctypes.c_void_p)

    def cb(h, l):
        n = u32.GetWindowTextLengthW(h)
        if n:
            buf = ctypes.create_unicode_buffer(n + 1)
            u32.GetWindowTextW(h, buf, n + 1)
            if "Minecraft" in buf.value:
                found.append(h)
        return True

    u32.EnumWindows(EnumProc(cb), 0)
    ok = False
    for h in found:
        u32.ShowWindow(h, 9)
        # Alt tap lifts the foreground lock so SetForegroundWindow is honoured
        u32.keybd_event(0x12, 0, 0, 0)
        time.sleep(0.05)
        u32.SetForegroundWindow(h)
        u32.keybd_event(0x12, 0, KEYEVENTF_KEYUP, 0)
        time.sleep(0.3)
        if u32.GetForegroundWindow() == h:
            ok = True
    return ok


def main():
    cmds = sys.argv[1:]
    if not cmds:
        print("usage: ingame_cmd.py <command> [...]")
        return 1
    if not focus_minecraft():
        print("Minecraft window not found")
        return 2
    time.sleep(0.6)
    for cmd in cmds:
        tap(0x54)          # T -> open chat
        time.sleep(0.5)
        type_text(cmd)
        time.sleep(0.15)
        tap(0x0D)          # Enter
        time.sleep(0.7)
        print("sent:", cmd)
    return 0


if __name__ == "__main__":
    sys.exit(main())
