package com.owner.techdemo.greenstone;

import com.owner.techdemo.greenstone.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Prototype 1 — 绿石系统 · 红石的速度/稳定性升级 command set */
public final class GreenstoneEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("greenstone").executes(c -> {
                c.getSource().sendMessage(Text.literal("§b=== 1.3 Prototype 1 · 绿石系统 · 红石的速度/稳定性升级 ==="));
                c.getSource().sendMessage(Text.literal("§7/starcoremain greenstone help §f- 查看帮助"));
                return 1;
            }).then(literal("help").executes(c -> {
                c.getSource().sendMessage(Text.literal("§7/starcoremain greenstone help §f- 本帮助"));
                c.getSource().sendMessage(Text.literal("§7站在设备下方执行可读取其状态"));
                return 1;
            })));
        });
    }
    private GreenstoneEvents() {}
}
