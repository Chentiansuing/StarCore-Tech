package com.owner.techdemo.quantum13;

import com.owner.techdemo.quantum13.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.text.Text;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Prototype 2 — quantum command set */
public final class Quantum13Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("quantum13").executes(c -> {
                c.getSource().sendMessage(Text.literal("§b=== 1.3 Prototype 2 · 量子计算 ==="));
                c.getSource().sendMessage(Text.literal("§7/starcoremain quantum13 help §f- 查看帮助"));
                return 1;
            }).then(literal("help").executes(c -> {
                c.getSource().sendMessage(Text.literal("§7站在量子设备下方查看其状态"));
                return 1;
            })));
        });
    }
    private Quantum13Events() {}
}
