package com.owner.techdemo.pr6chem;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.pr6chem.entity.Pr6WorkBlockEntity;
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

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Prerelease 6 — 化学/打印/SSAA/待办交互与 /starcoremain pr6 命令集。 */
public final class Pr6Events {

    public static final String[] FLOW = {
            "[筛分] 原矿 → 矿石筛网(20目/效率) → 高频振动筛(60目) → 滚筒筛 → 传动粉碎轮(τω / μN / 邦德功耗)",
            "[制盐] 粗盐 → 溶解槽(溶解度) → 饱和盐水罐 → 精密过滤器 → 蒸发结晶器 → 离心分离 → 细盐干燥 → 分级 → 高纯精盐",
            "[化学] 精盐 → 隔膜电解槽(法拉第) → 烧碱/氯气/氢气；滴定台 / pH 计 / 气体发生器 / 冷却结晶 / 精密蒸馏",
            "[周期表] IUPAC 118 元素真实数据 + 25 条配平工业方程式 + 摩尔质量/浓度/pH/气体/电解公式；按 Y 打开周期表界面",
            "[SSAA] 工业打印机生成 CSV 报表、邮件警报器高优先级报警、模板工作站 HTML 校核、批量报表机延迟日报、待办到期提醒",
            "[待办] 按 T 打开待办清单；/starcoremain pr6 todo add|due|list|done|rm；到期任务经 SSAA 自动提醒"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof Pr6WorkBlockEntity machine)
                    || !Pr6Blocks.isPr6(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            machine.interact(player, player.isSneaking(), world, pos);
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("pr6")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== Prerelease 6 完整化学 / SSAA 深度集成 / 加载动画 / EULA 2 ===",
                                "§f32 方块 + 16 物品：矿石筛网 / 传动粉碎轮 / 粗盐→细盐 / 118 元素周期表 / 打印机 / SSAA 邮件 / 待办",
                                "§7/starcoremain pr6 physics|element <符号/序数>|periodic|mass <化学式>|reactions|salt|mail|todo|recipes|status"
                        });
                        return 1;
                    });

            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), ChemMechanics.report());
                return 1;
            }));

            root.then(literal("element")
                    .then(argument("query", StringArgumentType.string()).executes(ctx -> {
                        String q = StringArgumentType.getString(ctx, "query");
                        ChemElements.Element e = null;
                        try { e = ChemElements.byZ(Integer.parseInt(q)); } catch (Exception ignored) {}
                        if (e == null) e = ChemElements.bySymbol(q);
                        if (e == null) {
                            for (ChemElements.Element cand : ChemElements.ALL)
                                if (cand.zh.equals(q)) { e = cand; break; }
                        }
                        ctx.getSource().sendMessage(Text.literal(e == null
                                ? "§c未找到元素：" + q
                                : "§b[元素周期表] §f" + e.display()));
                        return 1;
                    })));

            root.then(literal("periodic").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== IUPAC 元素周期表（118 元素，按 Y 打开图形界面）==="));
                for (int p = 1; p <= 7; p++) {
                    StringBuilder sb = new StringBuilder("§f第 " + p + " 周期：");
                    for (ChemElements.Element e : ChemElements.ALL) {
                        if (e.period == p && e.z >= 57 && e.z <= 71) continue;
                        if (e.period == p && e.z >= 89 && e.z <= 103) continue;
                        sb.append(e.symbol).append(' ');
                    }
                    src.sendMessage(Text.literal(sb.toString()));
                }
                src.sendMessage(Text.literal("§f镧系 57-71：La Ce Pr Nd Pm Sm Eu Gd Tb Dy Ho Er Tm Yb Lu"));
                src.sendMessage(Text.literal("§f锕系 89-103：Ac Th Pa U Np Pu Am Cm Bk Cf Es Fm Md No Lr"));
                return 1;
            }));

            root.then(literal("mass")
                    .then(argument("formula", StringArgumentType.greedyString()).executes(ctx -> {
                        String f = StringArgumentType.getString(ctx, "formula");
                        double m = ChemElements.molarMass(f);
                        ctx.getSource().sendMessage(Text.literal(m > 0
                                ? String.format(Locale.ROOT, "§b[摩尔质量] §f%s = %.4f g/mol", f, m)
                                : "§c无法解析化学式：" + f));
                        return 1;
                    })));

            root.then(literal("reactions").executes(ctx -> {
                send(ctx.getSource(), ChemReactions.balanceReport());
                return 1;
            }));

            root.then(literal("reaction")
                    .then(argument("name", StringArgumentType.string()).executes(ctx -> {
                        String n = StringArgumentType.getString(ctx, "name");
                        ChemReactions.Equation eq = ChemReactions.byName(n);
                        if (eq == null) {
                            ctx.getSource().sendMessage(Text.literal("§c未找到反应：" + n + "（用 /starcoremain pr6 reactions 查看清单）"));
                            return 1;
                        }
                        ctx.getSource().sendMessage(Text.literal("§b[反应] §f" + eq.name + " §7| " + eq.condition));
                        ctx.getSource().sendMessage(Text.literal("§f" + eq.formula() + " §7| 质量残差 §a"
                                + String.format(Locale.ROOT, "%.4f g/mol", eq.massResidual())));
                        return 1;
                    })));

            root.then(literal("salt").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 粗盐提取细盐完整工艺（SI 物料衡算）===",
                        "§f粗盐 NaCl → 溶解槽(20°C 溶解度 " + String.format(Locale.ROOT, "%.1f", ChemMechanics.naclSolubility(20))
                                + " g/100g H2O) → 饱和盐水罐(ρ=" + (int) ChemMechanics.RHO_BRINE + " kg/m³)",
                        "§f→ 精密过滤(除 Mg²⁺/Ca²⁺/SO₄²⁻) → 蒸发结晶(Q=ṁ·h_fg, " + String.format(Locale.ROOT, "%.2f kW",
                                ChemMechanics.evaporationKw(0.042)) + ") → 离心(1250 g)",
                        "§f→ 干燥(98.5% 干基) → 60 目分级 → 高纯精盐 | 1 kg 粗盐(purity 0.92, η 0.94) → "
                                + String.format(Locale.ROOT, "%.2f kg", ChemMechanics.refinedSaltKg(1, 0.92, 0.94))
                });
                return 1;
            }));

            root.then(literal("mail").executes(ctx -> {
                send(ctx.getSource(), Pr6Ssaa.statsLines());
                ctx.getSource().sendMessage(Text.literal(Pr6Ssaa.checkConfig()));
                return 1;
            }));
            root.then(literal("mail").then(literal("check").executes(ctx -> {
                ctx.getSource().sendMessage(Text.literal(Pr6Ssaa.checkConfig()));
                return 1;
            })));
            root.then(literal("mail").then(literal("history").executes(ctx -> {
                send(ctx.getSource(), Pr6Ssaa.historyLines(10));
                return 1;
            })));
            root.then(literal("mail").then(literal("retry").executes(ctx -> {
                ctx.getSource().sendMessage(Text.literal("§a[SSAA] 已重试失败邮件 " + com.owner.smtpapi.SmtpApi.retryFailed() + " 封"));
                return 1;
            })));
            root.then(literal("mail").then(literal("report").executes(ctx -> {
                var rec = Pr6Ssaa.sendChemistryReport(null);
                ctx.getSource().sendMessage(Text.literal("§a[SSAA] 化学校核报表已入队：" + rec.id));
                return 1;
            })));
            root.then(literal("mail").then(literal("todo").executes(ctx -> {
                var due = Pr6Todo.dueTasks(System.currentTimeMillis() / 1000L, 3600L);
                if (due.isEmpty()) {
                    ctx.getSource().sendMessage(Text.literal("§7当前没有到期或 1 小时内到期的待办"));
                } else {
                    var rec = Pr6Ssaa.sendTodoReminder(due, null);
                    ctx.getSource().sendMessage(Text.literal("§a[SSAA] 已发送 " + due.size() + " 项待办提醒：" + rec.id));
                }
                return 1;
            })));

            root.then(literal("todo").executes(ctx -> {
                send(ctx.getSource(), Pr6Todo.summaryLines());
                return 1;
            }));
            root.then(literal("todo").then(literal("add")
                    .then(argument("text", StringArgumentType.greedyString()).executes(ctx -> {
                        int id = Pr6Todo.add(StringArgumentType.getString(ctx, "text"), 0);
                        ctx.getSource().sendMessage(Text.literal("§a[待办] 已添加 #" + id));
                        return 1;
                    }))));
            root.then(literal("todo").then(literal("due")
                    .then(argument("text", StringArgumentType.string())
                            .then(argument("dueSec", IntegerArgumentType.integer()).executes(ctx -> {
                                int id = Pr6Todo.add(StringArgumentType.getString(ctx, "text"),
                                        IntegerArgumentType.getInteger(ctx, "dueSec"));
                                ctx.getSource().sendMessage(Text.literal("§a[待办] 已添加 #" + id + "（带截止提醒）"));
                                return 1;
                            })))));
            root.then(literal("todo").then(literal("done")
                    .then(argument("id", IntegerArgumentType.integer()).executes(ctx -> {
                        int id = IntegerArgumentType.getInteger(ctx, "id");
                        ctx.getSource().sendMessage(Text.literal(Pr6Todo.done(id, true)
                                ? "§a[待办] #" + id + " 已完成" : "§c[待办] #" + id + " 不存在"));
                        return 1;
                    }))));
            root.then(literal("todo").then(literal("rm")
                    .then(argument("id", IntegerArgumentType.integer()).executes(ctx -> {
                        int id = IntegerArgumentType.getInteger(ctx, "id");
                        ctx.getSource().sendMessage(Text.literal(Pr6Todo.remove(id)
                                ? "§a[待办] #" + id + " 已删除" : "§c[待办] #" + id + " 不存在"));
                        return 1;
                    }))));

            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== Prerelease 6 玩法速览 ==="));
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
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof Pr6WorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 Pr6 设备"));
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

    private Pr6Events() {}
}
