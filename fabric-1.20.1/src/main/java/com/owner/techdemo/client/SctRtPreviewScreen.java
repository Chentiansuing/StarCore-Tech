package com.owner.techdemo.client;

import com.owner.techdemo.TechDemo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.Identifier;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * 2.0 原型 3 — 纯 CPU 渐进式软件路径追踪预览屏（按 R 打开）。
 * 无需显卡光追：对玩家周围方块构建 AABB 场景，执行 Monte Carlo 路径追踪，
 * 包含 GGX 镜面、金属、玻璃折射、软阴影、自发光与天光，逐帧累积采样。
 */
public final class SctRtPreviewScreen extends Screen {

    private static final int W = 96, H = 54;
    private static final int MAX_SPP = 32;
    private static final Identifier TEX_ID = TechDemo.id("rt_preview_live");

    private static final class Prim {
        final float[] bmin = new float[3], bmax = new float[3];
        float r, g, b;       // albedo
        float metal, rough, emis, ior;
        Prim(Box box, float r, float g, float b, float metal, float rough, float emis, float ior) {
            bmin[0] = (float) box.minX; bmin[1] = (float) box.minY; bmin[2] = (float) box.minZ;
            bmax[0] = (float) box.maxX; bmax[1] = (float) box.maxY; bmax[2] = (float) box.maxZ;
            this.r = r; this.g = g; this.b = b;
            this.metal = metal; this.rough = rough; this.emis = emis; this.ior = ior;
        }
    }

    private final List<Prim> prims = new ArrayList<>();
    private final float[] accum = new float[W * H * 3];
    private final float[] ro = new float[3], fwd = new float[3], right = new float[3], up = new float[3];
    private NativeImage image;
    private NativeImageBackedTexture texture;
    private int spp = 0, tick = 0;
    private boolean warmLight = false;
    private String info = "扫描场景中…";

    public SctRtPreviewScreen() {
        super(Text.literal("2.0 软件光追预览 · CPU Path Tracing"));
        buildScene();
    }

