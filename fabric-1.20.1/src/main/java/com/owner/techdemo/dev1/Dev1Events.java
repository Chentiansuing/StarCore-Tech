/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
 *  net.fabricmc.fabric.api.event.player.UseBlockCallback
 *  net.minecraft.util.ActionResult
 *  net.minecraft.server.command.ServerCommandSource
 *  net.minecraft.server.command.CommandManager
 *  net.minecraft.text.Text
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.server.network.ServerPlayerEntity
 */
package com.owner.techdemo.dev1;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.dev1.entity.DevControllerBlockEntity;
import com.owner.techdemo.dev1.entity.DevDebugTerminalBlockEntity;
import com.owner.techdemo.dev1.entity.DevEnergyProbeBlockEntity;
import com.owner.techdemo.dev1.entity.DevGearHousingBlockEntity;
import com.owner.techdemo.dev1.entity.DevGearShaftBlockEntity;
import com.owner.techdemo.dev1.entity.DevLargeGearBlockEntity;
import com.owner.techdemo.dev1.entity.DevMonitorBlockEntity;
import com.owner.techdemo.dev1.entity.DevMotorTier1BlockEntity;
import com.owner.techdemo.dev1.entity.DevMotorTier2BlockEntity;
import com.owner.techdemo.dev1.entity.DevMotorTier3BlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Dev1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> StarCoreMainCommands.add((LiteralArgumentBuilder<net.minecraft.server.command.ServerCommandSource>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.server.command.CommandManager.literal((String)"dev").then(net.minecraft.server.command.CommandManager.literal((String)"help").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b=== Dev 1.0 build221a \u00b7 \u5f00\u53d1\u8005\u5de5\u5177\u96c6 ==="), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain dev status \u00a7f- \u5f53\u524d\u8bbe\u5907\u72b6\u6001"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain dev api \u00a7f- API \u7248\u672c\u4e0e\u63a5\u5165\u8bf4\u660e"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain dev power <n> \u00a7f- \u63a7\u5236\u5668\u529f\u7387"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain dev rpm <n> \u00a7f- \u9a6c\u8fbe\u8f6c\u901f"), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"api").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b[StarCore API] \u00a7f\u7248\u672c 1 | energy() / machines() / registry() \u00a77\u2014 \u5176\u4ed6\u6a21\u7ec4\u53ef\u7ecf api \u5305\u63a5\u5165"), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"status").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            Object m = "\u00a77\u7ad9\u5728 dev \u8bbe\u5907\u4e0a\u65b9\u6267\u884c /dev status";
            if (be instanceof DevMotorTier1BlockEntity) {
                DevMotorTier1BlockEntity x = (DevMotorTier1BlockEntity)be;
                m = "\u00a7b[\u4e00\u7ea7\u9a6c\u8fbe] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u8f6c\u901f " + x.getRpm() + " | \u626d\u77e9 " + x.getTorque();
            } else if (be instanceof DevMotorTier2BlockEntity) {
                DevMotorTier2BlockEntity x = (DevMotorTier2BlockEntity)be;
                m = "\u00a7b[\u4e8c\u7ea7\u9a6c\u8fbe] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u8f6c\u901f " + x.getRpm() + " | \u626d\u77e9 " + x.getTorque();
            } else if (be instanceof DevMotorTier3BlockEntity) {
                DevMotorTier3BlockEntity x = (DevMotorTier3BlockEntity)be;
                m = "\u00a7b[\u4e09\u7ea7\u9a6c\u8fbe] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u8f6c\u901f " + x.getRpm() + " | \u626d\u77e9 " + x.getTorque();
            } else if (be instanceof DevLargeGearBlockEntity) {
                DevLargeGearBlockEntity x = (DevLargeGearBlockEntity)be;
                m = "\u00a7b[\u5927\u578b\u9f7f\u8f6e] \u00a7f" + (x.isSpinning() ? "\u00a7a\u8f6c\u52a8" : "\u00a7c\u9759\u6b62") + " | \u9f7f\u6570 " + x.getTeeth() + " | \u8fde\u63a5 " + x.getLinks() + " | \u626d\u77e9 " + x.getTorque();
            } else if (be instanceof DevDebugTerminalBlockEntity) {
                DevDebugTerminalBlockEntity x = (DevDebugTerminalBlockEntity)be;
                m = "\u00a7b[\u8c03\u8bd5\u7ec8\u7aef] \u00a7f\u626b\u63cf " + x.getScanned() + " \u65b9\u5757 | \u673a\u5668 " + x.getMachines() + " | \u5468\u671f " + x.getTicks();
            } else if (be instanceof DevEnergyProbeBlockEntity) {
                DevEnergyProbeBlockEntity x = (DevEnergyProbeBlockEntity)be;
                m = "\u00a7b[\u80fd\u91cf\u63a2\u9488] \u00a7f\u68c0\u51fa " + x.getDetected() + " | \u5cf0\u503c " + x.getPeak() + " | \u91c7\u6837 " + x.getSamples();
            } else if (be instanceof DevMonitorBlockEntity) {
                DevMonitorBlockEntity x = (DevMonitorBlockEntity)be;
                m = "\u00a7b[\u7cfb\u7edf\u76d1\u89c6\u5668] \u00a7f\u5b9e\u4f53 " + x.getEntities() + " | BE " + x.getBlockentities() + " | \u5468\u671f " + x.getCycles();
            } else if (be instanceof DevControllerBlockEntity) {
                DevControllerBlockEntity x = (DevControllerBlockEntity)be;
                m = "\u00a7b[\u5f00\u53d1\u63a7\u5236\u5668] \u00a7f" + (x.isActive() ? "\u00a7a\u6d3b\u52a8" : "\u00a7c\u5173\u95ed") + " | \u529f\u7387 " + x.getPower() + "% | \u8fde\u63a5 " + x.getLinks();
            } else if (be instanceof DevGearShaftBlockEntity) {
                DevGearShaftBlockEntity x = (DevGearShaftBlockEntity)be;
                m = "\u00a7b[\u4f20\u52a8\u8f74] \u00a7f\u901f\u5ea6 " + x.getSpeed() + " | \u8fde\u63a5 " + x.getLinks() + " | \u5468\u671f " + x.getCycles();
            } else if (be instanceof DevGearHousingBlockEntity) {
                DevGearHousingBlockEntity x = (DevGearHousingBlockEntity)be;
                m = "\u00a7b[\u9f7f\u8f6e\u5916\u58f3] \u00a7f\u5b8c\u6574\u5ea6 " + x.getIntegrity() + "% | \u963b\u5c3c " + x.getDamping() + " | " + (x.isSealed() ? "\u00a7a\u5bc6\u5c01" : "\u00a7c\u5f00\u653e");
            }
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)m), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"power").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof DevControllerBlockEntity) {
                DevControllerBlockEntity x = (DevControllerBlockEntity)be;
                x.setPower(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u529f\u7387 " + x.getPower() + "%")), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"rpm").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)0, (int)4000)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            int n = IntegerArgumentType.getInteger((CommandContext)c, (String)"n");
            if (be instanceof DevMotorTier1BlockEntity) {
                DevMotorTier1BlockEntity x = (DevMotorTier1BlockEntity)be;
                x.setRpm(n);
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u8f6c\u901f " + x.getRpm())), false);
            } else if (be instanceof DevMotorTier2BlockEntity) {
                DevMotorTier2BlockEntity x = (DevMotorTier2BlockEntity)be;
                x.setRpm(n);
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u8f6c\u901f " + x.getRpm())), false);
            } else if (be instanceof DevMotorTier3BlockEntity) {
                DevMotorTier3BlockEntity x = (DevMotorTier3BlockEntity)be;
                x.setRpm(n);
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u8f6c\u901f " + x.getRpm())), false);
            }
            return 1;
        }))))));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) {
                return net.minecraft.util.ActionResult.PASS;
            }
            net.minecraft.block.entity.BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof DevLargeGearBlockEntity) {
                DevLargeGearBlockEntity x = (DevLargeGearBlockEntity)be;
                player.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7b[\u5927\u578b\u9f7f\u8f6e] \u00a7f\u9f7f\u6570 " + x.getTeeth() + " | \u8fde\u63a5 " + x.getLinks() + " | \u626d\u77e9 " + x.getTorque())), false);
                return net.minecraft.util.ActionResult.SUCCESS;
            }
            if (be instanceof DevEnergyProbeBlockEntity) {
                DevEnergyProbeBlockEntity x = (DevEnergyProbeBlockEntity)be;
                player.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7b[\u80fd\u91cf\u63a2\u9488] \u00a7f\u68c0\u51fa " + x.getDetected() + " | \u5cf0\u503c " + x.getPeak())), false);
                return net.minecraft.util.ActionResult.SUCCESS;
            }
            return net.minecraft.util.ActionResult.PASS;
        });
    }

    private Dev1Events() {
    }
}

