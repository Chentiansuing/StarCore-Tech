package com.owner.techdemo.alpha4.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** 组装工厂 GUI 客户端界面 - 绘制进度条与成型状态 */
@Environment(EnvType.CLIENT)
public class FactoryScreen extends HandledScreen<FactoryScreenHandler> {

    private static final Identifier TEXTURE = new Identifier("starcoretech", "textures/gui/factory_gui.png");

    public FactoryScreen(FactoryScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 166;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        // 用原版熔炉纹理做底（无自定义资源时也能显示）
        context.drawTexture(new Identifier("minecraft", "textures/gui/container/furnace.png"),
                x, y, 0, 0, backgroundWidth, backgroundHeight);

        // 进度条（模拟熔炉箭头位置）
        int progress = handler.getProgress();
        int barWidth = Math.min(24, progress / 10);
        if (barWidth > 0) {
            context.fill(x + 90, y + 34, x + 90 + barWidth, y + 38, 0xFFFF9C00);
        }

        // 成型状态指示灯
        int ledColor = handler.isFormed() ? 0xFF55FF55 : 0xFFFF5555;
        context.fill(x + 12, y + 18, x + 18, y + 24, ledColor);

        // 产量文字
        context.drawText(textRenderer, "Assembled: " + handler.getAssembled(),
                x + 92, y + 8, 0xFFFFFF, false);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void init() {
        super.init();
        titleX = (backgroundWidth - textRenderer.getWidth(title)) / 2;
        titleY = 6;
    }
}
