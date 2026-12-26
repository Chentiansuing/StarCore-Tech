package com.owner.techdemo.a5deepspace;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a5deepspace.entity.A5MachineBlockEntity;
import com.owner.techdemo.a5deepspace.entity.A5WorkBlockEntity;
import com.owner.techdemo.a5deepspace.entity.DeepSpaceArrayBlockEntity;
import com.owner.techdemo.a5deepspace.entity.DeepSpaceProbeEntity;
import com.owner.techdemo.a5deepspace.entity.ElevatorAnchorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.FusionReactorBlockEntity;
import com.owner.techdemo.a5deepspace.entity.LifeSupportBlockEntity;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.entity.BlockEntity;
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

import java.util.List;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 Alpha 5 — 深空设备交互、探测器发射与 /starcoremain deepspace 命令集。 */
public final class A5Events {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof A5MachineBlockEntity machine)
                    || !A5Blocks.isA5(world.getBlockState(pos).getBlock())) return ActionResult.PASS;

            if (player.isSneaking()) {
                machine.toggle();
                msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭");
                return ActionResult.SUCCESS;
            }
            if (machine instanceof LifeSupportBlockEntity life) {
                life.crew = (life.crew + 1) % (LifeSupportBlockEntity.MAX_CREW + 1);
                life.markDirty();
                msg(player, life.statusLine());
            } else if (machine instanceof DeepSpaceArrayBlockEntity array) {
                array.cyclePreset();
                msg(player, array.statusLine());
            } else if (machine instanceof ElevatorAnchorBlockEntity anchor) {
                anchor.cycleAltitude();
                msg(player, anchor.statusLine());
            } else if (machine instanceof A5WorkBlockEntity work) {
                if (work.kind == A5WorkBlockEntity.ASSEMBLER || work.kind == A5WorkBlockEntity.SHIPYARD) {
                    work.cycleRecipe();
                }
                msg(player, work.statusLine());
            } else {
                msg(player, machine.statusLine());
            }
            return ActionResult.SUCCESS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient) return TypedActionResult.pass(ItemStack.EMPTY);
            ItemStack stack = player.getStackInHand(hand);
            if (!stack.isOf(A5Items.PROBE_KEY)) return TypedActionResult.pass(stack);
            if (!(world instanceof ServerWorld sw)) return TypedActionResult.pass(stack);
            BlockPos center = player.getBlockPos();
            boolean hasConsole = false;
            for (int dx = -8; dx <= 8 && !hasConsole; dx++)
                for (int dy = -4; dy <= 6 && !hasConsole; dy++)
                    for (int dz = -8; dz <= 8 && !hasConsole; dz++)
                        if (sw.getBlockEntity(center.add(dx, dy, dz)) instanceof A5WorkBlockEntity w
                                && w.kind == A5WorkBlockEntity.CONSOLE) hasConsole = true;
            if (!hasConsole) {
                msg(player, "§c需要站在深空任务控制台 8 格内才能发射探测器");
                return TypedActionResult.pass(stack);
            }
            A3Tech tech = A3Tech.get(sw);
            if (!tech.has(15)) {
                msg(player, "§c[发射拒绝] 需先解锁科技「离子推进与深空探测」");
                return TypedActionResult.pass(stack);
            }
            int payload = detectPayload(sw, center);
            double targetAu = detectTargetAu(sw, center);
            DeepSpaceProbeEntity probe = A5Entities.PROBE_TYPE.create(sw);
            if (probe == null) {
                msg(player, "§c[发射失败] 探测器实体创建失败");
                return TypedActionResult.pass(stack);
            }
            probe.payload = payload;
            probe.targetAu = targetAu;
            probe.ownerUuid = player.getUuid();
            probe.callsign = "SCT-DS-" + (sw.getTime() % 10000);
            probe.setPosition(center.getX() + 0.5, center.getY() + 2.0, center.getZ() + 0.5);
            if (!sw.spawnEntity(probe)) {
                msg(player, "§c[发射失败] 探测器实体生成失败");
                return TypedActionResult.pass(stack);
            }
            stack.decrement(1);
            msg(player, "§a[深空探测器发射] " + probe.statusLine());
            msg(player, "§7Isp " + Units.fmt(DeepSpaceMechanics.ION_ISP, 0)
                    + " s · ṁ " + Units.fmt(DeepSpaceProbeEntity.mdotKgS() * 1e6, 2)
                    + " mg/s · P " + Units.power(DeepSpaceProbeEntity.powerKw()));
            return TypedActionResult.success(player.getStackInHand(hand));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("deepspace")
                    .executes(ctx -> {
                        for (String line : DeepSpaceMechanics.constants())
                            ctx.getSource().sendMessage(Text.literal(line));
                        ctx.getSource().sendMessage(Text.literal("§7/starcoremain deepspace hohmann <km1> <km2> · fusion <mol> · delay <AU> · recipes · probes · status"));
                        return 1;
                    })
                    .then(literal("physics").executes(ctx -> {
                        for (String line : DeepSpaceMechanics.constants())
                            ctx.getSource().sendMessage(Text.literal(line));
                        return 1;
                    }))
                    .then(literal("hohmann")
                            .then(argument("alt1", DoubleArgumentType.doubleArg(100.0, 100000.0))
                                    .then(argument("alt2", DoubleArgumentType.doubleArg(100.0, 100000.0))
                                            .executes(ctx -> {
                                                double a = DoubleArgumentType.getDouble(ctx, "alt1");
                                                double b = DoubleArgumentType.getDouble(ctx, "alt2");
                                                for (String line : DeepSpaceMechanics.hohmann(a, b))
                                                    ctx.getSource().sendMessage(Text.literal(line));
                                                return 1;
                                            }))))
                    .then(literal("fusion")
                            .then(argument("mol", DoubleArgumentType.doubleArg(0.001, 10000.0))
                                    .executes(ctx -> {
                                        for (String line : DeepSpaceMechanics.fusion(DoubleArgumentType.getDouble(ctx, "mol")))
                                            ctx.getSource().sendMessage(Text.literal(line));
                                        return 1;
                                    })))
                    .then(literal("delay")
                            .then(argument("au", DoubleArgumentType.doubleArg(0.0001, 100.0))
                                    .executes(ctx -> {
                                        for (String line : DeepSpaceMechanics.delay(DoubleArgumentType.getDouble(ctx, "au")))
                                            ctx.getSource().sendMessage(Text.literal(line));
                                        return 1;
                                    })))
                    .then(literal("recipes").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        A3Tech tech = A3Tech.get(worldOf(src));
                        for (int i = 0; i < A5Recipes.PROBE.length; i++) {
                            A5Recipes.AssemblyRecipe r = A5Recipes.PROBE[i];
                            src.sendMessage(Text.literal("§7[探测器 " + i + "] §f" + r.label()
                                    + " §7| " + r.inputLine() + " §7| " + r.ticks() + " tick"
                                    + " §7| 科技 §f" + A5Recipes.techName(r.techIdx())
                                    + (tech == null || tech.has(r.techIdx()) ? " §a✔" : " §c✖")));
                        }
                        for (int i = 0; i < A5Recipes.SHIPYARD.length; i++) {
                            A5Recipes.AssemblyRecipe r = A5Recipes.SHIPYARD[i];
                            src.sendMessage(Text.literal("§7[船坞 " + i + "] §f" + r.label()
                                    + " §7| " + r.inputLine() + " §7| " + r.ticks() + " tick"
                                    + " §7| 科技 §f" + A5Recipes.techName(r.techIdx())
                                    + (tech == null || tech.has(r.techIdx()) ? " §a✔" : " §c✖")));
                        }
                        return 1;
                    }))
                    .then(literal("probes").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        ServerWorld sw = worldOf(src);
                        if (sw == null) return 1;
                        BlockPos c = BlockPos.ofFloored(src.getPosition());
                        List<DeepSpaceProbeEntity> list = sw.getEntitiesByClass(DeepSpaceProbeEntity.class,
                                new Box(c).expand(4096.0, 512.0, 4096.0), p -> true);
                        src.sendMessage(Text.literal("§b=== 在航深空探测器 §7| 共 §f" + list.size() + " 艘 ==="));
                        for (DeepSpaceProbeEntity p : list) src.sendMessage(Text.literal(p.statusLine()));
                        return 1;
                    }))
                    .then(literal("status").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        ServerWorld sw = worldOf(src);
                        if (sw == null) return 1;
                        BlockPos c = BlockPos.ofFloored(src.getPosition());
                        boolean found = false;
                        for (int dx = -8; dx <= 8; dx++)
                            for (int dy = -4; dy <= 6; dy++)
                                for (int dz = -8; dz <= 8; dz++) {
                                    if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof A5MachineBlockEntity m) {
                                        src.sendMessage(Text.literal(m.statusLine()));
                                        found = true;
                                    }
                                }
                        if (!found) src.sendMessage(Text.literal("§7附近 8 格内没有深空设备"));
                        return 1;
                    })));
        });
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        return src.getWorld() != null ? src.getWorld() : src.getServer().getWorld(World.OVERWORLD);
    }

    private static int detectPayload(World world, BlockPos center) {
        for (int dx = -8; dx <= 8; dx++)
            for (int dy = -4; dy <= 6; dy++)
                for (int dz = -8; dz <= 8; dz++)
                    if (world.getBlockEntity(center.add(dx, dy, dz)) instanceof A5WorkBlockEntity w
                            && w.kind == A5WorkBlockEntity.ASSEMBLER) {
                        A5Recipes.AssemblyRecipe r = w.current();
                        return r.payload() >= 0 ? r.payload() : A5DeepSpace.PROBE_SURVEY;
                    }
        return A5DeepSpace.PROBE_SURVEY;
    }

    private static double detectTargetAu(World world, BlockPos center) {
        for (int dx = -8; dx <= 8; dx++)
            for (int dy = -4; dy <= 6; dy++)
                for (int dz = -8; dz <= 8; dz++)
                    if (world.getBlockEntity(center.add(dx, dy, dz)) instanceof DeepSpaceArrayBlockEntity a)
                        return a.targetAu;
        return DeepSpaceArrayBlockEntity.PRESETS_AU[0];
    }

    private static void msg(PlayerEntity p, String s) { p.sendMessage(Text.literal(s), false); }

    private A5Events() {}
}
