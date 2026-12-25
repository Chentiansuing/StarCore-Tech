package com.owner.techdemo.dev1;

import com.owner.techdemo.api.StarCoreApi;
import com.owner.techdemo.dev1.entity.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Dev 1.0 build221a — /dev command set + machine interaction */
public final class Dev1Events {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((d, ra, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("dev")
                .then(literal("help").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b=== Dev 1.0 build221a · 开发者工具集 ==="), false);
                    p.sendMessage(Text.literal("§7/starcoremain dev status §f- 当前设备状态"), false);
                    p.sendMessage(Text.literal("§7/starcoremain dev api §f- API 版本与接入说明"), false);
                    p.sendMessage(Text.literal("§7/starcoremain dev power <n> §f- 控制器功率"), false);
                    p.sendMessage(Text.literal("§7/starcoremain dev rpm <n> §f- 马达转速"), false);
                    return 1;
                }))
                .then(literal("api").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    p.sendMessage(Text.literal("§b[StarCore API] §f版本 " + StarCoreApi.API_VERSION
                        + " | energy() / machines() / registry() §7— 其他模组可经 api 包接入"), false);
                    return 1;
                }))
                .then(literal("status").executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    String m = "§7站在 dev 设备上方执行 /dev status";
                    if (be instanceof DevMotorTier1BlockEntity x) m = "§b[一级马达] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 转速 " + x.getRpm() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevMotorTier2BlockEntity x) m = "§b[二级马达] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 转速 " + x.getRpm() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevMotorTier3BlockEntity x) m = "§b[三级马达] §f" + (x.isRunning()?"§a运行":"§c停机") + " | 转速 " + x.getRpm() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevLargeGearBlockEntity x) m = "§b[大型齿轮] §f" + (x.isSpinning()?"§a转动":"§c静止") + " | 齿数 " + x.getTeeth() + " | 连接 " + x.getLinks() + " | 扭矩 " + x.getTorque();
                    else if (be instanceof DevDebugTerminalBlockEntity x) m = "§b[调试终端] §f扫描 " + x.getScanned() + " 方块 | 机器 " + x.getMachines() + " | 周期 " + x.getTicks();
                    else if (be instanceof DevEnergyProbeBlockEntity x) m = "§b[能量探针] §f检出 " + x.getDetected() + " | 峰值 " + x.getPeak() + " | 采样 " + x.getSamples();
                    else if (be instanceof DevMonitorBlockEntity x) m = "§b[系统监视器] §f实体 " + x.getEntities() + " | BE " + x.getBlockentities() + " | 周期 " + x.getCycles();
                    else if (be instanceof DevControllerBlockEntity x) m = "§b[开发控制器] §f" + (x.isActive()?"§a活动":"§c关闭") + " | 功率 " + x.getPower() + "% | 连接 " + x.getLinks();
                    else if (be instanceof DevGearShaftBlockEntity x) m = "§b[传动轴] §f速度 " + x.getSpeed() + " | 连接 " + x.getLinks() + " | 周期 " + x.getCycles();
                    else if (be instanceof DevGearHousingBlockEntity x) m = "§b[齿轮外壳] §f完整度 " + x.getIntegrity() + "% | 阻尼 " + x.getDamping() + " | " + (x.isSealed()?"§a密封":"§c开放");
                    p.sendMessage(Text.literal(m), false);
                    return 1;
                }))
                .then(literal("power").then(argument("n", IntegerArgumentType.integer(1,100)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    if (be instanceof DevControllerBlockEntity x) { x.setPower(IntegerArgumentType.getInteger(c,"n")); p.sendMessage(Text.literal("§a功率 " + x.getPower() + "%"), false); }
                    return 1;
                })))
                .then(literal("rpm").then(argument("n", IntegerArgumentType.integer(0,4000)).executes(c -> {
                    PlayerEntity p = c.getSource().getPlayerOrThrow();
                    BlockEntity be = p.getWorld().getBlockEntity(p.getBlockPos().down(2));
                    int n = IntegerArgumentType.getInteger(c,"n");
                    if (be instanceof DevMotorTier1BlockEntity x) { x.setRpm(n); p.sendMessage(Text.literal("§a转速 " + x.getRpm()), false); }
                    else if (be instanceof DevMotorTier2BlockEntity x) { x.setRpm(n); p.sendMessage(Text.literal("§a转速 " + x.getRpm()), false); }
                    else if (be instanceof DevMotorTier3BlockEntity x) { x.setRpm(n); p.sendMessage(Text.literal("§a转速 " + x.getRpm()), false); }
                    return 1;
                })))
            );
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(hit.getBlockPos());
            if (be instanceof DevLargeGearBlockEntity x) {
                player.sendMessage(Text.literal("§b[大型齿轮] §f齿数 " + x.getTeeth() + " | 连接 " + x.getLinks() + " | 扭矩 " + x.getTorque()), false);
                return ActionResult.SUCCESS;
            }
            if (be instanceof DevEnergyProbeBlockEntity x) {
                player.sendMessage(Text.literal("§b[能量探针] §f检出 " + x.getDetected() + " | 峰值 " + x.getPeak()), false);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }
    private Dev1Events() {}
}
