package com.owner.techdemo.pr4media;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.pr4media.entity.Pr4WorkBlockEntity;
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

/** 1.3 Prerelease 4 — 影像/光盘/公式计算/状态/矿石/绿石交互与 /starcoremain pr4 命令集。 */
public final class Pr4Events {

    public static final String[] FLOW = {
            "[影像] 数码相机右键拍摄（群系/坐标/EV/相片图案）→ 暗房冲洗 / 印相机 → 相框 / 相册 / 照片墙 / 幻灯机",
            "[光盘] 空白 CD-R 700MB / DVD-R 4.7GB / BD-R 25GB → 光盘刻录机 → 读取器 / 复制机 / 修复机 / 光盘库",
            "[公式] 电子公式计算器 + 公式键盘：支持 + - * / ^ ()、sin/cos/sqrt/log/ln/abs、pi/e/g/c 常量与 SI 换算",
            "[状态] 全设备 7 态：待机 / 运行 / 缺料 / 过载 / 过热 / 离线 / 维护；方块发光与红石实时反映状态",
            "[矿石] 14 种新矿石：铝土/锂/钨/钛/铬/镍/锌/磷/钾盐/岩盐/石英/锰/稀土/石墨，配原矿掉落与加工链",
            "[绿石] 18 个增强方块：电容/蓄电池/发电机/涡轮/放大器/滤波器/振荡器/ALU/透镜/变压器/中继站"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof Pr4WorkBlockEntity machine)
                    || !Pr4Blocks.isPr4(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            if (player.isSneaking() && machine.kind != 0 && machine.kind != 62 && machine.kind != 63) {
                machine.maintenance = !machine.maintenance;
                machine.setState(machine.maintenance ? Pr4Mechanics.State.MAINTENANCE : Pr4Mechanics.State.IDLE);
                msg(player, machine.maintenance ? "§b[状态] 已切换至维护模式" : "§a[状态] 已退出维护模式");
            } else {
                machine.interact(player, player.isSneaking());
            }
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("pr4")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== Prerelease 4 影像数据与绿石增强 ===",
                                "§f64 方块 + 36 物品：图片相片 / 光盘刻录 / 电子公式计算器 / 7 态运行状态 / 14 矿石 / 18 绿石增强",
                                "§7/starcoremain pr4 optics|disc|calc <表达式>|greenstone|states|recipes|status"
                        });
                        return 1;
                    });

            root.then(literal("optics")
                    .then(argument("shutter", DoubleArgumentType.doubleArg(0.0001, 30.0))
                            .executes(ctx -> {
                                send(ctx.getSource(), Pr4Mechanics.opticsReport(
                                        Pr4Mechanics.SENSOR_W_MM, Pr4Mechanics.FOCAL_MM,
                                        Pr4Mechanics.F_NUMBER,
                                        DoubleArgumentType.getDouble(ctx, "shutter"), Pr4Mechanics.ISO));
                                return 1;
                            })));

            root.then(literal("disc").executes(ctx -> {
                send(ctx.getSource(), Pr4Mechanics.discReport("CD-R 52×", Pr4Mechanics.CD_MB, Pr4Mechanics.CD_52X_MBS));
                send(ctx.getSource(), Pr4Mechanics.discReport("DVD-R 16×", Pr4Mechanics.DVD_MB, Pr4Mechanics.DVD_16X_MBS));
                send(ctx.getSource(), Pr4Mechanics.discReport("BD-R 4×", Pr4Mechanics.BD_MB, Pr4Mechanics.BD_4X_MBS));
                return 1;
            }));

            root.then(literal("calc")
                    .then(argument("expression", StringArgumentType.greedyString()).executes(ctx -> {
                        String expr = StringArgumentType.getString(ctx, "expression");
                        ctx.getSource().sendMessage(Text.literal("§b[电子公式] §f" + expr + " " + Pr4Mechanics.calculate(expr)));
                        return 1;
                    })));

            root.then(literal("greenstone").executes(ctx -> {
                send(ctx.getSource(), Pr4Mechanics.greenstoneReport());
                return 1;
            }));

            root.then(literal("states").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== 方块 7 态运行状态机 ==="));
                for (Pr4Mechanics.State s : Pr4Mechanics.State.values()) {
                    src.sendMessage(Text.literal("  " + s.color + s.label + " §7| 红石信号 §f"
                            + Pr4Mechanics.stateSignal(s) + " §7| 方块发光 §f"
                            + switch (s) {
                                case OFFLINE, MAINTENANCE -> 0;
                                case IDLE -> 2;
                                case STARVED -> 6;
                                case RUNNING -> 10;
                                case OVERLOAD, OVERHEAT -> 15;
                            }));
                }
                return 1;
            }));

            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== Prerelease 4 玩法速览 ==="));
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
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof Pr4WorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有 Pr4 设备"));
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

    private Pr4Events() {}
}
