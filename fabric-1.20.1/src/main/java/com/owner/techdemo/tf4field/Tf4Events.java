package com.owner.techdemo.tf4field;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.tf4field.entity.Tf4WorkBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Locale;

import static net.minecraft.server.command.CommandManager.literal;

/** 2.0 原型 4 — StarCore Comprehensive 交互与 /starcoremain tf4 命令树。 */
public final class Tf4Events {

    public static final String[] FLOW = {
            "[固定绳与螺丝] 固定绳锚点/张紧器/拉索按 30°~75° 算张力与 M20 抗拔；扭矩扳手台显示预紧力 F=T/(K·d)",
            "[抗震与插口] 铅芯隔震支座/调谐质量阻尼器/X 撑/剪力键，两孔与三相工业插座 + 配线架/桥架/电缆/光纤",
            "[重力与磁铁] 重力板潜行右键切 0.2g~2.0g 改变局部重力；N52/电磁铁/超导磁体真实吸力牵引铁质物品与矿车"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (world.getBlockEntity(pos) instanceof Tf4WorkBlockEntity m
                    && Tf4Blocks.isTf4(world.getBlockState(pos).getBlock())) {
                m.interact(player, player.isSneaking());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("tf4")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== StarCore Comprehensive · 星核综合 2.0 原型 4 ===",
                                "§fWe Create and Cover Everything — 我们创造并覆盖一切",
                                "§7/starcoremain tf4 physics|gravity|magnet|seismic|rope|cable|recipes|status"
                        });
                        return 1;
                    });
            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), Tf4FieldMechanics.report());
                return 1;
            }));
            root.then(literal("gravity").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 重力场 SI ===",
                        String.format(Locale.ROOT, "§fg₀=%.5f m/s² | 自由落体 2m @0.2g: %.2f s | 单摆 1m: %.2f s",
                                Tf4FieldMechanics.earthGravity(),
                                Tf4FieldMechanics.fallTimeS(2.0, Tf4FieldMechanics.G0 * 0.2),
                                Tf4FieldMechanics.pendulumPeriodS(1.0, Tf4FieldMechanics.G0)),
                        String.format(Locale.ROOT, "§f75 kg 在 2.0g 下视重 %.0f N | 势能 @10m = %.2f kJ",
                                75.0 * Tf4FieldMechanics.G0 * 2.0,
                                Tf4FieldMechanics.potentialEnergyJ(75.0, Tf4FieldMechanics.G0, 10.0) / 1000.0)
                });
                return 1;
            }));
            root.then(literal("magnet").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 磁场 SI ===",
                        String.format(Locale.ROOT, "§fN52 Br=1.45T @10cm² 吸力 %.1f kN | 电磁铁 800匝/12A/0.3m B=%.3f T",
                                Tf4FieldMechanics.magnetPullN(1.45, 0.01) / 1000.0,
                                Tf4FieldMechanics.solenoidB(1.0, 800, 12.0, 0.30)),
                        String.format(Locale.ROOT, "§fNbTi 超导 9T 磁能密度 %.1f MJ/m³ | 霍尔 10mA/1T/0.5mm → %.2f mV",
                                Tf4FieldMechanics.magneticEnergyJ(9.0, 1.0) / 1e6,
                                Tf4FieldMechanics.hallVoltageV(1.05e-3, 0.010, 1.0, 0.0005) * 1000.0),
                        String.format(Locale.ROOT, "§f硅钢片涡流损耗 @1.5T/50Hz/0.35mm = %.1f W/m³",
                                Tf4FieldMechanics.eddyLossW(1.5, 50.0, 0.00035, 1.0, 4.7e-7))
                });
                return 1;
            }));
            root.then(literal("seismic").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 抗震结构 SI ===",
                        String.format(Locale.ROOT, "§f隔震支座 80t/k=2MN/m：T=%.2f s | α=%.2f g | 底部剪力 %.0f kN",
                                Tf4FieldMechanics.isolationPeriodS(80_000.0, 2.0e6),
                                Tf4FieldMechanics.seismicAlphaG(2.06, 0.35, 0.30),
                                Tf4FieldMechanics.baseShearN(800_000.0, 0.30) / 1000.0),
                        String.format(Locale.ROOT, "§fTMD μ=0.05：f_d=%.3f Hz | 黏滞阻尼 c=45kN·s/m @0.25m/s F=%.1f kN",
                                Tf4FieldMechanics.tmdFreqHz(1.0, 0.05),
                                Tf4FieldMechanics.dampingForceN(45_000.0, 0.25, 0.5) / 1000.0),
                        "§f层间位移角限值 1/250（GB 50011）"
                });
                return 1;
            }));
            root.then(literal("rope").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 固定绳与螺栓 SI ===",
                        String.format(Locale.ROOT, "§f双拉索 5t @45°：T=%.1f kN | M20 锚栓抗拔(h=180mm,τ=1.6MPa)=%.1f kN",
                                Tf4FieldMechanics.guylineTensionN(5000.0, Math.toRadians(45), Tf4FieldMechanics.G0) / 1000.0,
                                Tf4FieldMechanics.anchorPulloutN(0.020, 0.18, 1.6e6) / 1000.0),
                        String.format(Locale.ROOT, "§fM20 @210 N·m 预紧力=%.1f kN | 8.8 级抗剪=%.1f kN",
                                Tf4FieldMechanics.boltPreloadN(210.0, 0.20, 0.020) / 1000.0,
                                Tf4FieldMechanics.boltShearN(320e6, 0.020) / 1000.0)
                });
                return 1;
            }));
            root.then(literal("cable").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 插口与线缆 SI ===",
                        String.format(Locale.ROOT, "§f三相 63A/30m 压降=%.2f V（限 20 V）| 最小铜芯=%.1f mm²",
                                Tf4FieldMechanics.voltageDrop3PhaseV(63.0, 30.0, 0.00075, 0.00012, 0.85),
                                Tf4FieldMechanics.cableAreaMm2(63.0, 5.0)),
                        String.format(Locale.ROOT, "§f单模光纤 0.35 dB/km @2km=%.2f dB | 三相 400V 工业插座 125 A",
                                Tf4FieldMechanics.fiberLossDb(0.35, 2.0))
                });
                return 1;
            }));
            root.then(literal("recipes").executes(ctx -> {
                send(ctx.getSource(), FLOW);
                return 1;
            }));
            root.then(literal("status").executes(ctx -> {
                ServerWorld sw = ctx.getSource().getWorld() != null ? ctx.getSource().getWorld()
                        : ctx.getSource().getServer() != null ? ctx.getSource().getServer().getWorld(World.OVERWORLD) : null;
                if (sw == null) return 1;
                BlockPos c = BlockPos.ofFloored(ctx.getSource().getPosition());
                int n = 0;
                for (int x = -10; x <= 10 && n < 10; x++)
                    for (int y = -3; y <= 6 && n < 10; y++)
                        for (int z = -10; z <= 10 && n < 10; z++) {
                            if (sw.getBlockEntity(c.add(x, y, z)) instanceof Tf4WorkBlockEntity m) {
                                ctx.getSource().sendMessage(Text.literal(m.statusLine()));
                                n++;
                            }
                        }
                if (n == 0) ctx.getSource().sendMessage(Text.literal("§7附近没有 TF4 场物理方块"));
                return 1;
            }));
            StarCoreMainCommands.add(root);
        });
    }

    private static void send(ServerCommandSource src, String[] lines) {
        for (String line : lines) src.sendMessage(Text.literal(line));
    }

    private Tf4Events() {}
}
