package com.owner.techdemo.loginet.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

/**
 * 1.2 Beta 1.1 build83a — 请求终端 GUI：网络库存统计 + 取物按钮。
 */
public class TerminalScreen extends HandledScreen<TerminalScreenHandler> {

    public TerminalScreen(TerminalScreenHandler handler, PlayerInventory inv, Text title) {
        super(handler, inv, title);
        backgroundWidth = 200;
        backgroundHeight = 234;
    }

    @Override protected void init() {
        super.init();
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("取 1 个"), b -> handler.onButtonClick(client.player, 0))
                .dimensions(x + 16, y + 92, 78, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("取 64 个"), b -> handler.onButtonClick(client.player, 1))
                .dimensions(x + 106, y + 92, 78, 20).build());
    }

    @Override protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        ctx.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF101520);
        ctx.fill(x + 1, y + 1, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFF1A2130);
        ctx.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF3A4A66);

        TerminalScreenHandler h = handler;
        ctx.drawText(textRenderer, "§b=== LogiNet 请求终端 ===", x + 12, y + 10, 0xFFFFFF, false);
        ctx.drawText(textRenderer, "物品种类: " + h.getTypes(), x + 12, y + 30, 0xFFFFFF, false);
        ctx.drawText(textRenderer, "存储总量: " + h.getTotal(), x + 12, y + 46, 0xFFFFFF, false);
        ctx.drawText(textRenderer, "种类上限: " + h.getCapacity() + "  单元: " + h.getCells(), x + 12, y + 62, 0xAAAAAA, false);
        ctx.drawText(textRenderer, "§7Shift+点击背包存入网络", x + 12, y + 118, 0x888888, false);
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        super.render(ctx, mouseX, mouseY, delta);
        drawMouseoverTooltip(ctx, mouseX, mouseY);
    }
}
