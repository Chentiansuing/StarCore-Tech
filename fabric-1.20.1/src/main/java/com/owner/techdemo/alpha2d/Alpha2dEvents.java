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
package com.owner.techdemo.alpha2d;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.owner.techdemo.alpha2d.entity.AntimatterContainmentBlockEntity;
import com.owner.techdemo.alpha2d.entity.FusionGeneratorBlockEntity;
import com.owner.techdemo.alpha2d.entity.MagneticCoilBlockEntity;
import com.owner.techdemo.alpha2d.entity.NeutronBeamBlockEntity;
import com.owner.techdemo.alpha2d.entity.ParticleAcceleratorBlockEntity;
import com.owner.techdemo.alpha2d.entity.ParticleColliderBlockEntity;
import com.owner.techdemo.alpha2d.entity.ParticleDetectorBlockEntity;
import com.owner.techdemo.alpha2d.entity.PlasmaContainmentBlockEntity;
import com.owner.techdemo.alpha2d.entity.SynchrotronBlockEntity;
import com.owner.techdemo.alpha2d.entity.TokamakReactorBlockEntity;
import com.owner.techdemo.command.StarCoreMainCommands;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Alpha2dEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> StarCoreMainCommands.add((LiteralArgumentBuilder<net.minecraft.server.command.ServerCommandSource>)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.server.command.CommandManager.literal((String)"fusion").then(net.minecraft.server.command.CommandManager.literal((String)"help").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a7b=== Alpha2 build152a: \u805a\u53d8\u80fd\u6e90\u4e0e\u7c92\u5b50\u7269\u7406 ==="), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain fusion status \u00a7f- \u5f53\u524d\u8bbe\u5907\u72b6\u6001"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain fusion current <n> \u00a7f- \u78c1\u7ebf\u5708\u7535\u6d41"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain fusion efficiency <n> \u00a7f- \u805a\u53d8\u53d1\u7535\u673a\u6548\u7387"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain fusion luminosity <n> \u00a7f- \u5bf9\u649e\u673a\u4eae\u5ea6"), false);
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)"\u00a77/starcoremain fusion intensity <n> \u00a7f- \u4e2d\u5b50\u675f\u5f3a\u5ea6"), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"status").executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            Object m = "\u00a77\u7ad9\u5728\u805a\u53d8/\u7c92\u5b50\u8bbe\u5907\u4e0a\u65b9\u6267\u884c /fusion status";
            if (be instanceof TokamakReactorBlockEntity) {
                TokamakReactorBlockEntity x = (TokamakReactorBlockEntity)be;
                m = "\u00a7b[\u6258\u5361\u9a6c\u514b] \u00a7f" + (x.isStable() ? "\u00a7a\u7a33\u5b9a" : "\u00a7c\u4e0d\u7a33") + " | \u6e29\u5ea6 " + x.getTemperature() + " | \u7b49\u79bb\u5b50\u4f53 " + x.getPlasma() + " | \u7ea6\u675f " + x.getConfinement() + "%";
            } else if (be instanceof ParticleAcceleratorBlockEntity) {
                ParticleAcceleratorBlockEntity x = (ParticleAcceleratorBlockEntity)be;
                m = "\u00a7b[\u7c92\u5b50\u52a0\u901f\u5668] \u00a7f" + (x.isActive() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u80fd\u91cf " + x.getEnergy() + " | \u901f\u5ea6 " + x.getVelocity() + " | \u7c92\u5b50 " + x.getParticles();
            } else if (be instanceof ParticleColliderBlockEntity) {
                ParticleColliderBlockEntity x = (ParticleColliderBlockEntity)be;
                m = "\u00a7b[\u7c92\u5b50\u5bf9\u649e\u673a] \u00a7f" + (x.isRunning() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u4eae\u5ea6 " + x.getLuminosity() + " | \u78b0\u649e " + x.getCollisions() + " | \u4e8b\u4ef6 " + x.getEvents();
            } else if (be instanceof FusionGeneratorBlockEntity) {
                FusionGeneratorBlockEntity x = (FusionGeneratorBlockEntity)be;
                m = "\u00a7b[\u805a\u53d8\u53d1\u7535\u673a] \u00a7f" + (x.isOnline() ? "\u00a7a\u5728\u7ebf" : "\u00a7c\u79bb\u7ebf") + " | \u8f93\u51fa " + x.getOutput() + " | \u6548\u7387 " + x.getEfficiency() + "% | \u71c3\u6599 " + x.getFuel();
            } else if (be instanceof PlasmaContainmentBlockEntity) {
                PlasmaContainmentBlockEntity x = (PlasmaContainmentBlockEntity)be;
                m = "\u00a7b[\u7b49\u79bb\u5b50\u4f53\u7ea6\u675f] \u00a7f" + (x.isContained() ? "\u00a7a\u7ea6\u675f" : "\u00a7c\u5931\u63a7") + " | \u6e29\u5ea6 " + x.getTemperature() + " | \u5bc6\u5ea6 " + x.getDensity() + " | \u7a33\u5b9a " + x.getStability() + "%";
            } else if (be instanceof SynchrotronBlockEntity) {
                SynchrotronBlockEntity x = (SynchrotronBlockEntity)be;
                m = "\u00a7b[\u540c\u6b65\u8f90\u5c04\u6e90] \u00a7f" + (x.isActive() ? "\u00a7a\u8fd0\u884c" : "\u00a7c\u505c\u673a") + " | \u80fd\u91cf " + x.getEnergy() + " | \u675f\u6d41 " + x.getBeam() + " | \u8f90\u5c04 " + x.getRadiation();
            } else if (be instanceof NeutronBeamBlockEntity) {
                NeutronBeamBlockEntity x = (NeutronBeamBlockEntity)be;
                m = "\u00a7b[\u4e2d\u5b50\u675f] \u00a7f" + (x.isFiring() ? "\u00a7a\u53d1\u5c04" : "\u00a7c\u5f85\u673a") + " | \u5f3a\u5ea6 " + x.getIntensity() + " | \u901a\u91cf " + x.getFlux() + " | \u9776 " + x.getTarget();
            } else if (be instanceof AntimatterContainmentBlockEntity) {
                AntimatterContainmentBlockEntity x = (AntimatterContainmentBlockEntity)be;
                m = "\u00a7b[\u53cd\u7269\u8d28\u7ea6\u675f] \u00a7f" + (x.isStable() ? "\u00a7a\u7a33\u5b9a" : "\u00a7c\u5371\u9669") + " | \u8d28\u91cf " + x.getMass() + " | \u7ea6\u675f " + x.getConfinement() + "% | \u6e6e\u706d " + x.getAnnihilations();
            } else if (be instanceof MagneticCoilBlockEntity) {
                MagneticCoilBlockEntity x = (MagneticCoilBlockEntity)be;
                m = "\u00a7b[\u78c1\u7ea6\u675f\u7ebf\u5708] \u00a7f" + (x.isSuperconducting() ? "\u00a7a\u8d85\u5bfc" : "\u00a7c\u5e38\u5bfc") + " | \u5f3a\u5ea6 " + x.getStrength() + " | \u7535\u6d41 " + x.getCurrent() + " | \u5468\u671f " + x.getCycles();
            } else if (be instanceof ParticleDetectorBlockEntity) {
                ParticleDetectorBlockEntity x = (ParticleDetectorBlockEntity)be;
                m = "\u00a7b[\u7c92\u5b50\u63a2\u6d4b\u5668] \u00a7f" + (x.isOnline() ? "\u00a7a\u5728\u7ebf" : "\u00a7c\u79bb\u7ebf") + " | \u8ba1\u6570 " + x.getCounts() + " | \u6548\u7387 " + x.getEfficiency() + "% | \u4fe1\u53f7 " + x.getSignals();
            }
            p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)m), false);
            return 1;
        }))).then(net.minecraft.server.command.CommandManager.literal((String)"current").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)0, (int)1000)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof MagneticCoilBlockEntity) {
                MagneticCoilBlockEntity x = (MagneticCoilBlockEntity)be;
                x.setCurrent(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u7ebf\u5708\u7535\u6d41 " + x.getCurrent())), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"efficiency").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)100)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof FusionGeneratorBlockEntity) {
                FusionGeneratorBlockEntity x = (FusionGeneratorBlockEntity)be;
                x.setEfficiency(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u805a\u53d8\u6548\u7387 " + x.getEfficiency() + "%")), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"luminosity").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)1000)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof ParticleColliderBlockEntity) {
                ParticleColliderBlockEntity x = (ParticleColliderBlockEntity)be;
                x.setLuminosity(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u5bf9\u649e\u4eae\u5ea6 " + x.getLuminosity())), false);
            }
            return 1;
        })))).then(net.minecraft.server.command.CommandManager.literal((String)"intensity").then(net.minecraft.server.command.CommandManager.argument((String)"n", (ArgumentType)IntegerArgumentType.integer((int)1, (int)1000)).executes(c -> {
            net.minecraft.server.network.ServerPlayerEntity p = ((net.minecraft.server.command.ServerCommandSource)c.getSource()).getPlayerOrThrow();
            net.minecraft.block.entity.BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
            if (be instanceof NeutronBeamBlockEntity) {
                NeutronBeamBlockEntity x = (NeutronBeamBlockEntity)be;
                x.setIntensity(IntegerArgumentType.getInteger((CommandContext)c, (String)"n"));
                p.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7a\u4e2d\u5b50\u675f\u5f3a\u5ea6 " + x.getIntensity())), false);
            }
            return 1;
        }))))));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) {
                return net.minecraft.util.ActionResult.PASS;
            }
            net.minecraft.block.entity.BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof TokamakReactorBlockEntity) {
                TokamakReactorBlockEntity x = (TokamakReactorBlockEntity)be;
                player.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7b[\u6258\u5361\u9a6c\u514b] \u00a7f" + (x.isStable() ? "\u00a7a\u7a33\u5b9a" : "\u00a7c\u4e0d\u7a33") + " | \u7b49\u79bb\u5b50\u4f53 " + x.getPlasma() + " | \u7ea6\u675f " + x.getConfinement() + "%")), false);
                return net.minecraft.util.ActionResult.SUCCESS;
            }
            if (be instanceof AntimatterContainmentBlockEntity) {
                AntimatterContainmentBlockEntity x = (AntimatterContainmentBlockEntity)be;
                player.sendMessage((net.minecraft.text.Text)net.minecraft.text.Text.literal((String)("\u00a7b[\u53cd\u7269\u8d28\u7ea6\u675f] \u00a7f" + (x.isStable() ? "\u00a7a\u7a33\u5b9a" : "\u00a7c\u5371\u9669") + " | \u8d28\u91cf " + x.getMass() + " | \u6e6e\u706d " + x.getAnnihilations())), false);
                return net.minecraft.util.ActionResult.SUCCESS;
            }
            return net.minecraft.util.ActionResult.PASS;
        });
    }

    private Alpha2dEvents() {
    }
}

