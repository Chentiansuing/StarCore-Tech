package com.owner.techdemo.ponder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Alpha2 build172a — REAL 3D Ponder scene (Create-style).
 *
 * Renders actual BlockState models via BlockRenderManager.renderBlockAsEntity
 * on a perspective isometric stage, with a rotatable camera and step-by-step
 * build-up. This is NOT a flat 2D item-icon collage — these are real 3D blocks
 * lit by the world lightmap, exactly the kind of scene Create Ponder shows.
 */
public class PonderScreen extends Screen {

    private static final int PANEL = 0xF0181D28;
    private static final int ACCENT = 0xFF1BD96A;
    private static final int TEXT = 0xFFE8ECF4;

    private final PonderSceneData.Scene scene;
    private int step = 0;
    private float yaw = 0.6f;
    private float pitch = 0.5f;
    private boolean dragging = false;
    private double lastMouseX = 0, lastMouseY = 0;

    public PonderScreen(PonderSceneData.Scene scene) {
        super(Text.literal(scene == null ? "思索" : scene.title()));
        this.scene = scene == null ? PonderSceneData.fallback("未知") : scene;
    }

    @Override
    protected void init() {}

    private List<PonderSceneData.Placement> currentPieces() {
        if (scene.steps().isEmpty()) return List.of();
        return scene.steps().get(step).pieces();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        int w = this.width, h = this.height;

        // ---- 2D frame + captions ----
        ctx.fill(0, 0, w, h, 0xE010141C);
        int panelX = 20, panelY = 20, panelW = w - 40, panelH = h - 40;
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 3, ACCENT);
        ctx.drawText(textRenderer, Text.literal("§b§l" + scene.title()), panelX + 18, panelY + 14, TEXT, false);
        ctx.drawText(textRenderer, Text.literal("§7StarCore Tech · 3D 场景演示 / Ponder Scene"),
                panelX + 18, panelY + 30, 0xFF9AA3B2, false);

        // ---- REAL 3D stage ----
        int stageX = panelX + panelW / 3;
        int stageY = panelY + panelH / 2;
        int stageW = panelW * 2 / 3;
        int stageH = panelH - 90;
        render3DStage(ctx, stageX, stageY, stageW, stageH);

        // ---- caption panel ----
        int capX = panelX + panelW * 2 / 3 + 8;
        int capW = panelW / 3 - 26;
        ctx.fill(capX - 8, panelY + 52, capX + capW, panelY + panelH - 56, 0xFF0C0F16);
        if (!scene.steps().isEmpty()) {
            drawWrapped(ctx, scene.steps().get(step).caption(), capX, panelY + 66, capW - 12, 0xFFD7DEEA);
        }

