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
import com.owner.techdemo.nano1.entity.NanoPurifierBlockEntity;
import com.owner.techdemo.nano1.entity.NanoScannerBlockEntity;
import com.owner.techdemo.nano1.entity.NanoStorageBlockEntity;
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
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"status").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            Object m = "\u00a77\u7ad9\u5728\u7eb3\u7c73\u8bbe\u5907\u4e0a\u65b9\u6267\u884c /nano status";
            if (be instanceof NanoAssemblerBlockEntity) {
                NanoAssemblerBlockEntity x = (NanoAssemblerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u88c5\u914d\u5668] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u539f\u5b50 " + x.getAtoms() + " | \u8fdb\u5ea6 " + x.getProgress() + "%";
                                                } else if (be instanceof NanoScannerBlockEntity) {
                NanoScannerBlockEntity x = (NanoScannerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u626b\u63cf\u4eea] \u00a7f" + (x.isActive() ? "\u00a7a\u6d3b\u52a8" : "\u00a7c\u505c\u6b62") + " | \u626b\u63cf " + x.getScanned() + " | \u7ed3\u6784 " + x.getStructures();
                        } else if (be instanceof NanoPurifierBlockEntity) {
                NanoPurifierBlockEntity x = (NanoPurifierBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u51c0\u5316\u5668] \u00a7f" + (x.isClean() ? "\u00a7a\u7eaf\u51c0" : "\u00a7c\u5904\u7406\u4e2d") + " | \u7eaf\u5ea6 " + x.getPurity() + "% | \u5904\u7406 " + x.getProcessed();
                        } else if (be instanceof NanoStorageBlockEntity) {
                NanoStorageBlockEntity x = (NanoStorageBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u5b58\u50a8\u9635\u5217] \u00a7f" + (x.isSealed() ? "\u00a7a\u5bc6\u5c01" : "\u00a7c\u5f00\u653e") + " | \u5b58\u50a8 " + x.getStored() + "/" + x.getCapacity() + " | \u5360\u7528 " + x.getUsed() + "%";
            } else if (be instanceof NanoControllerBlockEntity) {
                NanoControllerBlockEntity x = (NanoControllerBlockEntity)be;
                m = "\u00a7b[\u7eb3\u7c73\u4e3b\u673a] \u00a7f" + (x.isOptimal() ? "\u00a7a\u6700\u4f18" : "\u00a7c\u6b20\u8f7d") + " | \u8282\u70b9 " + x.getNodes() + " | \u4ea7\u80fd " + x.getOutput() + " | \u5468\u671f " + x.getCycles();
            }
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)m), false);
            return 1;
        })))))));
    }

    private Nano1Events() {
    }
}

