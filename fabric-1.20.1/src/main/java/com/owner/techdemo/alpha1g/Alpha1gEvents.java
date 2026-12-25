package com.owner.techdemo.alpha1g;

import com.owner.techdemo.alpha1g.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** build379a 智能存储网络命令与交互 */
public final class Alpha1gEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("network")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Build 379a: 智能存储网络 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain network status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain network channels <n> §f- 存储核心频道"), false);
                    p.sendMessage(Text.literal("§7/starcoremain network tier <n> §f- 驱动器等级"), false);
                    p.sendMessage(Text.literal("§7/starcoremain network speed <n> §f- 合成核心速度"), false);
                    p.sendMessage(Text.literal("§7/starcoremain network channel <n> §f- 路由频道"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在网络设备上方执行 /network status";
                    if (be instanceof NetStorageCoreBlockEntity x) m = "§b[存储核心] §f频道 " + x.getChannels() + " | 占用 " + x.getUsed() + "/" + x.getCapacity() + " | 驱动器 " + x.getDrives();
                    else if (be instanceof StorageDriveBlockEntity x) m = "§b[存储驱动器] §f等级 " + x.getTier() + "K | 条目 " + x.getFormatted();
                    else if (be instanceof NetControllerBlockEntity x) m = "§b[网络控制器] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 设备 " + x.getDevices() + " | 频道 " + x.getChannels();
                    else if (be instanceof NetCraftCoreBlockEntity x) m = "§b[合成核心] §f队列 " + x.getQueued() + " | 进度 " + x.getProgress() + "% | 完成 " + x.getCompleted() + " | 速度 " + x.getSpeed();
                    else if (be instanceof CraftingProcessorBlockEntity x) m = "§b[合成处理器] §f" + (x.isLinked()?"§a已链接":"§c未链接") + " | 加速 " + x.getBoost() + "x | 周期 " + x.getCycles();
                    else if (be instanceof NetItemInterfaceBlockEntity x) m = "§b[物品接口] §f模式 " + x.getMode() + " | 吞吐 " + x.getTransferred();
                    else if (be instanceof NetPatternEncoderBlockEntity x) m = "§b[模式编码器] §f模式 " + x.getPatterns() + " | 槽 " + x.getSlots();
                    else if (be instanceof NetChannelRouterBlockEntity x) m = "§b[频道路由器] §f频道 " + x.getChannel() + " | 负载 " + x.getLoad() + "/" + x.getCapacity();
                    else if (be instanceof NetTerminalBlockEntity x) m = "§b[网络终端] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 刷新 " + x.getRefreshes();
                    else if (be instanceof NetEnergyCellBlockEntity x) m = "§b[能量单元] §f" + x.getEnergy() + "/" + x.getCapacity() + " | 速率 " + x.getRate();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("channels").then(argument("n", IntegerArgumentType.integer(1,64)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NetStorageCoreBlockEntity x) { x.setChannels(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a频道 " + x.getChannels()), false); }
                    return 1;
                })))
                .then(literal("tier").then(argument("n", IntegerArgumentType.integer(1,64)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof StorageDriveBlockEntity x) { x.setTier(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a等级 " + x.getTier() + "K"), false); }
                    return 1;
                })))
                .then(literal("speed").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NetCraftCoreBlockEntity x) { x.setSpeed(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a速度 " + x.getSpeed()), false); }
                    return 1;
                })))
                .then(literal("channel").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NetChannelRouterBlockEntity x) { x.setChannel(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a频道 " + x.getChannel()), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof NetControllerBlockEntity x) {
                player.sendMessage(Text.literal("§b[网络控制器] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 设备 " + x.getDevices()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof NetCraftCoreBlockEntity x) {
                player.sendMessage(Text.literal("§b[合成核心] §f队列 " + x.getQueued() + " | 完成 " + x.getCompleted()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha1gEvents() {}
}
