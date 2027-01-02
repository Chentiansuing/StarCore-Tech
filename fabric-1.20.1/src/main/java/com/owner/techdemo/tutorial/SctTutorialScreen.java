package com.owner.techdemo.tutorial;

import com.owner.techdemo.BuildInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.List;

/**
 * 1.3-prerelease1 — 低门槛游戏内教程（替代 Ponder）。
 *
 * <p>首次进入世界自动展示，之后按 H 键、/starcoremain tutorial 或配置菜单均可随时重开。
 * 无长按、无多键组合、无独立索引书：4 页看完即可上手。
 */
public class SctTutorialScreen extends Screen {

    private static final int PANEL_W = 560;
    private static final int PANEL_H = 330;
    private static final int LINE_H = 14;

    private static final String[] TITLES = {
            "欢迎 · WCCE 纯科技",
            "三步上手 · 零门槛",
            "四网与 SI 单位",
            "命令与帮助"
    };

    private static final String[][] PAGES = {
            {
                    "§b" + BuildInfo.ALIAS + " — " + BuildInfo.TAGLINE,
                    "",
                    "§fStarCore Comprehensive 是纯科技与工业自动化大型模组：",
                    "  §a零魔法 · 零奇幻 · 零玄学§f，所有方块、配方与数值",
                    "  都落到真实工程原理与 SI 单位上。",
                    "",
                    "§e本版本：" + BuildInfo.display(),
                    "§7共 " + BuildInfo.BLOCKS + " 个方块/物品 + " + BuildInfo.RECIPES + " 条配方，支持 " + BuildInfo.LANGUAGES + " 种语言。",
                    "",
                    "§7Ponder 已移除；本教程即官方上手指引。",
                    "§7以后随时按 §nH§7 或输入 §n/starcoremain tutorial§7 重开。"
            },
            {
                    "§e① 供电",
                    "  §f先放一台发电设备（电池 / 蒸汽机 / 交流发电机），",
                    "  或直接接 §b市电插座§f；模式无需复杂前置步骤。",
                    "",
                    "§e② 放机器与机壳",
                    "  §f放置加工机器、传送带或 Beta 4 传动设备；",
                    "  Create 风格的 §b传动机壳 / 齿轮机壳§f 可用于厂房搭建。",
                    "",
                    "§e③ 连接与查看",
                    "  §f用传动轴、传送带、管线或电线连接；",
                    "  §b普通右键§f看实时轴功率 / 扭矩 / 转速 / 温度，",
                    "  §b潜行右键§f启停；投入对应金属材料即自动加工精密件。",
                    "",
                    "§a不用背配方表，也不用先跑一长串命令。"
            },
            {
                    "§e四张网络，自动求解",
                    "  §b市电网§f — 电压 / 电流 / 功率（V / A / W）",
                    "  §b流体网§f — 冷却液与工艺介质（kg/s）",
                    "  §b热网§f — 热流与焓降（W / kW，P = ṁ·Δh·η）",
                    "  §b工厂网§f — 物流、订单与调度",
                    "",
                    "§e动力与热力单位速查",
                    "  §f扭矩 N·m · 角速度 rad/s · 转速 RPM · 功率 W/kW/MW",
                    "  §f转动惯量 kg·m² · 比热 kJ/(kg·K) · 压力 Pa/bar",
                    "  §f换算：1 PS = 735.49875 W · 1 bar = 100 kPa",
                    "",
                    "§7输入 §n/starcoremain beta4 units§7 查看完整单位表。"
            },
            {
                    "§e常用命令（全部挂在 /starcoremain）",
                    "  §f/starcoremain help         命令总目录",
                    "  §f/starcoremain version      版本与阶段",
                    "  §f/starcoremain beta4 units  动力/热力单位表",
                    "  §f/starcoremain beta4 shaft 42 600   轴功率计算",
                    "  §f/starcoremain beta4 status  当前工位状态",
                    "",
                    "§e游戏内入口",
                    "  §f§nH§f 键 — 打开本教程",
                    "  §f§nO§f 键 — 配置菜单（含「联系作者」与教程入口）",
                    "",
                    "§7官网与更新说明见项目仓库；祝建造顺利，喵～"
            }
    };

    private int page = 0;

    public SctTutorialScreen() {
        super(Text.literal("StarCore Comprehensive · 游戏内教程"));
    }

    @Override
    protected void init() {
        int px = (width - PANEL_W) / 2;
        int py = (height - PANEL_H) / 2;
        int by = py + PANEL_H - 36;

        addDrawableChild(ButtonWidget.builder(Text.literal("§7← 上一页"), b -> turn(-1))
                .dimensions(px + 20, by, 110, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§a下一页 →"), b -> turn(1))
                .dimensions(px + PANEL_W - 130, by, 110, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("§c关闭"), b -> MinecraftClient.getInstance().setScreen(null))
                .dimensions(px + (PANEL_W - 120) / 2, by, 120, 22).build());
    }

    private void turn(int delta) {
        page = Math.max(0, Math.min(TITLES.length - 1, page + delta));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT) { turn(1); return true; }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT) { turn(-1); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        int px = (width - PANEL_W) / 2;
        int py = (height - PANEL_H) / 2;

        ctx.fill(px, py, px + PANEL_W, py + PANEL_H, 0xFF0F1420);
        ctx.fill(px + 1, py + 1, px + PANEL_W - 1, py + PANEL_H - 1, 0xFF1A2233);
        ctx.drawBorder(px, py, PANEL_W, PANEL_H, 0xFF3A5A88);

        ctx.drawCenteredTextWithShadow(textRenderer, "§bStarCore Comprehensive · 游戏内教程", width / 2, py + 12, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "§7第 " + (page + 1) + " / " + TITLES.length
                + " 页 · " + TITLES[page], width / 2, py + 28, 0x99AACC);
        ctx.fill(px + 20, py + 44, px + PANEL_W - 20, py + 45, 0xFF3A5A88);

        int y = py + 56;
        for (String raw : PAGES[page]) {
            List<OrderedText> wrapped = textRenderer.wrapLines(Text.literal(raw.isEmpty() ? " " : raw), PANEL_W - 40);
            for (OrderedText line : wrapped) {
                ctx.drawTextWithShadow(textRenderer, line, px + 20, y, 0xDCE4F2);
                y += LINE_H;
            }
        }

        ctx.drawCenteredTextWithShadow(textRenderer, "§8← → 翻页 · H 键随时重开 · /starcoremain tutorial",
                width / 2, py + PANEL_H - 50, 0x8899AA);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
