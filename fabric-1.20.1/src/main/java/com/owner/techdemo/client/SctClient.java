package com.owner.techdemo.client;

import com.owner.techdemo.eula.SctEula;
import com.owner.techdemo.tutorial.SctTutorial;
import com.owner.techdemo.tutorial.SctTutorialScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * 1.3-prerelease1 — 客户端统一入口（Ponder 已移除）。
 *
 * <p>保留全部 GUI 与粒子引擎注册；新增 EULA 门禁（见 TitleScreenMixin）、
 * 游戏内教程（首次进世界自动弹出 + H 键 + /starcoremain tutorial）与 O 键配置菜单。
 */
public class SctClient implements ClientModInitializer {

    private static final KeyBinding CONFIG_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.config", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_O, "category.starcoretech.main"));

    private static final KeyBinding TUTORIAL_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.tutorial", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_H, "category.starcoretech.main"));

    private static final KeyBinding PERIODIC_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.periodic", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_Y, "category.starcoretech.main"));

    private static final KeyBinding TODO_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.todo", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_T, "category.starcoretech.main"));

    private static final KeyBinding ABOUT_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.about", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_B, "category.starcoretech.main"));

    private static final KeyBinding RT_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.rt", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_R, "category.starcoretech.main"));

    @Override
    public void onInitializeClient() {
        // Alpha 4: 注册多方块工厂 GUI 客户端界面
        ScreenRegistry.register(
                com.owner.techdemo.alpha4.TechDemoIds.FACTORY_SCREEN_HANDLER,
                com.owner.techdemo.alpha4.gui.FactoryScreen::new);

        // 1.2 Beta 1: 工业冶炼厂 GUI
        ScreenRegistry.register(
                com.owner.techdemo.frontier.FrontierIds.SMELTER_SCREEN_HANDLER,
                com.owner.techdemo.frontier.gui.SmelterScreen::new);

        // 1.2 Beta 1 build20a: 中央控制台 GUI
        ScreenRegistry.register(
                com.owner.techdemo.control.ControlIds.CONSOLE_SCREEN_HANDLER,
                com.owner.techdemo.control.gui.ConsoleScreen::new);

        // 1.2 Beta 1.1 build83a: 请求终端 GUI
        ScreenRegistry.register(
                com.owner.techdemo.loginet.LogiNetIds.TERMINAL_SCREEN_HANDLER,
                com.owner.techdemo.loginet.gui.TerminalScreen::new);

        // 1.3 build101b: 全面电脑系统 GUI
        ScreenRegistry.register(
                com.owner.techdemo.computer.ComputerIds.CORE_SCREEN_HANDLER,
                com.owner.techdemo.computer.gui.ComputerScreen::new);

        // 1.2.1 prerelease 1: 统一可视化粒子引擎
        com.owner.techdemo.particle.UnifiedParticleEngine.register();

        // /starcoremain tutorial 的客户端接收端
        ClientPlayNetworking.registerGlobalReceiver(SctTutorial.PACKET,
                (client, handler, buf, sender) -> client.execute(() -> client.setScreen(new SctTutorialScreen())));

        // 首次进世界自动展示游戏内教程
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (SctEula.shouldShowTutorial()) {
                SctEula.markTutorialSeen();
                client.execute(() -> client.setScreen(new SctTutorialScreen()));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (CONFIG_KEY.wasPressed()) {
                client.setScreen(new com.owner.techdemo.config.gui.ConfigScreen());
            }
            if (TUTORIAL_KEY.wasPressed() && client.player != null) {
                client.setScreen(new SctTutorialScreen());
            }
            if (PERIODIC_KEY.wasPressed() && client.player != null) {
                client.setScreen(new SctPeriodicTableScreen());
            }
            if (TODO_KEY.wasPressed() && client.player != null) {
                client.setScreen(new SctTodoScreen());
            }
            if (ABOUT_KEY.wasPressed()) {
                client.setScreen(new SctAboutScreen());
            }
            if (RT_KEY.wasPressed() && client.player != null) {
                client.setScreen(new SctRtPreviewScreen());
            }
        });
    }
}
