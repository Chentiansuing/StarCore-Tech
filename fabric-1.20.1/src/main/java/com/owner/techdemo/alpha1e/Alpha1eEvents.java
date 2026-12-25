package com.owner.techdemo.alpha1e;

import com.owner.techdemo.alpha1e.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** build203a 精密控制命令与交互 */
public final class Alpha1eEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("control")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Build 203a: 精密控制 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain control status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain control threshold <n> §f- 阈值开关阈值"), false);
                    p.sendMessage(Text.literal("§7/starcoremain control step <n> §f- 序列器步长(ticks)"), false);
                    p.sendMessage(Text.literal("§7/starcoremain control pattern <n> §f- 序列器位图"), false);
                    p.sendMessage(Text.literal("§7/starcoremain control interval <n> §f- 流量阀间隔"), false);
                    p.sendMessage(Text.literal("§7/starcoremain control period <n> §f- 循环周期"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在精密控制设备上方执行 /control status";
                    if (be instanceof ItemThresholdSwitchBlockEntity x) m = "§c[阈值开关] §f物品 " + x.getCount() + " / 阈值 " + x.getThreshold() + " → 输出 " + x.getOutput();
                    else if (be instanceof SequencerBlockEntity x) m = "§c[序列器] §f步 " + x.getStep() + "/16 | " + (x.isStepOn()?"§a开":"§7关") + " | 循环 " + x.getCycles();
                    else if (be instanceof ItemCounterBlockEntity x) m = "§c[物品计数] §f总计 " + x.getTotal() + " | 当前 " + x.getRecent();
                    else if (be instanceof FlowValveBlockEntity x) m = "§c[流量阀] §f间隔 " + x.getInterval() + "t | 已过 " + x.getPassed();
                    else if (be instanceof PulseEncoderBlockEntity x) m = "§c[编码器] §f输入 " + x.getInput() + " → BCD " + x.getEncoded();
                    else if (be instanceof CycleTimerBlockEntity x) m = "§c[循环计时] §f" + (x.isOn()?"§a开":"§7关") + " " + x.getElapsed() + "/" + x.getPeriod() + " | 循环 " + x.getCycles();
                    else if (be instanceof StockMonitorBlockEntity x) m = "§c[库存监视] §f" + x.getCount() + "/" + x.getCapacity() + " → " + x.getRatio() + "/15";
                    else if (be instanceof ItemRequestTerminalBlockEntity x) m = "§c[请求终端] §f信号 " + x.getSignal() + " | 请求 " + x.getRequests() + " 次";
                    else if (be instanceof StressGaugeBlockEntity x) m = "§c[应力表] §f邻居 " + x.getNeighbors() + " | 转速 " + x.getSpeed() + " | 峰值 " + x.getPeak();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("threshold").then(argument("n", IntegerArgumentType.integer(1,1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof ItemThresholdSwitchBlockEntity x) { x.setThreshold(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a阈值 " + x.getThreshold()), false); }
                    return 1;
                })))
                .then(literal("step").then(argument("n", IntegerArgumentType.integer(1,200)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof SequencerBlockEntity x) { x.setStepTicks(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a步长 " + x.getStepTicks() + "t"), false); }
                    return 1;
                })))
                .then(literal("pattern").then(argument("n", IntegerArgumentType.integer(0,65535)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof SequencerBlockEntity x) { x.setPattern(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a位图 " + x.getPattern()), false); }
                    return 1;
                })))
                .then(literal("interval").then(argument("n", IntegerArgumentType.integer(1,200)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof FlowValveBlockEntity x) { x.setInterval(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a间隔 " + x.getInterval() + "t"), false); }
                    return 1;
                })))
                .then(literal("period").then(argument("n", IntegerArgumentType.integer(2,1200)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof CycleTimerBlockEntity x) { x.setPeriod(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a周期 " + x.getPeriod() + "t"), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof SequencerBlockEntity x) {
                player.sendMessage(Text.literal("§c[序列器] §f步 " + x.getStep() + "/16 | " + (x.isStepOn()?"§a开":"§7关")), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof StressGaugeBlockEntity x) {
                player.sendMessage(Text.literal("§c[应力表] §f转速 " + x.getSpeed() + " | 峰值 " + x.getPeak()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha1eEvents() {}
}
