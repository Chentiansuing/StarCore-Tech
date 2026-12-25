package com.owner.techdemo.frontier;

import com.owner.techdemo.frontier.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Beta 1 — GUI 交互 + /frontier 命令（研究/冶炼/采矿） */
public final class FrontierEvents {

    public static void register() {
        // 右击冶炼厂核心打开真 GUI
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof SmelterCoreBlockEntity core) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> com.owner.techdemo.frontier.gui.SmelterScreenHandler.create(syncId, inv, core),
                        Text.literal("工业冶炼厂")));
                return ActionResult.SUCCESS;
            }
            if (be instanceof ResearchTableBlockEntity table) {
                player.sendMessage(Text.literal("§b[研究台] §f知识 " + table.getKnowledge()
                        + " | 已解锁 " + table.getUnlockedCount() + "/" + ResearchTableBlockEntity.TECH_IDS.length
                        + " §7— 用 /frontier tech <编号> 解锁"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof FrontierMinerBlockEntity miner) {
                player.sendMessage(Text.literal("§b[深层采矿机] §f" + (miner.isRunning()?"§a运行":"§c停机")
                        + " | 已挖 " + miner.getMined() + " | 燃料 " + miner.getFuel()
                        + " | 磨损 " + miner.getWear() + "%"), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("frontier")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Beta 1 · 前沿工业系统 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain frontier status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain frontier tech <0-4> §f- 解锁科技"), false);
                    p.sendMessage(Text.literal("§7/starcoremain frontier techlist §f- 科技树列表"), false);
                    p.sendMessage(Text.literal("§7/starcoremain frontier knowledge <n> §f- 注入知识（调试）"), false);
                    p.sendMessage(Text.literal("§7/starcoremain frontier repair §f- 修复采矿机钻头"), false);
                    return 1;
                }))
                .then(literal("techlist").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (!(be instanceof ResearchTableBlockEntity t)) {
                        p.sendMessage(Text.literal("§c站在研究台上执行"), false); return 1;
                    }
                    for (int i = 0; i < ResearchTableBlockEntity.TECH_IDS.length; i++) {
                        String mark = t.isUnlocked(i) ? "§a[已解锁]" : "§7[未解锁]";
                        p.sendMessage(Text.literal(mark + " §e" + i + " §f" + ResearchTableBlockEntity.TECH_NAMES[i]
                                + " §7- 成本 " + ResearchTableBlockEntity.TECH_COSTS[i]), false);
                    }
                    p.sendMessage(Text.literal("§b当前知识: §f" + t.getKnowledge()), false);
                    return 1;
                }))
                .then(literal("tech").then(argument("n", IntegerArgumentType.integer(0, 4)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    int n = IntegerArgumentType.getInteger(c, "n");
                    if (be instanceof ResearchTableBlockEntity t) {
                        boolean ok = t.unlock(n);
                        p.sendMessage(Text.literal(ok ? "§a已解锁: " + ResearchTableBlockEntity.TECH_NAMES[n]
                                : "§c解锁失败：知识不足或已解锁"), false);
                    }
                    return 1;
                })))
                .then(literal("knowledge").then(argument("n", IntegerArgumentType.integer(1, 100000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof ResearchTableBlockEntity t) {
                        t.addKnowledge(IntegerArgumentType.getInteger(c, "n"));
                        p.sendMessage(Text.literal("§a知识 +" + IntegerArgumentType.getInteger(c, "n") + " = " + t.getKnowledge()), false);
                    }
                    return 1;
                })))
                .then(literal("repair").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof FrontierMinerBlockEntity m) { m.repair(); p.sendMessage(Text.literal("§a钻头已修复"), false); }
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在 frontier 设备上方执行 /frontier status";
                    if (be instanceof SmelterCoreBlockEntity x) m = "§b[冶炼厂] §f" + (x.isFormed()?"§a成型":"§c需 8 外壳") + " | 进度 " + x.getProgress() + "% | 燃料 " + x.getFuel() + " | 已炼 " + x.getSmelted();
                    else if (be instanceof ResearchTableBlockEntity x) m = "§b[研究台] §f知识 " + x.getKnowledge() + " | 解锁 " + x.getUnlockedCount() + "/" + ResearchTableBlockEntity.TECH_IDS.length;
                    else if (be instanceof FrontierMinerBlockEntity x) m = "§b[采矿机] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 挖 " + x.getMined() + " | 磨损 " + x.getWear() + "%";
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
            );
        });
    }

    private FrontierEvents() {}
}
