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
        com.owner.techdemo.command.UnifiedCommands.bootstrap(); // build191a: 命令注册表初始化

        // === 命令 /starcore ===
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("starcore")
                    .then(literal("info").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        src.sendMessage(Text.literal("§b[StarCore Tech] §f" + com.owner.techdemo.BuildInfo.display()));
                        src.sendMessage(Text.literal("§7内容: " + com.owner.techdemo.BuildInfo.BLOCKS + " 方块/物品 | "
                                + com.owner.techdemo.BuildInfo.RECIPES + " 配方 | "
                                + com.owner.techdemo.BuildInfo.LANGUAGES + " 语言 | Minecraft "
                                + com.owner.techdemo.BuildInfo.MC_VERSION));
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
                    // Ponder 思索系统（对标 Create）：/starcore ponder [方块名]，无参数打开索引
                    .then(literal("ponder").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.useBook(com.owner.techdemo.ponder.PonderIndex.create(), net.minecraft.util.Hand.MAIN_HAND);
                        ctx.getSource().sendMessage(Text.literal("§b[思索] 已打开 Ponder 索引 — 手持模组物品或看向方块长按 U 查看 3D 教程"));
                        return 1;
                    })
                    .then(argument("target", com.mojang.brigadier.arguments.StringArgumentType.string()).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        String target = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "target");
                        p.useBook(com.owner.techdemo.ponder.PonderRegistry.bookFor(target), net.minecraft.util.Hand.MAIN_HAND);
                        return 1;
                    })))
                    // build191a: 统一命令系统（数据驱动帮助/搜索/统计）
                    .then(com.owner.techdemo.command.UnifiedCommands.helpNode())
                    .then(com.owner.techdemo.command.UnifiedCommands.listNode())
                    .then(com.owner.techdemo.command.UnifiedCommands.searchNode())
                    .then(com.owner.techdemo.command.UnifiedCommands.statsNode())
                    .then(com.owner.techdemo.command.UnifiedCommands.versionNode())
                    .then(com.owner.techdemo.command.UnifiedCommands.modulesNode())
            );
            // build191a: 短别名 /sc
            com.owner.techdemo.command.UnifiedCommands.registerAlias();
        });

        // === 更新通知 ===
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (Alpha1Config.enableUpdateNotification) {
                handler.player.sendMessage(Text.literal("§b[StarCore Tech] §f" + com.owner.techdemo.BuildInfo.VERSION
                        + " 已加载 — 输入 /starcore help 查看命令"), false);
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

        // === 方块右击：齿轮网络 / GUI / 思索索引（对标 Create Ponder） ===
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (world.isClient) return ActionResult.PASS;
            net.minecraft.block.BlockState st = world.getBlockState(hit.getBlockPos());
            if (st.isOf(Alpha1Blocks.LARGE_GEAR) || st.isOf(Alpha1Blocks.POWER_AXLE) || st.isOf(Alpha1Blocks.CRUSHER_WHEEL)) {
                Alpha1Logic.reportGear(world, hit.getBlockPos(), player);
                return ActionResult.SUCCESS;
            }
            if (st.isOf(Alpha1Blocks.PONDER)) {
                // 对标机械动力 Create 的 Ponder：右击打开思索索引手册
                player.useBook(com.owner.techdemo.ponder.PonderIndex.create(), hand);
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
