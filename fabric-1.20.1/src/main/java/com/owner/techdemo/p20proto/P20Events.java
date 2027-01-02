package com.owner.techdemo.p20proto;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.p20proto.entity.P20WorkBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Locale;

import static net.minecraft.server.command.CommandManager.literal;

/** 2.0 原型 1 — 重载运输交互与 /starcoremain p20 命令集。 */
public final class P20Events {

    public static final String[] FLOW = {
            "[机车] 柴油/电力机车与矿用自卸车右键发车/停车，实时计算粘着牵引力、坡道阻力、均衡速度与制动距离",
            "[信号] 道岔/信号灯/道口栏杆/转盘右键循环 4 档并输出红石；调度塔一键群控 16 格内机车",
            "[装卸] 装车站/卸车机/称重桥/制动试验台/加油机/检修台构成完整重载 logistic 闭环"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof P20WorkBlockEntity m)
                    || !P20Blocks.isP20(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            m.interact(player, player.isSneaking(), world, pos);
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("p20")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== 2.0 原型 1 · 重载运输与动力机械 ===",
                                "§f20 方块 + 8 部件：柴油/电力机车 / 矿用自卸车 / 钢轨道岔信号 / 装卸与调度",
                                "§7/starcoremain p20 physics|traction|brake|recipes|status"
                        });
                        return 1;
                    });
            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), P20Mechanics.report());
                return 1;
            }));
            root.then(literal("traction").executes(ctx -> {
                double mass = P20Mechanics.LOCO_MASS_KG + 4 * 80_000.0;
                double grade = P20Mechanics.GRADE_PCT / 100.0;
                ctx.getSource().sendMessage(Text.literal("§b=== 牵引与阻力 ==="));
                ctx.getSource().sendMessage(Text.literal(String.format(Locale.ROOT,
                        "§f粘着 F=μmg = %.0f kN | 1.2%% 坡道总阻力 @15 m/s = %.0f kN",
                        P20Mechanics.adhesionForceN(P20Mechanics.MU_DRY, P20Mechanics.LOCO_MASS_KG) / 1000.0,
                        P20Mechanics.totalResistanceN(mass, grade, 15.0) / 1000.0)));
                ctx.getSource().sendMessage(Text.literal(String.format(Locale.ROOT,
                        "§f均衡速度 = %.1f km/h | 轴重 = %.1f kN",
                        P20Mechanics.equilibriumSpeedMs(P20Mechanics.LOCO_POWER_KW, mass, grade) * 3.6,
                        P20Mechanics.axleLoadKn(P20Mechanics.LOCO_MASS_KG, P20Mechanics.AXLES))));
                return 1;
            }));
            root.then(literal("brake").executes(ctx -> {
                double d = P20Mechanics.brakingDistanceM(P20Mechanics.MAX_SPEED_MS, P20Mechanics.BRAKE_DECEL, 1.5);
                ctx.getSource().sendMessage(Text.literal(String.format(Locale.ROOT,
                        "§b[制动] §f100 km/h → 0：d = %.0f m | 动能 %.1f MJ | 弯道超高(600m,80km/h) %.0f mm",
                        d, P20Mechanics.kineticEnergyKj(P20Mechanics.LOCO_MASS_KG, P20Mechanics.MAX_SPEED_MS) / 1000.0,
                        P20Mechanics.cantMm(80 / 3.6, 600.0))));
                return 1;
            }));
            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== 2.0 原型 1 玩法速览 ==="));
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
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof P20WorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 2.0 原型设备"));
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

    private P20Events() {}
}
