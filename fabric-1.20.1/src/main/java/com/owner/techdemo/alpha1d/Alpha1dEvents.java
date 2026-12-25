package com.owner.techdemo.alpha1d;

import com.owner.techdemo.alpha1d.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;
import com.mojang.brigadier.arguments.IntegerArgumentType;

/** build193a 红石特大更新 - 命令与交互 */
public final class Alpha1dEvents {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("redstone")
                    .then(literal("help").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§c=== Build 193a: 红石特大更新 ==="), false);
                        p.sendMessage(Text.literal("§7/starcoremain redstone pulse <ticks> §f- 脉冲宽度"), false);
                        p.sendMessage(Text.literal("§7/starcoremain redstone div <n> §f- 分频系数"), false);
                        p.sendMessage(Text.literal("§7/starcoremain redstone limit <n> §f- 计数上限"), false);
                        p.sendMessage(Text.literal("§7/starcoremain redstone delay <ticks> §f- 定时延时"), false);
                        p.sendMessage(Text.literal("§7/starcoremain redstone mode <0-3> §f- 逻辑门模式(AND/OR/XOR/NAND)"), false);
                        p.sendMessage(Text.literal("§7/starcoremain redstone channel <n> §f- 无线频道"), false);
                        p.sendMessage(Text.literal("§7/starcoremain redstone status §f- 当前红石设备状态"), false);
                        return 1;
                    }))
                    .then(literal("status").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        String m = "§7站在红石功能方块上方执行 /redstone status";
                        if (be instanceof PulseGeneratorBlockEntity x) m = "§c[脉冲发生器] §f" + (x.isActive()?"激活":"待机") + " | 脉冲 " + x.getPulses();
                        else if (be instanceof FrequencyDividerBlockEntity x) m = "§c[分频器] §f÷" + x.getDivisor() + " | 输出 " + x.getOutputs();
                        else if (be instanceof RedstoneCounterBlockEntity x) m = "§c[计数器] §f" + x.getCount() + "/" + x.getLimit() + " | 周期 " + x.getCycles();
                        else if (be instanceof RedstoneTimerBlockEntity x) m = "§c[定时器] §f" + (x.isRunning()?"计时中":"待机") + " | 触发 " + x.getFired();
                        else if (be instanceof SignalAmplifierBlockEntity x) m = "§c[放大器] §f" + x.getInput() + "→" + x.getOutput() + " | 增益 " + x.getGain();
                        else if (be instanceof LogicProcessorBlockEntity x) m = "§c[逻辑处理器] §f模式 " + x.getMode() + " | 输出 " + x.getOutput() + " | 运算 " + x.getEvaluations();
                        else if (be instanceof WirelessTransmitterBlockEntity x) m = "§c[无线发射] §f频道 " + x.getChannel() + " | 信号 " + x.getSignal();
                        else if (be instanceof WirelessReceiverBlockEntity x) m = "§c[无线接收] §f频道 " + x.getChannel() + " | 信号 " + x.getSignal();
                        p.sendMessage(Text.literal(m), false);
                        return 1;
                    }))
                    .then(literal("pulse").then(argument("ticks", IntegerArgumentType.integer(1,200)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof PulseGeneratorBlockEntity x) {
                            x.setDuration(IntegerArgumentType.getInteger(ctx,"ticks"));
                            p.sendMessage(Text.literal("§a[脉冲] 宽度 " + x.getDuration() + "t"), false);
                        } else p.sendMessage(Text.literal("§7站在脉冲发生器上方执行"), false);
                        return 1;
                    })))
                    .then(literal("div").then(argument("n", IntegerArgumentType.integer(1,16)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof FrequencyDividerBlockEntity x) {
                            x.setDivisor(IntegerArgumentType.getInteger(ctx,"n"));
                            p.sendMessage(Text.literal("§a[分频器] ÷" + x.getDivisor()), false);
                        } else p.sendMessage(Text.literal("§7站在分频器上方执行"), false);
                        return 1;
                    })))
                    .then(literal("limit").then(argument("n", IntegerArgumentType.integer(1,15)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof RedstoneCounterBlockEntity x) {
                            x.setLimit(IntegerArgumentType.getInteger(ctx,"n"));
                            p.sendMessage(Text.literal("§a[计数器] 上限 " + x.getLimit()), false);
                        } else p.sendMessage(Text.literal("§7站在计数器上方执行"), false);
                        return 1;
                    })))
                    .then(literal("delay").then(argument("ticks", IntegerArgumentType.integer(1,600)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof RedstoneTimerBlockEntity x) {
                            x.setDelay(IntegerArgumentType.getInteger(ctx,"ticks"));
                            p.sendMessage(Text.literal("§a[定时器] 延时 " + x.getDelay() + "t"), false);
                        } else p.sendMessage(Text.literal("§7站在定时器上方执行"), false);
                        return 1;
                    })))
                    .then(literal("mode").then(argument("m", IntegerArgumentType.integer(0,3)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof LogicProcessorBlockEntity x) {
                            x.setMode(IntegerArgumentType.getInteger(ctx,"m"));
                            p.sendMessage(Text.literal("§a[逻辑] 模式 " + x.getMode() + " (0=AND 1=OR 2=XOR 3=NAND)"), false);
                        } else p.sendMessage(Text.literal("§7站在逻辑处理器上方执行"), false);
                        return 1;
                    })))
                    .then(literal("channel").then(argument("n", IntegerArgumentType.integer(1,16)).executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        int n = IntegerArgumentType.getInteger(ctx,"n");
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof WirelessTransmitterBlockEntity x) { x.setChannel(n); p.sendMessage(Text.literal("§a[发射] 频道 " + n), false); }
                        else if (be instanceof WirelessReceiverBlockEntity x) { x.setChannel(n); p.sendMessage(Text.literal("§a[接收] 频道 " + n), false); }
                        else p.sendMessage(Text.literal("§7站在无线红石设备上方执行"), false);
                        return 1;
                    })))
            );
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof LogicProcessorBlockEntity x) {
                player.sendMessage(Text.literal("§c[逻辑处理器] §f模式 " + x.getMode() + " | 输出 " + x.getOutput()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof RedstoneCounterBlockEntity x) {
                player.sendMessage(Text.literal("§c[计数器] §f" + x.getCount() + "/" + x.getLimit()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private Alpha1dEvents() {}
}
