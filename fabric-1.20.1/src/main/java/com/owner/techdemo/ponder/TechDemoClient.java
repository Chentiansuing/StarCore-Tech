package com.owner.techdemo.ponder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

/**
 * 客户端入口 —— 实现 Create 风格的"思索"交互：
 * 准星指向模组方块/手持模组物品时，长按 W 键（可配置）填满进度后弹出教程书。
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

            // 解析当前"可思索"目标：优先准星方块，其次手持物品
            String target = resolveTarget(mc);
            if (target == null) { holdTicks = 0; lastTargetKey = ""; return; }

            // 目标切换则重置进度
            if (!target.equals(lastTargetKey)) { holdTicks = 0; lastTargetKey = target; }

            if (PONDER_KEY.isPressed()) {
                holdTicks++;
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

    /** 返回 (注册名, 显示名)，或 null */
    private static String resolveTarget(MinecraftClient mc) {
        // 1) 准星方块
        HitResult hit = mc.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK && mc.world != null) {
            BlockHitResult bhr = (BlockHitResult) hit;
            net.minecraft.block.BlockState st = mc.world.getBlockState(bhr.getBlockPos());
            net.minecraft.util.Identifier id = net.minecraft.registry.Registries.BLOCK.getId(st.getBlock());
            if (id.getNamespace().equals("starcoretech")) return id.getPath();
        }
        // 2) 手持物品
        ItemStack held = mc.player.getMainHandStack();
        if (!held.isEmpty()) {
            net.minecraft.util.Identifier id = net.minecraft.registry.Registries.ITEM.getId(held.getItem());
            if (id.getNamespace().equals("starcoretech")) {
                String path = id.getPath();
                // 方块物品 → 同名教程；纯物品 → 尝试 gear_item 等
                return path;
            }
        }
        return null;
    }
}
