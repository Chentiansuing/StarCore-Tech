package com.owner.techdemo.client;

import com.owner.techdemo.BuildInfo;
import com.owner.techdemo.eula.SctEula;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

/**
 * 1.3 Prerelease 6 — 注册加载动画。
 * 按真实 {@link RegistrationProgress} 阶段逐项点亮，带进度条与 WCCE 标语，可跳过。
 */
public class SctLoadingScreen extends Screen {

    private static final int TOTAL_TICKS = 48; // 约 2.4 秒
    private int tick = 0;
    private boolean finished = false;

    public SctLoadingScreen() {
        super(Text.literal("StarCore Comprehensive · 注册加载"));
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("跳过动画"), b -> finish())
                .dimensions(width / 2 - 55, height - 48, 110, 22).build());
    }

    @Override
    public void tick() {
        super.tick();
        if (tick < TOTAL_TICKS) tick++;
        if (tick >= TOTAL_TICKS && !finished) finish();
    }

    private void finish() {
        if (finished) return;
        finished = true;
        SctEula.markLoadingSeen();
        MinecraftClient client = MinecraftClient.getInstance();
        client.setScreen(new net.minecraft.client.gui.screen.TitleScreen(true));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int cx = width / 2;
        int panelW = Math.min(560, width - 40);
        int px = cx - panelW / 2;
        int py = Math.max(24, height / 2 - 150);

        context.fill(px, py, px + panelW, py + 276, 0xE8182028);
        context.fill(px, py, px + panelW, py + 2, 0xFF4EC9A0);
        context.fill(px, py + 274, px + panelW, py + 276, 0xFF4EC9A0);

        // 标题与 WCCE 标语
        context.drawCenteredTextWithShadow(textRenderer, "§bStarCore Comprehensive", cx, py + 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "§aTF — We Create and Cover Everything", cx, py + 36, 0xB8F4D8);
        context.drawCenteredTextWithShadow(textRenderer,
                "§7" + BuildInfo.VERSION + " · " + BuildInfo.display(), cx, py + 52, 0x9AA8B8);

        // 进度条
        int barX = px + 28, barY = py + 74, barW = panelW - 56, barH = 14;
        float pct = Math.min(1.0F, tick / (float) TOTAL_TICKS);
        context.fill(barX, barY, barX + barW, barY + barH, 0xFF0E1318);
        context.fill(barX + 1, barY + 1, barX + 1 + (int) ((barW - 2) * pct), barY + barH - 1, 0xFF35C48E);
        context.drawCenteredTextWithShadow(textRenderer,
                String.format("注册中 %d%%", (int) (pct * 100)), cx, barY + 18, 0xC8E8D8);

        // 逐项点亮真实注册阶段
        List<String> stages = RegistrationProgress.displayStages();
        int shown = (int) Math.ceil(pct * stages.size());
        int start = Math.max(0, shown - 9);
        int y = barY + 38;
        for (int i = start; i < Math.min(shown, stages.size()); i++) {
            boolean current = i == shown - 1;
            String prefix = current ? "§a▶ " : "§7✓ ";
            String color = current ? "§f" : "§9";
            context.drawTextWithShadow(textRenderer, prefix + color + stages.get(i), px + 32, y,
                    current ? 0xFFFFFF : 0xA8B8C8);
            y += 13;
        }
        if (y > py + 244) y = py + 244;
        context.drawCenteredTextWithShadow(textRenderer,
                "§7纯科技 · 零魔法 · 真实 SI 工程单位", cx, py + 250, 0x8FA0B0);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
