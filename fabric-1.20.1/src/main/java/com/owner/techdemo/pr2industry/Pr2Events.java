package com.owner.techdemo.pr2industry;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.pr2industry.entity.Pr2WorkBlockEntity;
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

/** 1.3 Prerelease 2 — 重工业设备交互与 /starcoremain pr2 命令集。 */
public final class Pr2Events {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof Pr2WorkBlockEntity machine)
                    || !Pr2Blocks.isPr2(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            if (player.isSneaking()) {
                machine.toggle();
                msg(player, machine.enabled ? "§a[Pr2] 机组已启用" : "§7[Pr2] 机组已关闭");
            } else {
                msg(player, machine.statusLine());
                msg(player, "§7投入槽 0 物料自动加工；潜行右键启停；相邻市电/流体/热网提供协同");
            }
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("pr2")
                    .executes(ctx -> {
                        send(ctx.getSource(), Pr2Mechanics.constants());
                        return 1;
                    });

            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), Pr2Mechanics.constants());
                return 1;
            }));

            root.then(literal("mining")
                    .then(argument("bucket_m3", DoubleArgumentType.doubleArg(0.5, 20.0))
                            .then(argument("cycle_s", DoubleArgumentType.doubleArg(2.0, 120.0))
                                    .then(argument("belt_m", DoubleArgumentType.doubleArg(1.0, 500.0))
                                            .then(argument("angle_deg", DoubleArgumentType.doubleArg(0.0, 18.0))
                                                    .executes(ctx -> {
                                                        send(ctx.getSource(), Pr2Mechanics.miningReport(
                                                                DoubleArgumentType.getDouble(ctx, "bucket_m3"),
                                                                DoubleArgumentType.getDouble(ctx, "cycle_s"),
                                                                DoubleArgumentType.getDouble(ctx, "belt_m"),
                                                                DoubleArgumentType.getDouble(ctx, "angle_deg")));
                                                        return 1;
                                                    }))))));

            root.then(literal("rolling")
                    .then(argument("h0_mm", DoubleArgumentType.doubleArg(5.0, 500.0))
                            .then(argument("h1_mm", DoubleArgumentType.doubleArg(1.0, 100.0))
                                    .then(argument("temp_c", DoubleArgumentType.doubleArg(600.0, 1600.0))
                                            .then(argument("speed_ms", DoubleArgumentType.doubleArg(0.1, 20.0))
                                                    .executes(ctx -> {
                                                        send(ctx.getSource(), Pr2Mechanics.rollingReport(
                                                                DoubleArgumentType.getDouble(ctx, "h0_mm"),
                                                                DoubleArgumentType.getDouble(ctx, "h1_mm"),
                                                                DoubleArgumentType.getDouble(ctx, "temp_c"),
                                                                DoubleArgumentType.getDouble(ctx, "speed_ms")));
                                                        return 1;
                                                    }))))));

            root.then(literal("metallurgy")
                    .then(argument("billet_kg", DoubleArgumentType.doubleArg(10.0, 10000.0))
                            .then(argument("start_c", DoubleArgumentType.doubleArg(600.0, 1700.0))
                                    .then(argument("end_c", DoubleArgumentType.doubleArg(20.0, 500.0))
                                            .then(argument("solid_s", DoubleArgumentType.doubleArg(10.0, 5000.0))
                                                    .executes(ctx -> {
                                                        send(ctx.getSource(), Pr2Mechanics.metallurgyReport(
                                                                DoubleArgumentType.getDouble(ctx, "billet_kg"),
                                                                DoubleArgumentType.getDouble(ctx, "start_c"),
                                                                DoubleArgumentType.getDouble(ctx, "end_c"),
                                                                DoubleArgumentType.getDouble(ctx, "solid_s")));
                                                        return 1;
                                                    }))))));

            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== Prerelease 2 矿山→冶金→出货工序链 ==="));
                for (String line : Pr2Recipes.FLOW) src.sendMessage(Text.literal("§f" + line));
                return 1;
            }));

            root.then(literal("status").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                ServerWorld sw = worldOf(src);
                if (sw == null) return 1;
                BlockPos c = BlockPos.ofFloored(src.getPosition());
                boolean found = false;
                for (int dx = -12; dx <= 12; dx++)
                    for (int dy = -4; dy <= 6; dy++)
                        for (int dz = -12; dz <= 12; dz++) {
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof Pr2WorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 Pr2 重工业设备"));
                return 1;
            }));

            StarCoreMainCommands.add(root);
        });
    }

    private static void send(ServerCommandSource src, String[] lines) {
        for (String line : lines) src.sendMessage(Text.literal(line));
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        return src.getWorld() != null ? src.getWorld() : src.getServer().getWorld(World.OVERWORLD);
    }

    private static void msg(PlayerEntity p, String s) { p.sendMessage(Text.literal(s), false); }

    private Pr2Events() {}
}
