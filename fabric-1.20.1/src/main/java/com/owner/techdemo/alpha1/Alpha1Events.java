package com.owner.techdemo.alpha1;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.owner.techdemo.alpha1.entity.MachineBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha 1 事件：命令 / GUI / 右击 / 更新通知 */
public final class Alpha1Events {

    public static void register() {
        Alpha1Config.load();

        // === 命令 /starcore ===
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("starcore")
                    .then(literal("info").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        src.sendMessage(Text.literal("§b[StarCore Tech] §fAlpha 1 — 59 方块/物品, 7 种语言"));
                        src.sendMessage(Text.literal("§7发电倍率: " + Alpha1Config.globalPowerMultiplier
                                + " | NPC间隔: " + Alpha1Config.npcWorkInterval + "t | 吸附范围: " + Alpha1Config.vacuumRange));
                        return 1;
                    }))
                    .then(literal("config")
                            .then(argument("multiplier", IntegerArgumentType.integer(1, 100)).executes(ctx -> {
                                int m = IntegerArgumentType.getInteger(ctx, "multiplier");
                                Alpha1Config.globalPowerMultiplier = m;
                                Alpha1Config.save();
                                ctx.getSource().sendMessage(Text.literal("§a[配置] 发电倍率设为 " + m));
                                return 1;
                            })))
                    .then(literal("gui").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        openGui(p, Text.literal("StarCore 终端"));
                        return 1;
                    }))
            );
        });

        // === 更新通知 ===
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (Alpha1Config.enableUpdateNotification) {
                handler.player.sendMessage(Text.literal("§b[StarCore Tech] §fAlpha 1 已加载 — 输入 /starcore info 查看状态"), false);
            }
        });

        // === 物品右击：唱片播放 / 齿轮传动提示 / 思索 ===
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isEmpty() || world.isClient) return TypedActionResult.pass(stack);
            if (stack.isOf(Alpha1Items.DISC_STAR) || stack.isOf(Alpha1Items.DISC_NOTE) || stack.isOf(Alpha1Items.DISC_SUN)) {
                String name = stack.isOf(Alpha1Items.DISC_STAR) ? "星之挽歌" : stack.isOf(Alpha1Items.DISC_NOTE) ? "机械音符" : "烈日进行曲";
                player.sendMessage(Text.literal("§d♪ 正在播放: " + name + " ♪"), false);
                return TypedActionResult.success(stack);
            }
            if (stack.isOf(Alpha1Items.GEAR_ITEM)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 200, 2));
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        });

        // === 方块右击：齿轮网络 / GUI（机器方块打开界面） / 思索给经验 ===
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (world.isClient) return ActionResult.PASS;
            net.minecraft.block.BlockState st = world.getBlockState(hit.getBlockPos());
            if (st.isOf(Alpha1Blocks.LARGE_GEAR) || st.isOf(Alpha1Blocks.POWER_AXLE) || st.isOf(Alpha1Blocks.CRUSHER_WHEEL)) {
                Alpha1Logic.reportGear(world, hit.getBlockPos(), player);
                return ActionResult.SUCCESS;
            }
            if (st.isOf(Alpha1Blocks.PONDER)) {
                player.addExperience(5);
                player.sendMessage(Text.literal("§b[思索] 获得 5 点经验"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof MachineBlockEntity mb) {
                openGui(player, Text.literal("§b" + mb.getKind()));
                return ActionResult.SUCCESS;
            }
            if (be instanceof Inventory && st.isOf(Alpha1Blocks.CART)) {
                openGui(player, Text.literal("车斗"));
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    /** 打开 9x3 GUI（部分 GUI：机器/终端/车斗共用通用容器界面） */
    private static void openGui(PlayerEntity player, Text title) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv,
                        new net.minecraft.inventory.SimpleInventory(27)),
                title));
    }

    private Alpha1Events() {}
}
