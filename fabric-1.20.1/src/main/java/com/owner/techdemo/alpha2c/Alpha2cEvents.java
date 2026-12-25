package com.owner.techdemo.alpha2c;

import com.owner.techdemo.alpha2c.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha2 build103a 量子存储命令与交互 */
public final class Alpha2cEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("quantum")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Alpha2 build103a: 量子存储与物质压缩 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain quantum status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain quantum factor <n> §f- 物质压缩倍率"), false);
                    p.sendMessage(Text.literal("§7/starcoremain quantum ratio <n> §f- 虚空压缩比"), false);
                    p.sendMessage(Text.literal("§7/starcoremain quantum phase <n> §f- 相位调节"), false);
                    p.sendMessage(Text.literal("§7/starcoremain quantum tier <n> §f- 量子驱动器等级"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在量子设备上方执行 /quantum status";
                    if (be instanceof QuantumStorageCoreBlockEntity x) m = "§b[量子存储核心] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 占用 " + x.getUsed() + "/" + x.getCapacity() + " | 单元 " + x.getCells();
                    else if (be instanceof QuantumDriveBlockEntity x) m = "§b[量子驱动] §f等级 " + x.getTier() + " | 存储 " + x.getStored() + " | 周期 " + x.getCycles();
                    else if (be instanceof QuantumEntanglerBlockEntity x) m = "§b[量子纠缠] §f链路 " + x.getLink() + " | 配对 " + x.getPairs() + " | 同步 " + x.getSyncs() + " | " + (x.isStable()?"§a稳定":"§c不稳");
                    else if (be instanceof MatterCompressorBlockEntity x) m = "§b[物质压缩] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 倍率 " + x.getFactor() + "x | 处理 " + x.getProcessed();
                    else if (be instanceof VoidCompressorBlockEntity x) m = "§b[虚空压缩] §f" + (x.isActive()?"§a活动":"§c停止") + " | 比例 " + x.getRatio() + ":1 | 已压 " + x.getCompressed();
                    else if (be instanceof DimensionalSiloBlockEntity x) m = "§b[维度仓] §f" + (x.isSealed()?"§a密封":"§c开放") + " | 存储 " + x.getStored() + "/" + x.getCapacity() + " | 维度 " + x.getDimensions();
                    else if (be instanceof SingularityCoreBlockEntity x) m = "§b[奇点核心] §f" + (x.isContained()?"§a约束":"§c危险") + " | 质量 " + x.getMass() + " | 输出 " + x.getOutput() + " | 事件 " + x.getEvents();
                    else if (be instanceof SpatialAnchorBlockEntity x) m = "§b[空间锚] §f" + (x.isAnchored()?"§a锚定":"§c游离") + " | 坐标 " + x.getX() + "," + x.getY() + "," + x.getZ();
                    else if (be instanceof PhaseRegulatorBlockEntity x) m = "§b[相位调节] §f" + (x.isLocked()?"§a锁定":"§c解锁") + " | 相位 " + x.getPhase() + " | 稳定 " + x.getStability() + "%";
                    else if (be instanceof QuantumTerminalBlockEntity x) m = "§b[量子终端] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 刷新 " + x.getRefreshes();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("factor").then(argument("n", IntegerArgumentType.integer(2,64)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof MatterCompressorBlockEntity x) { x.setFactor(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a倍率 " + x.getFactor() + "x"), false); }
                    return 1;
                })))
                .then(literal("ratio").then(argument("n", IntegerArgumentType.integer(2,128)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof VoidCompressorBlockEntity x) { x.setRatio(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a压缩比 " + x.getRatio() + ":1"), false); }
                    return 1;
                })))
                .then(literal("phase").then(argument("n", IntegerArgumentType.integer(0,15)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof PhaseRegulatorBlockEntity x) { x.setPhase(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a相位 " + x.getPhase()), false); }
                    return 1;
                })))
                .then(literal("tier").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof QuantumDriveBlockEntity x) { x.setTier(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a等级 " + x.getTier()), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof QuantumStorageCoreBlockEntity x) {
                player.sendMessage(Text.literal("§b[量子存储核心] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 占用 " + x.getUsed() + "/" + x.getCapacity()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof SingularityCoreBlockEntity x) {
                player.sendMessage(Text.literal("§b[奇点核心] §f" + (x.isContained()?"§a约束":"§c危险") + " | 质量 " + x.getMass()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha2cEvents() {}
}
