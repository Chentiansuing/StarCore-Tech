package com.owner.techdemo.demo1;

import com.owner.techdemo.demo1.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Demo 1 — /demo command set */
public final class Demo1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("demo")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Demo 1 · 智能制造 4.0 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain demo status §f- 设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain demo power <n> §f- 激光功率"), false);
                    p.sendMessage(Text.literal("§7/starcoremain demo speed <n> §f- 装配速度"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在 demo 设备上方执行 /demo status";
                    if (be instanceof DemoFactoryCoreBlockEntity x) m = "§b[工厂核心] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 产能 " + x.getOutput() + " | 效率 " + x.getEfficiency() + "%";
                    else if (be instanceof DemoAssemblyMachineBlockEntity x) m = "§b[装配机] §f" + (x.isRunning()?"§a运行":"§c待机") + " | 已装 " + x.getAssembled() + " | 速度 " + x.getSpeed();
                    else if (be instanceof DemoQualityScannerBlockEntity x) m = "§b[质检站] §f扫描 " + x.getScanned() + " | 合格 " + x.getPassed() + " | 次品 " + x.getFailed();
                    else if (be instanceof DemoLaserCutterBlockEntity x) m = "§b[激光切割] §f" + (x.isActive()?"§a活动":"§c停止") + " | 功率 " + x.getPower() + "% | 切割 " + x.getCuts() + " | 热量 " + x.getHeat();
                    else if (be instanceof DemoCncMachineBlockEntity x) m = "§b[CNC 中心] §f" + (x.isRunning()?"§a运行":"§c待机") + " | 加工 " + x.getProcessed() + " | 精度 " + x.getPrecision() + "%";
                    else if (be instanceof DemoConveyorHubBlockEntity x) m = "§b[传送枢纽] §f" + (x.isFlowing()?"§a流动":"§c停止") + " | 入 " + x.getInbound() + " | 出 " + x.getOutbound();
                    else if (be instanceof DemoRobotArmBlockEntity x) m = "§b[机器人臂] §f" + (x.isActive()?"§a活动":"§c停止") + " | 角度 " + x.getAngle() + "° | 抓取 " + x.getPicks() + " | 放置 " + x.getPlaces();
                    else if (be instanceof DemoAgvDispatcherBlockEntity x) m = "§b[AGV 调度] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 车队 " + x.getFleet() + " | 完成 " + x.getCompleted();
                    else if (be instanceof DemoPredictiveMaintBlockEntity x) m = "§b[预测维护] §f健康 " + x.getHealth() + "% | 预测 " + x.getPredicted() + " | " + (x.isAlert()?"§c告警":"§a正常") + " | 维护 " + x.getMaintained();
                    else if (be instanceof DemoCentralSystemBlockEntity x) m = "§b[中央系统] §f" + (x.isOptimal()?"§a最优":"§c欠载") + " | 节点 " + x.getNodes() + " | 吞吐 " + x.getThroughput() + " | 运行 " + x.getUptime();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof DemoLaserCutterBlockEntity x) { x.setPower(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a功率 " + x.getPower() + "%"), false); }
                    return 1;
                })))
                .then(literal("speed").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof DemoAssemblyMachineBlockEntity x) { x.setSpeed(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a速度 " + x.getSpeed()), false); }
                    return 1;
                })))
            );
        });
    }
    private Demo1Events() {}
}
