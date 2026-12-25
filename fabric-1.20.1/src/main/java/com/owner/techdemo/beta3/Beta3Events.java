package com.owner.techdemo.beta3;

import com.owner.techdemo.beta3.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.inventory.SimpleInventory;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;
import com.mojang.brigadier.arguments.IntegerArgumentType;

/** Beta 3 事件：核电站 / 公司系统 / 命令 / 成就 */
public final class Beta3Events {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("beta3")
                    .then(literal("help").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§b=== Beta 3 核能与公司 ==="), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta3 reactor §f- 查看核反应堆状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta3 corp §f- 查看公司状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta3 rods <0-100> §f- 调整控制棒"), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta3 fuel <数量> §f- 加注核燃料"), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta3 deposit <数量> §f- 存入公司代币"), false);
                        p.sendMessage(Text.literal("§7/starcoremain beta3 hire <数量> §f- 雇佣员工"), false);
                        return 1;
                    }))
                    .then(literal("reactor").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof ReactorCoreBlockEntity r) {
                            p.sendMessage(Text.literal("§b[核反应堆] §f燃料 " + r.getFuel() + "/100"
                                    + " | 热量 " + r.getHeat() + "/1000"
                                    + " | 控制棒 " + r.getControlRods() + "%"
                                    + " | 冷却塔 " + r.getCooling()
                                    + (r.isMelting() ? " §c[过热警告!]" : " §a[稳定]")
                                    + "\n§7累计发电: §f" + r.getTotalGenerated()), false);
                        } else p.sendMessage(Text.literal("§7站在反应堆核心上方执行"), false);
                        return 1;
                    }))
                    .then(literal("rods").then(argument("value", IntegerArgumentType.integer(0,100)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof ReactorCoreBlockEntity r) {
                            r.setControlRods(IntegerArgumentType.getInteger(ctx,"value"));
                            p.sendMessage(Text.literal("§a[反应堆] 控制棒设为 " + r.getControlRods() + "%"), false);
                        } else p.sendMessage(Text.literal("§7站在反应堆核心上方执行"), false);
                        return 1;
                    })))
                    .then(literal("fuel").then(argument("amount", IntegerArgumentType.integer(1,100)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof ReactorCoreBlockEntity r) {
                            r.insertFuel(IntegerArgumentType.getInteger(ctx,"amount"));
                            p.sendMessage(Text.literal("§a[反应堆] 燃料加注至 " + r.getFuel() + "/100"), false);
                            com.owner.techdemo.beta1.Achievements.unlock(p, "nuclear_engineer");
                        } else p.sendMessage(Text.literal("§7站在反应堆核心上方执行"), false);
                        return 1;
                    })))
                    .then(literal("corp").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof CorpTerminalBlockEntity c) {
                            p.sendMessage(Text.literal(c.report()), false);
                        } else p.sendMessage(Text.literal("§7站在公司终端上方执行"), false);
                        return 1;
                    }))
                    .then(literal("deposit").then(argument("amount", IntegerArgumentType.integer(1,1000000)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof CorpTerminalBlockEntity c) {
                            c.deposit(IntegerArgumentType.getInteger(ctx,"amount"));
                            p.sendMessage(Text.literal("§a[公司] 存入代币，余额 " + c.getBalance()), false);
                            com.owner.techdemo.beta1.Achievements.unlock(p, "corp_founder");
                            if (c.getBalance() >= 10000) com.owner.techdemo.beta1.Achievements.unlock(p, "corp_tycoon");
                            if (c.getLevel() >= 10) com.owner.techdemo.beta1.Achievements.unlock(p, "corporate_empire");
                        } else p.sendMessage(Text.literal("§7站在公司终端上方执行"), false);
                        return 1;
                    })))
                    .then(literal("hire").then(argument("amount", IntegerArgumentType.integer(1,1000)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof CorpTerminalBlockEntity c) {
                            c.hire(IntegerArgumentType.getInteger(ctx,"amount"));
                            p.sendMessage(Text.literal("§a[公司] 雇佣员工，当前 " + c.getEmployees() + " 人，等级 " + c.getLevel()), false);
                        } else p.sendMessage(Text.literal("§7站在公司终端上方执行"), false);
                        return 1;
                    })))
            );
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof ReactorCoreBlockEntity r) {
                player.sendMessage(Text.literal("§b[核反应堆] §f热量 " + r.getHeat()
                        + " | 燃料 " + r.getFuel() + " | 控制棒 " + r.getControlRods()
                        + " | 冷却 " + r.getCooling()
                        + (r.isMelting() ? " §c[过热!]" : " §a[稳定]")), false);
                if (r.getTotalGenerated() >= 1_000_000) {
                    com.owner.techdemo.beta1.Achievements.unlock(player, "chain_reaction");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof CorpTerminalBlockEntity c) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, c.getInventory()),
                        Text.literal("§b公司终端 · " + c.getCompanyName())));
                player.sendMessage(Text.literal(c.report()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private Beta3Events() {}
}
