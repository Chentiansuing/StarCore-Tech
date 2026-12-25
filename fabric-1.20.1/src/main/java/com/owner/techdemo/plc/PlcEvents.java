package com.owner.techdemo.plc;

import com.owner.techdemo.plc.entity.PlcBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import static net.minecraft.server.command.CommandManager.literal;
import static net.minecraft.server.command.CommandManager.argument;
import com.mojang.brigadier.arguments.StringArgumentType;

/** 1.3 build43a — PLC 命令：/plc program <代码> / regs / run / stop / default */
public final class PlcEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("plc")
                .executes(c -> {
                    c.getSource().sendMessage(Text.literal("§b=== PLC 可编程逻辑控制器 ==="));
                    c.getSource().sendMessage(Text.literal("§7/starcoremain plc program <代码|default> §f- 写入程序（_ 表示空格，| 表示换行）"));
                    c.getSource().sendMessage(Text.literal("§7/starcoremain plc regs §f- 查看 R0-R7 寄存器 / 周期 / PC"));
                    c.getSource().sendMessage(Text.literal("§7/starcoremain plc run|stop §f- 运行/暂停"));
                    return 1;
                })
                .then(literal("program")
                    .then(argument("code", StringArgumentType.greedyString()).executes(c -> {
                        PlcBlockEntity plc = targetPlc(c.getSource());
                        if (plc == null) { c.getSource().sendMessage(Text.literal("§c请看向 PLC 方块（8 格内）")); return 0; }
                        String code = StringArgumentType.getString(c, "code");
                        if ("default".equalsIgnoreCase(code)) code = PlcBlockEntity.DEFAULT_PROGRAM;
                        else code = code.replace('_', ' ').replace('|', '\n');
                        plc.setSource(code);
                        c.getSource().sendMessage(Text.literal("§a程序已写入：" + plc.getProgramSize() + " 条指令"));
                        return 1;
                    })))
                .then(literal("regs").executes(c -> {
                    PlcBlockEntity plc = targetPlc(c.getSource());
                    if (plc == null) { c.getSource().sendMessage(Text.literal("§c请看向 PLC 方块")); return 0; }
                    StringBuilder sb = new StringBuilder("§b寄存器: ");
                    for (int i = 0; i < 8; i++) sb.append("R").append(i).append("=").append(plc.getReg(i)).append(" ");
                    c.getSource().sendMessage(Text.literal(sb.toString()));
                    c.getSource().sendMessage(Text.literal("§7周期=" + plc.getCycles() + " PC=" + plc.getPc()
                            + " 输出=" + plc.getOutput(0) + "," + plc.getOutput(1)));
                    return 1;
                }))
                .then(literal("run").executes(c -> {
                    PlcBlockEntity plc = targetPlc(c.getSource());
                    if (plc == null) return 0;
                    plc.setRunning(true);
                    c.getSource().sendMessage(Text.literal("§aPLC 已运行"));
                    return 1;
                }))
                .then(literal("stop").executes(c -> {
                    PlcBlockEntity plc = targetPlc(c.getSource());
                    if (plc == null) return 0;
                    plc.setRunning(false);
                    c.getSource().sendMessage(Text.literal("§ePLC 已暂停"));
                    return 1;
                }))
            );
        });
    }

    /** 找玩家视线方向 8 格内的 PLC（简化：直接取玩家脚下附近最近的 PLC）。 */
    private static PlcBlockEntity targetPlc(ServerCommandSource src) {
        if (src.getWorld() == null) return null;
        BlockPos origin = BlockPos.ofFloored(src.getPosition());
        for (int dx = -4; dx <= 4; dx++) for (int dy = -4; dy <= 4; dy++) for (int dz = -4; dz <= 4; dz++) {
            BlockEntity be = src.getWorld().getBlockEntity(origin.add(dx, dy, dz));
            if (be instanceof PlcBlockEntity plc) return plc;
        }
        return null;
    }

    private PlcEvents() {}
}
