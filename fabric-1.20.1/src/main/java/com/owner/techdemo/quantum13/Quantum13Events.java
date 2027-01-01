/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
 *  net.minecraft.server.command.ServerCommandSource
 *  net.minecraft.server.command.CommandManager
 *  net.minecraft.text.Text
 */
package com.owner.techdemo.quantum13;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

public final class Quantum13Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> StarCoreMainCommands.add((LiteralArgumentBuilder<net.minecraft.server.command.ServerCommandSource>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.server.command.CommandManager.literal((String)"quantum13").executes(c -> {
            ((net.minecraft.server.command.ServerCommandSource)c.getSource()).sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b=== 1.3 Prototype 2 \u00b7 \u91cf\u5b50\u8ba1\u7b97 ==="));
            ((net.minecraft.server.command.ServerCommandSource)c.getSource()).sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain quantum13 help \u00a7f- \u67e5\u770b\u5e2e\u52a9"));
            return 1;
        })).then(net.minecraft.server.command.CommandManager.literal((String)"help").executes(c -> {
            ((net.minecraft.server.command.ServerCommandSource)c.getSource()).sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77\u7ad9\u5728\u91cf\u5b50\u8bbe\u5907\u4e0b\u65b9\u67e5\u770b\u5176\u72b6\u6001"));
            return 1;
        })))));
    }

    private Quantum13Events() {
    }
}

