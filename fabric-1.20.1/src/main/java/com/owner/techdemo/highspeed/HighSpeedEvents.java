package com.owner.techdemo.highspeed;

import com.owner.techdemo.api.IRotarySource;
import com.owner.techdemo.highspeed.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Beta 1 build109a — 高速马达交互：右击查看转速 + /spd 命令 */
public final class HighSpeedEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof IRotarySource src) {
                String name = nameOf(be);
                player.sendMessage(Text.literal("§b[" + name + "] §f" + (src.isOutputting() ? "§a运转" : "§c停机")
                        + " | 转速 " + String.format("%.2f", src.getOutputRpm()) + "x"
                        + " §7— 红石信号调速，接相邻传动轴/齿轮箱"), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("spd")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Beta 1 build109a · 高速马达与传动 ==="), false);
                    p.sendMessage(Text.literal("§7马达 §fMk.I(1.6x) / Mk.II(2.8x) / Mk.III(4.2x) / 涡轮(5.0x)，红石信号调速"), false);
                    p.sendMessage(Text.literal("§7传动 §f飞轮储能 / 齿轮箱变速 / 离合器 / 调速器 / 联轴器 / 轴承 / 转子"), false);
                    p.sendMessage(Text.literal("§7/starcoremain spd chain §f- 扫描脚下传动链转速"), false);
                    return 1;
                }))
                .then(literal("chain").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    net.minecraft.util.math.BlockPos center = p.getBlockPos().down();
                    // 扫描周围 5 格的旋转动力源，找最大转速
                    float max = 0f; int count = 0;
                    for (int dx = -5; dx <= 5; dx++) for (int dy = -2; dy <= 2; dy++) for (int dz = -5; dz <= 5; dz++) {
                        BlockEntity be = p.getWorld().getBlockEntity(center.add(dx, dy, dz));
                        if (be instanceof IRotarySource s && s.isOutputting()) { max = Math.max(max, s.getOutputRpm()); count++; }
                    }
                    p.sendMessage(Text.literal("§b[传动链] §f检测到 " + count + " 个动力部件 | 峰值转速 "
                            + String.format("%.2f", max) + "x"), false);
                    return 1;
                }))
            );
        });
    }

    private static String nameOf(BlockEntity be) {
        if (be instanceof HighSpeedMotorTier1BlockEntity) return "高速马达 Mk.I";
        if (be instanceof HighSpeedMotorTier2BlockEntity) return "高速马达 Mk.II";
        if (be instanceof HighSpeedMotorTier3BlockEntity) return "高速马达 Mk.III";
        if (be instanceof TurboMotorBlockEntity) return "涡轮增压马达";
        if (be instanceof FlywheelBlockEntity) return "惯性飞轮";
        if (be instanceof GearboxBlockEntity) return "变速齿轮箱";
        if (be instanceof ClutchBlockEntity) return "电磁离合器";
        if (be instanceof GovernorBlockEntity) return "限速调速器";
        if (be instanceof CouplingBlockEntity) return "联轴器";
        if (be instanceof TachometerBlockEntity) return "转速表";
        if (be instanceof PrecisionBearingBlockEntity) return "精密轴承";
        if (be instanceof HighSpeedRotorBlockEntity) return "高速转子";
        return "旋转部件";
    }

    private HighSpeedEvents() {}
}
