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
package com.owner.techdemo.prealpha1;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

public final class PreAlpha1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> StarCoreMainCommands.add((LiteralArgumentBuilder<net.minecraft.server.command.ServerCommandSource>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.server.command.CommandManager.literal((String)"prealpha1").executes(c -> {
            ((net.minecraft.server.command.ServerCommandSource)c.getSource()).sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b=== 1.3 Pre-Alpha 1 \u00b7 build 11a ==="));
            ((net.minecraft.server.command.ServerCommandSource)c.getSource()).sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain prealpha1 help \u00a7f- \u67e5\u770b\u5e2e\u52a9"));
            return 1;
        })).then(net.minecraft.server.command.CommandManager.literal((String)"help").executes(c -> {
            ((net.minecraft.server.command.ServerCommandSource)c.getSource()).sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77\u4f20\u52a8\u6746/\u8bb0\u5f55\u5668/\u6444\u50cf\u673a/\u673a\u7bb1/\u6e38\u620f\u673a/\u7ec4\u88c5\u673a\u5e8a/\u7ec4\u88c5\u673a\u5668/\u6676\u4f53\u7ba1"));
            return 1;
        })))));
    }

    private PreAlpha1Events() {
    }
}

