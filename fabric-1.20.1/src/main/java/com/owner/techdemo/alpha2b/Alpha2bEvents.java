package com.owner.techdemo.alpha2b;

import com.owner.techdemo.alpha2b.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha2 build51a 计算机命令与交互 */
public final class Alpha2bEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("compute")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Alpha2 build51a: 计算机与数据处理 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain compute status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain compute freq <n> §f- 计算核心主频"), false);
                    p.sendMessage(Text.literal("§7/starcoremain compute cores <n> §f- CPU 核心数"), false);
                    p.sendMessage(Text.literal("§7/starcoremain compute rate <n> §f- 数据处理速率"), false);
                    p.sendMessage(Text.literal("§7/starcoremain compute qubits <n> §f- 量子比特数"), false);
                    p.sendMessage(Text.literal("§7/starcoremain compute wake <0|1> §f- 机器人唤醒/休眠"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在计算设备上方执行 /compute status";
                    if (be instanceof ComputeCoreBlockEntity x) m = "§b[计算核心] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 主频 " + x.getFrequency() + " | 负载 " + x.getLoad() + "% | 周期 " + x.getCycles();
                    else if (be instanceof ComputeCpuBlockEntity x) m = "§b[CPU] §f" + x.getCores() + " 核 | 指令 " + x.getInstructions() + " | 温度 " + x.getTemperature() + "°" + (x.isThrottled()?" §c降频!":"");
                    else if (be instanceof ComputeGpuBlockEntity x) m = "§b[GPU] §f" + (x.isActive()?"§a运行":"§c停止") + " | 着色器 " + x.getShaders() + " | VRAM " + x.getVram();
                    else if (be instanceof ComputeMemoryBlockEntity x) m = "§b[内存] §f" + x.getUsed() + "/" + x.getCapacity() + " | 读 " + x.getReads() + " 写 " + x.getWrites();
                    else if (be instanceof ProgramEncoderBlockEntity x) m = "§b[程序编码] §f程序 " + x.getPrograms() + " | 已编码 " + x.getEncoded() + " | 槽 " + x.getSlots();
                    else if (be instanceof DataProcessorBlockEntity x) m = "§b[数据处理] §f已处理 " + x.getProcessed() + " | 速率 " + x.getRate() + " | 队列 " + x.getQueued();
                    else if (be instanceof DataAnalyzerBlockEntity x) m = "§b[数据分析] §f扫描 " + x.getScanned() + " | 种类 " + x.getUnique() + " | 周期 " + x.getCycles();
                    else if (be instanceof AutomataCoreBlockEntity x) m = "§b[自动机] §f" + (x.isActive()?"§a运行":"§c待机") + " | 任务 " + x.getTasks() + " | 完成 " + x.getCompleted() + " | 效率 " + x.getEfficiency() + "%";
                    else if (be instanceof RobotBrainBlockEntity x) m = "§b[机器人大脑] §f" + (x.isAwake()?"§a清醒":"§c休眠") + " | 决策 " + x.getDecisions() + " | 学习 " + x.getLearning() + " | IQ " + x.getIq();
                    else if (be instanceof QuantumProcessorBlockEntity x) m = "§b[量子处理器] §f" + x.getQubits() + " 量子比特 | 运算 " + x.getOperations() + " | 相干 " + x.getCoherence() + "%";
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("freq").then(argument("n", IntegerArgumentType.integer(100,10000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof ComputeCoreBlockEntity x) { x.setFrequency(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a主频 " + x.getFrequency()), false); }
                    return 1;
                })))
                .then(literal("cores").then(argument("n", IntegerArgumentType.integer(1,64)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof ComputeCpuBlockEntity x) { x.setCores(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a核心 " + x.getCores()), false); }
                    return 1;
                })))
                .then(literal("rate").then(argument("n", IntegerArgumentType.integer(1,1024)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof DataProcessorBlockEntity x) { x.setRate(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a速率 " + x.getRate()), false); }
                    return 1;
                })))
                .then(literal("qubits").then(argument("n", IntegerArgumentType.integer(2,64)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof QuantumProcessorBlockEntity x) { x.setQubits(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a量子比特 " + x.getQubits()), false); }
                    return 1;
                })))
                .then(literal("wake").then(argument("v", IntegerArgumentType.integer(0,1)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof RobotBrainBlockEntity x) { x.setAwake(IntegerArgumentType.getInteger(c,"v")==1); p.sendMessage(Text.literal("§a机器人 " + (x.isAwake()?"唤醒":"休眠")), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof ComputeCoreBlockEntity x) {
                player.sendMessage(Text.literal("§b[计算核心] §f" + (x.isOnline()?"§a在线":"§c离线") + " | 负载 " + x.getLoad() + "%"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof RobotBrainBlockEntity x) {
                player.sendMessage(Text.literal("§b[机器人大脑] §f" + (x.isAwake()?"§a清醒":"§c休眠") + " | 决策 " + x.getDecisions()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha2bEvents() {}
}
