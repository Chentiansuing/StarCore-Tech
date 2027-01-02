package com.owner.techdemo.tutorial;

import com.owner.techdemo.command.StarCoreMainCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.network.PacketByteBuf;
import io.netty.buffer.Unpooled;

import static net.minecraft.server.command.CommandManager.literal;

/**
 * 1.3-prerelease1 — 游戏内教程服务端入口：/starcoremain tutorial。
 * 通过 Fabric 网络包通知客户端打开教程界面（替代已移除的 Ponder）。
 */
public final class SctTutorial {

    public static final Identifier PACKET = new Identifier("starcoretech", "tutorial");

    public static void register() {
        StarCoreMainCommands.add(literal("tutorial").executes(ctx -> {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            ServerPlayNetworking.send(player, PACKET, new PacketByteBuf(Unpooled.buffer()));
            player.sendMessage(Text.literal("§b[教程] 已打开 StarCore Comprehensive 游戏内教程（按 H 可随时重开）"), false);
            return 1;
        }));
    }

    private SctTutorial() {}
}
