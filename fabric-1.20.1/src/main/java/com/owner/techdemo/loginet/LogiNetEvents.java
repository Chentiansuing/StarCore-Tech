package com.owner.techdemo.loginet;

import com.owner.techdemo.loginet.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Beta 1.1 build83a — 智能物流交互 + /logi 命令 */
public final class LogiNetEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());

            // 请求终端：打开 GUI（找范围内核心）
            if (be instanceof RequestTerminalBlockEntity term) {
                StorageCoreBlockEntity core = RequestTerminalBlockEntity.findCore(world, hit.getBlockPos());
                if (core == null) {
                    player.sendMessage(Text.literal("§c附近没有存储核心（6 格内）"), true);
                    return ActionResult.SUCCESS;
                }
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                        (syncId, inv, p) -> com.owner.techdemo.loginet.gui.TerminalScreenHandler.create(syncId, inv, core),
                        Text.literal("LogiNet 请求终端")));
                return ActionResult.SUCCESS;
            }

            // 存储核心：查看账本摘要
            if (be instanceof StorageCoreBlockEntity core) {
                player.sendMessage(Text.literal("§b[存储核心] §f" + core.getTypes() + " 种物品 | 总量 "
                        + core.getTotalStored() + " | 单元 " + core.getCellCount() + " | 容量 " + core.getCapacity()
                        + " §7— 右击请求终端取物"), false);
                return ActionResult.SUCCESS;
            }

            // 总线：查看/转向
            if (be instanceof ImportBusBlockEntity imp) {
                player.sendMessage(Text.literal("§b[输入总线] §f朝向 " + imp.getFacing().getName()
                        + " | 已存 " + imp.getMoved()), true);
                return ActionResult.SUCCESS;
            }
            if (be instanceof ExportBusBlockEntity exp) {
                player.sendMessage(Text.literal("§b[输出总线] §f朝向 " + exp.getFacing().getName()
                        + " | 已取 " + exp.getMoved() + " §7— 在请求槽放物品指定取出"), true);
                return ActionResult.SUCCESS;
            }
            if (be instanceof AccessTerminalBlockEntity acc) {
                player.sendMessage(Text.literal("§b[访问终端] §f网络物品种类 " + acc.getTypes()), true);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("logi")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Beta 1.1 · 智能物流仓储 ==="), false);
                    p.sendMessage(Text.literal("§7流程 §f输入总线→存储核心(+单元扩容)→输出总线/请求终端取物"), false);
                    p.sendMessage(Text.literal("§7/starcoremain logi status §f- 附近存储核心状态"), false);
                    p.sendMessage(Text.literal("§7右击请求终端 §f- 打开 GUI 取物；Shift+点击背包存入网络"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    StorageCoreBlockEntity core = findNearCore(p);
                    if (core == null) { p.sendMessage(Text.literal("§c附近没有存储核心"), false); return 1; }
                    p.sendMessage(Text.literal("§b=== 物流网络 ==="), false);
                    p.sendMessage(Text.literal("§e种类 §f" + core.getTypes() + "/" + core.getCapacity()
                            + " | 总量 " + core.getTotalStored() + " | 单元 " + core.getCellCount()), false);
                    p.sendMessage(Text.literal("§a累计存入 §f" + core.getInserted() + " | 取出 " + core.getExtracted()), false);
                    return 1;
                }))
            );
        });
    }

    private static StorageCoreBlockEntity findNearCore(PlayerEntity p) {
        net.minecraft.util.math.BlockPos c = p.getBlockPos();
        for (int x=-8;x<=8;x++) for (int y=-4;y<=4;y++) for (int z=-8;z<=8;z++) {
            BlockEntity be = p.getWorld().getBlockEntity(c.add(x,y,z));
            if (be instanceof StorageCoreBlockEntity core) return core;
        }
        return null;
    }

    private LogiNetEvents() {}
}
