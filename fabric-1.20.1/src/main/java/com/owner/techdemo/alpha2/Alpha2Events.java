package com.owner.techdemo.alpha2;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.owner.techdemo.alpha2.entity.ComputerBlockEntity;
import com.owner.techdemo.network.NetworkManager;
import com.owner.techdemo.network.NetworkType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.inventory.SimpleInventory;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha 2 事件：电脑 GUI / 网络诊断命令 / 方块交互 */
public final class Alpha2Events {

    public static void register() {
        // === 命令 /network ===
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("network")
                    .then(literal("scan").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        net.minecraft.util.math.BlockPos pos = p.getBlockPos();
                        StringBuilder sb = new StringBuilder("§b[网络扫描] §f位置 " + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "\n");
                        for (NetworkType t : NetworkType.values()) {
                            int size = NetworkManager.findNetwork(p.getWorld(), pos, t).size();
                            sb.append("§7").append(t.getChineseName()).append(": §f").append(size).append(" 节点\n");
                        }
                        p.sendMessage(Text.literal(sb.toString()), false);
                        return 1;
                    }))
                    .then(literal("diag").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(findComputerPos(p));
                        if (be instanceof ComputerBlockEntity computer) {
                            p.sendMessage(Text.literal(computer.diagnostic()), false);
                        } else {
                            p.sendMessage(Text.literal("§c[网络] 附近没有电脑"), false);
                        }
                        return 1;
                    }))
                    .then(literal("type")
                            .then(argument("type", StringArgumentType.word()).executes(ctx -> {
                                PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                String t = StringArgumentType.getString(ctx, "type").toLowerCase();
                                NetworkType type = switch (t) {
                                    case "energy", "e", "能量" -> NetworkType.ENERGY;
                                    case "fluid", "f", "流体" -> NetworkType.FLUID;
                                    case "mechanical", "m", "机械" -> NetworkType.MECHANICAL;
                                    default -> NetworkType.DATA;
                                };
                                int size = NetworkManager.findNetwork(p.getWorld(), p.getBlockPos(), type).size();
                                p.sendMessage(Text.literal("§b[网络] §f" + type.getChineseName() + ": " + size + " 节点"), false);
                                return 1;
                            })))
            );
        });

        // === 方块右击：电脑开 GUI，传送带调速度，网络终端诊断 ===
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            net.minecraft.block.BlockState st = world.getBlockState(hit.getBlockPos());

            if (be instanceof ComputerBlockEntity computer) {
                // 电脑 GUI：用 9x3 容器模拟终端界面（诊断信息通过聊天显示）
                openComputerGui(player, computer);
                return ActionResult.SUCCESS;
            }
            if (be instanceof com.owner.techdemo.alpha2.entity.ConveyorV2BlockEntity conveyor) {
                if (player.isSneaking()) {
                    int ns = conveyor.getSpeed() >= 5 ? 1 : conveyor.getSpeed() + 1;
                    conveyor.setSpeed(ns);
                    player.sendMessage(Text.literal("§6[传送带] 速度调至 " + ns + " 档"), false);
                } else {
                    player.sendMessage(Text.literal("§6[传送带] 速度 " + conveyor.getSpeed() + " 档 | 已运送 " + conveyor.getMoved()
                            + " 件 | §7潜行右击调速"), false);
                }
                return ActionResult.SUCCESS;
            }
            if (st.isOf(Alpha2Blocks.NETWORK_TERMINAL)) {
                NetworkSnapshotLocal snap = new NetworkSnapshotLocal(NetworkManager.snapshot(world, hit.getBlockPos(), NetworkType.DATA));
                player.sendMessage(Text.literal("§b[网络终端] §f数据网络 " + snap.size + " 节点 | 产出 " + snap.produced + " | 消耗 " + snap.consumed), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private static void openComputerGui(PlayerEntity player, ComputerBlockEntity computer) {
        player.sendMessage(Text.literal(computer.diagnostic()), false);
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, new SimpleInventory(27)),
                Text.literal("§b星核电脑 v2.0")));
    }

    /** 在玩家附近找电脑（半径8） */
    private static net.minecraft.util.math.BlockPos findComputerPos(PlayerEntity player) {
        for (int dx=-8; dx<=8; dx++) for (int dy=-4; dy<=4; dy++) for (int dz=-8; dz<=8; dz++) {
            net.minecraft.util.math.BlockPos p = player.getBlockPos().add(dx,dy,dz);
            if (player.getWorld().getBlockEntity(p) instanceof ComputerBlockEntity) return p;
        }
        return player.getBlockPos();
    }

    private record NetworkSnapshotLocal(int size, int produced, int consumed) {
        NetworkSnapshotLocal(com.owner.techdemo.network.NetworkSnapshot s) {
            this(s.size(), s.getProduced(), s.getConsumed());
        }
    }

    private Alpha2Events() {}
}
