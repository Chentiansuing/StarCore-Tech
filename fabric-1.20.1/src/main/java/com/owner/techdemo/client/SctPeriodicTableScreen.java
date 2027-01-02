package com.owner.techdemo.client;

import com.owner.techdemo.pr6chem.ChemElements;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Locale;

/**
 * 1.3 Prerelease 6 — IUPAC 118 元素周期表交互界面（按 Y 打开）。
 * 悬停/点击任意元素格显示原子序数、符号、相对原子质量、周期/族与分类。
 */
public class SctPeriodicTableScreen extends Screen {

    private static final int CELL = 30;
    private static final int GAP = 2;
    private static final int COLS = 18;
    private static final int ROWS = 10;
    private static final String[] CATEGORIES = {
            "碱金属", "碱土金属", "过渡金属", "后过渡金属", "类金属", "非金属", "卤素", "稀有气体", "镧系", "锕系"
    };

    private int ox, oy;
    private ChemElements.Element selected = ChemElements.byZ(17); // 默认选中氯

    public SctPeriodicTableScreen() {
        super(Text.literal("StarCore Comprehensive · 元素周期表"));
    }

    @Override
    protected void init() {
        int gridW = COLS * (CELL + GAP) - GAP;
        ox = (width - gridW) / 2;
        oy = Math.max(46, (height - ROWS * (CELL + GAP)) / 2 - 12);
        addDrawableChild(ButtonWidget.builder(Text.literal("§c关闭"), b -> this.close())
                .dimensions(width / 2 - 45, height - 30, 90, 20).build());
    }

    private ChemElements.Element hovered(int mx, int my) {
        int gx = mx - ox, gy = my - oy;
        if (gx < 0 || gy < 0) return null;
        int col = gx / (CELL + GAP), row = gy / (CELL + GAP);
        if (gx % (CELL + GAP) >= CELL || gy % (CELL + GAP) >= CELL) return null;
        if (col >= COLS || row >= ROWS) return null;
        for (ChemElements.Element e : ChemElements.ALL) {
            if (ChemElements.gridRow(e) == row && ChemElements.gridCol(e) == col) return e;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        ChemElements.Element e = hovered((int) mouseX, (int) mouseY);
        if (e != null) {
            selected = e;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        ChemElements.Element hover = hovered(mouseX, mouseY);
        ChemElements.Element show = hover != null ? hover : selected;

        context.drawCenteredTextWithShadow(textRenderer,
                "§b元素周期表 §f| IUPAC 118 元素 · 相对原子质量 (u)", width / 2, 14, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "§7悬停或点击元素格查看数据 · 纯科学数据，非现实安全认证", width / 2, 28, 0x9AA8B8);

        // 周期表网格
        for (ChemElements.Element e : ChemElements.ALL) {
            int c = ChemElements.gridCol(e), r = ChemElements.gridRow(e);
            int x = ox + c * (CELL + GAP), y = oy + r * (CELL + GAP);
            int color = categoryColor(e.category);
            boolean active = e == show;
            context.fill(x, y, x + CELL, y + CELL, active ? 0xFF3A6B58 : 0xE8242C36);
            context.fill(x, y, x + CELL, y + 2, color);
            context.fill(x, y, x + 2, y + CELL, color);
            context.drawTextWithShadow(textRenderer, String.valueOf(e.z), x + 2, y + 2, 0x8FA4B8);
            context.drawCenteredTextWithShadow(textRenderer, e.symbol, x + CELL / 2, y + 11, 0xFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer, e.zh.length() > 3 ? e.symbol : e.zh,
                    x + CELL / 2, y + 21, 0xB8D8C8);
        }

        // 镧系/锕系引导标记
        context.drawTextWithShadow(textRenderer, "§957–71", ox + 2 * (CELL + GAP), oy + 5 * (CELL + GAP) + 10, 0x9AA8B8);
        context.drawTextWithShadow(textRenderer, "§989–103", ox + 2 * (CELL + GAP), oy + 6 * (CELL + GAP) + 10, 0x9AA8B8);

        int infoY = oy + ROWS * (CELL + GAP) + 4;
        if (infoY > height - 54) infoY = height - 54;
        if (show != null) {
            context.drawCenteredTextWithShadow(textRenderer,
                    String.format(Locale.ROOT, "§b[%d %s %s] §f%.4f u §7| 第%d周期 第%d族 §7| %s",
                            show.z, show.symbol, show.zh, show.atomicMass(), show.period, show.group, show.category),
                    width / 2, infoY, 0xFFFFFF);
        }

        // 分类图例
        int lx = ox, ly = infoY + 14;
        for (String cat : CATEGORIES) {
            int color = categoryColor(cat);
            context.fill(lx, ly + 2, lx + 8, ly + 10, color);
            context.drawTextWithShadow(textRenderer, cat, lx + 11, ly, 0xB8C4D0);
            lx += 56;
        }
    }

    private static int categoryColor(String cat) {
        return switch (cat) {
            case "碱金属" -> 0xFFE06C75;
            case "碱土金属" -> 0xFFE5A04B;
            case "过渡金属" -> 0xFF6FB3D2;
            case "后过渡金属" -> 0xFF7FC8A9;
            case "类金属" -> 0xFFB49BE2;
            case "非金属" -> 0xFF61C554;
            case "卤素" -> 0xFFE8D45A;
            case "稀有气体" -> 0xFFB078E0;
            case "镧系" -> 0xFF5CB8B2;
            case "锕系" -> 0xFFD47FA6;
            default -> 0xFF8899AA;
        };
    }

    @Override
    public boolean shouldCloseOnEsc() { return true; }
}
