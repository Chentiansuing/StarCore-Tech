package com.owner.techdemo.alpha1h;

import com.owner.techdemo.alpha1h.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** build473b 自动物流命令与交互 */
public final class Alpha1hEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("logistics")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Build 473b: 自动物流与铁路 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain logistics status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain logistics capacity <n> §f- 货站容量"), false);
                    p.sendMessage(Text.literal("§7/starcoremain logistics priority <n> §f- 调度优先级"), false);
                    p.sendMessage(Text.literal("§7/starcoremain logistics power <n> §f- 加速轨道推力"), false);
                    p.sendMessage(Text.literal("§7/starcoremain logistics route <n> §f- 控制路线"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在物流设备上方执行 /logistics status";
                    if (be instanceof CargoStationBlockEntity x) m = "§b[货运站] §f装 " + x.getLoaded() + " 卸 " + x.getUnloaded() + " | 容量 " + x.getCapacity();
                    else if (be instanceof CargoDispatcherBlockEntity x) m = "§b[货运调度] §f队列 " + x.getQueued() + " | 运行 " + x.getActive() + " | 完成 " + x.getCompleted() + " | 优先 " + x.getPriority();
                    else if (be instanceof LogisticsSorterBlockEntity x) m = "§b[智能分拣] §f路线 " + x.getRoute() + " | 已分拣 " + x.getSorted() + " | 过滤 " + x.getFilters();
                    else if (be instanceof RailBoosterAdvBlockEntity x) m = "§b[加速轨道] §f" + (x.isActive()?"§a开":"§c关") + " | 推力 " + x.getPower() + " | 加速 " + x.getBoosts() + " 次";
                    else if (be instanceof RailLoaderBlockEntity x) m = "§b[装货轨道] §f" + (x.isEnabled()?"§a开":"§c关") + " | 已装 " + x.getLoaded() + " | 速率 " + x.getRate();
                    else if (be instanceof RailUnloaderBlockEntity x) m = "§b[卸货轨道] §f" + (x.isEnabled()?"§a开":"§c关") + " | 已卸 " + x.getUnloaded();
                    else if (be instanceof LogisticsHubBlockEntity x) m = "§b[物流枢纽] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 连接 " + x.getLinks() + " | 吞吐 " + x.getThroughput();
                    else if (be instanceof FreightControllerBlockEntity x) m = "§b[货运控制] §f路线 " + x.getRoute() + " | 信号 " + (x.isSignal()?"§a通":"§c停") + " | 周期 " + x.getCycles();
                    else if (be instanceof RailScaleBlockEntity x) m = "§b[称重轨道] §f重量 " + x.getWeight() + " | 样本 " + x.getSamples();
                    else if (be instanceof LogisticsMonitorBlockEntity x) m = "§b[物流监视] §f总吞吐 " + x.getTotal() + " | 刷新 " + x.getRefreshes();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("capacity").then(argument("n", IntegerArgumentType.integer(9,729)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof CargoStationBlockEntity x) { x.setCapacity(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a容量 " + x.getCapacity()), false); }
                    return 1;
                })))
                .then(literal("priority").then(argument("n", IntegerArgumentType.integer(1,9)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof CargoDispatcherBlockEntity x) { x.setPriority(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a优先级 " + x.getPriority()), false); }
                    return 1;
                })))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(1,1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof RailBoosterAdvBlockEntity x) { x.setPower(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a推力 " + x.getPower()), false); }
                    return 1;
                })))
                .then(literal("route").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof FreightControllerBlockEntity x) { x.setRoute(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a路线 " + x.getRoute()), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof CargoDispatcherBlockEntity x) {
                player.sendMessage(Text.literal("§b[货运调度] §f队列 " + x.getQueued() + " | 完成 " + x.getCompleted()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof LogisticsHubBlockEntity x) {
                player.sendMessage(Text.literal("§b[物流枢纽] §f连接 " + x.getLinks() + " | 吞吐 " + x.getThroughput()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha1hEvents() {}
}
