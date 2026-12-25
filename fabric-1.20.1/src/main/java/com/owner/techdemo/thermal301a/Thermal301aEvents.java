package com.owner.techdemo.thermal301a;

import com.owner.techdemo.thermal301a.entity.ArcFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatExchangerBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatReservoirBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatSourceBlockEntity;
import com.owner.techdemo.thermal301a.entity.HeatValveBlockEntity;
import com.owner.techdemo.thermal301a.entity.InductionFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.PyrometerBlockEntity;
import com.owner.techdemo.thermal301a.entity.ProcessMachineBlockEntity;
import com.owner.techdemo.thermal301a.entity.QuenchFurnaceBlockEntity;
import com.owner.techdemo.thermal301a.entity.RefineryBlockEntity;
import com.owner.techdemo.thermal301a.entity.ChemicalReactorBlockEntity;
import com.owner.techdemo.thermal301a.entity.DistillationTowerBlockEntity;
import com.owner.techdemo.thermal301a.entity.ThermalMachineBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 build 301a — 热工设备右键交互（投料/取料/岩浆蓄热/开关）与 /thermal 命令。 */
public final class Thermal301aEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (!Thermal301aBlocks.isThermal(state.getBlock())) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(pos);
            ItemStack held = player.getStackInHand(hand);

            if (be instanceof HeatValveBlockEntity valve) {
                valve.toggle(world, pos);
                msg(player, valve.isOpen() ? "§a热闸阀：开启" : "§c热闸阀：关闭（热网已切断）");
                return ActionResult.SUCCESS;
            }
            if (be instanceof HeatReservoirBlockEntity res) {
                if (held.isOf(Items.LAVA_BUCKET)) {
                    double put = res.injectHeat(world, pos, Thermal301a.LAVA_BUCKET_KJ);
                    if (put > 1.0) {
                        held.setCount(0);
                        player.getInventory().offerOrDrop(new ItemStack(Items.BUCKET));
                        msg(player, "§a岩浆注入蓄热器 §f" + fmt(put) + " kJ §7· 当前 §f" + Thermal301a.temp(res.getTemp()));
                    } else {
                        msg(player, "§c蓄热器已接近上限，无法继续注入");
                    }
                } else {
                    ThermalGrid.Grid g = ThermalGrid.at(world, pos);
                    msg(player, "§b=== 蓄热器 ===");
                    msg(player, "§7自身温度 §f" + Thermal301a.temp(res.getTemp()) + " §7· 蓄热 §f" + fmt(res.storedKj()) + " kJ");
                    msg(player, "§7热网峰值 §f" + Thermal301a.temp(g.peakTemp) + " §7· 蓄热总量 §f" + fmt(g.heatKj) + " kJ");
                    msg(player, "§8岩浆桶右键注入 9000 kJ；请接导热管向热网供热");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof HeatExchangerBlockEntity ex) {
                ThermalGrid.Grid g = ThermalGrid.at(world, pos);
                msg(player, "§b=== 热交换器 ===");
                msg(player, "§7热网温度 §f" + Thermal301a.temp(g.temperatureAt(pos)) + " §7· 自身蓄热 §f" + Thermal301a.temp(ex.getTemp()));
                msg(player, "§7背面进水 §f" + com.owner.techdemo.fluid220b.Fluid220b.display(ex.inputFluid())
                        + " §7→ 正面蒸汽 §f" + com.owner.techdemo.fluid220b.Fluid220b.display(ex.outputFluid())
                        + " §7· 缓冲 §f" + ex.getAmountMb() + " mB");
                msg(player, "§7门槛 §f≥180°C + 150 kJ / 1000 mB 水 §7· 累计 §f" + ex.getWorked());
                return ActionResult.SUCCESS;
            }
            if (be instanceof PyrometerBlockEntity pyro) {
                msg(player, "§b高温计 §7· 热网 §f" + Thermal301a.temp(pyro.getLastGridTemp())
                        + " §7· 红石输出 §f" + pyro.getSignal() + " / 15");
                return ActionResult.SUCCESS;
            }
            if (be instanceof ThermalMachineBlockEntity machine) {
                if (player.isSneaking()) {
                    machine.toggle();
                    msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭");
                    return ActionResult.SUCCESS;
                }
                if (tryInsertOrTake(player, machine, held)) return ActionResult.SUCCESS;
                reportMachine(player, world, pos, machine);
                return ActionResult.SUCCESS;
            }
            ThermalGrid.Grid g = ThermalGrid.at(world, pos);
            reportGrid(player, g, pos);
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("thermal")
                .executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    send(src, "§b=== 热工冶金与化工系统 · build 301a ===");
                    send(src, "§7/starcoremain thermal status §f- 附近热网（峰值温度/总蓄热/节点/注入与消耗）");
                    send(src, "§7右键设备 §f- 投料/取料/读数；潜行右键开关机；岩浆桶点蓄热器注热");
                    send(src, "§7工艺链 §f- 电弧炉/感应炉供热 → 导热管 → 蓄热器 → 淬火炉/精炼炉/反应釜/蒸馏塔");
                    return 1;
                })
                .then(literal("status").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    BlockPos p = findNearest(src.getWorld(), BlockPos.ofFloored(src.getPosition()));
                    if (p == null) { send(src, "§c附近 8 格内没有热工设备"); return 0; }
                    reportGrid(src, ThermalGrid.at(src.getWorld(), p), p);
                    return 1;
                }))
            );
        });
    }

    /** 返回 true 表示完成了投料或取料，不再打印状态。 */
    private static boolean tryInsertOrTake(PlayerEntity player, ThermalMachineBlockEntity be, ItemStack held) {
        int outSlot = be.outputSlot();
        if (held.isEmpty()) {
            if (outSlot >= 0 && outSlot < be.getInventory().size() && !be.getInventory().getStack(outSlot).isEmpty()) {
                ItemStack out = be.getInventory().getStack(outSlot);
                player.getInventory().offerOrDrop(out.copy());
                be.getInventory().setStack(outSlot, ItemStack.EMPTY);
                be.getInventory().markDirty();
                be.markDirty();
                return true;
            }
            return false;
        }
        if (be instanceof ProcessMachineBlockEntity proc) {
            if (held.isOf(proc.input0())) {
                insertOne(be, 0, held);
                return true;
            }
            if (proc.input1() != null && held.isOf(proc.input1())) {
                insertOne(be, 1, held);
                return true;
            }
        } else if (be instanceof HeatSourceBlockEntity src) {
            if (held.isOf(src.inputItem())) {
                insertOne(be, 0, held);
                return true;
            }
        }
        return false;
    }

    private static void insertOne(ThermalMachineBlockEntity be, int slot, ItemStack held) {
        ItemStack cur = be.getInventory().getStack(slot);
        if (!cur.isEmpty() && !cur.isOf(held.getItem())) return;
        held.decrement(1);
        if (cur.isEmpty()) be.getInventory().setStack(slot, new ItemStack(held.getItem(), 1));
        else cur.increment(1);
        be.getInventory().markDirty();
        be.markDirty();
    }

    private static void reportMachine(PlayerEntity player, World world, BlockPos pos, ThermalMachineBlockEntity be) {
        ThermalGrid.Grid g = ThermalGrid.at(world, pos);
        msg(player, "§b=== " + name(be) + " ===");
        msg(player, be.isActive() ? "§a运行中" : (be.isEnabled() ? "§7待机（等待供电/温度/原料）" : "§7已关闭"));
        if (be.ratedAmps() > 0.0) {
            msg(player, "§7额定 §f" + fmt(be.ratedAmps()) + " A §7· 需 ≥" + (int) be.minVoltage() + " V");
        }
        if (be.minTemp() > 0.0) {
            msg(player, "§7温度门槛 §f≥" + (int) be.minTemp() + "°C §7· 每轮耗热 §f" + fmt(be.heatPerCycle()) + " kJ");
        }
        if (be.getSourceTemp() > Thermal301a.AMBIENT + 1.0) {
            msg(player, "§7供热温度 §f" + Thermal301a.temp(be.getSourceTemp()) + " §7· 每 20 tick 向热网注入 §f" + fmt(be.heatOutputKj()) + " kJ");
        }
        if (be instanceof ProcessMachineBlockEntity proc) {
            String req = proc.fluidRequirement();
            String extra = req.isEmpty() ? "" : " §7· 背面流体 §f" + com.owner.techdemo.fluid220b.Fluid220b.display(req)
                    + " " + proc.fluidMb() + " mB";
            msg(player, "§7配方 §f" + Thermal301a.display(proc.input0())
                    + (proc.input1() != null ? " + " + Thermal301a.display(proc.input1()) : "")
                    + " §7→ §f" + Thermal301a.display(proc.outputStack().getItem()) + " ×" + proc.outputStack().getCount() + extra);
        } else if (be instanceof HeatSourceBlockEntity src) {
            msg(player, "§7粗炼 §f" + Thermal301a.display(src.inputItem()) + " §7→ §f" + Thermal301a.display(src.outputItem()));
        }
        msg(player, "§7累计动作 §f" + be.getWorked() + " §7· 热网传导 §f" + Thermal301a.temp(g.temperatureAt(pos)));
        if (be.getInventory().size() > 0) {
            StringBuilder sb = new StringBuilder("§7库存 ");
            for (int i = 0; i < be.getInventory().size(); i++) {
                ItemStack s = be.getInventory().getStack(i);
                sb.append("§f[").append(i).append("]").append(s.isEmpty() ? "空" : Thermal301a.display(s.getItem()) + "×" + s.getCount()).append(" ");
            }
            msg(player, sb.toString());
        }
        msg(player, "§8手持原料右键投料 / 空手右键取成品 / 潜行右键开关");
    }

    private static String name(ThermalMachineBlockEntity be) {
        if (be instanceof ArcFurnaceBlockEntity) return "电弧炉";
        if (be instanceof InductionFurnaceBlockEntity) return "感应炉";
        if (be instanceof QuenchFurnaceBlockEntity) return "淬火炉";
        if (be instanceof RefineryBlockEntity) return "合金精炼炉";
        if (be instanceof ChemicalReactorBlockEntity) return "化工反应釜";
        if (be instanceof DistillationTowerBlockEntity) return "蒸馏塔";
        return "热工设备";
    }

    private static void reportGrid(PlayerEntity player, ThermalGrid.Grid g, BlockPos pos) {
        msg(player, "§b=== 热工管网 ===");
        msg(player, "§7节点 §f" + g.nodes.size() + " §7· 当前温度 §f" + Thermal301a.temp(g.temperatureAt(pos))
                + " §7· 峰值 §f" + Thermal301a.temp(g.peakTemp));
        msg(player, "§7蓄热 §f" + fmt(g.heatKj) + " kJ §7· 本轮注入 §f" + fmt(g.injectedKj)
                + " kJ §7· 消耗 §f" + fmt(g.consumedKj) + " kJ");
    }

    private static void reportGrid(ServerCommandSource src, ThermalGrid.Grid g, BlockPos pos) {
        send(src, "§b=== 热工管网 ===");
        send(src, "§7节点 §f" + g.nodes.size() + " §7· 当前温度 §f" + Thermal301a.temp(g.temperatureAt(pos))
                + " §7· 峰值 §f" + Thermal301a.temp(g.peakTemp));
        send(src, "§7蓄热 §f" + fmt(g.heatKj) + " kJ §7· 本轮注入 §f" + fmt(g.injectedKj)
                + " kJ §7· 消耗 §f" + fmt(g.consumedKj) + " kJ");
    }

    private static BlockPos findNearest(World world, BlockPos center) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; dx++) for (int dy = -4; dy <= 4; dy++) for (int dz = -8; dz <= 8; dz++) {
            BlockPos p = center.add(dx, dy, dz);
            if (!Thermal301aBlocks.isThermal(world.getBlockState(p).getBlock())) continue;
            double d = p.getSquaredDistance(center);
            if (d < bestD) { bestD = d; best = p; }
        }
        return best;
    }

    private static void msg(PlayerEntity player, String s) { player.sendMessage(Text.literal(s)); }
    private static void send(ServerCommandSource src, String s) { src.sendMessage(Text.literal(s)); }
    private static String fmt(double v) { return String.format("%.1f", v); }

    private Thermal301aEvents() {}
}
