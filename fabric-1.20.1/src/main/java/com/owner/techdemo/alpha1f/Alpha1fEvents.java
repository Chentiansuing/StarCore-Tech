/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
 *  net.fabricmc.fabric.api.event.player.UseBlockCallback
 *  net.minecraft.util.ActionResult
 *  net.minecraft.server.command.ServerCommandSource
 *  net.minecraft.server.command.CommandManager
 *  net.minecraft.text.Text
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.server.network.ServerPlayerEntity
 */
package com.owner.techdemo.alpha1f;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.owner.techdemo.alpha1f.entity.ChemicalReactorBlockEntity;
import com.owner.techdemo.alpha1f.entity.CrystallizerBlockEntity;
import com.owner.techdemo.alpha1f.entity.DistillationTowerBlockEntity;
import com.owner.techdemo.alpha1f.entity.FluidMixerBlockEntity;
import com.owner.techdemo.alpha1f.entity.GasLiquefierBlockEntity;
import com.owner.techdemo.alpha1f.entity.OreEnricherMk2BlockEntity;
import com.owner.techdemo.alpha1f.entity.OreSifterBlockEntity;
import com.owner.techdemo.alpha1f.entity.OreWasherBlockEntity;
import com.owner.techdemo.alpha1f.entity.PurificationColumnAdvBlockEntity;
import com.owner.techdemo.alpha1f.entity.SolutionTankBlockEntity;
import com.owner.techdemo.command.StarCoreMainCommands;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Alpha1fEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> StarCoreMainCommands.add((LiteralArgumentBuilder<net.minecraft.server.command.ServerCommandSource>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.server.command.CommandManager.literal((String)"chemistry").then(net.minecraft.server.command.CommandManager.literal((String)"help").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b=== Build 302a: \u77ff\u77f3\u6df1\u52a0\u5de5\u4e0e\u5316\u5de5 ==="), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain chemistry status \u00a7f- \u5f53\u524d\u8bbe\u5907\u72b6\u6001"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain chemistry inject <n> \u00a7f- \u5411\u6eb6\u6db2\u69fd\u6ce8\u5165\u6d41\u4f53"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain chemistry extract <n> \u00a7f- \u4ece\u6eb6\u6db2\u69fd\u62bd\u53d6\u6d41\u4f53"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain chemistry ratio <n> \u00a7f- \u6d41\u4f53\u6df7\u5408\u5668\u914d\u6bd4"), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"status").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            Object m = "\u00a77\u7ad9\u5728\u5316\u5de5\u8bbe\u5907\u4e0a\u65b9\u6267\u884c /chemistry status";
            if (be instanceof OreWasherBlockEntity) {
                OreWasherBlockEntity x = (OreWasherBlockEntity)be;
                m = "\u00a7c[\u6d17\u77ff\u673a] \u00a7f\u8fdb\u5ea6 " + x.getProgress() + "/1000 | \u5df2\u6d17 " + x.getWashed();
            } else if (be instanceof OreSifterBlockEntity) {
                OreSifterBlockEntity x = (OreSifterBlockEntity)be;
                m = "\u00a7c[\u632f\u52a8\u7b5b] \u00a7f\u8fdb\u5ea6 " + x.getProgress() + " | \u5df2\u7b5b " + x.getSifted();
            } else if (be instanceof OreEnricherMk2BlockEntity) {
                OreEnricherMk2BlockEntity x = (OreEnricherMk2BlockEntity)be;
                m = "\u00a7c[\u5bcc\u96c6\u673a] \u00a7f\u8fdb\u5ea6 " + x.getProgress() + " | \u80fd\u91cf " + x.getEnergy() + " | \u4ea7 " + x.getProduced();
            } else if (be instanceof CrystallizerBlockEntity) {
                CrystallizerBlockEntity x = (CrystallizerBlockEntity)be;
                m = "\u00a7c[\u7ed3\u6676\u5668] \u00a7f\u751f\u957f " + x.getGrowth() + "/1000 | \u6536\u83b7 " + x.getHarvests();
            } else if (be instanceof SolutionTankBlockEntity) {
                SolutionTankBlockEntity x = (SolutionTankBlockEntity)be;
                m = "\u00a7c[\u6eb6\u6db2\u69fd] \u00a7f" + x.getFluid() + "/" + x.getCapacity() + " | \u8f6c\u79fb " + x.getTransfers();
            } else if (be instanceof ChemicalReactorBlockEntity) {
                ChemicalReactorBlockEntity x = (ChemicalReactorBlockEntity)be;
                m = "\u00a7c[\u53cd\u5e94\u91dc] \u00a7f\u8fdb\u5ea6 " + x.getProgress() + " | \u53cd\u5e94 " + x.getReactions() + " \u6b21";
            } else if (be instanceof DistillationTowerBlockEntity) {
                DistillationTowerBlockEntity x = (DistillationTowerBlockEntity)be;
                m = "\u00a7c[\u84b8\u998f\u5854] \u00a7f\u7eaf\u5ea6 " + x.getPurity() + "/15 | \u84b8\u998f " + x.getDistilled();
            } else if (be instanceof FluidMixerBlockEntity) {
                FluidMixerBlockEntity x = (FluidMixerBlockEntity)be;
                m = "\u00a7c[\u6df7\u5408\u5668] \u00a7f\u914d\u6bd4A " + x.getRatioA() + "% | \u6df7\u5408 " + x.getMix() + "% | \u6279\u6b21 " + x.getBatches();
            } else if (be instanceof GasLiquefierBlockEntity) {
                GasLiquefierBlockEntity x = (GasLiquefierBlockEntity)be;
                m = "\u00a7c[\u6db2\u5316\u5668] \u00a7f\u538b\u529b " + x.getPressure() + " | \u6db2\u4f53 " + x.getLiquid() + " | \u5faa\u73af " + x.getCycles();
            } else if (be instanceof PurificationColumnAdvBlockEntity) {
                PurificationColumnAdvBlockEntity x = (PurificationColumnAdvBlockEntity)be;
                m = "\u00a7c[\u51c0\u5316\u5854] \u00a7f\u6742\u8d28 " + x.getImpurity() + " | \u63d0\u7eaf " + x.getPurified();
            }
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)m), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"inject").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)8000)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof SolutionTankBlockEntity) {
                SolutionTankBlockEntity x = (SolutionTankBlockEntity)be;
                x.inject(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a[\u6eb6\u6db2\u69fd] " + x.getFluid() + "/" + x.getCapacity())), false);
            } else {
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77\u7ad9\u5728\u6eb6\u6db2\u69fd\u4e0a\u65b9\u6267\u884c"), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"extract").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)8000)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof SolutionTankBlockEntity) {
                SolutionTankBlockEntity x = (SolutionTankBlockEntity)be;
                int got = x.extract(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a[\u6eb6\u6db2\u69fd] \u53d6\u51fa " + got + " | \u5269 " + x.getFluid())), false);
            } else {
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77\u7ad9\u5728\u6eb6\u6db2\u69fd\u4e0a\u65b9\u6267\u884c"), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"ratio").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)0, (int)100)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof FluidMixerBlockEntity) {
                FluidMixerBlockEntity x = (FluidMixerBlockEntity)be;
                x.setRatioA(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a[\u6df7\u5408\u5668] \u914d\u6bd4A " + x.getRatioA() + "%")), false);
            } else {
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77\u7ad9\u5728\u6d41\u4f53\u6df7\u5408\u5668\u4e0a\u65b9\u6267\u884c"), false);
            }
            return 1;
        }))))));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) {
                return net.minecraft.util.ActionResult.PASS;
            }
            net.minecraft.block.entity.BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof SolutionTankBlockEntity) {
                SolutionTankBlockEntity x = (SolutionTankBlockEntity)be;
                player.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7c[\u6eb6\u6db2\u69fd] \u00a7f" + x.getFluid() + "/" + x.getCapacity())), false);
                return net.minecraft.util.ActionResult.SUCCESS;
            }
            if (be instanceof ChemicalReactorBlockEntity) {
                ChemicalReactorBlockEntity x = (ChemicalReactorBlockEntity)be;
                player.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7c[\u53cd\u5e94\u91dc] \u00a7f\u53cd\u5e94 " + x.getReactions() + " \u6b21")), false);
                return net.minecraft.util.ActionResult.SUCCESS;
            }
            return net.minecraft.util.ActionResult.PASS;
        });
    }

    private Alpha1fEvents() {
    }
}

