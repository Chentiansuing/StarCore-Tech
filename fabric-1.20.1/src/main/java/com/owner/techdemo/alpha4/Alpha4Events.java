package com.owner.techdemo.alpha4;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.owner.techdemo.alpha4.entity.*;
import com.owner.techdemo.alpha4.recipe.MachineRecipe;
import com.owner.techdemo.alpha4.recipe.RecipeLookup;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha 4 事件：多方块 GUI / 配方查询命令 / 机械交互 */
public final class Alpha4Events {

    public static void register() {
        TechDemoIds.register();
        com.owner.techdemo.alpha4.recipe.MachineRecipe.register();

        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("alpha4")
                    .then(literal("recipes").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        for (MachineRecipe.Kind kind : MachineRecipe.Kind.values()) {
                            java.util.List<MachineRecipe> list = RecipeLookup.list(p.getWorld(), kind);
                            p.sendMessage(Text.literal("§b[" + kind + "] §f" + list.size() + " 条配方"), false);
                            for (MachineRecipe r : list) {
                                p.sendMessage(Text.literal("  §7" + r.getResult().getName().getString()
                                        + " §8(" + r.getEnergyCost() + "E)"), false);
                            }
                        }
                        return 1;
                    }))
                    .then(literal("multiblock").executes(ctx -> {
                        PlayerEntity p = ctx.getSource().getPlayerOrThrow();
                        BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                        if (be instanceof FactoryCoreBlockEntity core) {
                            p.sendMessage(Text.literal("§b[组装工厂] §f结构"
                                    + (core.isFormed() ? "§a完整" : "§c未成型")
                                    + " | 进度 " + core.getProgress() + " | 已组装 " + core.getAssembled()), false);
                        } else {
                            p.sendMessage(Text.literal("§7站在组装工厂核心上方执行"), false);
                        }
                        return 1;
                    }))
            );
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            net.minecraft.block.BlockState st = world.getBlockState(hit.getBlockPos());

            if (be instanceof FactoryCoreBlockEntity core) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> com.owner.techdemo.alpha4.gui.FactoryScreenHandler.create(syncId, inv, core),
                        Text.literal("§b组装工厂 · Assembly Factory")));
                return ActionResult.SUCCESS;
            }
            if (be instanceof RoboticArmBlockEntity arm) {
                arm.setRunning(!arm.isRunning());
                player.sendMessage(Text.literal("§6[机械臂] " + (arm.isRunning() ? "§a启动" : "§c停止")
                        + " | 已抓取 " + arm.getGrabbed()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof AutoBuilderBlockEntity builder) {
                builder.setRunning(!builder.isRunning());
                player.sendMessage(Text.literal("§6[自动建造器] " + (builder.isRunning() ? "§a启动" : "§c停止")
                        + " | 已建造 " + builder.getBuilt()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof VehicleChassisBlockEntity chassis) {
                chassis.setAssembled(!chassis.isAssembled());
                player.sendMessage(Text.literal("§6[载具底盘] " + (chassis.isAssembled() ? "§a已组装" : "§c已拆卸")), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof ProcessorBlockEntity proc) {
                player.sendMessage(Text.literal("§b[" + proc.getKindStr() + "] §f进度 " + proc.getProgress()
                        + " | 已处理 " + proc.getProcessed()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private Alpha4Events() {}
}
