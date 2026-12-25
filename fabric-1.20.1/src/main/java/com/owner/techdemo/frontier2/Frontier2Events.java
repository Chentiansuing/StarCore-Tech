package com.owner.techdemo.frontier2;

import com.owner.techdemo.frontier2.entity.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Direction;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Beta 1 build20a — 动态机械交互：右击转向 + /dyn 命令 */
public final class Frontier2Events {

    public static void register() {
        // 潜行右击动态机械 → 旋转朝向（传送带/提取器）
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient || !player.isSneaking()) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof ConveyorBlockEntity c) {
                c.setFacing(c.getFacing().rotateYClockwise());
                player.sendMessage(Text.literal("§b[传送带] §f朝向 → " + c.getFacing().getName()), true);
                return ActionResult.SUCCESS;
            }
            if (be instanceof ExtractorBlockEntity e) {
                e.setFacing(e.getFacing().rotateYClockwise());
                player.sendMessage(Text.literal("§b[提取器] §f朝向 → " + e.getFacing().getName()), true);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("dyn")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Beta 1 build20a · 动态机械 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain dyn status §f- 脚下设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain dyn energy <n> §f- 给脚下能量管道注入能量"), false);
                    p.sendMessage(Text.literal("§7潜行+右击 §f- 旋转传送带/提取器朝向"), false);
                    p.sendMessage(Text.literal("§7红石供能传动轴 §f- 相邻轴链式旋转（逐格衰减）"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down());
                    String m = "§7站在动态机械上执行 /dyn status";
                    if (be instanceof ConveyorBlockEntity x) m = "§b[传送带] §f朝向 " + x.getFacing().getName() + " | 已搬 " + x.getMoved() + " | 缓存 " + countItems(x);
                    else if (be instanceof EnergyPipeBlockEntity x) m = "§b[能量管道] §f能量 " + x.getEnergy() + "/" + x.getCapacity() + " | 流量 " + x.getFlow();
                    else if (be instanceof RotaryShaftBlockEntity x) m = "§b[传动轴] §f" + (x.isSpinning()?"§a旋转":"§c静止") + " | 转速 " + String.format("%.0f", x.getRpm()*100) + "% | 角度 " + String.format("%.0f", x.getAngle()) + "°";
                    else if (be instanceof ExtractorBlockEntity x) m = "§b[提取器] §f朝向 " + x.getFacing().getName() + " | 已提 " + x.getExtracted();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("energy").then(argument("n", IntegerArgumentType.integer(0, 2000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down());
                    int n = IntegerArgumentType.getInteger(c, "n");
                    if (be instanceof EnergyPipeBlockEntity x) {
                        x.receiveEnergy(n, false);
                        p.sendMessage(Text.literal("§a能量 +" + n + " = " + x.getEnergy()), false);
                    } else p.sendMessage(Text.literal("§c站在能量管道上执行"), false);
                    return 1;
                })))
            );
        });
    }

    private static int countItems(ConveyorBlockEntity c) {
        int n = 0;
        for (int i = 0; i < c.buffer.size(); i++) n += c.buffer.getStack(i).getCount();
        return n;
    }

    private Frontier2Events() {}
}
