package com.owner.techdemo.b2twin;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.b2twin.entity.B2MachineBlockEntity;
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

/** 1.3 Beta 2 — 数字孪生设备交互与 /starcoremain beta2 命令集。 */
public final class B2Events {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof B2MachineBlockEntity machine)
                    || !B2Blocks.isB2(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            if (player.isSneaking()) {
                machine.toggle();
                msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭");
            } else {
                msg(player, machine.statusLine());
            }
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("beta2")
                    .executes(ctx -> {
                        for (String line : TwinMechanics.constants())
                            ctx.getSource().sendMessage(Text.literal(line));
                        ctx.getSource().sendMessage(Text.literal(
                                "§7/starcoremain beta2 weibull <t h> <η h> <β> · bearing <rpm> <滚珠> <节圆mm> <滚珠mm> <角度> <f_max> · thermal <面积m²> <ε> <热面°C> <环境°C> · ultrasonic <声速m/s> <回波µs> · eoq <D> <S> <H> <z> <σ> <L> · spc <USL> <LSL> <μ> <σ> · pid · recipes · status"));
                        return 1;
                    })
                    .then(literal("physics").executes(ctx -> {
                        for (String line : TwinMechanics.constants())
                            ctx.getSource().sendMessage(Text.literal(line));
                        return 1;
                    }));

            root.then(literal("weibull")
                    .then(argument("t", DoubleArgumentType.doubleArg(0.0, 1e6))
                            .then(argument("eta", DoubleArgumentType.doubleArg(1.0, 1e6))
                                    .then(argument("beta", DoubleArgumentType.doubleArg(0.1, 20.0))
                                            .executes(ctx -> {
                                                send(ctx.getSource(), TwinMechanics.weibullReport(
                                                        DoubleArgumentType.getDouble(ctx, "t"),
                                                        DoubleArgumentType.getDouble(ctx, "eta"),
                                                        DoubleArgumentType.getDouble(ctx, "beta")));
                                                return 1;
                                            })))));

            root.then(literal("bearing")
                    .then(argument("rpm", DoubleArgumentType.doubleArg(1.0, 100000.0))
                            .then(argument("balls", IntegerArgumentType.integer(3, 64))
                                    .then(argument("pitch", DoubleArgumentType.doubleArg(1.0, 1000.0))
                                            .then(argument("ball", DoubleArgumentType.doubleArg(0.5, 200.0))
                                                    .then(argument("angle", DoubleArgumentType.doubleArg(0.0, 45.0))
                                                            .then(argument("fmax", DoubleArgumentType.doubleArg(1.0, 1e6))
                                                                    .executes(ctx -> {
                                                                        send(ctx.getSource(), TwinMechanics.bearingReport(
                                                                                DoubleArgumentType.getDouble(ctx, "rpm"),
                                                                                IntegerArgumentType.getInteger(ctx, "balls"),
                                                                                DoubleArgumentType.getDouble(ctx, "pitch"),
                                                                                DoubleArgumentType.getDouble(ctx, "ball"),
                                                                                DoubleArgumentType.getDouble(ctx, "angle"),
                                                                                DoubleArgumentType.getDouble(ctx, "fmax")));
                                                                        return 1;
                                                                    }))))))));

            root.then(literal("thermal")
                    .then(argument("area", DoubleArgumentType.doubleArg(0.001, 10000.0))
                            .then(argument("eps", DoubleArgumentType.doubleArg(0.01, 1.0))
                                    .then(argument("hot", DoubleArgumentType.doubleArg(-100.0, 3000.0))
                                            .then(argument("cold", DoubleArgumentType.doubleArg(-100.0, 1000.0))
                                                    .executes(ctx -> {
                                                        send(ctx.getSource(), TwinMechanics.thermalReport(
                                                                DoubleArgumentType.getDouble(ctx, "area"),
                                                                DoubleArgumentType.getDouble(ctx, "eps"),
                                                                DoubleArgumentType.getDouble(ctx, "hot"),
                                                                DoubleArgumentType.getDouble(ctx, "cold")));
                                                        return 1;
                                                    }))))));

            root.then(literal("ultrasonic")
                    .then(argument("speed", DoubleArgumentType.doubleArg(100.0, 20000.0))
                            .then(argument("delay", DoubleArgumentType.doubleArg(0.0, 1e5))
                                    .executes(ctx -> {
                                        send(ctx.getSource(), TwinMechanics.ultrasonicReport(
                                                DoubleArgumentType.getDouble(ctx, "speed"),
                                                DoubleArgumentType.getDouble(ctx, "delay")));
                                        return 1;
                                    }))));

            root.then(literal("eoq")
                    .then(argument("demand", DoubleArgumentType.doubleArg(1.0, 1e8))
                            .then(argument("order_cost", DoubleArgumentType.doubleArg(0.01, 1e8))
                                    .then(argument("holding", DoubleArgumentType.doubleArg(0.01, 1e8))
                                            .then(argument("z", DoubleArgumentType.doubleArg(0.0, 5.0))
                                                    .then(argument("sigma", DoubleArgumentType.doubleArg(0.0, 1e6))
                                                            .then(argument("lead", DoubleArgumentType.doubleArg(0.0, 100.0))
                                                                    .executes(ctx -> {
                                                                        send(ctx.getSource(), TwinMechanics.eoqReport(
                                                                                DoubleArgumentType.getDouble(ctx, "demand"),
                                                                                DoubleArgumentType.getDouble(ctx, "order_cost"),
                                                                                DoubleArgumentType.getDouble(ctx, "holding"),
                                                                                DoubleArgumentType.getDouble(ctx, "z"),
                                                                                DoubleArgumentType.getDouble(ctx, "sigma"),
                                                                                DoubleArgumentType.getDouble(ctx, "lead")));
                                                                        return 1;
                                                                    }))))))));

            root.then(literal("spc")
                    .then(argument("usl", DoubleArgumentType.doubleArg(-1e6, 1e6))
                            .then(argument("lsl", DoubleArgumentType.doubleArg(-1e6, 1e6))
                                    .then(argument("mean", DoubleArgumentType.doubleArg(-1e6, 1e6))
                                            .then(argument("sigma", DoubleArgumentType.doubleArg(0.0001, 1e6))
                                                    .executes(ctx -> {
                                                        send(ctx.getSource(), TwinMechanics.spcReport(
                                                                DoubleArgumentType.getDouble(ctx, "usl"),
                                                                DoubleArgumentType.getDouble(ctx, "lsl"),
                                                                DoubleArgumentType.getDouble(ctx, "mean"),
                                                                DoubleArgumentType.getDouble(ctx, "sigma")));
                                                        return 1;
                                                    }))))));

            root.then(literal("pid")
                    .then(argument("kp", DoubleArgumentType.doubleArg(0.0, 100.0))
                            .then(argument("ki", DoubleArgumentType.doubleArg(0.0, 100.0))
                                    .then(argument("kd", DoubleArgumentType.doubleArg(0.0, 100.0))
                                            .then(argument("error", DoubleArgumentType.doubleArg(-1000.0, 1000.0))
                                                    .then(argument("integral", DoubleArgumentType.doubleArg(-1000.0, 1000.0))
                                                            .then(argument("derivative", DoubleArgumentType.doubleArg(-1000.0, 1000.0))
                                                                    .executes(ctx -> {
                                                                        send(ctx.getSource(), TwinMechanics.pidReport(
                                                                                DoubleArgumentType.getDouble(ctx, "kp"),
                                                                                DoubleArgumentType.getDouble(ctx, "ki"),
                                                                                DoubleArgumentType.getDouble(ctx, "kd"),
                                                                                DoubleArgumentType.getDouble(ctx, "error"),
                                                                                DoubleArgumentType.getDouble(ctx, "integral"),
                                                                                DoubleArgumentType.getDouble(ctx, "derivative")));
                                                                        return 1;
                                                                    }))))))));

            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== Beta 2 预测性维护工序链（潜行右键切换启停）==="));
                for (int i = 0; i < B2Recipes.FLOW.length; i++) {
                    src.sendMessage(Text.literal("§7[" + i + "] §f" + B2Recipes.FLOW[i]));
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
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof B2MachineBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 Beta 2 数字孪生设备"));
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

    private B2Events() {}
}
