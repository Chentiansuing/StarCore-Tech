package com.owner.techdemo.ponder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

/**
 * 客户端入口 —— 171a 修复 Ponder 交互：
 *  1) W 键与前进冲突 → 改用 U 键（Create 同款），不再清零移动输入。
 *  2) 手持物品 / 看向方块都能触发 → 双目标解析。
 *  3) 文字书没用 → 打开 Create 风格的 3D 场景演示 PonderScreen。
 */
public class TechDemoClient implements ClientModInitializer {

    private static final KeyBinding PONDER_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.ponder", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_U, "category.starcoretech.ponder"));

    /** 1.2.1 prerelease 2: O 键打开配置菜单（含联系作者入口） */
    private static final KeyBinding CONFIG_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.config", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_O, "category.starcoretech.ponder"));

    private int holdTicks = 0;
    private static final int REQUIRED_TICKS = 8; // 0.4 秒长按，更跟手
    private String lastTargetKey = "";
    private boolean conflictWarned = false;
    private int lastPct = -1;

    @Override
    public void onInitializeClient() {
        // Alpha 4: 注册多方块工厂 GUI 客户端界面
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.alpha4.TechDemoIds.FACTORY_SCREEN_HANDLER,
                com.owner.techdemo.alpha4.gui.FactoryScreen::new);

        // 1.2 Beta 1: 工业冶炼厂 GUI
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.frontier.FrontierIds.SMELTER_SCREEN_HANDLER,
                com.owner.techdemo.frontier.gui.SmelterScreen::new);

        // 1.2 Beta 1 build20a: 中央控制台 GUI（粒子见下方统一引擎）
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.control.ControlIds.CONSOLE_SCREEN_HANDLER,
                com.owner.techdemo.control.gui.ConsoleScreen::new);

        // 1.2 Beta 1.1 build83a: 请求终端 GUI
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.loginet.LogiNetIds.TERMINAL_SCREEN_HANDLER,
                com.owner.techdemo.loginet.gui.TerminalScreen::new);

        // 1.3 build101b: 全面电脑系统 GUI
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.computer.ComputerIds.CORE_SCREEN_HANDLER,
                com.owner.techdemo.computer.gui.ComputerScreen::new);

        // 1.2.1 prerelease 1: 统一可视化粒子引擎 —— 把原先 6 个各自盲扫
        // 玩家周围立方体的粒子类（动态机械/蒸汽/高速马达/监控/物流/无线能量）
        // 合并为单次扫描，坐标 Mutable 复用，消除每秒数十万次临时对象分配。
        com.owner.techdemo.particle.UnifiedParticleEngine.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MinecraftClient mc = client;
            // 1.2.1 prerelease 2: O 键打开配置菜单（按下沿触发，界面打开时不处理 Ponder）
            if (CONFIG_KEY.wasPressed()) {
                mc.setScreen(new com.owner.techdemo.config.gui.ConfigScreen());
            }
            if (mc.player == null || mc.world == null || mc.currentScreen != null) { holdTicks = 0; return; }

            // 键位冲突守卫：旧 options.txt 若仍把 Ponder 绑在 W（前进），
            // 绝不让长按思索吞掉前进输入；此时直接跳过 Ponder 逻辑，等玩家改回 U 生效。
            if (PONDER_KEY.getBoundKeyTranslationKey().equals(mc.options.forwardKey.getBoundKeyTranslationKey())) {
                holdTicks = 0;
                lastTargetKey = "";
                if (!conflictWarned) {
                    conflictWarned = true;
                    mc.player.sendMessage(net.minecraft.text.Text.literal(
                            "\u00a7e[思索] 键位与前进冲突，请在「选项 \u2192 控制设置 \u2192 星核科技 \u00b7 思索」改到 U 键"), false);
                }
                return;
            }
            conflictWarned = false;

            // 解析当前"可思索"目标：仅手持模组物品
            String target = resolveTarget(mc);
            if (target == null) { holdTicks = 0; lastTargetKey = ""; return; }

            // 目标切换则重置进度
            if (!target.equals(lastTargetKey)) { holdTicks = 0; lastTargetKey = target; }

            if (PONDER_KEY.isPressed()) {
                holdTicks++;
                int pct = Math.min(100, holdTicks * 100 / REQUIRED_TICKS);
                // 只在 25% 台阶刷新行动栏，避免每 tick 刷屏抖动
                if (pct != lastPct && (pct % 25 == 0)) {
                    lastPct = pct;
                    mc.player.sendMessage(net.minecraft.text.Text.literal(
                            "§b[思索] §f" + target + " ... " + pct + "%"), true);
                }
                if (holdTicks >= REQUIRED_TICKS) {
                    holdTicks = 0;
                    lastPct = -1;
                    PonderScreen.open(target); // 3D 场景演示，替代文字书
                }
            } else {
                holdTicks = 0;
                lastPct = -1;
            }
        });
    }

    /** 优先手持模组物品；否则准星指向模组方块。两种都能触发。 */
    private static String resolveTarget(MinecraftClient mc) {
        ItemStack held = mc.player.getMainHandStack();
        if (!held.isEmpty()) {
            Identifier id = Registries.ITEM.getId(held.getItem());
            if (id.getNamespace().equals("starcoretech") && PonderRegistry.has(id.getPath())) {
                return id.getPath();
            }
        }
        HitResult hit = mc.crosshairTarget;
        if (hit instanceof BlockHitResult bhr) {
            Block b = mc.world.getBlockState(bhr.getBlockPos()).getBlock();
            Identifier id = Registries.BLOCK.getId(b);
            if (id.getNamespace().equals("starcoretech") && PonderRegistry.has(id.getPath())) {
                return id.getPath();
            }
        }
        return null;
    }
}
