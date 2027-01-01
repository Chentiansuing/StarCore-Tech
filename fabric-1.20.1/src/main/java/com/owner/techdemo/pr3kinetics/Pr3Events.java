package com.owner.techdemo.pr3kinetics;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.pr3kinetics.entity.Pr3WorkBlockEntity;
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

/** 1.3 Prerelease 3 — 实用机械交互与 /starcoremain pr3 命令集。 */
public final class Pr3Events {

    public static final String[] FLOW = {
            "[滑索与锚点] 锚点定高差与跨度，右击滑索沿绳滑行：a=g(sinθ−μcosθ)，v=√(2aL)",
            "[滑轮] 定滑轮改力方向、动滑轮省力一半（F=mg/2，行程加倍），滑轮组 n=2N",
            "[粉碎与压制] 粉碎轮 μN 对撞碾碎矿石；压制器 F=p·A（18 MPa×0.035m²=630 kN）",
            "[电梯] 轿厢+导轨+驱动主机+配重+呼叫面板+门：P=(m−m_cw)·g·v/η，平衡系数 0.5",
            "[车间管理] 显示器/转速表/压力表/称重传感器/警示灯/计数器实时读 SI 参数",
            "[物流] 装载漏斗/传送带漏斗/机械摆臂/抽屉/工具架/自动门/安全联锁门",
            "[声学与门禁] 门铃对讲器 + 声响感应器（dB SPL）+ 猫眼 + 气压喇叭 + 自动门",
            "[重力输送] 无动力滚筒/滑槽/折叠梯/绳梯/系绳/绞盘/钩子/吊钩，零耗电输送"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof Pr3WorkBlockEntity machine)
                    || !Pr3Blocks.isPr3(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            if (player.isSneaking() && machine.kind != 20 && machine.kind != 10 && machine.kind != 14) {
                if (machine.kind == 9 && world instanceof ServerWorld sw) {
                    machine.toggleWorkshop(sw, pos);
                    msg(player, "§a[车间管理器] 已统一切换 12 格内全部产线设备");
                } else {
                    machine.toggle();
                    msg(player, machine.enabled ? "§a[Pr3] 机组已启用" : "§7[Pr3] 机组已关闭");
                }
            } else {
                machine.interact(player, player.isSneaking());
            }
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("pr3")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== Prerelease 3 实用机械套件 ===",
                                "§f52 个 Create 风格实用方块：滑索 / 两种滑轮 / 粉碎轮 / 显示器 / 装载漏斗 / 笔刷 / 压制器 / 车间管理器 / 电梯系列 / 钩子 / 系绳 / 门铃对讲器 / 声响感应器 / 猫眼",
                                "§7输入 /starcoremain pr3 physics|pulley|zipline|elevator|sound|press|recipes|status"
                        });
                        return 1;
                    });

            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== Pr3 工程常数（SI）===",
                        "§7重力 g = §f" + Pr3Mechanics.G + " m/s² §7| 听阈 p₀ = 20 μPa",
                        "§7液压 §f" + Pr3Mechanics.PRESS_PRESSURE + " MPa × " + Pr3Mechanics.PRESS_AREA + " m² → "
                                + String.format("%.0f kN", Pr3Mechanics.pressForceKn(Pr3Mechanics.PRESS_PRESSURE, Pr3Mechanics.PRESS_AREA)),
                        "§7电梯额定 §f1000 kg §7| 对重 500 kg §7| 速度 1.6 m/s §7| 效率 0.82",
                        "§7粉碎轮法向力 §f" + (Pr3Mechanics.CRUSH_FORCE / 1000.0) + " kN §7| 摩擦 μ = " + Pr3Mechanics.STEEL_MU,
                        "§7系绳破断拉力 §f" + (Pr3Mechanics.ROPE_TENSION_MAX / 1000.0) + " kN"
                });
                return 1;
            }));

            root.then(literal("pulley")
                    .then(argument("mass_kg", DoubleArgumentType.doubleArg(1.0, 10000.0))
                            .then(argument("movable", IntegerArgumentType.integer(1, 6))
                                    .then(argument("rope_speed", DoubleArgumentType.doubleArg(0.01, 10.0))
                                            .executes(ctx -> {
                                                send(ctx.getSource(), Pr3Mechanics.pulleyReport(
                                                        DoubleArgumentType.getDouble(ctx, "mass_kg"),
                                                        IntegerArgumentType.getInteger(ctx, "movable"),
                                                        DoubleArgumentType.getDouble(ctx, "rope_speed")));
                                                return 1;
                                            })))));

            root.then(literal("zipline")
                    .then(argument("angle_deg", DoubleArgumentType.doubleArg(1.0, 60.0))
                            .then(argument("length_m", DoubleArgumentType.doubleArg(1.0, 200.0))
                                    .then(argument("mass_kg", DoubleArgumentType.doubleArg(1.0, 500.0))
                                            .executes(ctx -> {
                                                send(ctx.getSource(), Pr3Mechanics.ziplineReport(
                                                        DoubleArgumentType.getDouble(ctx, "angle_deg"),
                                                        DoubleArgumentType.getDouble(ctx, "length_m"),
                                                        DoubleArgumentType.getDouble(ctx, "mass_kg")));
                                                return 1;
                                            })))));

            root.then(literal("elevator")
                    .then(argument("load_kg", DoubleArgumentType.doubleArg(0.0, 2000.0))
                            .then(argument("speed_ms", DoubleArgumentType.doubleArg(0.1, 5.0))
                                    .executes(ctx -> {
                                        send(ctx.getSource(), Pr3Mechanics.elevatorReport(
                                                DoubleArgumentType.getDouble(ctx, "load_kg"),
                                                DoubleArgumentType.getDouble(ctx, "speed_ms")));
                                        return 1;
                                    }))));

            root.then(literal("sound")
                    .then(argument("pressure_pa", DoubleArgumentType.doubleArg(0.00002, 100.0))
                            .then(argument("r1", DoubleArgumentType.doubleArg(0.1, 100.0))
                                    .then(argument("r2", DoubleArgumentType.doubleArg(0.1, 100.0))
                                            .executes(ctx -> {
                                                send(ctx.getSource(), Pr3Mechanics.soundReport(
                                                        DoubleArgumentType.getDouble(ctx, "pressure_pa"),
                                                        DoubleArgumentType.getDouble(ctx, "r1"),
                                                        DoubleArgumentType.getDouble(ctx, "r2")));
                                                return 1;
                                            })))));

            root.then(literal("press")
                    .then(argument("pressure_mpa", DoubleArgumentType.doubleArg(0.1, 100.0))
                            .then(argument("area_m2", DoubleArgumentType.doubleArg(0.001, 2.0))
                                    .then(argument("speed_ms", DoubleArgumentType.doubleArg(0.01, 5.0))
                                            .executes(ctx -> {
                                                send(ctx.getSource(), Pr3Mechanics.pressReport(
                                                        DoubleArgumentType.getDouble(ctx, "pressure_mpa"),
                                                        DoubleArgumentType.getDouble(ctx, "area_m2"),
                                                        DoubleArgumentType.getDouble(ctx, "speed_ms")));
                                                return 1;
                                            })))));

            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== Prerelease 3 实用机械玩法速览 ==="));
                for (String line : FLOW) src.sendMessage(Text.literal("§f" + line));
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
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof Pr3WorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 Pr3 机械方块"));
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

    private Pr3Events() {}
}