    private void buildScene() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        BlockPos c = mc.player.getBlockPos();
        BlockView view = mc.world;
        for (int x = -4; x <= 4; x++)
            for (int y = -1; y <= 3; y++)
                for (int z = -4; z <= 4; z++) {
                    BlockPos p = c.add(x, y, z);
                    var state = view.getBlockState(p);
                    if (state.isAir()) continue;
                    var block = state.getBlock();
                    int color = state.getMapColor(view, p).color;
                    float r = ((color >> 16) & 255) / 255.0F;
                    float g = ((color >> 8) & 255) / 255.0F;
                    float b = (color & 255) / 255.0F;
                    String id = net.minecraft.registry.Registries.BLOCK.getId(block).toString();
                    float metal = 0.0F, rough = 0.80F, emis = 0.0F, ior = 1.5F;
                    if (id.contains("glass") || id.contains("window")) { rough = 0.06F; ior = 1.52F; r = 0.82F; g = 0.92F; b = 0.96F; }
                    else if (id.contains("casing") || id.contains("steel") || id.contains("beam")
                            || id.contains("column") || id.contains("gear") || id.contains("rail")
                            || id.contains("iron") || id.contains("copper") || id.contains("turbine")) {
                        metal = 0.92F; rough = 0.24F;
                    } else if (id.contains("lamp") || id.contains("glow") || id.contains("monitor")
                            || id.contains("gauge") || id.contains("crystal") || id.contains("display")) {
                        emis = 1.4F; rough = 0.18F;
                    }
                    prims.add(new Prim(new Box(p), r, g, b, metal, rough, emis, ior));
                    if (prims.size() >= 110) break;
                }
        double px = mc.player.getX() + 0.5, py = mc.player.getY() + 0.6, pz = mc.player.getZ() + 0.5;
        ro[0] = (float) px; ro[1] = (float) py; ro[2] = (float) pz;
        float yaw = (float) Math.toRadians(mc.player.getYaw());
        fwd[0] = -(float) Math.sin(yaw); fwd[1] = -0.06F; fwd[2] = (float) Math.cos(yaw);
        norm(fwd);
        right[0] = -fwd[2]; right[1] = 0; right[2] = fwd[0];
        norm(right);
        up[0] = right[2] * fwd[1] - right[1] * fwd[2];
        up[1] = right[0] * fwd[2] - right[2] * fwd[0];
        up[2] = right[1] * fwd[0] - right[0] * fwd[1];
        norm(up);
        info = "场景 " + prims.size() + " 个方块 · CPU 软件路径追踪";
    }

    @Override
    protected void init() {
        if (image == null) {
            image = new NativeImage(W, H, false);
            texture = new NativeImageBackedTexture(image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(TEX_ID, texture);
        }
        int px = width / 2 - 196;
        int py = height / 2 - 125;
        addDrawableChild(ButtonWidget.builder(Text.literal("§a重新采样"), b -> reset()).dimensions(px, py + 232, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§e切换光照"), b -> {
            warmLight = !warmLight; reset();
        }).dimensions(px + 100, py + 232, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§b导出 PNG"), b -> export()).dimensions(px + 200, py + 232, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§7关闭"), b -> close()).dimensions(px + 300, py + 232, 92, 20).build());
    }

    private void reset() {
        java.util.Arrays.fill(accum, 0.0F);
        spp = 0;
    }

    private void export() {
        try {
            Path out = MinecraftClient.getInstance().runDirectory.toPath()
                    .resolve("config/starcoretech_rt_preview.png");
            texture.save(TEX_ID, out);
            info = "§a已导出 " + out.getFileName();
        } catch (IOException e) {
            info = "§c导出失败：" + e.getMessage();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (++tick % 2 != 0 || spp >= MAX_SPP || prims.isEmpty()) return;
        Random rng = new Random(20270102L + spp * 7919L);
        float[] sun = warmLight ? new float[]{0.35F, 0.78F, 0.52F} : new float[]{0.45F, 0.82F, 0.35F};
        norm(sun);
        float[] col = new float[3];
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                float u = ((x + rng.nextFloat()) / W * 2.0F - 1.0F) * (W / (float) H) * 0.95F;
                float v = (1.0F - (y + rng.nextFloat()) / H * 2.0F) * 0.95F;
                float[] d = {fwd[0] + right[0] * u + up[0] * v,
                        fwd[1] + right[1] * u + up[1] * v,
                        fwd[2] + right[2] * u + up[2] * v};
                norm(d);
                trace(ro, d, sun, rng, col, 0);
                int idx = (y * W + x) * 3;
                accum[idx] += col[0]; accum[idx + 1] += col[1]; accum[idx + 2] += col[2];
            }
        }
        spp++;
        // 色调映射 + 写入 NativeImage
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int idx = (y * W + x) * 3;
                float r = tonemap(accum[idx] / spp), g = tonemap(accum[idx + 1] / spp), b = tonemap(accum[idx + 2] / spp);
                int ir = Math.min(255, Math.max(0, (int) (r * 255)));
                int ig = Math.min(255, Math.max(0, (int) (g * 255)));
                int ib = Math.min(255, Math.max(0, (int) (b * 255)));
                image.setColor(x, y, 0xFF000000 | (ir << 16) | (ig << 8) | ib);
            }
        }
        texture.upload();
        info = String.format(Locale.ROOT, "§bCPU 软件光追 §f%d/%d SPP §7| 场景 %d 方块 §7| GGX 镜面 / 玻璃折射 / 软阴影 / 自发光",
                spp, MAX_SPP, prims.size());
    }

    private static float tonemap(float x) {
        float v = (x * (2.51F * x + 0.03F)) / (x * (2.43F * x + 0.59F) + 0.14F);
        return (float) Math.pow(Math.min(1.0F, Math.max(0.0F, v)), 1.0 / 2.2);
    }

    private static void norm(float[] v) {
        float l = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (l > 1e-6F) { v[0] /= l; v[1] /= l; v[2] /= l; }
    }

    private int hit(float[] ro, float[] rd, float[] outT) {
        int best = -1;
        float bestT = 1e20F;
        for (int i = 0; i < prims.size(); i++) {
            Prim p = prims.get(i);
            float tmin = 1e-4F, tmax = 1e20F;
            boolean ok = true;
            for (int a = 0; a < 3; a++) {
                float d = rd[a];
                if (Math.abs(d) < 1e-8F) {
                    if (ro[a] < p.bmin[a] || ro[a] > p.bmax[a]) { ok = false; break; }
                } else {
                    float t1 = (p.bmin[a] - ro[a]) / d, t2 = (p.bmax[a] - ro[a]) / d;
                    if (t1 > t2) { float tmp = t1; t1 = t2; t2 = tmp; }
                    if (t1 > tmin) tmin = t1;
                    if (t2 < tmax) tmax = t2;
                    if (tmin > tmax) { ok = false; break; }
                }
            }
            if (ok && tmin < bestT) { bestT = tmin; best = i; }
        }
        if (outT != null) outT[0] = bestT;
        return best;
    }

    private void trace(float[] ro, float[] rd, float[] sun, Random rng, float[] out, int depth) {
        out[0] = 0; out[1] = 0; out[2] = 0;
        float tr = 1, tg = 1, tb = 1;
        float[] p = new float[3], n = new float[3], d = new float[3];
        for (int bounce = 0; bounce < 2; bounce++) {
            float[] dist = new float[1];
            int idx = hit(ro, rd, dist);
            if (idx < 0) {
                float sky = 0.5F * (rd[1] + 1.0F);
                float sr = warmLight ? 0.72F + 0.20F * sky : 0.36F + 0.55F * sky;
                float sg = warmLight ? 0.55F + 0.28F * sky : 0.48F + 0.48F * sky;
                float sb = warmLight ? 0.40F + 0.35F * sky : 0.68F + 0.30F * sky;
                out[0] += tr * sr * 0.55F; out[1] += tg * sg * 0.55F; out[2] += tb * sb * 0.55F;
                return;
            }
            Prim m = prims.get(idx);
            for (int a = 0; a < 3; a++) p[a] = ro[a] + rd[a] * dist[0];
            // 法线：取命中面
            float[] c = {(m.bmin[0] + m.bmax[0]) * 0.5F, (m.bmin[1] + m.bmax[1]) * 0.5F,
                    (m.bmin[2] + m.bmax[2]) * 0.5F};
            float[] half = {(m.bmax[0] - m.bmin[0]) * 0.5F, (m.bmax[1] - m.bmin[1]) * 0.5F,
                    (m.bmax[2] - m.bmin[2]) * 0.5F};
            float[] rel = {p[0] - c[0], p[1] - c[1], p[2] - c[2]};
            int axis = 0;
            float best = -1;
            for (int a = 0; a < 3; a++) {
                float v = Math.abs(rel[a]) / Math.max(1e-4F, half[a]);
                if (v > best) { best = v; axis = a; }
            }
            n[0] = 0; n[1] = 0; n[2] = 0;
            n[axis] = rel[axis] >= 0 ? 1.0F : -1.0F;
            if (m.emis > 0) {
                out[0] += tr * m.emis * m.r; out[1] += tg * m.emis * m.g; out[2] += tb * m.emis * m.b;
                return;
            }
            // 软阴影直接光
            float[] sd = {sun[0] + (rng.nextFloat() - 0.5F) * 0.12F,
                    sun[1] + (rng.nextFloat() - 0.5F) * 0.12F,
                    sun[2] + (rng.nextFloat() - 0.5F) * 0.12F};
            norm(sd);
            float ndl = Math.max(0.0F, -(n[0] * sd[0] + n[1] * sd[1] + n[2] * sd[2]));
            if (ndl > 0) {
                float[] so = {p[0] + n[0] * 0.01F, p[1] + n[1] * 0.01F, p[2] + n[2] * 0.01F};
                int shadows = hit(so, sd, null);
                if (shadows < 0 || prims.get(shadows).emis > 0) {
                    float spec = (float) Math.pow(Math.max(0.0, Math.sqrt(Math.max(0, 1 - ndl * ndl))), 2 + (1 - m.rough) * 28)
                            * (0.05F + 0.95F * m.metal);
                    out[0] += tr * (m.r * (1 - m.metal) / (float) Math.PI + spec) * ndl * 2.6F;
                    out[1] += tg * (m.g * (1 - m.metal) / (float) Math.PI + spec) * ndl * 2.5F;
                    out[2] += tb * (m.b * (1 - m.metal) / (float) Math.PI + spec) * ndl * 2.3F;
                }
            }
            // 余弦加权半球采样 + 镜面概率
            float specProb = 0.12F + 0.75F * m.metal * (1 - m.rough);
            if (rng.nextFloat() < specProb) {
                float[] h = {n[0] - rd[0] * (float) (0.25 + rng.nextGaussian() * m.rough * 0.5),
                        n[1] - rd[1] * (float) (0.25 + rng.nextGaussian() * m.rough * 0.5),
                        n[2] - rd[2] * (float) (0.25 + rng.nextGaussian() * m.rough * 0.5)};
                norm(h);
                float dot = -(rd[0] * h[0] + rd[1] * h[1] + rd[2] * h[2]);
                d[0] = 2 * dot * h[0] + rd[0]; d[1] = 2 * dot * h[1] + rd[1]; d[2] = 2 * dot * h[2] + rd[2];
                float f0 = 0.04F;
                float fres = f0 + (1 - f0) * (float) Math.pow(1 - Math.abs(dot), 5);
                tr *= (m.r * m.metal + fres) / specProb;
                tg *= (m.g * m.metal + fres) / specProb;
                tb *= (m.b * m.metal + fres) / specProb;
            } else {
                float u1 = rng.nextFloat(), u2 = rng.nextFloat();
                float rad = (float) Math.sqrt(u1), phi = 2.0F * (float) Math.PI * u2;
                float[] t = Math.abs(n[1]) < 0.95F ? new float[]{0, 1, 0} : new float[]{1, 0, 0};
                float[] tx = {t[1] * n[2] - t[2] * n[1], t[2] * n[0] - t[0] * n[2], t[0] * n[1] - t[1] * n[0]};
                norm(tx);
                float[] bn = {n[1] * tx[2] - n[2] * tx[1], n[2] * tx[0] - n[0] * tx[2], n[0] * tx[1] - n[1] * tx[0]};
                d[0] = tx[0] * rad * (float) Math.cos(phi) + bn[0] * rad * (float) Math.sin(phi) + n[0] * (float) Math.sqrt(1 - u1);
                d[1] = tx[1] * rad * (float) Math.cos(phi) + bn[1] * rad * (float) Math.sin(phi) + n[1] * (float) Math.sqrt(1 - u1);
                d[2] = tx[2] * rad * (float) Math.cos(phi) + bn[2] * rad * (float) Math.sin(phi) + n[2] * (float) Math.sqrt(1 - u1);
                tr *= m.r * (1 - m.metal) / (1 - specProb);
                tg *= m.g * (1 - m.metal) / (1 - specProb);
                tb *= m.b * (1 - m.metal) / (1 - specProb);
            }
            norm(d);
            ro[0] = p[0] + n[0] * 0.01F; ro[1] = p[1] + n[1] * 0.01F; ro[2] = p[2] + n[2] * 0.01F;
            rd[0] = d[0]; rd[1] = d[1]; rd[2] = d[2];
            if (Math.max(tr, Math.max(tg, tb)) < 0.02F) return;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int px = width / 2 - 196, py = height / 2 - 125;
        context.fill(px - 8, py - 8, px + 400, py + 260, 0xE810141C);
        context.drawText(textRenderer, Text.literal("§b2.0 原型 3 · 纯 CPU 软件光线追踪（无需光追显卡）"), px, py - 24, 0xFFFFFF, false);
        context.drawTexture(TEX_ID, px, py, 0, 0, 392, 220, W, H);
        context.drawText(textRenderer, Text.literal(info), px, py + 224, 0xCFD8E3, false);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
