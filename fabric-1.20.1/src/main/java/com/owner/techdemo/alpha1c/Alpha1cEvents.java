package com.owner.techdemo.alpha1c;

import com.owner.techdemo.alpha1c.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;
import com.mojang.brigadier.arguments.IntegerArgumentType;

/** build157a 太空纪元命令与交互 */
public final class Alpha1cEvents {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("space")
                    .then(literal("help").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§b=== 1.1 Build 157a: 太空纪元 ==="), false);
                        p.sendMessage(Text.literal("§7/starcoremain space rocket §f- 火箭发射台状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain space fuel <量> §f- 给发射台加燃料"), false);
                        p.sendMessage(Text.literal("§7/starcoremain space oxygen §f- 氧气发生器状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain space station §f- 空间站核心状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain space radar §f- 深空雷达状态"), false);
                        p.sendMessage(Text.literal("§7/starcoremain space lunar §f- 月球提取器状态"), false);
                        return 1;
                    }))
                    .then(literal("rocket").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof RocketPadBlockEntity r) {
                            p.sendMessage(Text.literal("§b[火箭发射台] §f燃料 " + r.getFuel() + "/1000"
                                    + " | 倒计时 " + r.getCountdown() + "/200 | 已发射 " + r.getLaunches()), false);
                        } else p.sendMessage(Text.literal("§7站在火箭发射台上方执行"), false);
                        return 1;
                    }))
                    .then(literal("fuel").then(argument("amount", IntegerArgumentType.integer(1,1000)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof RocketPadBlockEntity r) {
                            r.addFuel(IntegerArgumentType.getInteger(ctx, "amount"));
                            p.sendMessage(Text.literal("§a[发射台] 燃料 " + r.getFuel() + "/1000"), false);
                        } else p.sendMessage(Text.literal("§7站在火箭发射台上方执行"), false);
                        return 1;
                    })))
                    .then(literal("oxygen").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof OxygenGeneratorBlockEntity o) {
                            p.sendMessage(Text.literal("§b[氧气发生器] §f氧气 " + o.getOxygen()
                                    + " | 累计 " + o.getProduced() + " | 链接空间站 " + o.getLinkedStations()), false);
                        } else p.sendMessage(Text.literal("§7站在氧气发生器上方执行"), false);
                        return 1;
                    }))
                    .then(literal("station").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof SpaceStationCoreBlockEntity s) {
                            p.sendMessage(Text.literal("§b[空间站核心] §f" + (s.isOnline() ? "§a在线" : "§c离线")
                                    + " §f| 舱段 " + s.getModules() + " | 生命维持 " + s.getLifeSupport()), false);
                        } else p.sendMessage(Text.literal("§7站在空间站核心上方执行"), false);
                        return 1;
                    }))
                    .then(literal("radar").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof DeepSpaceRadarBlockEntity d) {
                            p.sendMessage(Text.literal("§b[深空雷达] §f信号 " + d.getSignal()
                                    + "% | 扫描 " + d.getScans() + " 次 | 发现 " + d.getDiscovered() + " 个信号源"), false);
                        } else p.sendMessage(Text.literal("§7站在深空雷达上方执行"), false);
                        return 1;
                    }))
                    .then(literal("lunar").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof LunarExtractorBlockEntity l) {
                            p.sendMessage(Text.literal("§b[月球提取器] §f进度 " + l.getProgress()
                                    + "/5000 | 已产 " + l.getProduced()), false);
                        } else p.sendMessage(Text.literal("§7站在月球提取器上方执行"), false);
                        return 1;
                    }))
            );
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof RocketPadBlockEntity r) {
                player.sendMessage(Text.literal("§b[火箭发射台] §f燃料 " + r.getFuel()
                        + " | 倒计时 " + r.getCountdown() + " | 已发射 " + r.getLaunches()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof SpaceStationCoreBlockEntity s) {
                player.sendMessage(Text.literal("§b[空间站核心] §f" + (s.isOnline() ? "§a在线" : "§c离线")
                        + " | 舱段 " + s.getModules() + " | 生命维持 " + s.getLifeSupport()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof DeepSpaceRadarBlockEntity d) {
                player.sendMessage(Text.literal("§b[深空雷达] §f信号 " + d.getSignal()
                        + "% | 发现 " + d.getDiscovered() + " 个信号源"), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private Alpha1cEvents() {}
}
