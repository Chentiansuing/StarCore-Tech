package com.owner.techdemo.b1integration;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.b1integration.entity.B1MachineBlockEntity;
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

/** 1.3 Beta 1 — 工业闭环设备交互与 /starcoremain beta1 命令集。 */
public final class B1Events {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof B1MachineBlockEntity machine)
                    || !B1Blocks.isB1(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            if (player.isSneaking()) {
                machine.toggle();
                msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭");
            } else {
                msg(player, machine.statusLine());
            }
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) ->
                com.owner.techdemo.command.StarCoreMainCommands.add(literal("beta1")
                        .executes(ctx -> {
                            for (String line : IntegrationMechanics.constants())
                                ctx.getSource().sendMessage(Text.literal(line));
                            ctx.getSource().sendMessage(Text.literal(
                                    "§7/starcoremain beta1 oee <MTBF h> <MTTR h> <理想 s> <实际 s> <良率> · line <瓶颈 s> <OEE> <λ/s> · queue <λ> <μ> <节点> · energy <IT kW> <总 kW> <TFLOPS> <余热 kJ> <热网 °C> · recipes · status"));
                            return 1;
                        })
                        .then(literal("physics").executes(ctx -> {
                            for (String line : IntegrationMechanics.constants())
                                ctx.getSource().sendMessage(Text.literal(line));
                            return 1;
                        }))
                        .then(literal("oee")
                                .then(argument("mtbf", DoubleArgumentType.doubleArg(1.0, 10000.0))
                                        .then(argument("mttr", DoubleArgumentType.doubleArg(0.01, 500.0))
                                                .then(argument("ideal", DoubleArgumentType.doubleArg(0.01, 600.0))
                                                        .then(argument("actual", DoubleArgumentType.doubleArg(0.01, 600.0))
                                                                .then(argument("quality", DoubleArgumentType.doubleArg(0.0, 1.0))
                                                                        .executes(ctx -> {
                                                                            for (String line : IntegrationMechanics.oeeReport(
                                                                                    DoubleArgumentType.getDouble(ctx, "mtbf"),
                                                                                    DoubleArgumentType.getDouble(ctx, "mttr"),
                                                                                    DoubleArgumentType.getDouble(ctx, "ideal"),
                                                                                    DoubleArgumentType.getDouble(ctx, "actual"),
                                                                                    DoubleArgumentType.getDouble(ctx, "quality")))
                                                                                ctx.getSource().sendMessage(Text.literal(line));
                                                                            return 1;
                                                                        })))))))
                        .then(literal("line")
                                .then(argument("bottleneck", DoubleArgumentType.doubleArg(0.1, 3600.0))
                                        .then(argument("eff", DoubleArgumentType.doubleArg(0.0, 1.0))
                                                .then(argument("lambda", DoubleArgumentType.doubleArg(0.0, 100.0))
                                                        .executes(ctx -> {
                                                            double tb = DoubleArgumentType.getDouble(ctx, "bottleneck");
                                                            for (String line : IntegrationMechanics.lineReport(
                                                                    new double[]{tb, tb * 0.8, tb * 0.6, tb * 0.5},
                                                                    DoubleArgumentType.getDouble(ctx, "eff"),
                                                                    DoubleArgumentType.getDouble(ctx, "lambda")))
                                                                ctx.getSource().sendMessage(Text.literal(line));
                                                            return 1;
                                                        })))))
                        .then(literal("queue")
                                .then(argument("lambda", DoubleArgumentType.doubleArg(0.01, 100.0))
                                        .then(argument("mu", DoubleArgumentType.doubleArg(0.01, 100.0))
                                                .then(argument("nodes", IntegerArgumentType.integer(1, 256))
                                                        .executes(ctx -> {
                                                            for (String line : IntegrationMechanics.queueReport(
                                                                    DoubleArgumentType.getDouble(ctx, "lambda"),
                                                                    DoubleArgumentType.getDouble(ctx, "mu"),
                                                                    IntegerArgumentType.getInteger(ctx, "nodes")))
                                                                ctx.getSource().sendMessage(Text.literal(line));
                                                            return 1;
                                                        })))))
                        .then(literal("energy")
                                .then(argument("it_kw", DoubleArgumentType.doubleArg(0.01, 10000.0))
                                        .then(argument("total_kw", DoubleArgumentType.doubleArg(0.01, 10000.0))
                                                .then(argument("tflops", DoubleArgumentType.doubleArg(0.0, 1e9))
                                                        .then(argument("q_kj", DoubleArgumentType.doubleArg(0.0, 1e9))
                                                                .then(argument("temp_c", DoubleArgumentType.doubleArg(20.0, 2000.0))
                                                                        .executes(ctx -> {
                                                                            for (String line : IntegrationMechanics.energyReport(
                                                                                    DoubleArgumentType.getDouble(ctx, "it_kw"),
                                                                                    DoubleArgumentType.getDouble(ctx, "total_kw"),
                                                                                    DoubleArgumentType.getDouble(ctx, "tflops"),
                                                                                    DoubleArgumentType.getDouble(ctx, "q_kj"),
                                                                                    DoubleArgumentType.getDouble(ctx, "temp_c")))
                                                                                ctx.getSource().sendMessage(Text.literal(line));
                                                                            return 1;
                                                                        })))))))
                        .then(literal("recipes").executes(ctx -> {
                            ServerCommandSource src = ctx.getSource();
                            src.sendMessage(Text.literal("§b=== Beta 1 自动化闭环工序链（潜行右键切换启停）==="));
                            for (int i = 0; i < B1Recipes.FLOW.length; i++) {
                                B1Recipes.LineStep s = B1Recipes.FLOW[i];
                                src.sendMessage(Text.literal("§7[" + i + "] §f" + s.label()
                                        + " §7| §f" + s.machine()
                                        + " §7| §f" + Units.fmt(s.cycleS()) + " s / "
                                        + Units.power(s.kw())
                                        + " §7| §f" + s.medium()
                                        + " §7| " + (s.output() == null ? "结算入国库" : "产出 §f" + s.output().getTranslationKey())));
                            }
                            return 1;
                        }))
                        .then(literal("status").executes(ctx -> {
                            ServerCommandSource src = ctx.getSource();
                            ServerWorld sw = worldOf(src);
                            if (sw == null) return 1;
                            BlockPos c = BlockPos.ofFloored(src.getPosition());
                            boolean found = false;
                            for (int dx = -10; dx <= 10; dx++)
                                for (int dy = -4; dy <= 6; dy++)
                                    for (int dz = -10; dz <= 10; dz++) {
                                        if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof B1MachineBlockEntity m) {
                                            src.sendMessage(Text.literal(m.statusLine()));
                                            found = true;
                                        }
                                    }
                            if (!found) src.sendMessage(Text.literal("§7附近 10 格内没有 Beta 1 工业闭环设备"));
                            return 1;
                        }))));
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        return src.getWorld() != null ? src.getWorld() : src.getServer().getWorld(World.OVERWORLD);
    }

    private static void msg(PlayerEntity p, String s) { p.sendMessage(Text.literal(s), false); }

    private B1Events() {}
}
