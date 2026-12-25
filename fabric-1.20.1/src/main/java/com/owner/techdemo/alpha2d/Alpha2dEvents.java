package com.owner.techdemo.alpha2d;

import com.owner.techdemo.alpha2d.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Alpha2 build152a /fusion 命令与设备交互 */
public final class Alpha2dEvents {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("fusion")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Alpha2 build152a: 聚变能源与粒子物理 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain fusion status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain fusion current <n> §f- 磁线圈电流"), false);
                    p.sendMessage(Text.literal("§7/starcoremain fusion efficiency <n> §f- 聚变发电机效率"), false);
                    p.sendMessage(Text.literal("§7/starcoremain fusion luminosity <n> §f- 对撞机亮度"), false);
                    p.sendMessage(Text.literal("§7/starcoremain fusion intensity <n> §f- 中子束强度"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在聚变/粒子设备上方执行 /fusion status";
                    if (be instanceof TokamakReactorBlockEntity x) m = "§b[托卡马克] §f" + (x.isStable() ? "§a稳定" : "§c不稳") + " | 温度 " + x.getTemperature() + " | 等离子体 " + x.getPlasma() + " | 约束 " + x.getConfinement() + "%";
                    else if (be instanceof ParticleAcceleratorBlockEntity x) m = "§b[粒子加速器] §f" + (x.isActive() ? "§a运行" : "§c停机") + " | 能量 " + x.getEnergy() + " | 速度 " + x.getVelocity() + " | 粒子 " + x.getParticles();
                    else if (be instanceof ParticleColliderBlockEntity x) m = "§b[粒子对撞机] §f" + (x.isRunning() ? "§a运行" : "§c停机") + " | 亮度 " + x.getLuminosity() + " | 碰撞 " + x.getCollisions() + " | 事件 " + x.getEvents();
                    else if (be instanceof FusionGeneratorBlockEntity x) m = "§b[聚变发电机] §f" + (x.isOnline() ? "§a在线" : "§c离线") + " | 输出 " + x.getOutput() + " | 效率 " + x.getEfficiency() + "% | 燃料 " + x.getFuel();
                    else if (be instanceof PlasmaContainmentBlockEntity x) m = "§b[等离子体约束] §f" + (x.isContained() ? "§a约束" : "§c失控") + " | 温度 " + x.getTemperature() + " | 密度 " + x.getDensity() + " | 稳定 " + x.getStability() + "%";
                    else if (be instanceof SynchrotronBlockEntity x) m = "§b[同步辐射源] §f" + (x.isActive() ? "§a运行" : "§c停机") + " | 能量 " + x.getEnergy() + " | 束流 " + x.getBeam() + " | 辐射 " + x.getRadiation();
                    else if (be instanceof NeutronBeamBlockEntity x) m = "§b[中子束] §f" + (x.isFiring() ? "§a发射" : "§c待机") + " | 强度 " + x.getIntensity() + " | 通量 " + x.getFlux() + " | 靶 " + x.getTarget();
                    else if (be instanceof AntimatterContainmentBlockEntity x) m = "§b[反物质约束] §f" + (x.isStable() ? "§a稳定" : "§c危险") + " | 质量 " + x.getMass() + " | 约束 " + x.getConfinement() + "% | 湮灭 " + x.getAnnihilations();
                    else if (be instanceof MagneticCoilBlockEntity x) m = "§b[磁约束线圈] §f" + (x.isSuperconducting() ? "§a超导" : "§c常导") + " | 强度 " + x.getStrength() + " | 电流 " + x.getCurrent() + " | 周期 " + x.getCycles();
                    else if (be instanceof ParticleDetectorBlockEntity x) m = "§b[粒子探测器] §f" + (x.isOnline() ? "§a在线" : "§c离线") + " | 计数 " + x.getCounts() + " | 效率 " + x.getEfficiency() + "% | 信号 " + x.getSignals();
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("current").then(argument("n", IntegerArgumentType.integer(0, 1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof MagneticCoilBlockEntity x) { x.setCurrent(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a线圈电流 " + x.getCurrent()), false); }
                    return 1;
                })))
                .then(literal("efficiency").then(argument("n", IntegerArgumentType.integer(1, 100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof FusionGeneratorBlockEntity x) { x.setEfficiency(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a聚变效率 " + x.getEfficiency() + "%"), false); }
                    return 1;
                })))
                .then(literal("luminosity").then(argument("n", IntegerArgumentType.integer(1, 1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof ParticleColliderBlockEntity x) { x.setLuminosity(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a对撞亮度 " + x.getLuminosity()), false); }
                    return 1;
                })))
                .then(literal("intensity").then(argument("n", IntegerArgumentType.integer(1, 1000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof NeutronBeamBlockEntity x) { x.setIntensity(IntegerArgumentType.getInteger(c, "n")); p.sendMessage(Text.literal("§a中子束强度 " + x.getIntensity()), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof TokamakReactorBlockEntity x) {
                player.sendMessage(Text.literal("§b[托卡马克] §f" + (x.isStable() ? "§a稳定" : "§c不稳") + " | 等离子体 " + x.getPlasma() + " | 约束 " + x.getConfinement() + "%"), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof AntimatterContainmentBlockEntity x) {
                player.sendMessage(Text.literal("§b[反物质约束] §f" + (x.isStable() ? "§a稳定" : "§c危险") + " | 质量 " + x.getMass() + " | 湮灭 " + x.getAnnihilations()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Alpha2dEvents() {}
}
