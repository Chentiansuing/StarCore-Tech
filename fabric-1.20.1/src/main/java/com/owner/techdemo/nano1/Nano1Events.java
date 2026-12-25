package com.owner.techdemo.nano1;

import com.owner.techdemo.nano1.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.2 Alpha 1 — /nano command set */
public final class Nano1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("nano")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== 1.2 Alpha 1 · 纳米科技与分子制造 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain nano status §f- 设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain nano power <n> §f- 合成器供能"), false);
                    p.sendMessage(Text.literal("§7/starcoremain nano tier <n> §f- 制造机等级"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在纳米设备上方执行 /nano status";
                    if (be instanceof NanoAssemblerBlockEntity x) m = "§b[纳米装配器] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 原子 " + x.getAtoms() + " | 进度 " + x.getProgress() + "%";
                    else if (be instanceof NanoDisassemblerBlockEntity x) m = "§b[纳米分解器] §f" + (x.isActive()?"§a活动":"§c停止") + " | 原子 " + x.getAtoms() + " | 存储 " + x.getStored();
                    else if (be instanceof NanoFabricatorBlockEntity x) m = "§b[纳米制造机] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 制造 " + x.getFabricated() + " | 等级 " + x.getTier() + " | 原子 " + x.getAtoms();
                    else if (be instanceof NanoReplicatorBlockEntity x) m = "§b[分子复制机] §f" + (x.isStable()?"§a稳定":"§c充能") + " | 复制 " + x.getCopies() + " | 保真 " + x.getFidelity() + "%";
                    else if (be instanceof NanoScannerBlockEntity x) m = "§b[纳米扫描仪] §f" + (x.isActive()?"§a活动":"§c停止") + " | 扫描 " + x.getScanned() + " | 结构 " + x.getStructures();
                    else if (be instanceof NanoInjectorBlockEntity x) m = "§b[纳米注入器] §f" + (x.isActive()?"§a活动":"§c停止") + " | 剂量 " + x.getDose() + " | 注入 " + x.getInjected();
                    else if (be instanceof NanoPurifierBlockEntity x) m = "§b[纳米净化器] §f" + (x.isClean()?"§a纯净":"§c处理中") + " | 纯度 " + x.getPurity() + "% | 处理 " + x.getProcessed();
                    else if (be instanceof NanoSynthesizerBlockEntity x) m = "§b[纳米合成器] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 合成 " + x.getSynthesized() + " | 能量 " + x.getEnergy();
                    else if (be instanceof NanoStorageBlockEntity x) m = "§b[纳米存储阵列] §f" + (x.isSealed()?"§a密封":"§c开放") + " | 存储 " + x.getStored() + "/" + x.getCapacity() + " | 占用 " + x.getUsed() + "%";
                    else if (be instanceof NanoControllerBlockEntity x) m = "§b[纳米主机] §f" + (x.isOptimal()?"§a最优":"§c欠载") + " | 节点 " + x.getNodes() + " | 产能 " + x.getOutput() + " | 周期 " + x.getCycles();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NanoSynthesizerBlockEntity x) { x.setEnergy(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a能量 " + x.getEnergy()), false); }
                    return 1;
                })))
                .then(literal("tier").then(argument("n", IntegerArgumentType.integer(1,16)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NanoFabricatorBlockEntity x) { x.setTier(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a等级 " + x.getTier()), false); }
                    return 1;
                })))
            );
        });
    }
    private Nano1Events() {}
}
