package com.owner.techdemo.control.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

/**
 * 1.2 Beta 1.1 build30a — 中央控制台仪表盘 GUI。
 * 实时绘制能量/蒸汽/转速/健康度条形图 + 节点统计 + 扫描半径。
 */
public class ConsoleScreen extends HandledScreen<ConsoleScreenHandler> {

    public ConsoleScreen(ConsoleScreenHandler handler, PlayerInventory inv, Text title) {
        super(handler, inv, title);
        backgroundWidth = 200;
        backgroundHeight = 222;
    }

    @Override protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        // 深色面板背景
        ctx.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF101520);
        ctx.fill(x + 1, y + 1, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFF1A2130);
        ctx.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF3A4A66);

        ConsoleScreenHandler h = handler;
        int eT = h.get(0), eC = Math.max(1, h.get(1));
        int sT = h.get(2), sC = Math.max(1, h.get(3));
        int rpm = h.get(4), nodes = h.get(5), health = h.get(6), radius = h.get(7);

        // 标题
        ctx.drawText(textRenderer, "§b=== STARCore CONTROL ===", x + 12, y + 10, 0xFFFFFF, false);

        // 能量网条
        ctx.drawText(textRenderer, "§ePOWER GRID", x + 12, y + 30, 0xFFFFFF, false);
        bar(ctx, x + 12, y + 44, 176, eT, eC, 0xFF55FF55);
        ctx.drawText(textRenderer, eT + " / " + eC + " EU", x + 12, y + 54, 0xAAAAAA, false);

        // 蒸汽网条
        ctx.drawText(textRenderer, "§9STEAM NET", x + 12, y + 72, 0xFFFFFF, false);
        bar(ctx, x + 12, y + 86, 176, sT, sC, 0xFF55AAFF);
        ctx.drawText(textRenderer, sT + " / " + sC + " SPU", x + 12, y + 96, 0xAAAAAA, false);

        // 转速条（峰值 5.0x → 500）
        ctx.drawText(textRenderer, "§6PEAK RPM", x + 12, y + 114, 0xFFFFFF, false);
        bar(ctx, x + 12, y + 128, 176, rpm, 500, rpm > 450 ? 0xFFFF5555 : 0xFFFFAA00);
        ctx.drawText(textRenderer, String.format("%.2f", rpm / 100f) + "x" + (rpm > 450 ? "  §cOVERSPEED!" : ""),
                x + 12, y + 138, 0xAAAAAA, false);

        // 系统健康度 + 节点数 + 扫描半径
        int hc = health >= 80 ? 0xFF55FF55 : (health >= 40 ? 0xFFFFAA00 : 0xFFFF5555);
        ctx.drawText(textRenderer, "§aHEALTH: " + health + "%", x + 12, y + 156, hc, false);
        ctx.drawText(textRenderer, "NODES: " + nodes + "   RADIUS: " + radius, x + 100, y + 156, 0xFFFFFF, false);
    }

    private void bar(DrawContext ctx, int x, int y, int w, int val, int max, int color) {
        ctx.fill(x, y, x + w, y + 8, 0xFF2A2A35);
        int fill = Math.max(0, Math.min(w, w * val / max));
        ctx.fill(x, y, x + fill, y + 8, color);
        ctx.drawBorder(x, y, w, 8, 0xFF445566);
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        super.render(ctx, mouseX, mouseY, delta);
        drawMouseoverTooltip(ctx, mouseX, mouseY);
    }

    @Override protected void init() {
        super.init();
        titleX = (backgroundWidth - textRenderer.getWidth(title)) / 2;
        titleY = 6;
    }
}
