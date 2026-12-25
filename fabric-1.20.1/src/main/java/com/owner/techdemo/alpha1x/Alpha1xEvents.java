package com.owner.techdemo.alpha1x;

import com.owner.techdemo.alpha1x.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;
import com.mojang.brigadier.arguments.IntegerArgumentType;

/** 1.1 Alpha 1 事件：智慧农业 + 机器人命令与交互 */
public final class Alpha1xEvents {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("alpha1x")
                    .then(literal("help").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§b=== 1.1 Alpha 1: 智慧农业 + 机器人 ==="), false);
                        p.sendMessage(Text.literal("§7/starcoremain alpha1x farm §f- 智能农场状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain alpha1x water <量> §f- 农场加水"), false);
                        p.sendMessage(Text.literal("§7/starcoremain alpha1x ai §f- AI 核心状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain alpha1x mode <AUTO|MANUAL> §f- AI 模式"), false);
                        p.sendMessage(Text.literal("§7/starcoremain alpha1x drone §f- 无人机平台状态"), false);
                        return 1;
                    }))
                    .then(literal("farm").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof SmartFarmBlockEntity f) {
                            p.sendMessage(Text.literal("§b[智能农场] §f水 " + f.getWater() + "/1000"
                                    + " | 生长 " + f.getGrown() + " | 收割 " + f.getHarvested()
                                    + " | 能量 " + f.getEnergyStorage().getEnergy()), false);
                            com.owner.techdemo.beta1.Achievements.unlock(p, "smart_farmer");
                        } else p.sendMessage(Text.literal("§7站在智能农场上方执行"), false);
                        return 1;
                    }))
                    .then(literal("water").then(argument("amount", IntegerArgumentType.integer(1,1000)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof SmartFarmBlockEntity f) {
                            f.fillWater(IntegerArgumentType.getInteger(ctx,"amount"));
                            p.sendMessage(Text.literal("§a[农场] 加水后 " + f.getWater() + "/1000"), false);
                        } else p.sendMessage(Text.literal("§7站在智能农场上方执行"), false);
                        return 1;
                    })))
                    .then(literal("ai").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof AiCoreBlockEntity ai) {
                            p.sendMessage(Text.literal(ai.report()), false);
                            if (ai.getLevel() >= 5) com.owner.techdemo.beta1.Achievements.unlock(p, "ai_overlord");
                        } else p.sendMessage(Text.literal("§7站在 AI 核心上方执行"), false);
                        return 1;
                    }))
                    .then(literal("mode").then(literal("AUTO").executes(ctx -> setMode(ctx.getSource().getPlayerOrThrow(), "AUTO")))
                          .then(literal("MANUAL").executes(ctx -> setMode(ctx.getSource().getPlayerOrThrow(), "MANUAL"))))
                    .then(literal("drone").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof DronePadBlockEntity d) {
                            p.sendMessage(Text.literal("§b[无人机平台] §f发射 " + d.getLaunches()
                                    + " 次 | 链接 AI 核心 " + d.getLinkedCore()), false);
                            if (d.getLaunches() > 0) com.owner.techdemo.beta1.Achievements.unlock(p, "drone_pilot");
                        } else p.sendMessage(Text.literal("§7站在无人机平台上方执行"), false);
                        return 1;
                    }))
            );
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof SmartFarmBlockEntity f) {
                player.sendMessage(Text.literal("§b[智能农场] §f水 " + f.getWater()
                        + " | 收割 " + f.getHarvested() + " | 能量 " + f.getEnergyStorage().getEnergy()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof AiCoreBlockEntity ai) {
                player.sendMessage(Text.literal(ai.report()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof DronePadBlockEntity d) {
                player.sendMessage(Text.literal("§b[无人机平台] §f发射 " + d.getLaunches()
                        + " 次 | 链接 " + d.getLinkedCore()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private static int setMode(PlayerEntity p, String mode) {
        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
        if (be instanceof AiCoreBlockEntity ai) {
            ai.setMode(mode);
            p.sendMessage(Text.literal("§a[AI 核心] 模式设为 " + ai.getMode()), false);
        } else p.sendMessage(Text.literal("§7站在 AI 核心上方执行"), false);
        return 1;
    }

    private Alpha1xEvents() {}
}
