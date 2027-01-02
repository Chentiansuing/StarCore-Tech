package com.owner.techdemo.alpha1xb;

import com.owner.techdemo.alpha1xb.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.Hand;

import static net.minecraft.server.command.CommandManager.literal;
import static net.minecraft.server.command.CommandManager.argument;
import com.mojang.brigadier.arguments.IntegerArgumentType;

/** build110a 事件：命令集 + 交互 + 一键跳转 GitHub */
public final class Alpha1xbEvents {
    public static final String REPO_URL = "https://github.com/Chentiansuing/StarCore-Tech";

    public static void register() {
        // 一键跳转 GitHub：命令 + 聊天可点击链接
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("github").executes(ctx -> {
                sendGithubLink(ctx.getSource().getPlayerOrThrow());
                return 1;
            }));
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("b110")
                    .then(literal("help").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§b=== build 110a 命令 ==="), false);
                        p.sendMessage(Text.literal("§7/starcoremain github §f- 一键跳转 GitHub（可点击链接）"), false);
                        p.sendMessage(Text.literal("§7/starcoremain b110 random <间隔> §f- 红石随机器间隔"), false);
                        p.sendMessage(Text.literal("§7/starcoremain b110 repeater <延迟> §f- 红石中转器延迟"), false);
                        p.sendMessage(Text.literal("§7/starcoremain b110 chest §f- 铁箱子占用格数"), false);
                        p.sendMessage(Text.literal("§7/starcoremain b110 stats §f- 机器统计"), false);
                        return 1;
                    }))
                    .then(literal("random").then(argument("ticks", IntegerArgumentType.integer(1,200)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof RedstoneRandomizerBlockEntity r) {
                            r.setInterval(IntegerArgumentType.getInteger(ctx,"ticks"));
                            p.sendMessage(Text.literal("§a[随机器] 间隔 " + r.getInterval() + "t"), false);
                        } else p.sendMessage(Text.literal("§7站在红石随机器上方执行"), false);
                        return 1;
                    })))
                    .then(literal("repeater").then(argument("ticks", IntegerArgumentType.integer(1,20)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof RedstoneRepeaterBlockEntity r) {
                            r.setDelay(IntegerArgumentType.getInteger(ctx,"ticks"));
                            p.sendMessage(Text.literal("§a[中转器] 延迟 " + r.getDelay() + "t"), false);
                        } else p.sendMessage(Text.literal("§7站在红石中转器上方执行"), false);
                        return 1;
                    })))
                    .then(literal("chest").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof IronChestBlockEntity c) {
                            p.sendMessage(Text.literal("§b[铁箱子] 占用 " + c.usedSlots() + "/54 格"), false);
                        } else p.sendMessage(Text.literal("§7站在铁箱子上方执行"), false);
                        return 1;
                    }))
                    .then(literal("stats").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        String msg;
                        if (be instanceof NukeFactoryBlockEntity n) msg = "§b[核弹生产器] 已产 " + n.getProduced() + " | 能量 " + n.getEnergyStorage().getEnergy();
                        else if (be instanceof PrinterBlockEntity pr) msg = "§b[打印机] 已打印 " + pr.getPrinted();
                        else if (be instanceof FastFanBlockEntity f) msg = "§b[快风扇] 推动 " + f.getPushes() + " 次";
                        else msg = "§7站在一台 build110a 机器上方执行";
                        p.sendMessage(Text.literal(msg), false);
                        return 1;
                    }))
            );
        });

        // 右击方块交互
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            Block b = world.getBlockState(hit.getBlockPos()).getBlock();
            if (b == Alpha1xbBlocks.GITHUB_PORTAL) {
                sendGithubLink(player);
                return ActionResult.SUCCESS;
            }
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof IronChestBlockEntity c) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x6(syncId, inv, c.getInventory()),
                        Text.literal("§b铁箱子 · 54 格")));
                return ActionResult.SUCCESS;
            }
            if (be instanceof PrinterBlockEntity pr) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, pr.getInventory()),
                        Text.literal("§b打印机 · 已打印 " + pr.getPrinted())));
                return ActionResult.SUCCESS;
            }
            if (be instanceof NukeFactoryBlockEntity n) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, n.getInventory()),
                        Text.literal("§c玩具核弹生产器 · 已产 " + n.getProduced())));
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        // 右键 GitHub 卡 → 一键跳转
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isEmpty() || !stack.isOf(Alpha1xbItems.GITHUB_CARD)) return TypedActionResult.pass(stack);
            if (!world.isClient) sendGithubLink(player);
            return TypedActionResult.success(stack);
        });
    }

    private static void sendGithubLink(PlayerEntity player) {
        // 必须在配置 高级 -> 跳转项目地址 开启后才生效（默认关闭）
        if (!com.owner.techdemo.alpha1.Alpha1Config.advancedJumpProjectUrl) {
            player.sendMessage(Text.literal("§c[跳转项目地址] 未启用。请在 config/starcoretech.properties 中")
                    .append(Text.literal("将 advanced.jump.project.url 设为 true").styled(st -> st.withColor(0xffaa00)))
                    .append(Text.literal("（高级 → 跳转项目地址）后重启生效。")), false);
            return;
        }
        player.sendMessage(Text.literal("§b[StarCore Comprehensive] §f点击下面的链接，一键跳转到 GitHub 仓库："), false);
        player.sendMessage(Text.literal("§n" + REPO_URL)
                .styled(s -> s.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, REPO_URL))), false);
    }

    private Alpha1xbEvents() {}
}
