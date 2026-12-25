package com.owner.techdemo.a3industry;

import com.owner.techdemo.a3industry.entity.AbstractVehicleEntity;
import com.owner.techdemo.a3industry.entity.AssemblyBlockEntity;
import com.owner.techdemo.a3industry.entity.CarEntity;
import com.owner.techdemo.a3industry.entity.DynoBlockEntity;
import com.owner.techdemo.a3industry.entity.PlaneEntity;
import com.owner.techdemo.a3industry.entity.ResearchRigBlockEntity;
import com.owner.techdemo.a3industry.entity.TorqueShaftBlockEntity;
import com.owner.techdemo.a3industry.entity.UnitGaugeBlockEntity;
import com.owner.techdemo.a3industry.entity.UtilityBlockEntity;
import com.owner.techdemo.fluid220b.FluidGrid;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.thermal301a.ThermalGrid;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.entity.BlockEntity;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Alpha 3 — 方块/载具钥匙交互与 /units /tech /a3 命令。 */
public final class A3Events {

    public static void register() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isEmpty() || world.isClient) return TypedActionResult.pass(stack);
            if (stack.isOf(A3Items.CAR_KEY) || stack.isOf(A3Items.PLANE_KEY)) {
                boolean isCar = stack.isOf(A3Items.CAR_KEY);
                if (!(world instanceof ServerWorld sw)) return TypedActionResult.pass(stack);
                AbstractVehicleEntity v = isCar ? CarEntity.TYPE.create(sw) : PlaneEntity.TYPE.create(sw);
                v.setPosition(player.getX(), player.getY() + 0.2, player.getZ());
                v.setYaw(player.getYaw());
                if (sw.spawnEntity(v)) {
                    player.startRiding(v);
                    stack.decrement(1);
                    msg(player, isCar
                            ? "§a汽车已交付 §7| W/S 油门倒车 · A/D 转向 · Space 刹车 · 右键仪表每 2 秒刷新"
                            : "§a飞机已交付 §7| W 推力 · A/D 偏航 · Space 抬头 · Shift 低头 · 空速 ≥65 km/h 起飞");
                }
                return TypedActionResult.success(player.getStackInHand(hand));
            }
            return TypedActionResult.pass(stack);
        });

        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (be == null || !A3Blocks.isA3(world.getBlockState(pos).getBlock())) return ActionResult.PASS;

            if (be instanceof AssemblyBlockEntity asm) {
                if (player.isSneaking()) { asm.toggle(); msg(player, asm.isEnabled() ? "§a装配器已启用" : "§7装配器已关闭"); }
                else { asm.cycleRecipe(); msg(player, asm.statusLine()); }
                return ActionResult.SUCCESS;
            }
            if (be instanceof ResearchRigBlockEntity rig) {
                if (player.isSneaking()) { rig.toggle(); msg(player, rig.isEnabled() ? "§a研究装置已启用" : "§7研究装置已关闭"); }
                else msg(player, rig.statusLine());
                return ActionResult.SUCCESS;
            }
            if (be instanceof UtilityBlockEntity util) {
                if (player.isSneaking()) { util.toggle(); msg(player, util.isEnabled() ? "§a设备已启用" : "§7设备已关闭"); }
                else msg(player, util.statusLine());
                return ActionResult.SUCCESS;
            }
            if (be instanceof TorqueShaftBlockEntity shaft) { msg(player, shaft.statusLine()); return ActionResult.SUCCESS; }
            if (be instanceof DynoBlockEntity dyno) { msg(player, dyno.statusLine()); return ActionResult.SUCCESS; }
            if (be instanceof UnitGaugeBlockEntity gauge) {
                for (String line : gauge.report()) msg(player, line);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("units")
                    .executes(ctx -> {
                        for (String line : Units.table()) ctx.getSource().sendMessage(Text.literal(line));
                        return 1;
                    })
                    .then(literal("status").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        ServerWorld sw = src.getWorld();
                        BlockPos center = BlockPos.ofFloored(src.getPosition());
                        MainsGrid.Grid mains = null;
                        FluidGrid.Grid fluid = null;
                        ThermalGrid.Grid heat = null;
                        double shaftKw = 0;
                        for (int dx = -4; dx <= 4 && (mains == null || fluid == null || heat == null); dx++)
                            for (int dy = -3; dy <= 3 && (mains == null || fluid == null || heat == null); dy++)
                                for (int dz = -4; dz <= 4 && (mains == null || fluid == null || heat == null); dz++) {
                                    BlockPos p = center.add(dx, dy, dz);
                                    BlockEntity be = sw.getBlockEntity(p);
                                    if (be == null) continue;
                                    if (mains == null && be instanceof com.owner.techdemo.mains58z.MainsDevice) mains = MainsGrid.at(sw, p);
                                    if (fluid == null && (be instanceof com.owner.techdemo.fluid220b.FluidNode
                                            || be instanceof com.owner.techdemo.fluid220b.entity.FluidMachineBlockEntity)) fluid = FluidGrid.at(sw, p);
                                    if (heat == null && (be instanceof com.owner.techdemo.thermal301a.ThermalNode
                                            || be instanceof com.owner.techdemo.thermal301a.entity.ThermalMachineBlockEntity)) heat = ThermalGrid.at(sw, p);
                                    if (be instanceof TorqueShaftBlockEntity s) shaftKw = Math.max(shaftKw, s.powerKw());
                                    if (be instanceof DynoBlockEntity d) shaftKw = Math.max(shaftKw, d.mechKw);
                                }
                        src.sendMessage(Text.literal("§b=== 附近四网 SI 读数 ==="));
                        if (mains != null) src.sendMessage(Text.literal("§7市电 §f" + Units.volt(mains.busVoltage)
                                + " §7| §f" + Units.amp(mains.current) + " §7| §f" + Units.watt(mains.powerW)
                                + " §7| 供电/需求 §f" + Units.amp(mains.supplyA) + "/" + Units.amp(mains.demandA)));
                        if (fluid != null) src.sendMessage(Text.literal("§7流体 §f" + Units.pressure(fluid.peakPressure)
                                + " §7| 介质 §f" + (fluid.fluid.isEmpty() ? "无" : fluid.fluid)
                                + " §7| 存量 §f" + Units.volume(fluid.supplyMb)));
                        if (heat != null) src.sendMessage(Text.literal("§7热工 §f" + Units.temp(heat.peakTemp)
                                + " §7| 蓄热 §f" + Units.energy(heat.heatKj)));
                        if (shaftKw > 0) src.sendMessage(Text.literal("§7机械 §f" + Units.power(shaftKw)));
                        for (AbstractVehicleEntity v : sw.getEntitiesByClass(AbstractVehicleEntity.class,
                                new Box(center).expand(16.0), e -> true)) {
                            src.sendMessage(Text.literal("§7载具 §f" + Units.speed(v.speedMs)
                                    + " §7| 电芯 §f" + Units.kwh(v.energyKwh)
                                    + " §7| 里程 §f" + Units.distance(v.odometerKm * 1000.0)));
                        }
                        return 1;
                    })));

            com.owner.techdemo.command.StarCoreMainCommands.add(literal("tech")
                    .executes(ctx -> {
                        try {
                            ServerCommandSource src = ctx.getSource();
                            ServerWorld sw = src.getWorld();
                            if (sw == null) sw = src.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
                            for (String line : A3Tech.get(sw).list()) src.sendMessage(Text.literal(line));
                            return 1;
                        } catch (Throwable t) {
                            t.printStackTrace();
                            throw t;
                        }
                    })
                    .then(literal("unlock")
                            .then(argument("id", IntegerArgumentType.integer(0, A3Tech.COUNT - 1))
                                    .executes(ctx -> {
                                        ServerCommandSource src = ctx.getSource();
                                        ServerWorld sw = src.getWorld();
                                        if (!(src.getEntity() instanceof PlayerEntity p)) {
                                            src.sendMessage(Text.literal("§c只能由玩家执行"));
                                            return 0;
                                        }
                                        int idx = IntegerArgumentType.getInteger(ctx, "id");
                                        src.sendMessage(Text.literal(A3Tech.get(sw).unlock(sw, idx, p)));
                                        return 1;
                                    }))));

            com.owner.techdemo.command.StarCoreMainCommands.add(literal("a3")
                    .then(literal("recipes").executes(ctx -> {
                        for (A3Recipes.AssemblyRecipe r : A3Recipes.ASSEMBLY) {
                            StringBuilder in = new StringBuilder();
                            for (int i = 0; i < r.inIds.length; i++) {
                                if (i > 0) in.append(" + ");
                                in.append(r.inCounts[i]).append("×").append(A3Industry.itemName(r.inIds[i]));
                            }
                            ctx.getSource().sendMessage(Text.literal("§7[" + r.kind + "] §f" + in
                                    + " §7→ §a" + r.label()
                                    + " §7| " + Units.power(r.minKw) + " §7| " + r.tech));
                        }
                        return 1;
                    }))
                    .then(literal("vehicles").executes(ctx -> {
                        ctx.getSource().sendMessage(Text.literal("§b=== 载具工程参数 (SI) ==="));
                        ctx.getSource().sendMessage(Text.literal("§7汽车 §f" + Units.mass(CarEntity.MASS_KG)
                                + " §7| 扭矩 §f" + Units.torque(CarEntity.MAX_TORQUE_NM)
                                + " §7| 额定功率 §f" + Units.power(CarEntity.MAX_POWER_KW)
                                + " §7| 传动比 §f" + Units.fmt(CarEntity.GEAR_RATIO) + ":1"
                                + " §7| 轮半径 §f" + Units.distance(CarEntity.WHEEL_RADIUS_M)
                                + " §7| 极速 §f" + Units.speed(CarEntity.MAX_SPEED_MS)));
                        ctx.getSource().sendMessage(Text.literal("§7飞机 §f" + Units.mass(PlaneEntity.MASS_KG)
                                + " §7| 翼面积 §f" + Units.fmt(PlaneEntity.WING_AREA_M2) + " m²"
                                + " §7| 推力功率 §f" + Units.power(PlaneEntity.MAX_THRUST_KW)
                                + " §7| 螺旋桨效率 §f" + Units.fmt(PlaneEntity.PROP_EFF * 100, 0) + "%"
                                + " §7| 极速 §f" + Units.speed(PlaneEntity.MAX_SPEED_MS)));
                        return 1;
                    })));
        });
    }

    private static void msg(PlayerEntity p, String s) { p.sendMessage(Text.literal(s), false); }

    private A3Events() {}
}
