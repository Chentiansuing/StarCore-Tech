package com.owner.techdemo.wep;

import com.owner.techdemo.wep.entity.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Beta 1.1 build254a — 无线能量交互 + /wep 命令 */
public final class WepEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            String msg = null;
            if (be instanceof TransmitterBlockEntity t) {
                msg = "§b[发射塔] §f频率 " + t.getFrequency() + " | 功率 " + t.getPower()
                        + " | 能量 " + t.getEnergy() + "/" + t.getCapacity()
                        + " | 累计发射 " + t.getTransmitted();
            } else if (be instanceof ReceiverBlockEntity r) {
                msg = "§b[接收器] §f频率 " + r.getFrequency() + " | " + (r.isLinked() ? "§a已连接" : "§c未连接")
                        + " | 效率 " + String.format("%.0f", r.getEfficiency()*100) + "%"
                        + " | 累计接收 " + r.getReceived();
            } else if (be instanceof WepMonitorBlockEntity m) {
                msg = "§b[监视器] §f连接设备 " + m.getLinkedCount() + " | 峰值效率 "
                        + String.format("%.0f", m.getPeakEff()*100) + "%";
            } else if (be instanceof WepBatteryBlockEntity b) {
                msg = "§b[无线电池] §f" + b.getEnergy() + "/" + b.getCapacity() + " EU";
            } else if (be instanceof ConverterBlockEntity c) {
                msg = "§b[转换器] §f能量 " + c.getEnergy() + " | 已转换 " + c.getConverted() + " EU";
            }
            if (msg != null) { player.sendMessage(Text.literal(msg), false); return ActionResult.SUCCESS; }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("wep")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Beta 1.1 · 无线能量传输 ==="), false);
                    p.sendMessage(Text.literal("§7流程 §f发射塔(频率+功率) → [中继/天线延长] → 接收器(同频+直视+距离) → 电网"), false);
                    p.sendMessage(Text.literal("§7/starcoremain wep status §f- 脚下设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain wep freq <1-16> §f- 设置脚下设备频率"), false);
                    p.sendMessage(Text.literal("§7/starcoremain wep power <20-1000> §f- 设置发射塔功率"), false);
                    p.sendMessage(Text.literal("§7注意 §f距离每格衰减2%，中间有方块会阻断！"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down());
                    String m = "§7站在无线设备上执行 /wep status";
                    if (be instanceof TransmitterBlockEntity x) m = "§b[发射塔] §f频率 " + x.getFrequency() + " | 功率 " + x.getPower() + " | 能量 " + x.getEnergy() + " | 发射 " + x.getTransmitted();
                    else if (be instanceof ReceiverBlockEntity x) m = "§b[接收器] §f频率 " + x.getFrequency() + " | " + (x.isLinked()?"§a连接":"§c断连") + " | 效率 " + String.format("%.0f",x.getEfficiency()*100) + "% | 接收 " + x.getReceived();
                    else if (be instanceof RelayBlockEntity x) m = "§b[中继塔] §f频率 " + x.getFrequency() + " | 运行中";
                    else if (be instanceof WepBatteryBlockEntity x) m = "§b[电池] §f" + x.getEnergy() + "/" + x.getCapacity();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("freq").then(argument("n", IntegerArgumentType.integer(1, 16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down());
                    int n = IntegerArgumentType.getInteger(c, "n");
                    if (be instanceof TransmitterBlockEntity t) { t.setFrequency(n); p.sendMessage(Text.literal("§a发射频率 → " + n), false); }
                    else if (be instanceof ReceiverBlockEntity r) { r.setFrequency(n); p.sendMessage(Text.literal("§a接收频率 → " + n), false); }
                    else p.sendMessage(Text.literal("§c站在发射塔/接收器上执行"), false);
                    return 1;
                })))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(20, 1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down());
                    int n = IntegerArgumentType.getInteger(c, "n");
                    if (be instanceof TransmitterBlockEntity t) { t.setPower(n); p.sendMessage(Text.literal("§a发射功率 → " + n), false); }
                    else p.sendMessage(Text.literal("§c站在发射塔上执行"), false);
                    return 1;
                })))
            );
        });
    }

    private WepEvents() {}
}
