package com.owner.techdemo.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.owner.techdemo.BuildInfo;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * 1.3 正式版 — 关于模组页（按 B / 配置菜单 / /starcoremain about）。
 * 内容来自 assets/starcoretech/about.json，可滚动阅读。
 */
public class SctAboutScreen extends Screen {

    private static final int PANEL_W = 620;
    private static final int PANEL_H = 360;
    private static final int LINE_H = 14;

    private List<OrderedText> lines = List.of();
    private int scroll = 0;
    private int viewportH;

    public SctAboutScreen() {
        super(Text.literal("StarCore Comprehensive · 关于模组"));
    }

    @Override
    protected void init() {
        int px = (width - PANEL_W) / 2, py = (height - PANEL_H) / 2;
        viewportH = PANEL_H - 96;
        scroll = 0;
        lines = buildLines();

        addDrawableChild(ButtonWidget.builder(Text.literal("§b游戏内教程"), b ->
                net.minecraft.client.MinecraftClient.getInstance()
                        .setScreen(new com.owner.techdemo.tutorial.SctTutorialScreen()))
                .dimensions(px + 20, py + PANEL_H - 30, 130, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§e重看 EULA 2"), b ->
                net.minecraft.client.MinecraftClient.getInstance()
                        .setScreen(new com.owner.techdemo.eula.SctEulaScreen()))
                .dimensions(px + 160, py + PANEL_H - 30, 130, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§a关闭"), b -> this.close())
                .dimensions(px + PANEL_W - 110, py + PANEL_H - 30, 90, 22).build());
    }

    private List<OrderedText> buildLines() {
        List<String> raw = new ArrayList<>();
        JsonObject d = loadAbout();
        raw.add("§b" + d.get("alias").getAsString() + " — " + d.get("tagline").getAsString());
        raw.add("§f版本 " + BuildInfo.VERSION + " · " + d.get("phase").getAsString()
                + " | " + d.get("minecraft").getAsString());
        raw.add("");
        raw.add("§a【纯科技硬约束】");
        array(d, "principles").forEach(raw::add);
        raw.add("");
        raw.add("§a【快捷键】");
        array(d, "keybinds").forEach(raw::add);
        raw.add("");
        raw.add("§a【系统与前置】");
        raw.add("§f" + d.get("prereq").getAsString());
        raw.add("§f" + d.get("license").getAsString());
        raw.add("§f联系作者：" + d.get("contact").getAsString());
        raw.add("");
        raw.add("§a【主要模块】");
        array(d, "modules").forEach(raw::add);
        raw.add("");
        raw.add("§a【版本线摘要】");
        array(d, "changelog").forEach(raw::add);

        List<OrderedText> out = new ArrayList<>();
        for (String s : raw) {
            if (s.isEmpty()) out.add(textRenderer.wrapLines(Text.literal(" "), PANEL_W - 44).get(0));
            else out.addAll(textRenderer.wrapLines(Text.literal(s), PANEL_W - 44));
        }
        return out;
    }

    private static List<String> array(JsonObject d, String key) {
        List<String> out = new ArrayList<>();
        JsonArray a = d.getAsJsonArray(key);
        if (a != null) for (JsonElement e : a) out.add("§f" + e.getAsString());
        return out;
    }

    private static JsonObject loadAbout() {
        try (BufferedReader r = Files.newBufferedReader(
                FabricLoader.getInstance().getModContainer("starcoretech")
                        .orElseThrow().findPath("assets/starcoretech/about.json").orElseThrow(),
                StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(r).getAsJsonObject();
        } catch (Exception e) {
            JsonObject fallback = new JsonObject();
            fallback.addProperty("alias", "WCCE");
            fallback.addProperty("tagline", "We Create and Cover Everything");
            fallback.addProperty("phase", "正式版");
            fallback.addProperty("minecraft", "1.20.1 Fabric");
            fallback.addProperty("prereq", "内嵌 SSAA 1.1-beta2");
            fallback.addProperty("license", "Apache-2.0 / EULA 2");
            fallback.addProperty("contact", "abcdefgabcdefg2026@yeah.net");
            fallback.add("principles", new JsonArray());
            fallback.add("keybinds", new JsonArray());
            fallback.add("modules", new JsonArray());
            fallback.add("changelog", new JsonArray());
            return fallback;
        }
    }

    private int maxScroll() { return Math.max(0, lines.size() * LINE_H - viewportH); }
    private int clamp(int v) { return Math.max(0, Math.min(maxScroll(), v)); }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll = clamp(scroll - (int) Math.round(amount * LINE_H * 3));
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int px = (width - PANEL_W) / 2, py = (height - PANEL_H) / 2;
        context.fill(px, py, px + PANEL_W, py + PANEL_H, 0xE8161C24);
        context.fill(px, py, px + PANEL_W, py + 2, 0xFF4EC9A0);
        context.fill(px, py + PANEL_H - 2, px + PANEL_W, py + PANEL_H, 0xFF4EC9A0);
        context.drawCenteredTextWithShadow(textRenderer,
                "§bStarCore Comprehensive · 关于模组 §f| WCCE", width / 2, py + 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "§7" + BuildInfo.display() + " · 1134 方块/物品 · 1413 配方 · 8 语言 · 1437 个 3D 图标",
                width / 2, py + 28, 0x9AA8B8);
        int top = py + 44;
        context.enableScissor(px + 18, top, px + PANEL_W - 18, top + viewportH);
        int start = scroll / LINE_H;
        int y = top - (scroll % LINE_H);
        for (int i = start; i < lines.size() && y < top + viewportH; i++) {
            if (y >= top - LINE_H) context.drawTextWithShadow(textRenderer, lines.get(i), px + 22, y, 0xFFFFFF);
            y += LINE_H;
        }
        context.disableScissor();
        context.drawCenteredTextWithShadow(textRenderer,
                "§7滚轮滚动 · 按 B 或 Esc 关闭", width / 2, py + PANEL_H - 44, 0x8FA0B0);
    }
}
