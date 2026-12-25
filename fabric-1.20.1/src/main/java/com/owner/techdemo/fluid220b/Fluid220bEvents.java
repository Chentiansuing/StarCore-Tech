package com.owner.techdemo.fluid220b;

import com.owner.techdemo.fluid220b.entity.BoilerBlockEntity;
import com.owner.techdemo.fluid220b.entity.CondenserBlockEntity;
import com.owner.techdemo.fluid220b.entity.ConverterBlockEntity;
import com.owner.techdemo.fluid220b.entity.CoolerBlockEntity;
import com.owner.techdemo.fluid220b.entity.DispenserBlockEntity;
import com.owner.techdemo.fluid220b.entity.FilterBlockEntity;
import com.owner.techdemo.fluid220b.entity.FluidMachineBlockEntity;
import com.owner.techdemo.fluid220b.entity.GaugeBlockEntity;
import com.owner.techdemo.fluid220b.entity.MixerBlockEntity;
import com.owner.techdemo.fluid220b.entity.PumpBlockEntity;
import com.owner.techdemo.fluid220b.entity.TankBlockEntity;
import com.owner.techdemo.fluid220b.entity.TurbineBlockEntity;
import com.owner.techdemo.fluid220b.entity.ValveBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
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
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 build 220b — 流体设备交互（右键读数/装桶/开关）与 /fluid 命令。 */
public final class Fluid220bEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (!Fluid220bBlocks.isFluid(state.getBlock())) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(pos);
            ItemStack held = player.getStackInHand(hand);

            if (be instanceof TankBlockEntity tank) {
                String bucketFluid = Fluid220b.fromBucket(held.getItem());
                if (!bucketFluid.isEmpty() && tank.fillSide(world, pos, null, bucketFluid, 1000) == 1000) {
                    held.setCount(0);
                    give(player, new ItemStack(Items.BUCKET));
                    msg(player, "§a储液罐灌入 §f" + Fluid220b.display(bucketFluid) + " 1000 mB");
                } else if (held.isOf(Items.BUCKET) && !tank.getFluidId().isEmpty()) {
                    String id = tank.getFluidId();
                    if (Fluid220b.bucket(id) == Items.BUCKET) {
                        msg(player, "§c工艺流体无法装桶，请接灌装机与储液罐管道");
                    } else if (tank.drainSide(world, pos, null, id, 1000) == 1000) {
                        held.setCount(0);
                        give(player, new ItemStack(Fluid220b.bucket(id)));
                        msg(player, "§a取出 §f" + Fluid220b.display(id) + " 1000 mB");
                    }
                } else {
                    msg(player, "§b=== 储液罐 ===");
                    msg(player, "§7流体 §f" + Fluid220b.display(tank.getFluidId()) + " §7· 存量 §f" + tank.getAmountMb() + " / 16000 mB");
                    msg(player, "§7压力 §f" + fmt(FluidGrid.at(world, pos).peakPressure) + " kPa §8(水/岩浆/牛奶桶右键灌入，空桶取出)");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof DispenserBlockEntity disp) {
                if (held.isOf(Items.BUCKET)) {
                    FluidGrid.Grid g = FluidGrid.at(world, pos);
                    if (g.fluid.isEmpty() || g.peakPressure < 60.0 || Fluid220b.bucket(g.fluid) == Items.BUCKET) {
                        msg(player, "§c无可用原版流体（需水/岩浆/牛奶，压力 ≥60 kPa）");
                    } else if (g.consume(world, g.fluid, 1000) == 1000) {
                        held.setCount(0);
                        give(player, new ItemStack(Fluid220b.bucket(g.fluid)));
                        msg(player, "§a灌装 §f" + Fluid220b.display(g.fluid) + " ×1000 mB");
                    }
                } else {
                    reportMachine(player, world, pos, disp, "灌装机");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof ValveBlockEntity valve) {
                valve.toggle(world, pos);
                msg(player, valve.isOpen() ? "§a阀门：开启" : "§c阀门：关闭（回路已切断）");
                return ActionResult.SUCCESS;
            }
            if (be instanceof FilterBlockEntity filter) {
                filter.cycle();
                msg(player, "§e过滤器允许流体：§f" + Fluid220b.display(filter.getAllowed()));
                return ActionResult.SUCCESS;
            }
            if (be instanceof FluidMachineBlockEntity machine) {
                if (player.isSneaking()) {
                    machine.toggle();
                    msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭");
                } else {
                    String name = "流体设备";
                    if (be instanceof PumpBlockEntity) name = "电动泵";
                    else if (be instanceof GaugeBlockEntity) name = "压力表";
                    else if (be instanceof BoilerBlockEntity) name = "蒸汽锅炉";
                    else if (be instanceof TurbineBlockEntity) name = "蒸汽轮机";
                    else if (be instanceof CondenserBlockEntity) name = "冷凝器";
                    else if (be instanceof MixerBlockEntity) name = "电解混合器";
                    else if (be instanceof CoolerBlockEntity) name = "冷却塔";
                    reportMachine(player, world, pos, machine, name);
                }
                return ActionResult.SUCCESS;
            }
            FluidGrid.Grid g = FluidGrid.at(world, pos);
            reportGrid(player, g, pos);
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("fluid")
                .executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    send(src, "§b=== 流体与蒸汽系统 · build 220b ===");
                    send(src, "§7/starcoremain fluid status §f- 附近流体管网（流体/峰值压力/存量/节点）");
                    send(src, "§7右键设备 §f- 读数/开关/装桶；潜行右键开关机");
                    return 1;
                })
                .then(literal("status").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    BlockPos p = findNearest(src.getWorld(), BlockPos.ofFloored(src.getPosition()));
                    if (p == null) { send(src, "§c附近 8 格内没有流体设备"); return 0; }
                    reportGrid(src, FluidGrid.at(src.getWorld(), p), p);
                    return 1;
                }))
            );
        });
    }

    private static void reportMachine(PlayerEntity player, World world, BlockPos pos, FluidMachineBlockEntity be, String name) {
        FluidGrid.Grid g = FluidGrid.at(world, pos);
        msg(player, "§b=== " + name + " ===");
        msg(player, be.isActive() ? "§a运行中" : (be.isEnabled() ? "§7待机（等待供电/进料）" : "§7已关闭"));
        msg(player, "§7额定 §f" + fmt(be.ratedAmps()) + " A §7· 需 ≥" + (int) be.minVoltage() + " V §7· 累计动作 §f" + be.getWorked());
        if (be instanceof ConverterBlockEntity conv) {
            msg(player, "§7进料 §f" + Fluid220b.display(conv.inputFluid()) + " §7→ 出料 §f" + Fluid220b.display(conv.outputFluid()));
            msg(player, "§7输出缓冲 §f" + conv.getAmountMb() + " mB §8(背面进、正面出)");
        }
        if (be instanceof GaugeBlockEntity gauge) {
            msg(player, "§7红石输出 §f" + gauge.getSignal() + " §7· 压力 §f" + fmt(gauge.getLastPressure()) + " kPa");
        }
        if (be instanceof TurbineBlockEntity) {
            msg(player, "§7发电 §f220 V · 8 A §7· 蒸汽压力 §f" + fmt(be.getLastPressure()) + " kPa §8(背面进蒸汽)");
        }
        msg(player, "§7管网 §f" + Fluid220b.display(g.fluid) + " §7· 峰值压力 §f" + fmt(g.peakPressure) + " kPa §7· 节点 " + g.nodes.size());
    }

    private static void reportGrid(PlayerEntity player, FluidGrid.Grid g, BlockPos pos) {
        msg(player, "§b=== 流体管网 ===");
        msg(player, "§7流体 §f" + Fluid220b.display(g.fluid) + " §7· 节点 §f" + g.nodes.size()
                + " §7· 峰值压力 §f" + fmt(g.pressureAt(pos)) + " / " + fmt(g.peakPressure) + " kPa");
        msg(player, "§7源存量 §f" + g.supplyMb + " mB §7· 本轮消耗 §f" + g.consumedMb + " mB");
        if (g.fluid.isEmpty()) msg(player, "§7管网为空：电动泵贴水源放置并通电，或用桶向储液罐灌入");
    }

    private static void reportGrid(ServerCommandSource src, FluidGrid.Grid g, BlockPos pos) {
        send(src, "§b=== 流体管网 ===");
        send(src, "§7流体 §f" + Fluid220b.display(g.fluid) + " §7· 节点 §f" + g.nodes.size()
                + " §7· 峰值压力 §f" + fmt(g.pressureAt(pos)) + " / " + fmt(g.peakPressure) + " kPa");
        send(src, "§7源存量 §f" + g.supplyMb + " mB §7· 本轮消耗 §f" + g.consumedMb + " mB");
    }

    private static BlockPos findNearest(World world, BlockPos center) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -8; dx <= 8; dx++) for (int dy = -4; dy <= 4; dy++) for (int dz = -8; dz <= 8; dz++) {
            BlockPos p = center.add(dx, dy, dz);
            if (!Fluid220bBlocks.isFluid(world.getBlockState(p).getBlock())) continue;
            double d = p.getSquaredDistance(center);
            if (d < bestD) { bestD = d; best = p; }
        }
        return best;
    }

    private static void give(PlayerEntity player, ItemStack stack) {
        player.getInventory().offerOrDrop(stack);
    }

    private static void msg(PlayerEntity player, String s) { player.sendMessage(Text.literal(s)); }
    private static void send(ServerCommandSource src, String s) { src.sendMessage(Text.literal(s)); }
    private static String fmt(double v) { return String.format("%.1f", v); }

    private Fluid220bEvents() {}
}
