package com.owner.techdemo.ponder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Alpha2 build171a — Create-style Ponder scene screen.
 *
 * Renders an isometric stage with actual in-mod items as "blocks", shown step
 * by step with captions. A/D or arrow keys switch steps; mouse drag rotates
 * the stage; Esc closes. This replaces the old plain written-book tutorials.
 */
public class PonderScreen extends Screen {

    private static final int BG = 0xE010141C;
    private static final int PANEL = 0xF0181D28;
    private static final int ACCENT = 0xFF1BD96A;
    private static final int TEXT = 0xFFE8ECF4;

    private final PonderSceneData.Scene scene;
    private int step = 0;
    private float yaw = 0.35f;
    private boolean dragging = false;
    private int lastMouseX = 0;

    public PonderScreen(PonderSceneData.Scene scene) {
        super(Text.literal(scene == null ? "思索" : scene.title()));
        this.scene = scene == null ? PonderSceneData.fallback("未知") : scene;
    }

    @Override
    protected void init() {
        // no buttons; keyboard + drag driven, like Create's ponder overlay
    }

    private List<PonderSceneData.Placement> currentPieces() {
        if (scene.steps().isEmpty()) return List.of();
        return scene.steps().get(step).pieces();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx);
        int w = this.width, h = this.height;

        // full dark overlay with subtle panel
        ctx.fill(0, 0, w, h, BG);
        int panelX = 24, panelY = 24, panelW = w - 48, panelH = h - 48;
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 3, ACCENT);

        // header
        ctx.drawText(textRenderer, Text.literal("§b§l" + scene.title()),
                panelX + 20, panelY + 14, TEXT, false);
        ctx.drawText(textRenderer, Text.literal("§7StarCore Tech · 思索场景 / Ponder Scene"),
                panelX + 20, panelY + 30, 0xFF9AA3B2, false);

        // ---- isometric stage ----
        int cx = panelX + panelW / 3;
        int cy = panelY + panelH / 2 + 20;
        float s = Math.min(28, panelW / 22f);
        drawStage(ctx, cx, cy, s);

        // ---- caption panel (right side) ----
        int capX = panelX + panelW * 2 / 3 + 10;
        int capW = panelW / 3 - 30;
        ctx.fill(capX - 8, panelY + 52, capX + capW, panelY + panelH - 60, 0xFF0C0F16);
        if (!scene.steps().isEmpty()) {
            String caption = scene.steps().get(step).caption();
            drawWrapped(ctx, caption, capX, panelY + 66, capW - 16, 0xFFD7DEEA);
        }

        // step indicator dots
        int total = scene.steps().size();
        for (int i = 0; i < total; i++) {
            int dx = panelX + panelW / 2 - (total * 14) / 2 + i * 14;
            int dy = panelY + panelH - 40;
            ctx.fill(dx, dy, dx + 9, dy + 9, i == step ? ACCENT : 0xFF55606F);
        }

        // controls hint
        ctx.drawText(textRenderer, Text.literal("§8A / D 或 ← → 切换步骤　·　拖动鼠标旋转视角　·　Esc 关闭"),
                panelX + 20, panelY + panelH - 22, 0xFF8A93A2, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    /** Draw the isometric floor grid and the placed item "blocks". */
    private void drawStage(DrawContext ctx, int cx, int cy, float s) {
        // floor grid
        int GRID = 3;
        for (int gx = -GRID; gx <= GRID; gx++) {
            int x1 = cx + (int) ((gx - GRID) * s * cos(yaw));
            int z1 = cy + (int) ((gx - GRID) * s * sin(yaw) * 0.5f);
            int x2 = cx + (int) ((gx + GRID) * s * cos(yaw));
            int z2 = cy + (int) ((gx + GRID) * s * sin(yaw) * 0.5f);
            ctx.fill(x1, z1, x2 + 1, z1 + 1, 0xFF2A3040);
        }
        // draw pieces sorted back-to-front by z then x
        List<PonderSceneData.Placement> pieces = new java.util.ArrayList<>(currentPieces());
        pieces.sort((a, b) -> {
            int da = a.x() + a.z(), db = b.x() + b.z();
            return Integer.compare(da, db);
        });
        for (PonderSceneData.Placement p : pieces) {
            ItemStack stack = resolve(p.id());
            float wx = p.x() * cos(yaw) - p.z() * sin(yaw);
            float wz = p.x() * sin(yaw) + p.z() * cos(yaw);
            int px = cx + (int) (wx * s) - 8;
            int py = cy + (int) (wz * s * 0.5f) - (int) (p.y() * s) - 16;
            if (p.highlight()) {
                ctx.fill(px - 4, py - 4, px + 20, py + 20, 0x551BD96A);
            }
            ctx.drawItem(stack, px, py);
        }
    }

    private static float cos(float a) { return (float) Math.cos(a); }
    private static float sin(float a) { return (float) Math.sin(a); }

    private ItemStack resolve(String id) {
        Identifier key = Identifier.tryParse(id.contains(":") ? id : "starcoretech:" + id);
        Item item = key == null ? null : Registries.ITEM.get(key);
        if (item == null || item == Registries.ITEM.get(Identifier.tryParse("minecraft:air"))) {
            return new ItemStack(net.minecraft.item.Items.REDSTONE_BLOCK);
        }
        return new ItemStack(item);
    }

    private void drawWrapped(DrawContext ctx, String text, int x, int y, int maxW, int color) {
        for (String raw : text.split("\n")) {
            if (raw.isEmpty()) { y += 12; continue; }
            StringBuilder line = new StringBuilder();
            for (String word : raw.split(" ")) {
                String test = line.length() == 0 ? word : line + " " + word;
                if (textRenderer.getWidth(test) > maxW && line.length() > 0) {
                    ctx.drawText(textRenderer, Text.literal(line.toString()), x, y, color, false);
                    y += 12; line.setLength(0); line.append(word);
                } else {
                    if (line.length() > 0) line.append(" ");
                    line.append(word);
                }
            }
            if (line.length() > 0) {
                ctx.drawText(textRenderer, Text.literal(line.toString()), x, y, color, false);
                y += 12;
            }
        }
    }

    private void nextStep(int delta) {
        if (scene.steps().isEmpty()) return;
        step = (step + delta + scene.steps().size()) % scene.steps().size();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_A || keyCode == GLFW.GLFW_KEY_LEFT) { nextStep(-1); return true; }
        if (keyCode == GLFW.GLFW_KEY_D || keyCode == GLFW.GLFW_KEY_RIGHT) { nextStep(1); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (button == 0) {
            yaw += (float) dx * 0.01f;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean shouldPause() { return false; }

    public static void open(String name) {
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.setScreen(new PonderScreen(PonderSceneData.get(name)));
    }
}
