package com.owner.techdemo.control;

import com.owner.techdemo.control.entity.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Beta 1.1 build30a — 中央控制台交互 + /ctl 命令 */
public final class ControlEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof MasterConsoleBlockEntity console) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> com.owner.techdemo.control.gui.ConsoleScreenHandler.create(syncId, inv, console),
                        Text.literal("StarCore 中央控制台")));
                return ActionResult.SUCCESS;
            }
            if (be instanceof SensorNodeBlockEntity s) {
                String[] kinds = {"能量", "蒸汽", "转速"};
                player.sendMessage(Text.literal("§b[传感器] §f" + kinds[Math.min(2, s.getKind())] + " = " + s.getValue()), true);
                return ActionResult.SUCCESS;
            }
            if (be instanceof AlarmBlockEntity a) {
                player.sendMessage(Text.literal("§b[报警器] §f" + (a.isAlerting() ? "§c告警中!" : "§a正常") + " | 累计 " + a.getAlerts()), true);
                return ActionResult.SUCCESS;
            }
            if (be instanceof DataLoggerBlockEntity l) {
                player.sendMessage(Text.literal("§b[数据记录器] §f当前 " + l.getValue() + " | 历史峰值 " + l.getPeak()), true);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("ctl")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Beta 1.1 · 中央监控台 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain ctl status §f- 控制台汇总（能量/蒸汽/转速）"), false);
                    p.sendMessage(Text.literal("§7/starcoremain ctl radius <4-24> §f- 调整扫描半径"), false);
                    p.sendMessage(Text.literal("§7右击控制台 §f- 打开真 GUI 仪表盘"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = findConsole(p);
                    if (!(be instanceof MasterConsoleBlockEntity m)) {
                        p.sendMessage(Text.literal("§c附近没有控制台（半径 8 格）"), false); return 1;
                    }
                    p.sendMessage(Text.literal("§b=== 中央控制台汇总 ==="), false);
                    p.sendMessage(Text.literal("§e电网 §f" + m.getEnergyTotal() + "/" + m.getEnergyCap() + " EU | " + m.getEnergyNodes() + " 节点"), false);
                    p.sendMessage(Text.literal("§9蒸汽 §f" + m.getSteamTotal() + "/" + m.getSteamCap() + " SPU | " + m.getSteamNodes() + " 节点"), false);
                    p.sendMessage(Text.literal("§6转速 §f" + String.format("%.2f", m.getPeakRpm()) + "x | " + m.getRotaryNodes() + " 动力设备"), false);
                    p.sendMessage(Text.literal("§a健康度 §f" + m.getHealth() + "% | 扫描半径 " + m.getScanRadius()), false);
                    return 1;
                }))
                .then(literal("radius").then(argument("r", IntegerArgumentType.integer(4, 24)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = findConsole(p);
                    int r = IntegerArgumentType.getInteger(c, "r");
                    if (be instanceof MasterConsoleBlockEntity m) {
                        m.setScanRadius(r);
                        p.sendMessage(Text.literal("§a扫描半径 → " + r), false);
                    } else p.sendMessage(Text.literal("§c附近没有控制台"), false);
                    return 1;
                })))
            );
        });
    }

    private static BlockEntity findConsole(PlayerEntity p) {
        net.minecraft.util.math.BlockPos c = p.getBlockPos();
        for (int dx = -8; dx <= 8; dx++) for (int dy = -4; dy <= 4; dy++) for (int dz = -8; dz <= 8; dz++) {
            BlockEntity be = p.getWorld().getBlockEntity(c.add(dx, dy, dz));
            if (be instanceof MasterConsoleBlockEntity) return be;
        }
        return null;
    }

    private ControlEvents() {}
}
