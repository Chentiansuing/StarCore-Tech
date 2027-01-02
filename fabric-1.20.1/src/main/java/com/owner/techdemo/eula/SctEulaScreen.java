package com.owner.techdemo.eula;

import com.owner.techdemo.BuildInfo;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * 1.3-prerelease1 — 进入主菜单前强制展示的 StarCore Comprehensive 自有 EULA。
 *
 * <p>纯原版 API，无外部依赖；Esc 不能绕过，不同意即退出游戏。
 * 条款正文来自 {@code assets/starcoretech/eula.txt}，与仓库根目录 EULA.md 一致。
 */
public class SctEulaScreen extends Screen {

    private static final int PANEL_W = 640;
    private static final int PANEL_H = 360;
    private static final int LINE_H = 12;
    private static final Identifier EULA_FILE = new Identifier("starcoretech", "eula.txt");

    private List<OrderedText> lines = List.of();
    private int scroll = 0;
    private int viewportX;
    private int viewportY;
    private int viewportH;

    public SctEulaScreen() {
        super(Text.literal("StarCore Comprehensive · 最终用户许可证"));
    }

    @Override
    protected void init() {
        reloadLines();
        int px = (width - PANEL_W) / 2;
        int py = (height - PANEL_H) / 2;
        viewportX = px + 22;
        viewportY = py + 58;
        viewportH = PANEL_H - 108;
        scroll = 0;

        int by = py + PANEL_H - 38;
        addDrawableChild(ButtonWidget.builder(Text.literal("§c不同意并退出游戏"), b -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.scheduleStop();
        }).dimensions(px + 22, by, 190, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§a我已阅读并同意 EULA 2"), b -> {
            SctEula.accept();
            MinecraftClient client = MinecraftClient.getInstance();
            client.setScreen(new com.owner.techdemo.client.SctLoadingScreen());
        }).dimensions(px + PANEL_W - 212, by, 190, 22).build());
    }

    private void reloadLines() {
        List<OrderedText> out = new ArrayList<>();
        for (String raw : readEula()) {
            // 空行保留段落间距
            if (raw.isEmpty()) {
                out.add(textRenderer.wrapLines(Text.literal(" "), PANEL_W - 44).get(0));
            } else {
                out.addAll(textRenderer.wrapLines(Text.literal(raw), PANEL_W - 44));
            }
        }
        lines = out;
    }

    private static List<String> readEula() {
        List<String> out = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(
                FabricLoader.getInstance().getModContainer("starcoretech")
                        .orElseThrow().findPath(EULA_FILE.getPath()).orElseThrow(),
                StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) out.add(line);
        } catch (IOException | RuntimeException e) {
            out.add("StarCore Comprehensive（星核综合）最终用户许可证（EULA）");
            out.add("");
            out.add("1. 本模组为纯科技设定，零魔法 / 零奇幻 / 零玄学，全部机制与数值基于真实工程原理与 SI 单位。");
            out.add("2. 源代码依 Apache-2.0 许可开放；美术与资源随模组分发，不得单独售卖或冒充官方版本。");
            out.add("3. 须遵守 Minecraft 原版 EULA 与适用法律法规；不得用于违法或侵害他人权益的用途。");
            out.add("4. 已 Jar-in-Jar 内嵌 SSAA 1.1-beta2；剥离内嵌且未单独安装前置库时将拒绝启动。");
            out.add("5. 不收集个人信息；「联系作者」仅发送你主动填写的内容。");
            out.add("6. 本模组按「原样」提供，不附任何明示或默示担保。");
            out.add("7. 点击「我已阅读并同意」即表示接受本许可证；不同意将退出游戏。");
        }
        return out;
    }

    private int maxScroll() {
        return Math.max(0, lines.size() * LINE_H - viewportH);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        scroll = clamp(scroll - (int) Math.round(amount * LINE_H * 3));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN) {
            scroll = clamp(scroll + (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN ? viewportH : LINE_H * 3));
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_UP || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP) {
            scroll = clamp(scroll - (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP ? viewportH : LINE_H * 3));
            return true;
        }
        // Esc / Enter 均不能绕过 EULA
        return keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE || super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(maxScroll(), value));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        int px = (width - PANEL_W) / 2;
        int py = (height - PANEL_H) / 2;

        ctx.fill(px, py, px + PANEL_W, py + PANEL_H, 0xFF0F1420);
        ctx.fill(px + 1, py + 1, px + PANEL_W - 1, py + PANEL_H - 1, 0xFF1A2233);
        ctx.drawBorder(px, py, PANEL_W, PANEL_H, 0xFF3A5A88);

        ctx.drawCenteredTextWithShadow(textRenderer, "§bStarCore Comprehensive · 最终用户许可证 (EULA)", width / 2, py + 12, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "§7" + BuildInfo.ALIAS + " — " + BuildInfo.TAGLINE + "  |  " + BuildInfo.display() + "  |  " + SctEula.REVISION,
                width / 2, py + 28, 0x99AACC);
        ctx.fill(px + 20, py + 44, px + PANEL_W - 20, py + 45, 0xFF3A5A88);

        ctx.enableScissor(viewportX, viewportY, viewportX + PANEL_W - 44, viewportY + viewportH);
        int first = scroll / LINE_H;
        int offset = scroll % LINE_H;
        for (int i = first; i < lines.size(); i++) {
            int y = viewportY + (i - first) * LINE_H - offset;
            if (y > viewportY + viewportH) break;
            if (y + LINE_H < viewportY) continue;
            ctx.drawTextWithShadow(textRenderer, lines.get(i), viewportX, y, 0xDCE4F2);
        }
        ctx.disableScissor();

        ctx.drawCenteredTextWithShadow(textRenderer, "§8↑↓ / PageUp / PageDown / 滚轮 阅读 · 必须同意后才可进入游戏",
                width / 2, py + PANEL_H - 52, 0x8899AA);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
