package com.owner.techdemo.alpha1f;

import com.owner.techdemo.alpha1f.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** build302a 化工命令与交互 */
public final class Alpha1fEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("chemistry")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Build 302a: 矿石深加工与化工 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain chemistry status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain chemistry inject <n> §f- 向溶液槽注入流体"), false);
                    p.sendMessage(Text.literal("§7/starcoremain chemistry extract <n> §f- 从溶液槽抽取流体"), false);
                    p.sendMessage(Text.literal("§7/starcoremain chemistry ratio <n> §f- 流体混合器配比"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在化工设备上方执行 /chemistry status";
                    if (be instanceof OreWasherBlockEntity x) m = "§c[洗矿机] §f进度 " + x.getProgress() + "/1000 | 已洗 " + x.getWashed();
                    else if (be instanceof OreSifterBlockEntity x) m = "§c[振动筛] §f进度 " + x.getProgress() + " | 已筛 " + x.getSifted();
                    else if (be instanceof OreEnricherMk2BlockEntity x) m = "§c[富集机] §f进度 " + x.getProgress() + " | 能量 " + x.getEnergy() + " | 产 " + x.getProduced();
                    else if (be instanceof CrystallizerBlockEntity x) m = "§c[结晶器] §f生长 " + x.getGrowth() + "/1000 | 收获 " + x.getHarvests();
                    else if (be instanceof SolutionTankBlockEntity x) m = "§c[溶液槽] §f" + x.getFluid() + "/" + x.getCapacity() + " | 转移 " + x.getTransfers();
                    else if (be instanceof ChemicalReactorBlockEntity x) m = "§c[反应釜] §f进度 " + x.getProgress() + " | 反应 " + x.getReactions() + " 次";
                    else if (be instanceof DistillationTowerBlockEntity x) m = "§c[蒸馏塔] §f纯度 " + x.getPurity() + "/15 | 蒸馏 " + x.getDistilled();
                    else if (be instanceof FluidMixerBlockEntity x) m = "§c[混合器] §f配比A " + x.getRatioA() + "% | 混合 " + x.getMix() + "% | 批次 " + x.getBatches();
                    else if (be instanceof GasLiquefierBlockEntity x) m = "§c[液化器] §f压力 " + x.getPressure() + " | 液体 " + x.getLiquid() + " | 循环 " + x.getCycles();
                    else if (be instanceof PurificationColumnAdvBlockEntity x) m = "§c[净化塔] §f杂质 " + x.getImpurity() + " | 提纯 " + x.getPurified();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("inject").then(argument("n", IntegerArgumentType.integer(1,8000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof SolutionTankBlockEntity x) {
                        x.inject(IntegerArgumentType.getInteger(c,"n"));
                        p.sendMessage(Text.literal("§a[溶液槽] " + x.getFluid() + "/" + x.getCapacity()), false);
                    } else p.sendMessage(Text.literal("§7站在溶液槽上方执行"), false);
                    return 1;
                })))
                .then(literal("extract").then(argument("n", IntegerArgumentType.integer(1,8000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof SolutionTankBlockEntity x) {
                        int got = x.extract(IntegerArgumentType.getInteger(c,"n"));
                        p.sendMessage(Text.literal("§a[溶液槽] 取出 " + got + " | 剩 " + x.getFluid()), false);
                    } else p.sendMessage(Text.literal("§7站在溶液槽上方执行"), false);
                    return 1;
                })))
                .then(literal("ratio").then(argument("n", IntegerArgumentType.integer(0,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof FluidMixerBlockEntity x) {
                        x.setRatioA(IntegerArgumentType.getInteger(c,"n"));
                        p.sendMessage(Text.literal("§a[混合器] 配比A " + x.getRatioA() + "%"), false);
                    } else p.sendMessage(Text.literal("§7站在流体混合器上方执行"), false);
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof SolutionTankBlockEntity x) {
                player.sendMessage(Text.literal("§c[溶液槽] §f" + x.getFluid() + "/" + x.getCapacity()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof ChemicalReactorBlockEntity x) {
                player.sendMessage(Text.literal("§c[反应釜] §f反应 " + x.getReactions() + " 次"), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha1fEvents() {}
}
