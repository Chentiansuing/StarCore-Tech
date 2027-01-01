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
package com.owner.techdemo.nano1;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.nano1.entity.NanoAssemblerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoControllerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoDisassemblerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoFabricatorBlockEntity;
import com.owner.techdemo.nano1.entity.NanoInjectorBlockEntity;
import com.owner.techdemo.nano1.entity.NanoPurifierBlockEntity;
import com.owner.techdemo.nano1.entity.NanoReplicatorBlockEntity;
import com.owner.techdemo.nano1.entity.NanoScannerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoStorageBlockEntity;
import com.owner.techdemo.nano1.entity.NanoSynthesizerBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Nano1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> StarCoreMainCommands.add((LiteralArgumentBuilder<net.minecraft.server.command.ServerCommandSource>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.server.command.CommandManager.literal((String)"nano").then(net.minecraft.server.command.CommandManager.literal((String)"help").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b=== 1.2 Alpha 1 \u00b7 \u7eb3\u7c73\u79d1\u6280\u4e0e\u5206\u5b50\u5236\u9020 ==="), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain nano status \u00a7f- \u8bbe\u5907\u72b6\u6001"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain nano power <n> \u00a7f- \u5408\u6210\u5668\u4f9b\u80fd"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain nano tier <n> \u00a7f- \u5236\u9020\u673a\u7b49\u7ea7"), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"status").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            Object m = "\u00a77\u7ad9\u5728\u7eb3\u7c73\u8bbe\u5907\u4e0a\u65b9\u6267\u884c /nano status";
            if (be instanceof NanoAssemblerBlockEntity) {
                NanoAssemblerBlockEntity x = (NanoAssemblerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u88c5\u914d\u5668] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u539f\u5b50 " + x.getAtoms() + " | \u8fdb\u5ea6 " + x.getProgress() + "%";
            } else if (be instanceof NanoDisassemblerBlockEntity) {
                NanoDisassemblerBlockEntity x = (NanoDisassemblerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u5206\u89e3\u5668] \u00a7f" + (x.isActive() ? "\u00a7a\u6d3b\u52a8" : "\u00a7c\u505c\u6b62") + " | \u539f\u5b50 " + x.getAtoms() + " | \u5b58\u50a8 " + x.getStored();
            } else if (be instanceof NanoFabricatorBlockEntity) {
                NanoFabricatorBlockEntity x = (NanoFabricatorBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u5236\u9020\u673a] \u00a7f" + (x.isOnline() ? "\u00a7a\u5728\u7ebf" : "\u00a7c\u79bb\u7ebf") + " | \u5236\u9020 " + x.getFabricated() + " | \u7b49\u7ea7 " + x.getTier() + " | \u539f\u5b50 " + x.getAtoms();
            } else if (be instanceof NanoReplicatorBlockEntity) {
                NanoReplicatorBlockEntity x = (NanoReplicatorBlockEntity)be;
                m = "\u00a7b[\u5206\u5b50\u590d\u5236\u673a] \u00a7f" + (x.isStable() ? "\u00a7a\u7a33\u5b9a" : "\u00a7c\u5145\u80fd") + " | \u590d\u5236 " + x.getCopies() + " | \u4fdd\u771f " + x.getFidelity() + "%";
            } else if (be instanceof NanoScannerBlockEntity) {
                NanoScannerBlockEntity x = (NanoScannerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u626b\u63cf\u4eea] \u00a7f" + (x.isActive() ? "\u00a7a\u6d3b\u52a8" : "\u00a7c\u505c\u6b62") + " | \u626b\u63cf " + x.getScanned() + " | \u7ed3\u6784 " + x.getStructures();
            } else if (be instanceof NanoInjectorBlockEntity) {
                NanoInjectorBlockEntity x = (NanoInjectorBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u6ce8\u5165\u5668] \u00a7f" + (x.isActive() ? "\u00a7a\u6d3b\u52a8" : "\u00a7c\u505c\u6b62") + " | \u5242\u91cf " + x.getDose() + " | \u6ce8\u5165 " + x.getInjected();
            } else if (be instanceof NanoPurifierBlockEntity) {
                NanoPurifierBlockEntity x = (NanoPurifierBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u51c0\u5316\u5668] \u00a7f" + (x.isClean() ? "\u00a7a\u7eaf\u51c0" : "\u00a7c\u5904\u7406\u4e2d") + " | \u7eaf\u5ea6 " + x.getPurity() + "% | \u5904\u7406 " + x.getProcessed();
            } else if (be instanceof NanoSynthesizerBlockEntity) {
                NanoSynthesizerBlockEntity x = (NanoSynthesizerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u5408\u6210\u5668] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u5408\u6210 " + x.getSynthesized() + " | \u80fd\u91cf " + x.getEnergy();
            } else if (be instanceof NanoStorageBlockEntity) {
                NanoStorageBlockEntity x = (NanoStorageBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u5b58\u50a8\u9635\u5217] \u00a7f" + (x.isSealed() ? "\u00a7a\u5bc6\u5c01" : "\u00a7c\u5f00\u653e") + " | \u5b58\u50a8 " + x.getStored() + "/" + x.getCapacity() + " | \u5360\u7528 " + x.getUsed() + "%";
            } else if (be instanceof NanoControllerBlockEntity) {
                NanoControllerBlockEntity x = (NanoControllerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u4e3b\u673a] \u00a7f" + (x.isOptimal() ? "\u00a7a\u6700\u4f18" : "\u00a7c\u6b20\u8f7d") + " | \u8282\u70b9 " + x.getNodes() + " | \u4ea7\u80fd " + x.getOutput() + " | \u5468\u671f " + x.getCycles();
            }
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)m), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"power").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof NanoSynthesizerBlockEntity) {
                NanoSynthesizerBlockEntity x = (NanoSynthesizerBlockEntity)be;
                x.setEnergy(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u80fd\u91cf " + x.getEnergy())), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"tier").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)16)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof NanoFabricatorBlockEntity) {
                NanoFabricatorBlockEntity x = (NanoFabricatorBlockEntity)be;
                x.setTier(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u7b49\u7ea7 " + x.getTier())), false);
            }
            return 1;
        }))))));
    }

    private Nano1Events() {
    }
}

