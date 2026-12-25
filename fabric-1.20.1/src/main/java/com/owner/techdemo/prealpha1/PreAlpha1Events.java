package com.owner.techdemo.prealpha1;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.text.Text;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Pre-Alpha 1 build 11a command set */
public final class PreAlpha1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("prealpha1").executes(c -> {
                c.getSource().sendMessage(Text.literal("§b=== 1.3 Pre-Alpha 1 · build 11a ==="));
                c.getSource().sendMessage(Text.literal("§7/starcoremain prealpha1 help §f- 查看帮助"));
                return 1;
            }).then(literal("help").executes(c -> {
                c.getSource().sendMessage(Text.literal("§7传动杆/记录器/摄像机/机箱/游戏机/组装机床/组装机器/晶体管"));
                return 1;
            })));
        });
    }
    private PreAlpha1Events() {}
}
