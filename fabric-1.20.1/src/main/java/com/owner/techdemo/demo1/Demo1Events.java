/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
 *  net.minecraft.server.command.ServerCommandSource
 *  net.minecraft.server.command.CommandManager
 *  net.minecraft.text.Text
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.server.network.ServerPlayerEntity
 */
package com.owner.techdemo.demo1;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.demo1.entity.DemoAgvDispatcherBlockEntity;
import com.owner.techdemo.demo1.entity.DemoAssemblyMachineBlockEntity;
import com.owner.techdemo.demo1.entity.DemoCentralSystemBlockEntity;
import com.owner.techdemo.demo1.entity.DemoCncMachineBlockEntity;
import com.owner.techdemo.demo1.entity.DemoConveyorHubBlockEntity;
import com.owner.techdemo.demo1.entity.DemoFactoryCoreBlockEntity;
import com.owner.techdemo.demo1.entity.DemoLaserCutterBlockEntity;
import com.owner.techdemo.demo1.entity.DemoPredictiveMaintBlockEntity;
import com.owner.techdemo.demo1.entity.DemoQualityScannerBlockEntity;
import com.owner.techdemo.demo1.entity.DemoRobotArmBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Demo1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> StarCoreMainCommands.add((LiteralArgumentBuilder<net.minecraft.server.command.ServerCommandSource>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.server.command.CommandManager.literal((String)"demo").then(net.minecraft.server.command.CommandManager.literal((String)"help").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b=== 1.2 Demo 1 \u00b7 \u667a\u80fd\u5236\u9020 4.0 ==="), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain demo status \u00a7f- \u8bbe\u5907\u72b6\u6001"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain demo power <n> \u00a7f- \u6fc0\u5149\u529f\u7387"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain demo speed <n> \u00a7f- \u88c5\u914d\u901f\u5ea6"), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"status").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            Object m = "\u00a77\u7ad9\u5728 demo \u8bbe\u5907\u4e0a\u65b9\u6267\u884c /demo status";
            if (be instanceof DemoFactoryCoreBlockEntity) {
                DemoFactoryCoreBlockEntity x = (DemoFactoryCoreBlockEntity)be;
                m = "\u00a7b[\u5de5\u5382\u6838\u5fc3] \u00a7f" + (x.isOnline() ? "\u00a7a\u5728\u7ebf" : "\u00a7c\u79bb\u7ebf") + " | \u4ea7\u80fd " + x.getOutput() + " | \u6548\u7387 " + x.getEfficiency() + "%";
            } else if (be instanceof DemoAssemblyMachineBlockEntity) {
                DemoAssemblyMachineBlockEntity x = (DemoAssemblyMachineBlockEntity)be;
                m = "\u00a7b[\u88c5\u914d\u673a] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u5f85\u673a") + " | \u5df2\u88c5 " + x.getAssembled() + " | \u901f\u5ea6 " + x.getSpeed();
            } else if (be instanceof DemoQualityScannerBlockEntity) {
                DemoQualityScannerBlockEntity x = (DemoQualityScannerBlockEntity)be;
                m = "\u00a7b[\u8d28\u68c0\u7ad9] \u00a7f\u626b\u63cf " + x.getScanned() + " | \u5408\u683c " + x.getPassed() + " | \u6b21\u54c1 " + x.getFailed();
            } else if (be instanceof DemoLaserCutterBlockEntity) {
                DemoLaserCutterBlockEntity x = (DemoLaserCutterBlockEntity)be;
                m = "\u00a7b[\u6fc0\u5149\u5207\u5272] \u00a7f" + (x.isActive() ? "\u00a7a\u6d3b\u52a8" : "\u00a7c\u505c\u6b62") + " | \u529f\u7387 " + x.getPower() + "% | \u5207\u5272 " + x.getCuts() + " | \u70ed\u91cf " + x.getHeat();
            } else if (be instanceof DemoCncMachineBlockEntity) {
                DemoCncMachineBlockEntity x = (DemoCncMachineBlockEntity)be;
                m = "\u00a7b[CNC \u4e2d\u5fc3] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u5f85\u673a") + " | \u52a0\u5de5 " + x.getProcessed() + " | \u7cbe\u5ea6 " + x.getPrecision() + "%";
            } else if (be instanceof DemoConveyorHubBlockEntity) {
                DemoConveyorHubBlockEntity x = (DemoConveyorHubBlockEntity)be;
                m = "\u00a7b[\u4f20\u9001\u67a2\u7ebd] \u00a7f" + (x.isFlowing() ? "\u00a7a\u6d41\u52a8" : "\u00a7c\u505c\u6b62") + " | \u5165 " + x.getInbound() + " | \u51fa " + x.getOutbound();
            } else if (be instanceof DemoRobotArmBlockEntity) {
                DemoRobotArmBlockEntity x = (DemoRobotArmBlockEntity)be;
                m = "\u00a7b[\u673a\u5668\u4eba\u81c2] \u00a7f" + (x.isActive() ? "\u00a7a\u6d3b\u52a8" : "\u00a7c\u505c\u6b62") + " | \u89d2\u5ea6 " + x.getAngle() + "\u00b0 | \u6293\u53d6 " + x.getPicks() + " | \u653e\u7f6e " + x.getPlaces();
            } else if (be instanceof DemoAgvDispatcherBlockEntity) {
                DemoAgvDispatcherBlockEntity x = (DemoAgvDispatcherBlockEntity)be;
                m = "\u00a7b[AGV \u8c03\u5ea6] \u00a7f" + (x.isOnline() ? "\u00a7a\u5728\u7ebf" : "\u00a7c\u79bb\u7ebf") + " | \u8f66\u961f " + x.getFleet() + " | \u5b8c\u6210 " + x.getCompleted();
            } else if (be instanceof DemoPredictiveMaintBlockEntity) {
                DemoPredictiveMaintBlockEntity x = (DemoPredictiveMaintBlockEntity)be;
                m = "\u00a7b[\u9884\u6d4b\u7ef4\u62a4] \u00a7f\u5065\u5eb7 " + x.getHealth() + "% | \u9884\u6d4b " + x.getPredicted() + " | " + (x.isAlert() ? "\u00a7c\u544a\u8b66" : "\u00a7a\u6b63\u5e38") + " | \u7ef4\u62a4 " + x.getMaintained();
            } else if (be instanceof DemoCentralSystemBlockEntity) {
                DemoCentralSystemBlockEntity x = (DemoCentralSystemBlockEntity)be;
                m = "\u00a7b[\u4e2d\u592e\u7cfb\u7edf] \u00a7f" + (x.isOptimal() ? "\u00a7a\u6700\u4f18" : "\u00a7c\u6b20\u8f7d") + " | \u8282\u70b9 " + x.getNodes() + " | \u541e\u5410 " + x.getThroughput() + " | \u8fd0\u884c " + x.getUptime();
            }
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)m), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"power").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof DemoLaserCutterBlockEntity) {
                DemoLaserCutterBlockEntity x = (DemoLaserCutterBlockEntity)be;
                x.setPower(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u529f\u7387 " + x.getPower() + "%")), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"speed").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof DemoAssemblyMachineBlockEntity) {
                DemoAssemblyMachineBlockEntity x = (DemoAssemblyMachineBlockEntity)be;
                x.setSpeed(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u901f\u5ea6 " + x.getSpeed())), false);
            }
            return 1;
        }))))));
    }

    private Demo1Events() {
    }
}

