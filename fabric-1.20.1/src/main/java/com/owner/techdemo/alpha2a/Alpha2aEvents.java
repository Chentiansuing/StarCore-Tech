package com.owner.techdemo.alpha2a;

import com.owner.techdemo.alpha2a.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha2 build15a 智能电网命令与交互 */
public final class Alpha2aEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("grid")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Alpha2 build15a: 智能电网 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain grid status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain grid ratio <n> §f- 变压器变比"), false);
                    p.sendMessage(Text.literal("§7/starcoremain grid channels <n> §f- 分配器通道"), false);
                    p.sendMessage(Text.literal("§7/starcoremain grid limit <n> §f- 断路器阈值"), false);
                    p.sendMessage(Text.literal("§7/starcoremain grid reset §f- 复位断路器/电表"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在电网设备上方执行 /grid status";
                    if (be instanceof GasTurbineGen2BlockEntity x) m = "§b[燃气轮机] §f" + (x.isBurning()?"§a燃烧":"§c停机") + " | 燃料 " + x.getFuel() + " | 输出 " + x.getOutput();
                    else if (be instanceof SolarArrayGen2BlockEntity x) m = "§b[太阳能阵列] §f" + (x.isSkyVisible()?"§a日照":"§c夜间") + " | 输出 " + x.getOutput() + " | 峰值 " + x.getPeak();
                    else if (be instanceof GridTransformerBlockEntity x) m = "§b[变压器] §f" + x.getInput() + "→" + x.getOutput() + " | 变比 1:" + x.getRatio() + " | 损耗 " + x.getLosses();
                    else if (be instanceof GridDistributorBlockEntity x) m = "§b[电网分配] §f输入 " + x.getInput() + " | " + x.getChannels() + " 通道 × " + x.getPerChannel() + " | 已分配 " + x.getDistributed();
                    else if (be instanceof GridMeterBlockEntity x) m = "§b[智能电表] §f当前 " + x.getCurrent() + " | 累计 " + x.getTotal() + " | 峰值 " + x.getPeak();
                    else if (be instanceof GridBreakerBlockEntity x) m = "§b[断路器] §f" + (x.isTripped()?"§c跳闸":"§a正常") + " | " + x.getCurrent() + "/" + x.getLimit() + " | 跳闸 " + x.getTrips() + " 次";
                    else if (be instanceof GridBatteryBankBlockEntity x) m = "§b[电池组] §f" + x.getCharge() + "/" + x.getCapacity() + " | 速率 " + x.getRate() + " | 循环 " + x.getCycles();
                    else if (be instanceof GridControllerBlockEntity x) m = "§b[电网控制] §f" + (x.isBalanced()?"§a平衡":"§c离线") + " | 发电 " + x.getGeneration() + " | 运行 " + x.getTicks() + "t";
                    else if (be instanceof EnergyStorageCoreBlockEntity x) m = "§b[能源核心] §f" + x.getEnergy() + "/" + x.getCapacity() + " | 输入 " + x.getInput() + " 输出 " + x.getOutput();
                    else if (be instanceof GridMonitorBlockEntity x) m = "§b[电网监视] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 刷新 " + x.getRefreshes();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("ratio").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof GridTransformerBlockEntity x) { x.setRatio(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a变比 1:" + x.getRatio()), false); }
                    return 1;
                })))
                .then(literal("channels").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof GridDistributorBlockEntity x) { x.setChannels(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a通道 " + x.getChannels()), false); }
                    return 1;
                })))
                .then(literal("limit").then(argument("n", IntegerArgumentType.integer(16,1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof GridBreakerBlockEntity x) { x.setLimit(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a阈值 " + x.getLimit()), false); }
                    return 1;
                })))
                .then(literal("reset").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof GridBreakerBlockEntity x) { x.setTripped(false); p.sendMessage(Text.literal("§a断路器已复位"), false); }
                    else if (be instanceof GridMeterBlockEntity x) { x.setTotal(0); x.setPeak(0); p.sendMessage(Text.literal("§a电表已清零"), false); }
                    return 1;
                }))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof GridControllerBlockEntity x) {
                player.sendMessage(Text.literal("§b[电网控制] §f" + (x.isBalanced()?"§a平衡":"§c离线") + " | 发电 " + x.getGeneration()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof GridBreakerBlockEntity x) {
                player.sendMessage(Text.literal("§b[断路器] §f" + (x.isTripped()?"§c跳闸":"§a正常") + " | " + x.getCurrent() + "/" + x.getLimit()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha2aEvents() {}
}
