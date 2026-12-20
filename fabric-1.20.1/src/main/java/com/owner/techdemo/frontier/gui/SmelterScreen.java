package com.owner.techdemo.frontier.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** 1.2 Beta 1 — 工业冶炼厂 GUI 绘制（进度条/成型灯/燃料指示） */
public class SmelterScreen extends HandledScreen<SmelterScreenHandler> {

    private static final Identifier BG = new Identifier("minecraft", "textures/gui/container/furnace.png");

    public SmelterScreen(SmelterScreenHandler handler, PlayerInventory inv, Text title) {
        super(handler, inv, title);
        backgroundWidth = 176;
        backgroundHeight = 186;
    }

    @Override protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        ctx.drawTexture(BG, x, y, 0, 0, backgroundWidth, backgroundHeight);

        SmelterScreenHandler h = handler;
        // 冶炼进度条（横向）
        int progress = h.getProgress();
        if (progress > 0) {
            int w = progress * 24 / 100;
            ctx.fill(x + 44, y + 46, x + 44 + w, y + 52, 0xFFFF9C00);
        }
        // 成型状态灯：绿=成型 红=未成型
        ctx.fill(x + 12, y + 20, x + 20, y + 28, h.isFormed() ? 0xFF55FF55 : 0xFFFF5555);
        // 燃料指示
        if (h.getFuel() > 0) ctx.fill(x + 116, y + 62, x + 128, y + 66, 0xFFFFAA00);
        // 冶炼计数
        ctx.drawText(textRenderer, "Smelted: " + h.getSmelted(), x + 92, y + 18, 0xFFFFFF, false);
        ctx.drawText(textRenderer, h.isFormed() ? "FORMED" : "NEED 8 CASINGS",
                x + 24, y + 21, h.isFormed() ? 0xFF55FF55 : 0xFFFF5555, false);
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
