package com.owner.techdemo.computer.gui;

import com.owner.techdemo.computer.ComputerIds;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

/** 1.3 build101b — 计算机 GUI：显示硬件状态/OS 信息（命令用 /os） */
public class ComputerScreen extends HandledScreen<ComputerScreenHandler> {

    public ComputerScreen(ComputerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 240;
    }

    @Override
    protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        ctx.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF0B1420);
        ctx.fill(x + 1, y + 1, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFF152238);
        ctx.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF3A7A88);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        super.render(ctx, mouseX, mouseY, delta);
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        int cx = x + backgroundWidth / 2;

        ctx.drawCenteredTextWithShadow(textRenderer, "§b=== StarCore Computer ===", cx, y + 10, 0xFFFFFF);
        boolean online = handler.get(0) == 1;
        boolean powered = handler.get(1) == 1;
        ctx.drawCenteredTextWithShadow(textRenderer,
                online ? "§a● ONLINE" : (powered ? "§e● BOOTING (need CPU+主板)" : "§c○ OFFLINE (need power)"),
                cx, y + 24, 0xFFFFFF);

        int yy = y + 42;
        ctx.drawTextWithShadow(textRenderer, "§7CPU:    §f" + handler.get(2) + " 块  → 算力 " + (handler.get(2) * 10 + handler.get(6) * 5) + " c/t", x + 12, yy, 0xFFFFFF); yy += 14;
        ctx.drawTextWithShadow(textRenderer, "§7RAM:    §f" + handler.get(3) + " 块", x + 12, yy, 0xFFFFFF); yy += 14;
        ctx.drawTextWithShadow(textRenderer, "§7DISK:   §f" + handler.get(4) + " 块  → " + Math.max(16, handler.get(4) * 64) + " KB", x + 12, yy, 0xFFFFFF); yy += 14;
        ctx.drawTextWithShadow(textRenderer, "§7主板:   §f" + handler.get(5) + " 块", x + 12, yy, 0xFFFFFF); yy += 14;
        ctx.drawTextWithShadow(textRenderer, "§7集群:   §f" + handler.get(6) + " 节点  → 分发 " + handler.get(9) + " 任务", x + 12, yy, 0xFFFFFF); yy += 14;
        ctx.drawTextWithShadow(textRenderer, "§7存储:   §f" + handler.get(7) + " / " + handler.get(8) + " KB", x + 12, yy, 0xFFFFFF); yy += 20;

        ctx.drawCenteredTextWithShadow(textRenderer, "§8— 类操作系统 StarCore OS —", cx, yy, 0xAAAAAA); yy += 14;
        ctx.drawCenteredTextWithShadow(textRenderer, "§7站旁边输入命令：", cx, yy, 0xAAAAAA); yy += 12;
        ctx.drawCenteredTextWithShadow(textRenderer, "§e/starcoremain os help §7/ §e/starcoremain os ls §7/ §e/starcoremain os cat <文件>", cx, yy, 0xCCCCCC); yy += 12;
        ctx.drawCenteredTextWithShadow(textRenderer, "§e/starcoremain os echo hi > /home/a.txt", cx, yy, 0xCCCCCC); yy += 12;
        ctx.drawCenteredTextWithShadow(textRenderer, "§e/starcoremain os ps §7/ §e/starcoremain os free §7/ §e/starcoremain os neofetch", cx, yy, 0xCCCCCC);

        drawMouseoverTooltip(ctx, mouseX, mouseY);
    }

    @Override protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {}
}
