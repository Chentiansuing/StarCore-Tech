package com.owner.techdemo.b4transmission;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.b4transmission.entity.B4WorkBlockEntity;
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

/** 1.3 Beta 4 — 传动设备交互与 /starcoremain beta4 命令集。 */
public final class B4Events {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof B4WorkBlockEntity machine)
                    || !B4Blocks.isB4(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            if (player.isSneaking()) {
                machine.toggle();
                msg(player, machine.isEnabled() ? "§a传动机组已启用" : "§7传动机组已关闭");
            } else {
                msg(player, machine.statusLine());
            }
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("beta4")
                    .executes(ctx -> {
                        send(ctx.getSource(), TransmissionMechanics.constants());
                        return 1;
                    })
                    .then(literal("physics").executes(ctx -> {
                        send(ctx.getSource(), TransmissionMechanics.constants());
                        return 1;
                    }))
                    .then(literal("units").executes(ctx -> {
                        send(ctx.getSource(), PowerUnits.table());
                        return 1;
                    }));

            root.then(literal("shaft")
                    .then(argument("torque", DoubleArgumentType.doubleArg(0.0, 100000.0))
                            .then(argument("rpm", DoubleArgumentType.doubleArg(0.0, 100000.0))
                                    .executes(ctx -> {
                                        send(ctx.getSource(), TransmissionMechanics.shaftReport(
                                                DoubleArgumentType.getDouble(ctx, "torque"),
                                                DoubleArgumentType.getDouble(ctx, "rpm")));
                                        return 1;
                                    }))));

            root.then(literal("gear")
                    .then(argument("z1", IntegerArgumentType.integer(4, 256))
                            .then(argument("z2", IntegerArgumentType.integer(4, 256))
                                    .then(argument("torque", DoubleArgumentType.doubleArg(0.0, 100000.0))
                                            .then(argument("rpm", DoubleArgumentType.doubleArg(0.0, 100000.0))
                                                    .executes(ctx -> {
                                                        send(ctx.getSource(), TransmissionMechanics.gearReport(
                                                                IntegerArgumentType.getInteger(ctx, "z1"),
                                                                IntegerArgumentType.getInteger(ctx, "z2"),
                                                                DoubleArgumentType.getDouble(ctx, "torque"),
                                                                DoubleArgumentType.getDouble(ctx, "rpm")));
                                                        return 1;
                                                    }))))));

            root.then(literal("thermal")
                    .then(argument("mass_flow", DoubleArgumentType.doubleArg(0.0, 10000.0))
                            .then(argument("cp", DoubleArgumentType.doubleArg(0.01, 20.0))
                                    .then(argument("delta_t", DoubleArgumentType.doubleArg(0.0, 5000.0))
                                            .executes(ctx -> {
                                                send(ctx.getSource(), TransmissionMechanics.thermalReport(
                                                        DoubleArgumentType.getDouble(ctx, "mass_flow"),
                                                        DoubleArgumentType.getDouble(ctx, "cp"),
                                                        DoubleArgumentType.getDouble(ctx, "delta_t")));
                                                return 1;
                                            })))));

            root.then(literal("turbine")
                    .then(argument("mass_flow", DoubleArgumentType.doubleArg(0.0, 1000.0))
                            .then(argument("delta_h", DoubleArgumentType.doubleArg(0.0, 10000.0))
                                    .then(argument("eff", DoubleArgumentType.doubleArg(0.01, 1.0))
                                            .executes(ctx -> {
                                                send(ctx.getSource(), TransmissionMechanics.turbineReport(
                                                        DoubleArgumentType.getDouble(ctx, "mass_flow"),
                                                        DoubleArgumentType.getDouble(ctx, "delta_h"),
                                                        DoubleArgumentType.getDouble(ctx, "eff")));
                                                return 1;
                                            })))));

            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== Beta 4 机械传动工序链（潜行右键启停）==="));
                for (int i = 0; i < B4Recipes.FLOW.length; i++) {
                    src.sendMessage(Text.literal("§7[" + i + "] §f" + B4Recipes.FLOW[i]));
                }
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
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof B4WorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 Beta 4 传动设备"));
                return 1;
            }));

            com.owner.techdemo.command.StarCoreMainCommands.add(root);
        });
    }

    private static void send(ServerCommandSource src, String[] lines) {
        for (String line : lines) src.sendMessage(Text.literal(line));
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        return src.getWorld() != null ? src.getWorld() : src.getServer().getWorld(World.OVERWORLD);
    }

    private static void msg(PlayerEntity p, String s) { p.sendMessage(Text.literal(s), false); }

    private B4Events() {}
}
