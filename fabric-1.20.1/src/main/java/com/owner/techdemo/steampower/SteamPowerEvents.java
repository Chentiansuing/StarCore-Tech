package com.owner.techdemo.steampower;

import com.owner.techdemo.steampower.entity.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Beta 1 build64a — 蒸汽动力交互：右击加燃料/查看 + /steam 命令 */
public final class SteamPowerEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof SteamBoilerBlockEntity boiler) {
                ItemStack held = player.getMainHandStack();
                if (held.getItem() == Items.COAL || held.getItem() == Items.CHARCOAL
                        || held.getItem() == Items.OAK_LOG || held.getItem() == Items.SPRUCE_LOG) {
                    ItemStack f = boiler.fuelInv.getStack(0);
                    if (f.isEmpty()) { boiler.fuelInv.setStack(0, held.copy()); if (!player.isCreative()) held.decrement(1); }
                    else if (f.getItem() == held.getItem() && f.getCount() < f.getMaxCount()) {
                        f.increment(1); if (!player.isCreative()) held.decrement(1);
                    }
                    boiler.markDirty();
                    player.sendMessage(Text.literal("§b[锅炉] §f已加燃料，燃烧中"), true);
                    return ActionResult.SUCCESS;
                }
                player.sendMessage(Text.literal("§b[锅炉] §f蒸汽 " + boiler.getSteam() + "/" + boiler.getCapacity()
                        + " | " + (boiler.isBurning() ? "§a燃烧中" : "§c待燃料") + " | 累计 " + boiler.getProduced()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof SteamTurbineGenBlockEntity t) {
                player.sendMessage(Text.literal("§b[蒸汽轮机] §f蒸汽 " + t.getSteam() + "/" + t.getCapacity()
                        + " | " + (t.isRunning() ? "§a运转" : "§c停机") + " | 发电 " + t.getGenerated()
                        + " | 转子 " + String.format("%.0f", t.getRpm()*100) + "%"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof SteamCondenserBlockEntity c) {
                player.sendMessage(Text.literal("§b[冷凝器] §f蒸汽 " + c.getSteam() + "/" + c.getCapacity()
                        + " | 已回收水桶 " + c.getCondensed()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("steam")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Beta 1 build64a · 蒸汽动力闭环 ==="), false);
                    p.sendMessage(Text.literal("§7流程 §f锅炉(燃料→蒸汽) → 蒸汽管道 → 轮机(蒸汽→电) → 冷凝器(蒸汽→水)"), false);
                    p.sendMessage(Text.literal("§7/starcoremain steam status §f- 脚下设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain steam inject <n> §f- 给脚下设备注入蒸汽（调试）"), false);
                    p.sendMessage(Text.literal("§7右击锅炉 §f- 加煤/炭/原木燃料；右击其他设备看状态"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down());
                    String m = "§7站在蒸汽设备上执行 /steam status";
                    if (be instanceof SteamBoilerBlockEntity x) m = "§b[锅炉] §f" + (x.isBurning()?"§a燃烧":"§c待燃料") + " | 蒸汽 " + x.getSteam() + "/" + x.getCapacity() + " | 累计 " + x.getProduced();
                    else if (be instanceof SteamPipeBlockEntity x) m = "§b[蒸汽管道] §f蒸汽 " + x.getSteam() + "/" + x.getCapacity() + " | 流量 " + x.getFlow();
                    else if (be instanceof SteamTurbineGenBlockEntity x) m = "§b[轮机] §f" + (x.isRunning()?"§a运转":"§c停机") + " | 蒸汽 " + x.getSteam() + " | 发电 " + x.getGenerated();
                    else if (be instanceof SteamCondenserBlockEntity x) m = "§b[冷凝器] §f蒸汽 " + x.getSteam() + " | 水桶 " + x.getCondensed();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("inject").then(argument("n", IntegerArgumentType.integer(1, 4000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down());
                    int n = IntegerArgumentType.getInteger(c, "n");
                    if (be instanceof ISteamHandler h) {
                        int got = h.receiveSteam(n, false);
                        p.sendMessage(Text.literal("§a蒸汽 +" + got + " = " + h.getSteam() + "/" + h.getCapacity()), false);
                    } else p.sendMessage(Text.literal("§c站在蒸汽设备上执行"), false);
                    return 1;
                })))
            );
        });
    }

    private SteamPowerEvents() {}
}
