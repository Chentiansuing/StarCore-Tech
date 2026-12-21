package com.owner.techdemo.mains113a;

import com.owner.techdemo.mains113a.entity.ContactorBlockEntity;
import com.owner.techdemo.mains113a.entity.FuseBoxBlockEntity;
import com.owner.techdemo.mains113a.entity.Mains113aBlockEntity;
import com.owner.techdemo.mains113a.entity.VariacBlockEntity;
import com.owner.techdemo.mains58z.MainsGrid;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class Mains113aEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            Block b = state.getBlock();
            if (!Mains113aBlocks.isMains(b)) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(pos);
            ItemStack stack = player.getStackInHand(hand);

            if (be instanceof ContactorBlockEntity c) {
                if (player.isSneaking()) {
                    c.cycleMode();
                    msg(player, "§e接触器模式：" + c.modeText());
                } else {
                    msg(player, "§b=== 交流接触器 ===");
                    msg(player, c.isClosed() ? "§a闭合（回路导通）" : "§c断开（回路已切断）");
                    msg(player, "§7红石输入 §f" + c.getLastSignal() + " §7· 模式 §f" + c.modeText() + " §7· 动作 " + c.getSwitchCount() + " 次");
                    msg(player, "§8潜行右键切换：自动(红石) / 强制闭合 / 强制断开");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof FuseBoxBlockEntity fb) {
                if (fb.isBlown() && stack.isOf(Mains113aItems.FUSE_LINK)) {
                    fb.replaceFuse(world, pos);
                    if (!player.isCreative()) stack.decrement(1);
                    msg(player, "§a已更换保险丝，熔断器盒恢复导通");
                } else {
                    msg(player, "§b=== 熔断器盒 ===");
                    msg(player, fb.isBlown() ? "§c已熔断 §7· 手持保险丝右键更换" : "§a导通 §7· 额定 25 A（过流自动熔断）");
                    msg(player, "§7累计熔断 §f" + fb.getBlownCount() + " 次");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof VariacBlockEntity vr) {
                int tap = vr.cycleTap();
                msg(player, "§b=== 自耦调压器 ===");
                msg(player, "§7抽头 §f" + Math.round(vr.getRatio() * 100) + "% §7(第 " + (tap + 1) + "/" + VariacBlockEntity.TAPS + " 档) · 下游电压 ×" + String.format("%.1f", vr.getRatio()));
                return ActionResult.SUCCESS;
            }
            if (be instanceof Mains113aBlockEntity dev) {
                if (player.isSneaking()) {
                    dev.toggle();
                    msg(player, dev.isEnabled() ? "§a设备已启用" : "§7设备已关闭（卸载 " + String.format("%.1f", dev.ratedAmps()) + " A）");
                } else {
                    msg(player, "§b=== " + b.getName().getString() + " ===");
                    msg(player, dev.isActive() ? "§a运行中" : (dev.isEnabled() ? "§c电压不足（需 ≥" + (int) dev.minVoltage() + " V）" : "§7已关闭"));
                    msg(player, "§7额定 §f" + String.format("%.1f", dev.ratedAmps()) + " A §7· 需 ≥" + (int) dev.minVoltage() + " V §7· 实测 §f" + fmt(dev.getLastVoltage()) + " V");
                    msg(player, "§7累计动作 §f" + dev.getWorked() + " 次 §8(潜行右键 开/关)");
                }
                return ActionResult.SUCCESS;
            }
            MainsGrid.Grid g = MainsGrid.at(world, pos);
            msg(player, "§b=== " + b.getName().getString() + " ===");
            msg(player, "§7电压 §f" + fmt(g.voltageAt(pos)) + " V §7· 电流 §f" + fmt(g.current) + " A §7· 功率 §f" + fmt(g.powerW) + " W");
            msg(player, "§7供电 §f" + fmt(g.supplyA) + " A §7/ 需求 §f" + fmt(g.demandA) + " A §7· 电源 " + g.sourceCount + " · 负载 " + g.loadCount);
            return ActionResult.SUCCESS;
        });
    }

    private static void msg(PlayerEntity player, String s) {
        player.sendMessage(Text.literal(s));
    }

    private static String fmt(double v) {
        return String.format("%.1f", v);
    }

    private Mains113aEvents() {}
}
