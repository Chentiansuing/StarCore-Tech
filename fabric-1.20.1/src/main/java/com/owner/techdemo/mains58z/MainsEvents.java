package com.owner.techdemo.mains58z;

import com.owner.techdemo.mains58z.entity.BatteryBlockEntity;
import com.owner.techdemo.mains58z.entity.BreakerBlockEntity;
import com.owner.techdemo.mains58z.entity.DistBoxBlockEntity;
import com.owner.techdemo.mains58z.entity.GeneratorBlockEntity;
import com.owner.techdemo.mains58z.entity.HeaterBlockEntity;
import com.owner.techdemo.mains58z.entity.InverterBlockEntity;
import com.owner.techdemo.mains58z.entity.LampBlockEntity;
import com.owner.techdemo.mains58z.entity.MeterBlockEntity;
import com.owner.techdemo.mains58z.entity.PlugBlockEntity;
import com.owner.techdemo.mains58z.entity.SocketBlockEntity;
import com.owner.techdemo.mains58z.entity.StabilizerBlockEntity;
import com.owner.techdemo.mains58z.entity.TransformerBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

import static net.minecraft.server.command.CommandManager.literal;

/**
 * 1.3 build58z — 市电系统交互（右键操作/读数）与 /mains 命令集。
 */
public final class MainsEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (!MainsBlocks.isMains(state.getBlock())) return ActionResult.PASS;
            // 113a 起的市电二期设备由 Mains113aEvents 处理，这里放行
            if (com.owner.techdemo.mains113a.Mains113aBlocks.isMains(state.getBlock())) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(pos);
            ItemStack stack = player.getStackInHand(hand);

            if (be instanceof GeneratorBlockEntity gen) {
                if (isFuel(stack) && gen.getFuelTicks() < 190000) {
                    int add = fuelValue(stack);
                    gen.addFuel(add);
                    if (!player.isCreative()) stack.decrement(1);
                    msg(player, "§a已添加燃料 +" + add + " tick §7(剩余 " + gen.getFuelTicks() + " tick)");
                } else {
                    msg(player, "§b=== 交流发电机 ===");
                    msg(player, gen.isRunning() ? "§a运行中 §7· 剩余燃料 " + gen.getFuelTicks() + " tick" : "§c停机 §7· 手持煤炭/木炭/煤炭块右键加燃料");
                    msg(player, "§7输出 §f" + fmt(gen.getLastVoltage()) + " V §7· 负载电流 §f" + fmt(gen.getLastCurrent()) + " A §7· 额定 16 A");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof SocketBlockEntity sock) {
                sock.toggle();
                msg(player, sock.isSwitchedOn() ? "§a插座开关：ON §7(通电时输出 1-15 红石信号)" : "§c插座开关：OFF");
                return ActionResult.SUCCESS;
            }
            if (be instanceof PlugBlockEntity plug) {
                msg(player, plug.isPlugged() ? "§a插头：已插上 §7(取电 2A，输出红石 15)" : "§7插头：未通电 §7(需紧贴通电的插座)");
                return ActionResult.SUCCESS;
            }
            if (be instanceof MeterBlockEntity meter) {
                if (player.isSneaking()) {
                    meter.reset();
                    msg(player, "§e电表已清零");
                } else {
                    msg(player, "§b=== 电表 ===");
                    msg(player, "§7实时 §f" + fmt(meter.getLastVoltage()) + " V §7· §f" + fmt2(meter.getLastCurrent()) + " A §7· §f" + fmt(meter.getLastPower()) + " W");
                    msg(player, "§7累计电量 §e" + fmt3(meter.getEnergyWh() / 1000.0) + " kWh §7· 运行 " + (meter.getRuntime() / 20) + " s §8(潜行右键清零)");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof BreakerBlockEntity br) {
                boolean wasTripped = br.isTripped();
                br.toggle();
                if (wasTripped) msg(player, "§a断路器已复位并闭合");
                else msg(player, br.isConducting() ? "§a断路器：闭合" : "§e断路器：断开（回路已切断）");
                return ActionResult.SUCCESS;
            }
            if (be instanceof DistBoxBlockEntity box) {
                if (player.isSneaking()) {
                    box.reset();
                    msg(player, "§e配电箱统计已清零");
                } else {
                    msg(player, "§b=== 配电箱 ===");
                    msg(player, "§7回路插座 §f" + box.getCircuits() + " §7· 峰值电流 §f" + fmt(box.getPeakA()) + " A §7· 负载率 §f" + Math.round(box.getLastLoadRatio() * 100) + "%");
                    msg(player, "§7累计输出电量 §e" + fmt3(box.getDeliveredWh() / 1000.0) + " kWh §8(潜行右键清零)");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof TransformerBlockEntity tr) {
                msg(player, "§b=== 变压器 §7(降压 ×0.5)");
                msg(player, "§7输入 §f" + fmt(tr.getLastInV()) + " V §7→ 输出 §f" + fmt(tr.getLastOutV()) + " V");
                return ActionResult.SUCCESS;
            }
            if (be instanceof StabilizerBlockEntity st) {
                msg(player, "§b=== 稳压器 ===");
                msg(player, "§7输入 §f" + fmt(st.getLastInV()) + " V §7→ 输出 §f" + fmt(st.getLastOutV()) + " V §7· 稳压动作 §f" + st.getBoostCount());
                return ActionResult.SUCCESS;
            }
            if (be instanceof InverterBlockEntity inv) {
                msg(player, "§b=== 逆变器 ===");
                msg(player, "§7红石输入 §f" + inv.getRedstoneIn() + " §7→ 交流输出 §f" + fmt(inv.getOutputVoltage()) + " V §7· 额定 5 A");
                return ActionResult.SUCCESS;
            }
            if (be instanceof BatteryBlockEntity bat) {
                msg(player, "§b=== 蓄电池 ===");
                msg(player, "§7电量 §e" + fmt3(bat.getChargeWh() / 1000.0) + " / 1.000 kWh §7(" + Math.round(bat.getChargeWh() / BatteryBlockEntity.CAPACITY_WH * 100.0) + "%)");
                msg(player, "§7状态 §f" + bat.modeText() + " §8(有主电源时 5A 充电；无主电源时 8A 放电)");
                return ActionResult.SUCCESS;
            }
            if (be instanceof LampBlockEntity lamp) {
                lamp.toggle();
                msg(player, lamp.isEnabled() ? "§a电灯：开 §7(通电 ≥100V 时点亮)" : "§7电灯：关");
                return ActionResult.SUCCESS;
            }
            if (be instanceof HeaterBlockEntity heater) {
                heater.toggle();
                msg(player, heater.isEnabled() ? "§a电暖器：开 §7(8A 负载，≥180V 时发热融冰化雪)" : "§7电暖器：关");
                return ActionResult.SUCCESS;
            }
            // 电线等无实体导体：直接读所在回路
            MainsGrid.Grid g = MainsGrid.at(world, pos);
            reportGrid(player, g, pos);
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("mains")
                .executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    send(src, "§b=== 市电系统 · build 58z ===");
                    send(src, "§7/starcoremain mains status §f- 附近回路状态（电压/电流/功率/电源/负载）");
                    send(src, "§7/starcoremain mains nodes  §f- 回路方块统计");
                    send(src, "§7/starcoremain mains reset  §f- 复位附近跳闸的断路器");
                    send(src, "§7右键各设备 §f- 查看读数/开关（潜行右键电表·配电箱清零）");
                    return 1;
                })
                .then(literal("status").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    BlockPos p = findNearestMains(src);
                    if (p == null) { send(src, "§c附近 8 格内没有市电设备"); return 0; }
                    MainsGrid.Grid g = MainsGrid.at(worldOf(src), p);
                    send(src, "§b=== 回路状态 ===");
                    send(src, "§7母线电压 §f" + fmt(g.busVoltage) + " V §7· 电流 §f" + fmt(g.current) + " A §7· 功率 §f" + fmt(g.powerW) + " W");
                    send(src, "§7供电能力 §f" + fmt(g.supplyA) + " A §7· 负载需求 §f" + fmt(g.demandA) + " A §7· 电源 " + g.sourceCount + " · 负载 " + g.loadCount);
                    if (g.shorted) send(src, "§c⚡ 过流跳闸！断路器 " + (g.trippedBreaker == null ? "?" : g.trippedBreaker.toShortString()) + " 已断开，右键复位");
                    else if (g.demandA > g.supplyA + 0.01 && g.supplyA > 0) send(src, "§e⚠ 供电不足，电压跌落至 " + Math.round(g.busVoltage / MainsGrid.NOMINAL_V * 100.0) + "%");
                    return 1;
                }))
                .then(literal("nodes").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    BlockPos p = findNearestMains(src);
                    if (p == null) { send(src, "§c附近 8 格内没有市电设备"); return 0; }
                    MainsGrid.Grid g = MainsGrid.at(worldOf(src), p);
                    Map<Block, Integer> counts = new HashMap<>();
                    for (BlockPos n : g.nodes) {
                        Block b = worldOf(src).getBlockState(n).getBlock();
                        counts.merge(b, 1, Integer::sum);
                    }
                    StringBuilder sb = new StringBuilder("§b回路方块 " + g.nodes.size() + " 个: ");
                    for (Map.Entry<Block, Integer> e : counts.entrySet()) {
                        sb.append("§7").append(e.getKey().getName().getString()).append("×").append(e.getValue()).append(" ");
                    }
                    send(src, sb.toString());
                    return 1;
                }))
                .then(literal("reset").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    BlockPos p = findNearestMains(src);
                    if (p == null) { send(src, "§c附近 8 格内没有市电设备"); return 0; }
                    MainsGrid.Grid g = MainsGrid.at(worldOf(src), p);
                    int n = 0;
                    for (BlockPos bp : g.breakers) {
                        if (worldOf(src).getBlockEntity(bp) instanceof BreakerBlockEntity br && br.isTripped()) {
                            br.reset();
                            n++;
                        }
                    }
                    send(src, n > 0 ? "§a已复位 " + n + " 个跳闸断路器" : "§7回路中没有跳闸的断路器");
                    return 1;
                }))
            );
        });
    }

    private static boolean isFuel(ItemStack s) {
        return s.isOf(Items.COAL) || s.isOf(Items.CHARCOAL) || s.isOf(Items.COAL_BLOCK);
    }

    private static int fuelValue(ItemStack s) {
        return s.isOf(Items.COAL_BLOCK) ? 16000 : 1600;
    }

    private static void reportGrid(PlayerEntity player, MainsGrid.Grid g, BlockPos pos) {
        msg(player, "§b=== 回路诊断 ===");
        msg(player, "§7节点 §f" + g.nodes.size() + " §7· 电压 §f" + fmt(g.voltageAt(pos)) + " V §7· 电流 §f" + fmt(g.current) + " A §7· 功率 §f" + fmt(g.powerW) + " W");
        msg(player, "§7电源 §f" + g.sourceCount + " §7· 负载 §f" + g.loadCount + " §7· 供电 §f" + fmt(g.supplyA) + " A §7/ 需求 §f" + fmt(g.demandA) + " A");
        if (g.shorted) msg(player, "§c⚡ 断路器已过流跳闸");
        else if (g.sourceCount == 0) msg(player, "§7无电源（请放置交流发电机并加燃料，或用逆变器接红石）");
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        ServerWorld w = src.getWorld();
        return w != null ? w : src.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
    }

    private static BlockPos findNearestMains(ServerCommandSource src) {
        ServerWorld world = worldOf(src);
        BlockPos c = BlockPos.ofFloored(src.getPosition());
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; dx++) for (int dy = -4; dy <= 4; dy++) for (int dz = -8; dz <= 8; dz++) {
            BlockPos p = c.add(dx, dy, dz);
            if (!MainsBlocks.isMains(world.getBlockState(p).getBlock())) continue;
            double d = p.getSquaredDistance(c);
            if (d < bestD) { bestD = d; best = p; }
        }
        return best;
    }

    private static void msg(PlayerEntity player, String s) { player.sendMessage(Text.literal(s)); }

    private static void send(ServerCommandSource src, String s) { src.sendMessage(Text.literal(s)); }

    private static String fmt(double v) { return String.format("%.1f", v); }
    private static String fmt2(double v) { return String.format("%.2f", v); }
    private static String fmt3(double v) { return String.format("%.3f", v); }

    private MainsEvents() {}
}
