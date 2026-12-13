package com.owner.techdemo.ponder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/**
 * 客户端入口 —— 实现 Create 风格的"思索"交互：
 * 仅当手持模组物品（在物品栏/主手拿着）时，长按 W 键填满进度才弹出教程书。
 * 单纯准星指向方块不再触发——必须手里拿着该模组的物品。
 */
public class TechDemoClient implements ClientModInitializer {

    private static final KeyBinding PONDER_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.starcoretech.ponder", InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_W, "category.starcoretech.ponder"));

    private int holdTicks = 0;
    private static final int REQUIRED_TICKS = 40; // 2 秒长按
    private String lastTargetKey = "";

    @Override
    public void onInitializeClient() {
        // Alpha 4: 注册多方块工厂 GUI 客户端界面
        net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry.register(
                com.owner.techdemo.alpha4.TechDemoIds.FACTORY_SCREEN_HANDLER,
                com.owner.techdemo.alpha4.gui.FactoryScreen::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MinecraftClient mc = client;
            if (mc.player == null || mc.world == null) { holdTicks = 0; return; }

            // 解析当前"可思索"目标：仅手持模组物品
            String target = resolveTarget(mc);
            if (target == null) { holdTicks = 0; lastTargetKey = ""; return; }

            // 目标切换则重置进度
            if (!target.equals(lastTargetKey)) { holdTicks = 0; lastTargetKey = target; }

            if (PONDER_KEY.isPressed()) {
                holdTicks++;
                // 思索时锁定移动：长按 W 会和前进冲突，清掉输入避免玩家一边看教程一边掉坑
                mc.player.input.movementForward = 0;
                mc.player.input.movementSideways = 0;
                // 显示进度条（actionbar）
                int pct = Math.min(100, holdTicks * 100 / REQUIRED_TICKS);
                mc.player.sendMessage(net.minecraft.text.Text.literal(
                        "§b[思索] §f正在思考 " + target + " ... " + pct + "%"), true);
                if (holdTicks >= REQUIRED_TICKS) {
                    holdTicks = 0;
                    ItemStack book = PonderRegistry.bookFor(target);
                    mc.player.useBook(book, net.minecraft.util.Hand.MAIN_HAND);
                }
            } else {
                holdTicks = 0;
            }
        });
    }

    /** 只解析手持的模组物品；准星指向方块不再触发（按主人要求：只有物品栏里拿着才生效） */
    private static String resolveTarget(MinecraftClient mc) {
        ItemStack held = mc.player.getMainHandStack();
        if (!held.isEmpty()) {
            net.minecraft.util.Identifier id = net.minecraft.registry.Registries.ITEM.getId(held.getItem());
            if (id.getNamespace().equals("starcoretech")) return id.getPath();
        }
        return null;
    }
}
