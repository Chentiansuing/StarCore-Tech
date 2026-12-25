package com.owner.techdemo.beta1;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.owner.techdemo.beta1.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.TypedActionResult;
import net.minecraft.inventory.SimpleInventory;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Beta 1 事件：成就系统 / 传送门 / 升级站 / 命令 / 加入提示 */
public final class Beta1Events {

    public static void register() {
        // 加入服务器：Beta 测试员成就 + 分支提示
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            handler.player.sendMessage(Text.literal("§b[Future-Platform] §f欢迎来到 Beta 1！输入 /beta help 查看新功能"), false);
            Achievements.unlock(handler.player, "beta_tester");
        });

        // 命令 /beta
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("beta")
                    .then(literal("help").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§b=== Future-Platform Beta 1 ==="), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta achievements §f- 查看成就列表"), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta stats §f- 查看准星机器状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta portal <x> <y> <z> §f- 设置传送门目标"), false);
                        return 1;
                    }))
                    .then(literal("achievements").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§b[成就] §f共 " + Achievements.DEFS.size() + " 个"), false);
                        Achievements.DEFS.values().forEach(a ->
                                p.sendMessage(Text.literal("  §e" + a.title() + " §7- " + a.description()), false));
                        return 1;
                    }))
                    .then(literal("portal")
                            .then(argument("x", IntegerArgumentType.integer())
                                    .then(argument("y", IntegerArgumentType.integer())
                                            .then(argument("z", IntegerArgumentType.integer())
                                                    .executes(ctx -> {
                                                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                                        BlockPos pos = p.getBlockPos().down(2);
                                                        BlockEntity be = p.getWorld().getBlockEntity(pos);
                                                        if (be instanceof PortalCoreBlockEntity portal) {
                                                            BlockPos t = new BlockPos(
                                                                    IntegerArgumentType.getInteger(ctx, "x"),
                                                                    IntegerArgumentType.getInteger(ctx, "y"),
                                                                    IntegerArgumentType.getInteger(ctx, "z"));
                                                            portal.setTarget(t);
                                                            p.sendMessage(Text.literal("§a[传送门] 目标设为 " + t), false);
                                                        } else {
                                                            p.sendMessage(Text.literal("§c站在传送门核心上方执行"), false);
                                                        }
                                                        return 1;
                                                    })))))
                    .then(literal("stats").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(
                                p.getBlockPos().add((int)p.getRotationVec(1F).x*4, 0, (int)p.getRotationVec(1F).z*4));
                        if (be instanceof QuantumStorageBlockEntity q) {
                            p.sendMessage(Text.literal("§b[量子存储] §f" + q.getStored() + "/108 格已用"), false);
                        } else if (be instanceof AutoMinerBlockEntity m) {
                            p.sendMessage(Text.literal("§b[自动采矿机] §f已挖掘 " + m.getMined() + " 块"), false);
                        } else if (be instanceof PortalCoreBlockEntity portal) {
                            p.sendMessage(Text.literal("§b[传送门] §f" + (portal.isActive() ? "激活" : "未激活")
                                    + " | 已传送 " + portal.getTeleports() + " | 目标 " + portal.getTarget()), false);
                        } else if (be instanceof UpgradeBlockEntity u) {
                            p.sendMessage(Text.literal("§b[升级站] §f速度+" + u.getSpeedBoost()
                                    + " 能量+" + u.getEnergyBoost() + " 范围+" + u.getRangeBoost()), false);
                        } else {
                            p.sendMessage(Text.literal("§7准星指向 Beta 机器"), false);
                        }
                        return 1;
                    }))
            );
        });

        // 右击交互
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            net.minecraft.block.BlockState st = world.getBlockState(hit.getBlockPos());

            if (be instanceof UpgradeBlockEntity u) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, u.getUpgrades()),
                        Text.literal("§b升级站")));
                return ActionResult.SUCCESS;
            }
            if (be instanceof QuantumStorageBlockEntity q) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x6(syncId, inv, q.getInventory()),
                        Text.literal("§b量子存储 · 108格")));
                return ActionResult.SUCCESS;
            }
            if (be instanceof PortalCoreBlockEntity portal) {
                boolean frame = portal.checkFrame(world, hit.getBlockPos());
                portal.setActive(frame);
                player.sendMessage(Text.literal(frame ? "§a[传送门] 框架完整，已激活！"
                        : "§c[传送门] 需要 3x3 PORTAL_FRAME 框架"), false);
                if (frame) Achievements.unlock(player, "power_tycoon");
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        // 升级卡右击提示
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient) return TypedActionResult.pass(player.getStackInHand(hand));
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isOf(Beta1Items.PORTAL_KEY)) {
                player.sendMessage(Text.literal("§b[传送门钥匙] §f右击传送门核心设置目标 /beta portal"), false);
                return TypedActionResult.success(stack);
            }
            if (stack.isOf(Beta1Items.SPEED_UPGRADE) || stack.isOf(Beta1Items.ENERGY_UPGRADE)
                    || stack.isOf(Beta1Items.RANGE_UPGRADE)) {
                player.sendMessage(Text.literal("§6[升级卡] §f放入升级站生效"), false);
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        });
    }

    private Beta1Events() {}
}
