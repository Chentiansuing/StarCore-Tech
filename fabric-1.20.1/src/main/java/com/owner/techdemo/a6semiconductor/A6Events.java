package com.owner.techdemo.a6semiconductor;

import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a6semiconductor.entity.A6MachineBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.A6WorkBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.CoolingManifoldBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.HpcRackBlockEntity;
import com.owner.techdemo.a6semiconductor.entity.LithographyBlockEntity;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Alpha 6 — 半导体设备交互与 /starcoremain semiconductor 命令集。 */
public final class A6Events {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof A6MachineBlockEntity machine)
                    || !A6Blocks.isA6(world.getBlockState(pos).getBlock())) return ActionResult.PASS;

            if (player.isSneaking()) {
                machine.toggle();
                msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭");
                return ActionResult.SUCCESS;
            }
            if (machine instanceof LithographyBlockEntity litho) {
                litho.cycleNode();
                msg(player, litho.statusLine());
            } else if (machine instanceof HpcRackBlockEntity rack) {
                rack.cycleFreq();
                msg(player, rack.statusLine());
            } else if (machine instanceof CoolingManifoldBlockEntity manifold) {
                manifold.cycleFlow();
                msg(player, manifold.statusLine());
            } else if (machine instanceof A6WorkBlockEntity work && work.kind == A6WorkBlockEntity.CLEANROOM) {
                work.cycleIso();
                msg(player, work.statusLine());
            } else {
                msg(player, machine.statusLine());
            }
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("semiconductor")
                        .executes(ctx -> {
                            for (String line : SemiconductorMechanics.constants())
                                ctx.getSource().sendMessage(Text.literal(line));
                            ctx.getSource().sendMessage(Text.literal(
                                    "§7/starcoremain semiconductor litho <nm> <NA> · yield <ISO> <die_mm2> <nm> · power <nm> <GHz> <die_mm2> · cooling <L/min> <kW> · cluster <节点数> <并行度> · recipes · status"));
                            return 1;
                        })
                        .then(literal("physics").executes(ctx -> {
                            for (String line : SemiconductorMechanics.constants())
                                ctx.getSource().sendMessage(Text.literal(line));
                            return 1;
                        }))
                        .then(literal("litho")
                                .then(argument("node", DoubleArgumentType.doubleArg(1.0, 100.0))
                                        .then(argument("na", DoubleArgumentType.doubleArg(0.05, 1.6))
                                                .executes(ctx -> {
                                                    for (String line : SemiconductorMechanics.litho(
                                                            DoubleArgumentType.getDouble(ctx, "node"),
                                                            DoubleArgumentType.getDouble(ctx, "na")))
                                                        ctx.getSource().sendMessage(Text.literal(line));
                                                    return 1;
                                                }))))
                        .then(literal("yield")
                                .then(argument("iso", IntegerArgumentType.integer(1, 9))
                                        .then(argument("die", DoubleArgumentType.doubleArg(1.0, 500.0))
                                                .then(argument("node", DoubleArgumentType.doubleArg(1.0, 100.0))
                                                        .executes(ctx -> {
                                                            for (String line : SemiconductorMechanics.yieldReport(
                                                                    IntegerArgumentType.getInteger(ctx, "iso"),
                                                                    DoubleArgumentType.getDouble(ctx, "die"),
                                                                    DoubleArgumentType.getDouble(ctx, "node")))
                                                                ctx.getSource().sendMessage(Text.literal(line));
                                                            return 1;
                                                        })))))
                        .then(literal("power")
                                .then(argument("node", DoubleArgumentType.doubleArg(1.0, 100.0))
                                        .then(argument("freq", DoubleArgumentType.doubleArg(0.1, 10.0))
                                                .then(argument("die", DoubleArgumentType.doubleArg(1.0, 500.0))
                                                        .executes(ctx -> {
                                                            for (String line : SemiconductorMechanics.power(
                                                                    DoubleArgumentType.getDouble(ctx, "node"),
                                                                    DoubleArgumentType.getDouble(ctx, "freq"),
                                                                    DoubleArgumentType.getDouble(ctx, "die")))
                                                                ctx.getSource().sendMessage(Text.literal(line));
                                                            return 1;
                                                        })))))
                        .then(literal("cooling")
                                .then(argument("flow", DoubleArgumentType.doubleArg(0.01, 100.0))
                                        .then(argument("kw", DoubleArgumentType.doubleArg(0.01, 100.0))
                                                .executes(ctx -> {
                                                    for (String line : SemiconductorMechanics.cooling(
                                                            DoubleArgumentType.getDouble(ctx, "flow"),
                                                            DoubleArgumentType.getDouble(ctx, "kw")))
                                                        ctx.getSource().sendMessage(Text.literal(line));
                                                    return 1;
                                                }))))
                        .then(literal("cluster")
                                .then(argument("nodes", IntegerArgumentType.integer(1, 1024))
                                        .then(argument("parallel", DoubleArgumentType.doubleArg(0.0, 0.999))
                                                .executes(ctx -> {
                                                    for (String line : SemiconductorMechanics.cluster(
                                                            IntegerArgumentType.getInteger(ctx, "nodes"),
                                                            DoubleArgumentType.getDouble(ctx, "parallel")))
                                                        ctx.getSource().sendMessage(Text.literal(line));
                                                    return 1;
                                                }))))
                        .then(literal("recipes").executes(ctx -> {
                            ServerCommandSource src = ctx.getSource();
                            src.sendMessage(Text.literal("§b=== 晶圆工序链（右键光刻机切节点 / 机柜切频率 / 歧管切流量）==="));
                            for (int i = 0; i < A6Recipes.FAB_LINE.length; i++) {
                                A6Recipes.FabStep s = A6Recipes.FAB_LINE[i];
                                src.sendMessage(Text.literal("§7[" + i + "] §f" + s.label()
                                        + " §7| stage §f" + s.fromStage() + "→" + s.toStage()
                                        + " §7| 介质 §f" + s.medium()
                                        + " §7| §f" + Units.power(s.kw())));
                            }
                            src.sendMessage(Text.literal("§7可选制程 §f" + String.join(" / ",
                                    java.util.Arrays.stream(A6Semiconductor.NODES).mapToObj(n -> n + " nm")
                                            .toArray(String[]::new))));
                            return 1;
                        }))
                        .then(literal("status").executes(ctx -> {
                            ServerCommandSource src = ctx.getSource();
                            ServerWorld sw = worldOf(src);
                            if (sw == null) return 1;
                            BlockPos c = BlockPos.ofFloored(src.getPosition());
                            boolean found = false;
                            for (int dx = -8; dx <= 8; dx++)
                                for (int dy = -4; dy <= 6; dy++)
                                    for (int dz = -8; dz <= 8; dz++) {
                                        if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof A6MachineBlockEntity m) {
                                            src.sendMessage(Text.literal(m.statusLine()));
                                            found = true;
                                        }
                                    }
                            if (!found) src.sendMessage(Text.literal("§7附近 8 格内没有半导体设备"));
                            return 1;
                        })));
        });
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        return src.getWorld() != null ? src.getWorld() : src.getServer().getWorld(World.OVERWORLD);
    }

    private static void msg(PlayerEntity p, String s) { p.sendMessage(Text.literal(s), false); }

    private A6Events() {}
}
