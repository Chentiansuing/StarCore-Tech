package com.owner.techdemo.p13;

import com.owner.techdemo.p13.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Prototype 1 — Prototype 1 · 新型科技机械 command set */
public final class P13Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("p13").executes(c -> {
                c.getSource().sendMessage(Text.literal("§b=== 1.3 Prototype 1 · Prototype 1 · 新型科技机械 ==="));
                c.getSource().sendMessage(Text.literal("§7/starcoremain p13 help §f- 查看帮助"));
                return 1;
            }).then(literal("help").executes(c -> {
                c.getSource().sendMessage(Text.literal("§7/starcoremain p13 help §f- 本帮助"));
                c.getSource().sendMessage(Text.literal("§7站在设备下方执行可读取其状态"));
                return 1;
            })));
        });
    }
    private P13Events() {}
}
