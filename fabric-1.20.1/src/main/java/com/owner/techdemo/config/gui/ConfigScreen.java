package com.owner.techdemo.config.gui;

import com.owner.techdemo.alpha1.Alpha1Config;
import com.owner.techdemo.BuildInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * 1.2.1 prerelease 2 — 游戏内配置菜单（纯原版 API，无外部依赖）。
 *
 * 直接读写 Alpha1Config（config/starcoretech.properties），每项点击循环切换，
 * 改动即时 save() 持久化。底部提供"联系作者"入口。
 */
public class ConfigScreen extends Screen {

    private static final int PANEL_W = 360;
    private static final int PANEL_H = 250;

    public ConfigScreen() {
        super(Text.literal("StarCore Comprehensive §7配置"));
    }

    @Override
    protected void init() {
        int px = (width - PANEL_W) / 2;
        int py = (height - PANEL_H) / 2;
        int bw = 220;
        int bx = px + 20;
        int y = py + 40;
        int gap = 26;

        // 更新通知（开/关）
        addDrawableChild(ButtonWidget.builder(Text.literal(""), b -> {
            Alpha1Config.enableUpdateNotification = !Alpha1Config.enableUpdateNotification;
            Alpha1Config.save();
        }).dimensions(bx, y, bw, 20).build());
        y += gap;

        // 跳转项目地址（开/关）—— 高级选项，安全敏感
        addDrawableChild(ButtonWidget.builder(Text.literal(""), b -> {
            Alpha1Config.advancedJumpProjectUrl = !Alpha1Config.advancedJumpProjectUrl;
            Alpha1Config.save();
        }).dimensions(bx, y, bw, 20).build());
        y += gap;

        // 功率倍率（0.5 → 1.0 → 1.5 → 2.0）
        addDrawableChild(ButtonWidget.builder(Text.literal(""), b -> {
            float[] steps = {0.5F, 1.0F, 1.5F, 2.0F};
            int idx = 0;
            for (int i = 0; i < steps.length; i++) if (steps[i] == Alpha1Config.globalPowerMultiplier) idx = i;
            Alpha1Config.globalPowerMultiplier = steps[(idx + 1) % steps.length];
            Alpha1Config.save();
        }).dimensions(bx, y, bw, 20).build());
        y += gap;

        // 真空范围（1-8）
        addDrawableChild(ButtonWidget.builder(Text.literal(""), b -> {
            Alpha1Config.vacuumRange = Alpha1Config.vacuumRange >= 8 ? 1 : Alpha1Config.vacuumRange + 1;
            Alpha1Config.save();
        }).dimensions(bx, y, bw, 20).build());
        y += gap;

        // NPC 工作间隔（20-200，步进 20）
        addDrawableChild(ButtonWidget.builder(Text.literal(""), b -> {
            Alpha1Config.npcWorkInterval = Alpha1Config.npcWorkInterval >= 200 ? 20 : Alpha1Config.npcWorkInterval + 20;
            Alpha1Config.save();
        }).dimensions(bx, y, bw, 20).build());
        y += gap;

        // 联系作者（打开输入界面）
        addDrawableChild(ButtonWidget.builder(
                Text.literal("§b✉ 联系作者"),
                b -> MinecraftClient.getInstance().setScreen(new ContactScreen(this)))
                .dimensions(px + 20, y + 6, 160, 20).build());

        // 保存并关闭
        addDrawableChild(ButtonWidget.builder(Text.literal("§a保存并关闭"), b -> {
            Alpha1Config.save();
            MinecraftClient.getInstance().setScreen(null);
        }).dimensions(px + 200, y + 6, 140, 20).build());

        // 1.3 Prerelease 1: 游戏内教程（替代 Ponder）
        addDrawableChild(ButtonWidget.builder(Text.literal("§b📖 游戏内教程"), b ->
                MinecraftClient.getInstance().setScreen(new com.owner.techdemo.tutorial.SctTutorialScreen()))
                .dimensions(px + 20, py + PANEL_H - 30, 160, 20).build());

        // 1.3 正式版: 关于模组页
        addDrawableChild(ButtonWidget.builder(Text.literal("§eℹ 关于模组"), b ->
                MinecraftClient.getInstance().setScreen(new com.owner.techdemo.client.SctAboutScreen()))
                .dimensions(px + 200, py + PANEL_H - 30, 140, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        int px = (width - PANEL_W) / 2;
        int py = (height - PANEL_H) / 2;

        // 面板
        ctx.fill(px, py, px + PANEL_W, py + PANEL_H, 0xFF0F1420);
        ctx.fill(px + 1, py + 1, px + PANEL_W - 1, py + PANEL_H - 1, 0xFF1A2233);
        ctx.drawBorder(px, py, PANEL_W, PANEL_H, 0xFF3A5A88);

        ctx.drawCenteredTextWithShadow(textRenderer, "§b=== StarCore Comprehensive 配置 ===", width / 2, py + 12, 0xFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "§8" + BuildInfo.display(), px + 12, py + 24, 0x888888);

        // 重绘各按钮的动态标签（放在超类渲染之前，按钮文字随后覆盖）
        int bx = px + 22;
        int ty = py + 41;
        label(ctx, 0, bx, ty, "进服更新通知", onOff(Alpha1Config.enableUpdateNotification));
        label(ctx, 1, bx, ty + 26, "跳转项目地址(高级)", onOff(Alpha1Config.advancedJumpProjectUrl));
        label(ctx, 2, bx, ty + 52, "全局功率倍率", String.format("%.1fx", Alpha1Config.globalPowerMultiplier));
        label(ctx, 3, bx, ty + 78, "真空范围", Alpha1Config.vacuumRange + " 格");
        label(ctx, 4, bx, ty + 104, "NPC 工作间隔", Alpha1Config.npcWorkInterval + " tick");

        super.render(ctx, mouseX, mouseY, delta);
    }

    /** 在按钮左侧画标签、右侧画当前值（按钮本体透明文字，仅作点击热区）。 */
    private void label(DrawContext ctx, int row, int x, int y, String name, String value) {
        ctx.drawTextWithShadow(textRenderer, "§e" + name, x, y + 6, 0xFFFFFF);
        int right = x + 218;
        int vw = textRenderer.getWidth(value);
        ctx.drawTextWithShadow(textRenderer, "§a" + value, right - vw, y + 6, 0xFFFFFF);
    }

    private static String onOff(boolean b) { return b ? "§a开" : "§c关"; }

    @Override
    public boolean shouldPause() { return false; }
}
