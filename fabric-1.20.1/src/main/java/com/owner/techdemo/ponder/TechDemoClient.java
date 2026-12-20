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

    private int holdTicks = 0;
    private static final int REQUIRED_TICKS = 10; // 0.5 秒长按
    private String lastTargetKey = "";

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

        // 1.2 Beta 1 build20a: 动态机械可视化粒子
        com.owner.techdemo.frontier2.Frontier2Particles.register();

        // 1.2 Beta 1 build64a: 蒸汽动力可视化粒子
        com.owner.techdemo.steampower.SteamPowerParticles.register();

        // 1.2 Beta 1 build109a: 高速马达可视化粒子
        com.owner.techdemo.highspeed.HighSpeedParticles.register();

        // 1.2 Beta 1.1 build30a: 中央控制台 GUI + 监控粒子
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.control.ControlIds.CONSOLE_SCREEN_HANDLER,
                com.owner.techdemo.control.gui.ConsoleScreen::new);
        com.owner.techdemo.control.ControlParticles.register();

        // 1.2 Beta 1.1 build83a: 请求终端 GUI + 物流粒子
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.loginet.LogiNetIds.TERMINAL_SCREEN_HANDLER,
                com.owner.techdemo.loginet.gui.TerminalScreen::new);
        com.owner.techdemo.loginet.LogiNetParticles.register();

        // 1.2 Beta 1.1 build254a: 无线能量束可视化粒子
        com.owner.techdemo.wep.WepParticles.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MinecraftClient mc = client;
            if (mc.player == null || mc.world == null || mc.currentScreen != null) { holdTicks = 0; return; }

            // 解析当前"可思索"目标：仅手持模组物品
            String target = resolveTarget(mc);
            if (target == null) { holdTicks = 0; lastTargetKey = ""; return; }

            // 目标切换则重置进度
            if (!target.equals(lastTargetKey)) { holdTicks = 0; lastTargetKey = target; }

            if (PONDER_KEY.isPressed()) {
                holdTicks++;
                int pct = Math.min(100, holdTicks * 100 / REQUIRED_TICKS);
                mc.player.sendMessage(net.minecraft.text.Text.literal(
                        "§b[思索] §f" + target + " ... " + pct + "%"), true);
                if (holdTicks >= REQUIRED_TICKS) {
                    holdTicks = 0;
                    PonderScreen.open(target); // 3D 场景演示，替代文字书
                }
            } else {
                holdTicks = 0;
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
