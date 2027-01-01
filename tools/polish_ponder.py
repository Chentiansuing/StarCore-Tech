"""打磨 Ponder：交互体验、中文换行、场景差异化、文案清理。"""
import hashlib
import json
import pathlib
import re

BASE = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
JAVA = BASE / "fabric-1.20.1/src/main/java/com/owner/techdemo/ponder"
RES = BASE / "fabric-1.20.1/src/main/resources"
A = RES / "assets/starcoretech"


def polish_client():
    p = JAVA / "TechDemoClient.java"
    s = p.read_text(encoding="utf-8")
    if "conflictWarned" in s:
        print("TechDemoClient.java already polished")
        return
    s = s.replace("    private String lastTargetKey = \"\";\n",
                  "    private String lastTargetKey = \"\";\n    private boolean conflictWarned = false;\n    private int lastPct = -1;\n", 1)
    s = s.replace("    private static final int REQUIRED_TICKS = 10; // 0.5 秒长按",
                  "    private static final int REQUIRED_TICKS = 8; // 0.4 秒长按，更跟手", 1)
    old = """            if (PONDER_KEY.getBoundKeyTranslationKey().equals(mc.options.forwardKey.getBoundKeyTranslationKey())) {
                holdTicks = 0;
                lastTargetKey = "";
                return;
            }
"""
    new = """            if (PONDER_KEY.getBoundKeyTranslationKey().equals(mc.options.forwardKey.getBoundKeyTranslationKey())) {
                holdTicks = 0;
                lastTargetKey = "";
                if (!conflictWarned) {
                    conflictWarned = true;
                    mc.player.sendMessage(net.minecraft.text.Text.literal(
                            "\\u00a7e[思索] 键位与前进冲突，请在「选项 \\u2192 控制设置 \\u2192 星核科技 \\u00b7 思索」改到 U 键"), false);
                }
                return;
            }
            conflictWarned = false;
"""
    assert old in s
    s = s.replace(old, new, 1)
    old2 = """            if (PONDER_KEY.isPressed()) {
                holdTicks++;
                int pct = Math.min(100, holdTicks * 100 / REQUIRED_TICKS);
                mc.player.sendMessage(net.minecraft.text.Text.literal(
                        "\\u00a7b[思索] \\u00a7f" + target + " ... " + pct + "%"), true);
                if (holdTicks >= REQUIRED_TICKS) {
                    holdTicks = 0;
                    PonderScreen.open(target); // 3D 场景演示，替代文字书
                }
            } else {
                holdTicks = 0;
            }
"""
    # 源码实际含字面 §，统一用源码风格替换
    old2 = old2.replace("\\u00a7", "§")
    if old2 not in s:
        old2 = """            if (PONDER_KEY.isPressed()) {
                holdTicks++;
                int pct = Math.min(100, holdTicks * 100 / REQUIRED_TICKS);
                mc.player.sendMessage(net.minecraft.text.Text.literal(
                        "§b[思索] §f" + target + " ... " + pct + "%"), true);
                if (holdTicks >= REQUIRED_TICKS) {
                    holdTicks = 0;
                    PonderScreen.open(target); // 3D 场景演示，替代文字书
                }
            } else {
                holdTicks = 0;
            }
"""
    assert old2 in s, "hold block not found"
    new2 = """            if (PONDER_KEY.isPressed()) {
                holdTicks++;
                int pct = Math.min(100, holdTicks * 100 / REQUIRED_TICKS);
                // 只在 25% 台阶刷新行动栏，避免每 tick 刷屏抖动
                if (pct != lastPct && (pct % 25 == 0)) {
                    lastPct = pct;
                    mc.player.sendMessage(net.minecraft.text.Text.literal(
                            "§b[思索] §f" + target + " ... " + pct + "%"), true);
                }
                if (holdTicks >= REQUIRED_TICKS) {
                    holdTicks = 0;
                    lastPct = -1;
                    PonderScreen.open(target); // 3D 场景演示，替代文字书
                }
            } else {
                holdTicks = 0;
                lastPct = -1;
            }
"""
    s = s.replace(old2, new2, 1)
    p.write_text(s, encoding="utf-8")
    print("polished TechDemoClient.java")


def polish_screen():
    p = JAVA / "PonderScreen.java"
    s = p.read_text(encoding="utf-8")
    if "按字符实际宽度换行" in s:
        print("PonderScreen.java already polished")
        return
    old = """            return Registries.BLOCK.get(new Identifier("minecraft", "redstone_block")).getDefaultState();"""
    assert old in s
    s = s.replace(old, """            return Registries.BLOCK.get(new Identifier("minecraft", "iron_block")).getDefaultState();""", 1)

    start = s.index("    private void drawWrapped(")
    end = s.index("    private void nextStep(", start)
    new = """    /** 按字符实际宽度换行，兼容中文（中文无空格，原按词分行会溢出面板）。 */
    private void drawWrapped(DrawContext ctx, String text, int x, int y, int maxW, int color) {
        for (String raw : text.split("\\n")) {
            if (raw.isEmpty()) { y += 12; continue; }
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < raw.length(); i++) {
                char ch = raw.charAt(i);
                if (ch == '§' && i + 1 < raw.length()) {
                    line.append(ch).append(raw.charAt(++i));
                    continue;
                }
                String test = line.toString() + ch;
                if (textRenderer.getWidth(test) > maxW && line.length() > 0) {
                    ctx.drawText(textRenderer, Text.literal(line.toString()), x, y, color, false);
                    y += 12;
                    line.setLength(0);
                    if (ch != ' ') line.append(ch);
                } else {
                    line.append(ch);
                }
            }
            if (line.length() > 0) {
                ctx.drawText(textRenderer, Text.literal(line.toString()), x, y, color, false);
                y += 12;
            }
        }
    }

"""
    s = s[:start] + new + s[end:]
    p.write_text(s, encoding="utf-8")
    print("polished PonderScreen.java (CJK wrap + neutral fallback)")


