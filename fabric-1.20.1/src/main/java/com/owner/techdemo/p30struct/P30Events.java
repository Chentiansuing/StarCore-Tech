package com.owner.techdemo.p30struct;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.p30struct.entity.P30WorkBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Locale;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 2.0 原型 3 — 结构右键验算交互与 /starcoremain p30 命令树。 */
public final class P30Events {

    public static final String[] FLOW = {
            "[搭结构] 用钢梁/钢柱/楼板/墙/基础搭出承重体系；构件按真实材料与截面自动计算内力",
            "[看读数] 右键任意构件看 σ/δ/ε/SF/Pcr；潜行右键循环 +1 kN 施工荷载，可实测超载坍塌",
            "[软件光追] 按 R 打开 CPU 软件路径追踪预览；PBR 贴图在 Iris/PTGI 光追包下自动生效"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (world.getBlockEntity(pos) instanceof P30WorkBlockEntity m
                    && P30Blocks.isP30(world.getBlockState(pos).getBlock())) {
                m.interact(player, player.isSneaking());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("p30")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== 2.0 原型 3 · 真实物理结构与软件光追 ===",
                                "§f22 真实承重构件 / 9 工程材料 / 结构力学有限元 / labPBR 光追材质",
                                "§7/starcoremain p30 materials|physics|beam|buckle|truss|analyze|rt|recipes|status"
                        });
                        return 1;
                    });
            root.then(literal("materials").executes(ctx -> {
                send(ctx.getSource(), StructMaterials.table());
                return 1;
            }));
            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), StructMechanics.report());
                return 1;
            }));
            root.then(literal("beam").executes(ctx -> {
                var r = StructMechanics.simpleBeamUdl(12_000.0, 6.0,
                        StructMaterials.Kind.Q355B, StructMaterials.I20A, 1.0);
                ctx.getSource().sendMessage(Text.literal(String.format(Locale.ROOT,
                        "§b[梁验算] §fI20a 6m @12 kN/m → M=%.2f kN·m V=%.1f kN σ=%.2f MPa τ=%.2f MPa δ=%.2f mm (%.0f×跨度) SF=%.2f",
                        r.momentNm() / 1000.0, r.shearN() / 1000.0, r.sigmaPa() / 1e6,
                        r.tauPa() / 1e6, r.deflectionM() * 1000.0, r.spanRatio(), r.safetyFactor())));
                return 1;
            }));
            root.then(literal("buckle").executes(ctx -> {
                double pcr = StructMechanics.eulerBucklingN(StructMaterials.Kind.Q355B.E,
                        StructMaterials.H300.Ix(), 1.0, 4.0);
                ctx.getSource().sendMessage(Text.literal(String.format(Locale.ROOT,
                        "§b[压杆稳定] §fH300 4m 两端铰接 → Pcr=%.0f kN σ_cr=%.1f MPa λ=%.1f",
                        pcr / 1000.0, pcr / StructMaterials.H300.A() / 1e6,
                        StructMechanics.slenderness(1.0, 4.0, StructMaterials.H300))));
                return 1;
            }));
            root.then(literal("truss").executes(ctx -> {
                // 4 节点 5 杆经典屋架：底弦 0-1-2，顶节点 3，支座 0/2 固定
                double[][] nodes = {{0, 0}, {2, 0}, {4, 0}, {2, 2}};
                int[][] members = {{0, 1}, {1, 2}, {0, 3}, {3, 2}, {1, 3}};
                boolean[] fixed = {true, false, true, false};
                double[][] loads = {{0, 0}, {0, -10_000}, {0, 0}, {0, -18_000}};
                double[] axial = StructMechanics.trussFiniteElement(nodes, members, fixed, loads,
                        StructMaterials.Kind.Q355B, StructMaterials.L100);
                ctx.getSource().sendMessage(Text.literal("§b[2D 桁架有限元] §f矩阵位移法 K·u=F，5 杆轴力："));
                for (int i = 0; i < axial.length; i++)
                    ctx.getSource().sendMessage(Text.literal(String.format(Locale.ROOT,
                            "§f杆 %d-%d：N = %+.1f kN（%s） σ = %.1f MPa",
                            members[i][0], members[i][1], axial[i] / 1000.0,
                            axial[i] >= 0 ? "拉" : "压", Math.abs(axial[i]) / StructMaterials.L100.A() / 1e6)));
                return 1;
            }));
            root.then(literal("analyze")
                    .executes(ctx -> {
                        ServerWorld sw = worldOf(ctx.getSource());
                        if (sw == null) return 1;
                        send(ctx.getSource(), StructNetwork.report(sw,
                                BlockPos.ofFloored(ctx.getSource().getPosition()), 8));
                        return 1;
                    })
                    .then(argument("radius", IntegerArgumentType.integer(2, 16)).executes(ctx -> {
                        ServerWorld sw = worldOf(ctx.getSource());
                        if (sw == null) return 1;
                        send(ctx.getSource(), StructNetwork.report(sw,
                                BlockPos.ofFloored(ctx.getSource().getPosition()),
                                IntegerArgumentType.getInteger(ctx, "radius")));
                        return 1;
                    })));
            root.then(literal("rt").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 2.0 原型 3 · PBR 光追与软件光追 ===",
                        "§fIris/SEUS PTGI：自动读取 labPBR _s/_n/_e 贴图与 pbr_metal/pbr_glass/pbr_emissive 标签",
                        "§f无光追显卡：按 §aR §f打开纯 CPU 渐进式软件路径追踪预览（GGX 镜面 / 玻璃折射 / 软阴影 / 自发光）",
                        "§f离线高质软件光追预览：tools/rt_preview.png（384×216，Monte Carlo 路径追踪 + 双边降噪）"
                });
                return 1;
            }));
            root.then(literal("recipes").executes(ctx -> {
                send(ctx.getSource(), FLOW);
                return 1;
            }));
            root.then(literal("status").executes(ctx -> {
                ServerWorld sw = worldOf(ctx.getSource());
                if (sw == null) return 1;
                BlockPos c = BlockPos.ofFloored(ctx.getSource().getPosition());
                var res = StructNetwork.analyzeArea(sw, c, 8);
                int n = 0;
                for (var r : res.values()) {
                    ctx.getSource().sendMessage(Text.literal(r.line()));
                    if (++n >= 8) break;
                }
                if (n == 0) ctx.getSource().sendMessage(Text.literal("§7附近 8 格内没有结构构件"));
                return 1;
            }));
            StarCoreMainCommands.add(root);
        });
    }

    private static void send(ServerCommandSource src, String[] lines) {
        for (String line : lines) src.sendMessage(Text.literal(line));
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        return src.getWorld() != null ? src.getWorld()
                : src.getServer() != null ? src.getServer().getWorld(World.OVERWORLD) : null;
    }

    private P30Events() {}
}
