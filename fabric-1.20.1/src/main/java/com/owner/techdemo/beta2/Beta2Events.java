package com.owner.techdemo.beta2;

import com.owner.techdemo.beta2.dimension.TechDimension;
import com.owner.techdemo.beta2.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.inventory.SimpleInventory;

import static net.minecraft.server.command.CommandManager.literal;

/** Beta 2 事件：生态总线命令 / 维度锚点 / 系统联动 */
public final class Beta2Events {

    public static void register() {
        // 订阅 SystemBus：事件 → 统计 + 成就联动
        SystemBus.subscribe(payload -> {
            SystemBus.Stats.record(payload.event());
            if (payload.player() != null) {
                switch (payload.event()) {
                    case NETWORK_FORMED -> com.owner.techdemo.beta1.Achievements.unlock(payload.player(), "network_master");
                    case PORTAL_ACTIVATED -> com.owner.techdemo.beta1.Achievements.unlock(payload.player(), "power_tycoon");
                    case CART_DELIVERED -> com.owner.techdemo.beta1.Achievements.unlock(payload.player(), "rail_baron");
                    case DIMENSION_ENTERED -> payload.player().sendMessage(
                            Text.literal("§b[成就] 维度探索者 — 已记录第 " + SystemBus.Stats.dimensionVisits + " 次访问"), false);
                    default -> {}
                }
            }
        });

        // /beta2 命令
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("beta2")
                    .then(literal("bus").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        p.sendMessage(Text.literal(SystemBus.Stats.report()), false);
                        return 1;
                    }))
                    .then(literal("dimension").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        boolean in = TechDimension.inDimension(p.getBlockPos());
                        p.sendMessage(Text.literal("§b[维度] §f当前" + (in ? "§a在科技维度" : "§7在主世界")
                                + " | 锚点 Y=" + TechDimension.DIMENSION_Y), false);
                        return 1;
                    }))
                    .then(literal("eco").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof EcoCoreBlockEntity eco) {
                            p.sendMessage(Text.literal("§b[生态核心] §f共振 " + eco.getResonance()
                                    + " | 能量 " + eco.getEnergyStorage().getEnergy()), false);
                        } else {
                            p.sendMessage(Text.literal("§7站在生态核心上方执行"), false);
                        }
                        return 1;
                    }))
            );
        });

        // 右击交互
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof DimensionAnchorBlockEntity anchor) {
                anchor.teleport(player);
                return ActionResult.SUCCESS;
            }
            if (be instanceof EcoCoreBlockEntity eco) {
                player.sendMessage(Text.literal("§b[生态核心] §f共振 " + eco.getResonance()
                        + " | 能量 " + eco.getEnergyStorage().getEnergy()
                        + " §7— 全系统事件持续充能中"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof BoostedProcessorBlockEntity proc) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inv, proc.getInventory()),
                        Text.literal("§b增幅处理器 · 速度+" + proc.getAppliedSpeed() + " 节能+" + proc.getAppliedEnergy())));
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private Beta2Events() {}
}