def polish_text():
    p = JAVA / "PonderRegistryExtra.java"
    s = p.read_text(encoding="utf-8")
    a = "§e提示§0: 手持此物品长按 §nU§0 即可查看本教程。"
    b = "§e提示§0: 手持本物品长按 §nU§0 查看此教程——这是 Ponder 思索系统的标准操作。"
    rep = "§e操作§0: 按 §nA/D§0 切换演示步骤，拖动鼠标旋转 3D 场景。"
    n1, n2 = s.count(a), s.count(b)
    s = s.replace(a, rep).replace(b, rep)
    p.write_text(s, encoding="utf-8")
    print("polished PonderRegistryExtra.java:", n1, "+", n2, "boilerplate tips -> operation hints")


def polish_scenes():
    known = {p.stem for p in (A / "blockstates").glob("*.json")}
    titles = json.loads((RES / "data/starcoretech/ponder/scenes.json").read_text(encoding="utf-8"))

    fix = {
        "disc_note": "pa1x_optical_disc",
        "disc_star": "pa1x_optical_disc",
        "toy_nuke_display": "nuke_factory",
        "bicycle": "vehicle_chassis",
        "roadsign": "corp_neon_sign",
    }
    by_prefix = {}
    for x in known:
        by_prefix.setdefault(x.split("_")[0], []).append(x)
    for v in by_prefix.values():
        v.sort()

    def core_for(key):
        """物品类教程没有对应方块时，映射到同系列真实方块用于 3D 演示。"""
        c = fix.get(key, key)
        if c in known:
            return c
        pool = by_prefix.get(key.split("_")[0], [])
        if pool:
            h = int(hashlib.md5(key.encode()).hexdigest()[:8], 16)
            return pool[h % len(pool)]
        return "steel_cable" if "steel_cable" in known else sorted(known)[0]

    def siblings(key, n, seed):
        pref = key.split("_")[0]
        pool = [x for x in by_prefix.get(pref, []) if x != key]
        if len(pool) < 2:
            pool = ["steel_cable", "battery_tier1", "charger", "advanced_furnace", "conveyor_belt"]
            pool = [x for x in pool if x in known and x != key]
        h = int(hashlib.md5((key + seed).encode()).hexdigest()[:8], 16)
        out = []
        for i in range(n):
            out.append(pool[(h + i * 7) % len(pool)])
        return out

    updated = 0
    invalid = 0
    for key, scene in titles.items():
        core = core_for(key)
        if core != key:
            invalid += 1
        title = scene.get("title", key)
        sibs2 = siblings(core, 2, "s2")
        sibs3 = siblings(core, 4, "s3")
        p2 = [{"id": core, "x": 0, "y": 0, "z": 0, "h": True},
              {"id": sibs2[0], "x": -2, "y": 0, "z": 0, "h": False},
              {"id": sibs2[1], "x": 2, "y": 0, "z": 0, "h": False}]
        p3 = [{"id": core, "x": 0, "y": 0, "z": 0, "h": False},
              {"id": sibs3[0], "x": -2, "y": 0, "z": -1, "h": False},
              {"id": sibs3[1], "x": 2, "y": 0, "z": -1, "h": False},
              {"id": sibs3[2], "x": -2, "y": 0, "z": 1, "h": False},
              {"id": sibs3[3], "x": 2, "y": 0, "z": 1, "h": False},
              {"id": "b1i_energy_router" if "b1i_" in core or "b2t_" in core else "steel_cable",
               "x": 0, "y": 0, "z": 2, "h": False}]
        scene["steps"] = [
            {"caption": "§b§l步骤 1/3§0 —— 认识 §e" + title + "§0\n\n这是本系列的核心设备。先看它的外形与安装位置。",
             "pieces": [{"id": core, "x": 0, "y": 0, "z": 0, "h": True}]},
            {"caption": "§b§l步骤 2/3§0 —— 配套设备\n\n左右是同系列常用配套方块：§e" + sibs2[0] + "§0 与 §e" + sibs2[1] + "§0。\n\n按 §nA/D§0 切换步骤，拖动鼠标旋转 3D 场景。",
             "pieces": p2},
            {"caption": "§b§l步骤 3/3§0 —— 组成完整单元\n\n围绕核心布置四台配套设备并接入供能/连接部件，即可形成可运转的工业单元。",
             "pieces": p3},
        ]
        updated += 1

    out = RES / "data/starcoretech/ponder/scenes.json"
    out.write_text(json.dumps(titles, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    # 复检
    ids = {pc["id"] for s in titles.values() for st in s["steps"] for pc in st["pieces"]}
    bad = [x for x in ids if x not in known]
    print("polished scenes:", updated, "fixed invalid core ids:", invalid,
          "new size:", out.stat().st_size, "unknown placement ids:", len(bad), bad[:10])


if __name__ == "__main__":
    polish_client()
    polish_screen()
    polish_text()
    polish_scenes()
