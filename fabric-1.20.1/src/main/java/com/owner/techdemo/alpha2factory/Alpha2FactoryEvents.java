package com.owner.techdemo.alpha2factory;

import com.owner.techdemo.alpha2factory.entity.DispatcherBlockEntity;
import com.owner.techdemo.alpha2factory.entity.OrderBlockEntity;
import com.owner.techdemo.alpha2factory.entity.PayrollBlockEntity;
import com.owner.techdemo.alpha2factory.entity.RelayBlockEntity;
import com.owner.techdemo.alpha2factory.entity.SafetyBlockEntity;
import com.owner.techdemo.alpha2factory.entity.StockBlockEntity;
import com.owner.techdemo.alpha2factory.entity.TelemetryBlockEntity;
import com.owner.techdemo.econ177a.EconLedger;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Alpha 2 — 工厂总控右键交互与 /factory 命令。 */
public final class Alpha2FactoryEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (!Alpha2FactoryBlocks.isFactory(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(pos);

            if (be instanceof OrderBlockEntity order) {
                if (player.isSneaking()) { order.toggle(); msg(player, order.isEnabled() ? "§a订单终端已启用" : "§7订单终端已关闭"); return ActionResult.SUCCESS; }
                msg(player, player.getStackInHand(hand).isEmpty()
                        ? order.accept(player, world)
                        : order.deliver(player, world, player.getStackInHand(hand)));
                return ActionResult.SUCCESS;
            }
            if (be instanceof RelayBlockEntity relay) {
                if (player.isSneaking()) { relay.resetTrip(); msg(player, "§a继电器过流保护已复位"); }
                else relay.cycleChannel();
                msg(player, "§b优先继电器 §7· 通道 §f" + relay.getChannel()
                        + " §7· 配额阈值 §f≥" + (relay.getChannel() * 4 + 1)
                        + " §7· 当前配额 §f" + relay.getQuota()
                        + " §7· 状态 §f" + (relay.isTripped() ? "§c过流跳闸" : relay.isClosed() ? "§a闭合" : "§7断开"));
                return ActionResult.SUCCESS;
            }
            if (be instanceof StockBlockEntity stock) {
                if (player.isSneaking()) { stock.toggleAutoSell(); msg(player, stock.isAutoSell() ? "§a自动售货已开启" : "§7自动售货已关闭"); }
                else reportStock(player, world, pos);
                return ActionResult.SUCCESS;
            }
            if (be instanceof PayrollBlockEntity payroll) {
                if (player.isSneaking()) { payroll.toggle(); msg(player, payroll.isEnabled() ? "§a结算台已启用" : "§7结算台已关闭"); }
                else {
                    payroll.setPayee(player.getUuid());
                    msg(player, "§b自动结算台 §7· 收款人已设为 §f" + player.getName().getString()
                            + " §7· 活跃产线 §f" + payroll.getLastActive()
                            + " §7· 累计发放 §f" + payroll.getPaidTotal() + " §7币");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof SafetyBlockEntity safety) {
                if (player.isSneaking()) { safety.toggle(); msg(player, safety.isEnabled() ? "§a安全联锁已启用" : "§7安全联锁已关闭"); }
                else msg(player, "§b安全联锁器 §7· " + (safety.isInterlocked() ? "§c已触发" : "§a正常")
                        + " §7· 触发次数 §f" + safety.getTrips() + " §7· " + safety.getLastReason());
                return ActionResult.SUCCESS;
            }
            if (be instanceof DispatcherBlockEntity || be instanceof TelemetryBlockEntity) {
                if (player.isSneaking() && be instanceof DispatcherBlockEntity disp) {
                    disp.toggle();
                    msg(player, disp.isEnabled() ? "§a调度器已启用" : "§7调度器已关闭");
                    return ActionResult.SUCCESS;
                }
                reportDomain(player, FactoryGrid.at(world, pos));
                return ActionResult.SUCCESS;
            }
            if (be instanceof com.owner.techdemo.alpha2factory.entity.FactoryMachineBlockEntity machine) {
                if (player.isSneaking()) { machine.toggle(); msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭"); }
                else reportDomain(player, FactoryGrid.at(world, pos));
                return ActionResult.SUCCESS;
            }
            reportDomain(player, FactoryGrid.at(world, pos));
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("factory")
                .executes(ctx -> {
                    send(ctx.getSource(), "§b=== Alpha 2 · 四网联调与工厂总控 ===");
                    send(ctx.getSource(), "§7/starcoremain factory status §f- 四网实时状态与产线配额");
                    send(ctx.getSource(), "§7/starcoremain factory stock §f- 工厂库存账本与售货收入");
                    send(ctx.getSource(), "§7/starcoremain factory orders §f- 订单完成情况");
                    send(ctx.getSource(), "§7右键设备 §f- 查看/接单/交付/切换通道；潜行右键开关或复位");
                    return 1;
                })
                .then(literal("status").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    BlockPos p = findNearest(src.getWorld(), BlockPos.ofFloored(src.getPosition()));
                    if (p == null) { send(src, "§c附近 12 格内没有工厂总控设备"); return 0; }
                    reportDomain(src, FactoryGrid.at(src.getWorld(), p));
                    return 1;
                }))
                .then(literal("stock").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    ServerWorld sw = src.getWorld();
                    FactoryStock stock = FactoryStock.get(sw);
                    send(src, "§b=== 工厂库存账本 ===");
                    if (stock.isEmpty()) send(src, "§7库存为空（出货仓从相邻产线吸收产物）");
                    for (java.util.Map.Entry<String, Integer> e : stock.view().entrySet()) {
                        send(src, "§7" + Alpha2Factory.display(e.getKey()) + " §f×" + e.getValue());
                    }
                    send(src, "§7累计入库 §f" + stock.inbound + " §7· 出货 §f" + stock.shipped
                            + " §7· 售货收入 §f" + stock.revenue + " §7币");
                    return 1;
                }))
                .then(literal("orders").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    ServerWorld sw = src.getWorld();
                    FactoryStock stock = FactoryStock.get(sw);
                    EconLedger ledger = EconLedger.get(sw);
                    send(src, "§b=== 工厂订单与国库 ===");
                    send(src, "§7完成订单 §f" + stock.ordersDone + " §7· 逾期 §f" + stock.ordersFailed
                            + " §7· 国库 §f" + ledger.treasury() + " §7币");
                    return 1;
                }))
            );
        });
    }

    private static void reportDomain(PlayerEntity player, FactoryGrid.Domain d) {
        for (String line : FactoryGrid.describe(d).split("\n")) msg(player, line);
    }

    private static void reportDomain(ServerCommandSource src, FactoryGrid.Domain d) {
        for (String line : FactoryGrid.describe(d).split("\n")) send(src, line);
    }

    private static void reportStock(PlayerEntity player, World world, BlockPos pos) {
        if (!(world instanceof ServerWorld sw)) return;
        FactoryStock stock = FactoryStock.get(sw);
        msg(player, "§b=== 出货仓 ===");
        msg(player, "§7自动售货 §f" + (world.getBlockEntity(pos) instanceof StockBlockEntity s && s.isAutoSell() ? "开启" : "关闭")
                + " §7· 累计入库 §f" + stock.inbound + " §7· 售货收入 §f" + stock.revenue + " §7币");
        if (stock.isEmpty()) msg(player, "§8库存为空；把产线输出面朝向出货仓");
        else for (java.util.Map.Entry<String, Integer> e : stock.view().entrySet()) {
            msg(player, "§7" + Alpha2Factory.display(e.getKey()) + " §f×" + e.getValue());
        }
        msg(player, "§8潜行右键切换自动售货");
    }

    private static BlockPos findNearest(World world, BlockPos center) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -12; dx <= 12; dx++) for (int dy = -6; dy <= 6; dy++) for (int dz = -12; dz <= 12; dz++) {
            BlockPos p = center.add(dx, dy, dz);
            if (!Alpha2FactoryBlocks.isFactory(world.getBlockState(p).getBlock())) continue;
            double dist = p.getSquaredDistance(center);
            if (dist < bestD) { bestD = dist; best = p; }
        }
        return best;
    }

    private static void msg(PlayerEntity player, String s) { player.sendMessage(Text.literal(s)); }
    private static void send(ServerCommandSource src, String s) { src.sendMessage(Text.literal(s)); }

    private Alpha2FactoryEvents() {}
}
