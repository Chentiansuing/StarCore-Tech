package com.owner.techdemo.computer;

import com.owner.techdemo.computer.entity.AdvancedCaseBlockEntity;
import com.owner.techdemo.computer.entity.ComputerCoreBlockEntity;
import com.owner.techdemo.computer.gui.CaseScreenHandler;
import com.owner.techdemo.computer.gui.ComputerScreenHandler;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 build101b — 电脑系统交互（右键 GUI）+ /os 命令 + 集群诊断 */
public final class ComputerEvents {

    public static void register() {
        // 右键打开 GUI
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof ComputerCoreBlockEntity core) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> ComputerScreenHandler.create(syncId, inv, core),
                        Text.literal("§bStarCore Computer")));
                return ActionResult.SUCCESS;
            }
            if (be instanceof AdvancedCaseBlockEntity ac) {
                player.openHandledScreen(CaseScreenHandler.factory(ac));
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        // /os 命令
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("os")
                .executes(c -> {
                    send(c.getSource(), "§b=== StarCore OS ===");
                    send(c.getSource(), "§7/starcoremain os help §f- 命令列表");
                    send(c.getSource(), "§7/starcoremain os <命令> §f- 执行（如 /os ls、/os echo hi > /home/a.txt）");
                    send(c.getSource(), "§7/starcoremain os status §f- 硬件/集群状态");
                    send(c.getSource(), "§7右击计算机 §f- 打开 GUI 仪表盘");
                    return 1;
                })
                .then(literal("help").executes(c -> {
                    ComputerCoreBlockEntity core = findCore(c.getSource());
                    if (core == null) { send(c.getSource(), "§c附近没有计算机（半径 8 格）"); return 0; }
                    send(c.getSource(), core.exec("help"));
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    ComputerCoreBlockEntity core = findCore(c.getSource());
                    if (core == null) { send(c.getSource(), "§c附近没有计算机"); return 0; }
                    send(c.getSource(), "§b=== 计算机状态 ===");
                    send(c.getSource(), "§7在线 §f" + (core.isOnline() ? "§a是" : "§c否") + "  供电 §f" + (core.isPowered() ? "§a是" : "§c否"));
                    send(c.getSource(), "§7CPU §f" + core.getCpuCount() + "  内存 §f" + core.getRamCount() + "  硬盘 §f" + core.getDiskCount() + "  主板 §f" + core.getBoardCount());
                    send(c.getSource(), "§7算力 §f" + core.getOs().getCpuPower() + " c/t  存储 §f" + core.getOs().getFs().usedKb() + "/" + core.getOs().getFs().getCapacityKb() + " KB");
                    send(c.getSource(), "§7集群节点 §f" + core.getClusterNodes() + "  已分发任务 §f" + core.getTasksDispatched());
                    return 1;
                }))
                .then(literal("cluster").executes(c -> {
                    ComputerCoreBlockEntity core = findCore(c.getSource());
                    if (core == null) { send(c.getSource(), "§c附近没有计算机"); return 0; }
                    send(c.getSource(), "§b=== 集群诊断 ===");
                    send(c.getSource(), "§7相邻计算机节点: §f" + core.getClusterNodes());
                    send(c.getSource(), "§7算力加成: §f+" + (core.getClusterNodes() * 5) + " c/t");
                    send(c.getSource(), "§7已分发任务: §f" + core.getTasksDispatched());
                    send(c.getSource(), "§7提示: 把多台计算机主机相邻摆放即自动组网");
                    return 1;
                }))
                .then(argument("cmd", StringArgumentType.greedyString()).executes(c -> {
                    ComputerCoreBlockEntity core = findCore(c.getSource());
                    if (core == null) { send(c.getSource(), "§c附近没有计算机"); return 0; }
                    String cmd = StringArgumentType.getString(c, "cmd").replace('_', ' ');
                    String out = core.exec(cmd);
                    if (!out.isEmpty()) send(c.getSource(), out);
                    return 1;
                }))
            );
        });
    }

    private static void send(ServerCommandSource src, String msg) {
        src.sendMessage(Text.literal(msg));
    }

    private static ComputerCoreBlockEntity findCore(ServerCommandSource src) {
        if (src.getWorld() == null) return null;
        net.minecraft.util.math.BlockPos c = net.minecraft.util.math.BlockPos.ofFloored(src.getPosition());
        for (int dx = -8; dx <= 8; dx++) for (int dy = -4; dy <= 4; dy++) for (int dz = -8; dz <= 8; dz++) {
            BlockEntity be = src.getWorld().getBlockEntity(c.add(dx, dy, dz));
            if (be instanceof ComputerCoreBlockEntity core) return core;
        }
        return null;
    }

    private ComputerEvents() {}
}
