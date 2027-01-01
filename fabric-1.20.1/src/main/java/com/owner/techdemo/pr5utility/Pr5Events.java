package com.owner.techdemo.pr5utility;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.pr5utility.entity.Pr5WorkBlockEntity;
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

import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Prerelease 5 — 化工/仓储/输配电交互与 /starcoremain pr5 命令集。 */
public final class Pr5Events {

    public static final String[] FLOW = {
            "[化工] 原矿/盐/磷/锂/铝土 → 反应釜(80~150°C, Arrhenius/CSTR) → 精馏/吸收/换热 → 酸/纯碱/锂盐/氧化铝/聚合物",
            "[仓储] 成品/托盘 → 入库站 → 立体货架+堆垛机(循环时间) → 码垛/缠绕/分拣/检重/条码 → AGV → 月台出货结算企业币",
            "[电气] 柴油/燃气机组(并网发电) → 升压/降压变压器 → 开关柜/继电保护 → 无功补偿(cosφ→0.95) → 智能电表",
            "[四网] 60 设备全接市电；化工流体/冷却接流体网；反应/换热/锅炉/机组排热接热网；月台走 EconLedger 账本"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof Pr5WorkBlockEntity machine)
                    || !Pr5Blocks.isPr5(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            machine.interact(player, player.isSneaking());
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("pr5")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== Prerelease 5 化工 / 仓储 / 输配电 ===",
                                "§f60 方块 + 20 物品：化工单元 20 / 仓储物流 20 / 输配电与动力 20",
                                "§7/starcoremain pr5 physics|chemical|pump|warehouse|power|recipes|status"
                        });
                        return 1;
                    });

            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), Pr5Mechanics.physicsReport());
                return 1;
            }));

            root.then(literal("chemical").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                double k = Pr5Mechanics.arrhenius(Pr5Mechanics.REACTOR_A, Pr5Mechanics.REACTOR_EA, Pr5Mechanics.REACTOR_T_K);
                double tau = Pr5Mechanics.residenceTime(Pr5Mechanics.REACTOR_VOL_M3, Pr5Mechanics.REACTOR_FLOW_M3S);
                src.sendMessage(Text.literal("§b=== 化工单元 SI 校核 ==="));
                src.sendMessage(Text.literal("§fArrhenius k(80°C) = " + String.format(java.util.Locale.ROOT, "%.5f s⁻¹", k)
                        + " | CSTR τ = " + String.format(java.util.Locale.ROOT, "%.0f s", tau)
                        + " | X = " + String.format(java.util.Locale.ROOT, "%.1f%%", 100 * Pr5Mechanics.conversion(k, tau))));
                src.sendMessage(Text.literal("§fLMTD = " + String.format(java.util.Locale.ROOT, "%.2f K", Pr5Mechanics.lmtd(120, 65))
                        + " | Q = " + String.format(java.util.Locale.ROOT, "%.2f kW",
                        Pr5Mechanics.exchangerW(Pr5Mechanics.UA_WK, 12.0, 120, 65) / 1000.0)));
                src.sendMessage(Text.literal("§fFenske N_min(α=2.4) = "
                        + String.format(java.util.Locale.ROOT, "%.2f 板", Pr5Mechanics.fenskeStages(0.95, 0.05, 2.4))));
                return 1;
            }));

            root.then(literal("pump").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                double h = Pr5Mechanics.pumpHeadM(235.4, Pr5Mechanics.RHO_WATER, 0, 0);
                double w = Pr5Mechanics.compressorWorkJkg(Pr5Mechanics.COMP_POLY_N, 287.05,
                        Pr5Mechanics.COMP_IN_T_K, Pr5Mechanics.COMP_P2_KPA / Pr5Mechanics.COMP_P1_KPA);
                src.sendMessage(Text.literal("§b=== 泵与压缩机 SI 校核 ==="));
                src.sendMessage(Text.literal("§f离心泵 H = " + String.format(java.util.Locale.ROOT, "%.2f m", h)
                        + " | P = " + String.format(java.util.Locale.ROOT, "%.3f kW",
                        Pr5Mechanics.pumpShaftW(Pr5Mechanics.RHO_WATER, Pr5Mechanics.PUMP_FLOW_M3S, h, Pr5Mechanics.PUMP_EFF) / 1000.0)));
                src.sendMessage(Text.literal("§f相似定律(1.2×n): q̇=" + String.format(java.util.Locale.ROOT, "%.4f m³/s",
                        Pr5Mechanics.affinityFlow(Pr5Mechanics.PUMP_FLOW_M3S, 1.2))
                        + " | H=" + String.format(java.util.Locale.ROOT, "%.2f m", Pr5Mechanics.affinityHead(h, 1.2))));
                src.sendMessage(Text.literal("§f多变压缩 w = " + String.format(java.util.Locale.ROOT, "%.1f kJ/kg", w / 1000.0)
                        + " | P(0.25 kg/s) = " + String.format(java.util.Locale.ROOT, "%.2f kW",
                        Pr5Mechanics.compressorShaftW(0.25, w, Pr5Mechanics.COMP_EFF) / 1000.0)));
                return 1;
            }));

            root.then(literal("warehouse").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== 仓储物流节拍 SI 校核 ==="));
                src.sendMessage(Text.literal("§f立体库容 = " + (int) Pr5Mechanics.asrsCapacity(12, 20, 4, 2) + " 托盘位"
                        + " | 堆垛机循环 = " + String.format(java.util.Locale.ROOT, "%.2f s",
                        Pr5Mechanics.stackerCycleS(12, 28, Pr5Mechanics.ASRS_VX, Pr5Mechanics.ASRS_VZ, Pr5Mechanics.ASRS_HANDLING_S))));
                src.sendMessage(Text.literal("§fAGV 往返节拍 = " + String.format(java.util.Locale.ROOT, "%.2f s",
                        Pr5Mechanics.agvCycleS(Pr5Mechanics.AGV_DIST_M, Pr5Mechanics.AGV_SPEED,
                                Pr5Mechanics.AGV_LOAD_S, Pr5Mechanics.AGV_UNLOAD_S))
                        + " | 分拣能力 = " + String.format(java.util.Locale.ROOT, "%.0f 件/h",
                        Pr5Mechanics.sorterThroughput(Pr5Mechanics.SORTER_V, Pr5Mechanics.SORTER_PITCH, 0.97))));
                return 1;
            }));

            root.then(literal("power").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== 输配电 SI 校核 ==="));
                src.sendMessage(Text.literal("§f三相 P = √3VIcosφ = " + String.format(java.util.Locale.ROOT, "%.2f kW",
                        Pr5Mechanics.threePhaseW(Pr5Mechanics.NOMINAL_V, 640, 0.95) / 1000.0)
                        + " | 短路电流 I_k = " + String.format(java.util.Locale.ROOT, "%.0f A",
                        Pr5Mechanics.shortCircuitA(Pr5Mechanics.NOMINAL_V, Pr5Mechanics.GRID_Z_OHM))));
                src.sendMessage(Text.literal("§f无功补偿 Q_c(420kW, 0.78→0.95) = " + String.format(java.util.Locale.ROOT, "%.1f kvar",
                        Pr5Mechanics.reactiveCompKvar(420, 0.78, Pr5Mechanics.PF_TARGET))
                        + " | 柴油 η = " + String.format(java.util.Locale.ROOT, "%.1f%%",
                        100 * Pr5Mechanics.dieselEfficiency(Pr5Mechanics.DIESEL_KW,
                                Pr5Mechanics.DIESEL_KW * Pr5Mechanics.DIESEL_BSFCKG_KWH))));
                src.sendMessage(Text.literal("§f线路压降 ΔV(100m, 240A, 0.00012Ω/m) = " + String.format(java.util.Locale.ROOT, "%.1f V",
                        Pr5Mechanics.voltageDropV(240, 100, 0.00012, 0.00008, 0.95))));
                return 1;
            }));

            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== Prerelease 5 玩法速览 ==="));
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
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof Pr5WorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 Pr5 设备"));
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

    private Pr5Events() {}
}
