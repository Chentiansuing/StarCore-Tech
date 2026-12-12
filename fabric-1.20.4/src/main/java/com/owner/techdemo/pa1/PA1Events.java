package com.owner.techdemo.pa1;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import com.owner.techdemo.pa1.entity.ItemViewerBlockEntity;

/** Pre-Alpha 1 事件：物品右击功能 + 模组更新通知 */
public final class PA1Events {

    public static void register() {
        // 1) 物品更新通知：玩家进服时广播一条通知
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            handler.player.sendMessage(Text.literal("§b[StarCore Tech] §fPre-Alpha 1 已加载 — 19 个新方块/物品 + 更新通知系统在线！"), false);
            handler.player.sendMessage(Text.literal("§7提示：试试便携传送器、爆炸发生器、物品查看器等新内容。"), false);
        });

        // 2) 物品右击功能
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isEmpty() || world.isClient) {
                return TypedActionResult.pass(stack);
            }

            // 自行车：右击获得 30 秒速度 III（模拟骑行加速）
            if (stack.isOf(PA1Items.BICYCLE)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 2));
                player.sendMessage(Text.literal("§a[自行车] 冲刺加速！"), false);
                return TypedActionResult.success(stack);
            }

            // 便携传送器：右击传送到当前维度的最高安全位置（向上寻找）
            if (stack.isOf(PA1Items.PORTABLE_TELEPORTER)) {
                int targetY = findSurfaceY(world, (int) player.getX(), (int) player.getZ());
                player.teleport(player.getX(), targetY + 1.0, player.getZ());
                player.sendMessage(Text.literal("§d[便携传送器] 已传送至地表 (Y=" + targetY + ")"), false);
                return TypedActionResult.success(stack);
            }

            // 齿轮：右击给自身回复饥饿（模拟"机械动力补给"）
            if (stack.isOf(PA1Items.GEAR_ITEM)) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 200, 1));
                player.sendMessage(Text.literal("§e[齿轮] 机械增益：急迫 II"), false);
                return TypedActionResult.success(stack);
            }

            // 锁：右击发出锁定提示（真正锁定需配合容器 NBT，此处演示广播）
            if (stack.isOf(PA1Items.LOCK_ITEM)) {
                player.sendMessage(Text.literal("§6[锁] 已准备锁定目标容器"), false);
                return TypedActionResult.success(stack);
            }

            return TypedActionResult.pass(stack);
        });

        // 3) 方块右击：物品查看器显示相邻容器存量
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof ItemViewerBlockEntity viewer && !world.isClient) {
                net.minecraft.util.math.BlockPos base = hit.getBlockPos();
                StringBuilder sb = new StringBuilder("§b[物品查看器] §f相邻容器: ");
                int found = 0;
                for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
                    BlockEntity near = world.getBlockEntity(base.add(d.getVector()));
                    if (near instanceof Inventory inv) {
                        int count = 0;
                        for (int i = 0; i < inv.size(); i++) {
                            ItemStack s = inv.getStack(i);
                            if (!s.isEmpty()) count += s.getCount();
                        }
                        sb.append("§7[").append(d.getName()).append(":").append(count).append("] ");
                        found++;
                    }
                }
                String result = found > 0 ? sb.toString() : "§b[物品查看器] §f周围无容器";
                viewer.setLastScan(result.replaceAll("§.", ""));
                player.sendMessage(Text.literal(result), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    /** 从高空向下找第一个非空气方块表面 */
    private static int findSurfaceY(World world, int x, int z) {
        net.minecraft.util.math.BlockPos.Mutable pos = new net.minecraft.util.math.BlockPos.Mutable();
        for (int y = world.getTopY() - 1; y > world.getBottomY(); y--) {
            pos.set(x, y, z);
            if (!world.getBlockState(pos).isAir()) return y;
        }
        return 64;
    }

    private PA1Events() {}
}
