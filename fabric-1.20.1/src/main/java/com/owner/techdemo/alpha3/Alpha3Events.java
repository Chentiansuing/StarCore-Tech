package com.owner.techdemo.alpha3;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.owner.techdemo.alpha3.entity.ComboMachineBlockEntity;
import com.owner.techdemo.alpha3.entity.UtilityBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha 3 事件：组合机械 / 漏斗开关 / 统计命令 */
public final class Alpha3Events {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("factory")
                    .then(literal("list").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal("§b[组合机械] §f12 种机器 + 5 种工具 + 5 种轨道 + 34 功能方块"), false);
                        p.sendMessage(Text.literal("§7机器: 自动工作台/组合熔炉/粉碎机/压缩机/组装机/冶炼炉/合成器/回收机/压制机/切割机/搅拌机/分离机"), false);
                        p.sendMessage(Text.literal("§7全部兼容高级漏斗自动输入输出！"), false);
                        return 1;
                    }))
                    .then(literal("stats").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(targetBlock(p));
                        if (be instanceof ComboMachineBlockEntity m) {
                            p.sendMessage(Text.literal("§b[机器] §f" + m.getKind()
                                    + " | 进度 " + m.getProgress() + "/200 | 已产出 " + m.getCrafted()
                                    + " | 漏斗联动 " + (m.isAutoTransfer() ? "§a开" : "§c关")), false);
                        } else if (be instanceof UtilityBlockEntity u) {
                            p.sendMessage(Text.literal("§b[工具] §f" + u.getKind()
                                    + " | 计数 " + u.getCounter() + " | 激活 " + u.isActive()), false);
                        } else {
                            p.sendMessage(Text.literal("§c[工厂] 准星指向机器后再试"), false);
                        }
                        return 1;
                    }))
            );
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof ComboMachineBlockEntity m && player.isSneaking()) {
                m.setAutoTransfer(!m.isAutoTransfer());
                player.sendMessage(Text.literal("§6[机器] 漏斗联动 " + (m.isAutoTransfer() ? "§a开启" : "§c关闭")), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof ComboMachineBlockEntity m) {
                player.sendMessage(Text.literal("§b[" + m.getKind() + "] §f进度 " + m.getProgress()
                        + "/200 | 产出 " + m.getCrafted() + " | 潜行右击切换漏斗联动"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof UtilityBlockEntity u) {
                player.sendMessage(Text.literal("§b[" + u.getKind() + "] §f计数 " + u.getCounter()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    /** 视线前方 5 格的方块（简化：玩家脚下前方） */
    private static net.minecraft.util.math.BlockPos targetBlock(PlayerEntity player) {
        net.minecraft.util.math.Vec3d look = player.getRotationVec(1.0F);
        return player.getBlockPos().add(
                (int)(look.x*5), (int)(look.y*5)+1, (int)(look.z*5));
    }

    private Alpha3Events() {}
}