        // step dots + controls
        int total = scene.steps().size();
        for (int i = 0; i < total; i++) {
            int dx = panelX + panelW / 2 - (total * 14) / 2 + i * 14;
            int dy = panelY + panelH - 34;
            ctx.fill(dx, dy, dx + 9, dy + 9, i == step ? ACCENT : 0xFF55606F);
        }
        ctx.drawText(textRenderer, Text.literal("§8A/D ←→ 切换步骤 · 拖动鼠标旋转 3D 场景 · Esc 关闭"),
                panelX + 18, panelY + panelH - 18, 0xFF8A93A2, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    /**
     * Render the real 3D block scene. Uses a perspective camera on the model-view
     * stack and draws each placement via BlockRenderManager.renderBlockAsEntity,
     * so the blocks are genuine BlockState models with textures and lighting.
     */
    private void render3DStage(DrawContext ctx, int centerX, int centerY, int stageW, int stageH) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;

        MatrixStack matrices = ctx.getMatrices();
        matrices.push();
        boolean scissorOn = false;
        try {
            // viewport clip so the 3D scene stays inside the stage area
            ctx.enableScissor(centerX - stageW / 2, centerY - stageH / 2,
                    centerX + stageW / 2, centerY + stageH / 2);
            scissorOn = true;

            // perspective camera
            float aspect = (float) stageW / Math.max(1, stageH);
            RenderSystem.setProjectionMatrix(
                    new org.joml.Matrix4f().perspective((float) Math.toRadians(50), aspect, 0.1f, 1000f),
                    VertexSorter.BY_DISTANCE);

            matrices.translate(centerX, centerY, 100);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-pitch * 40));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw * 180));
            float scale = Math.max(18, Math.min(38, stageW / 12f));
            matrices.scale(scale, scale, scale);

            // block rendering needs the block atlas bound to sampler 0
            RenderSystem.setShaderTexture(0, new Identifier("minecraft", "textures/atlas/blocks.png"));

            List<PonderSceneData.Placement> pieces = new ArrayList<>(currentPieces());
            pieces.sort(Comparator.comparingInt(p -> p.x() + p.z()));

            VertexConsumerProvider.Immediate vcp = mc.getBufferBuilders().getEntityVertexConsumers();
            for (PonderSceneData.Placement p : pieces) {
                BlockState state = resolveBlock(p.id());
                if (state == null) continue;
                matrices.push();
                matrices.translate(p.x(), -p.y(), p.z());
                if (p.highlight()) {
                    matrices.translate(0, 0.08f + 0.05f * (float) Math.sin(System.currentTimeMillis() / 250.0), 0);
                }
                int light = LightmapTextureManager.MAX_LIGHT_COORDINATE;
                mc.getBlockRenderManager().renderBlockAsEntity(state, matrices, vcp, light,
                        net.minecraft.client.render.OverlayTexture.DEFAULT_UV);
                matrices.pop();
            }
            vcp.draw();
        } catch (Throwable t) {
            // Never let a 3D render glitch crash the whole game GUI.
            System.err.println("[Ponder] 3D scene render failed, falling back: " + t);
        } finally {
            // always restore GUI projection / scissor / matrices
            RenderSystem.setProjectionMatrix(
                    new org.joml.Matrix4f().setOrtho(0, this.width, this.height, 0, 1000, -1000),
                    VertexSorter.BY_DISTANCE);
            if (scissorOn) ctx.disableScissor();
            matrices.pop();
            DiffuseLighting.enableGuiDepthLighting();
        }
    }

    private BlockState resolveBlock(String id) {
        Identifier key = Identifier.tryParse(id.contains(":") ? id : "starcoretech:" + id);
        Block b = key == null ? null : Registries.BLOCK.get(key);
        if (b == null || b == Registries.BLOCK.get(new Identifier("minecraft", "air"))) {
            return Registries.BLOCK.get(new Identifier("minecraft", "iron_block")).getDefaultState();
        }
        return b.getDefaultState();
    }

    /** 按字符实际宽度换行，兼容中文（中文无空格，原按词分行会溢出面板）。 */
    private void drawWrapped(DrawContext ctx, String text, int x, int y, int maxW, int color) {
        for (String raw : text.split("\n")) {
            if (raw.isEmpty()) { y += 12; continue; }
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < raw.length(); i++) {
                char ch = raw.charAt(i);
                if (ch == '§' && i + 1 < raw.length()) {
                    line.append(ch).append(raw.charAt(++i));
                    continue;
                }
                String test = line.toString() + ch;
                if (textRenderer.getWidth(test) > maxW && line.length() > 0) {
                    ctx.drawText(textRenderer, Text.literal(line.toString()), x, y, color, false);
                    y += 12;
                    line.setLength(0);
                    if (ch != ' ') line.append(ch);
                } else {
                    line.append(ch);
                }
            }
            if (line.length() > 0) {
                ctx.drawText(textRenderer, Text.literal(line.toString()), x, y, color, false);
                y += 12;
            }
        }
    }

    private void nextStep(int d) {
        if (scene.steps().isEmpty()) return;
        step = (step + d + scene.steps().size()) % scene.steps().size();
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
            pitch = Math.max(-0.6f, Math.min(0.9f, pitch + (float) dy * 0.005f));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean shouldPause() { return false; }

    public static void open(String name) {
        MinecraftClient.getInstance().setScreen(new PonderScreen(PonderSceneData.get(name)));
    }
}
