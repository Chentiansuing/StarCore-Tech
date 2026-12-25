package com.owner.techdemo.a4space;

import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a3industry.Units;
import com.owner.techdemo.a4space.entity.A4MachineBlockEntity;
import com.owner.techdemo.a4space.entity.A4WorkBlockEntity;
import com.owner.techdemo.a4space.entity.LaunchPadBlockEntity;
import com.owner.techdemo.a4space.entity.PropellantTankBlockEntity;
import com.owner.techdemo.a4space.entity.SatelliteEntity;
import com.owner.techdemo.a4space.entity.SatelliteTrackerBlockEntity;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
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

/** 1.3 Alpha 4 — 推进剂加注 / 发射密钥 / 设备交互与 /space 命令集。 */
public final class A4Events {

    public static final int CANISTER_MB = 8192;

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (be == null || !A4Blocks.isA4(world.getBlockState(pos).getBlock())) return ActionResult.PASS;

            if (be instanceof PropellantTankBlockEntity tank) {
                ItemStack held = player.getStackInHand(hand);
                String fluid = fluidOf(held.getItem());
                if (fluid != null && !player.isSneaking()) {
                    int got = tank.fill(fluid, CANISTER_MB);
                    if (got > 0) { held.decrement(1); msg(player, "§a加注成功 §f" + Units.volume(got) + " " + fluid); }
                    else msg(player, "§c储罐已满或介质不兼容：" + tank.statusLine());
                    return ActionResult.SUCCESS;
                }
                if (player.isSneaking() && !tank.fluidId.isEmpty()) {
                    int taken = tank.drain(Math.min(CANISTER_MB, tank.amountMb));
                    if (taken > 0) {
                        giveOrDrop(player, canisterOf(tank.fluidId), taken >= CANISTER_MB ? 1 : 0);
                        msg(player, "§a回抽 §f" + Units.volume(taken) + " " + tank.fluidId);
                    }
                    return ActionResult.SUCCESS;
                }
                msg(player, tank.statusLine());
                return ActionResult.SUCCESS;
            }

            if (be instanceof A4WorkBlockEntity work) {
                if (player.isSneaking()) { work.toggle(); msg(player, work.isEnabled() ? "§a设备已启用" : "§7设备已关闭"); }
                else if (work.kind == A4WorkBlockEntity.ASSEMBLER) { work.cycleRecipe(); msg(player, work.statusLine()); }
                else msg(player, work.statusLine());
                return ActionResult.SUCCESS;
            }
            if (be instanceof A4MachineBlockEntity machine) {
                if (player.isSneaking()) { machine.toggle(); msg(player, machine.isEnabled() ? "§a设备已启用" : "§7设备已关闭"); }
                else if (be instanceof SatelliteTrackerBlockEntity tracker) {
                    for (String line : tracker.report()) msg(player, line);
                } else if (be instanceof LaunchPadBlockEntity pad) {
                    msg(player, pad.statusLine());
                    msg(player, "§7手持火箭发射密钥右键点火发射（潜行 = LH2/LOX，常规 = RP-1/LOX）");
                } else msg(player, machine.statusLine());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient) return TypedActionResult.pass(ItemStack.EMPTY);
            ItemStack stack = player.getStackInHand(hand);
            if (stack.isEmpty()) return TypedActionResult.pass(stack);
            if (stack.isOf(A4Items.ROCKET_KEY) || stack.isOf(A4Items.SATELLITE_KEY)) {
                LaunchPadBlockEntity pad = findPad(world, player.getBlockPos());
                if (pad == null || !(world instanceof ServerWorld sw)) {
                    msg(player, "§c需要站在发射台 8 格内才能发射");
                    return TypedActionResult.pass(stack);
                }
                boolean isRocket = stack.isOf(A4Items.ROCKET_KEY);
                int payload = detectPayload(world, player.getBlockPos());
                String result;
                if (isRocket) {
                    int propType = player.isSneaking() ? 1 : 0;
                    result = pad.launch(sw, player, propType, payload);
                    if (result.startsWith("§a")) stack.decrement(1);
                } else {
                    result = launchSatellite(sw, player, pad, payload);
                    if (result.startsWith("§a")) stack.decrement(1);
                }
                msg(player, result);
                return TypedActionResult.success(player.getStackInHand(hand));
            }
            return TypedActionResult.pass(stack);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("space")
                    .executes(ctx -> {
                        for (String line : OrbitalMechanics.constants()) ctx.getSource().sendMessage(Text.literal(line));
                        ctx.getSource().sendMessage(Text.literal("§7/starcoremain space orbit <km> · launch · satellites · recipes"));
                        return 1;
                    })
                    .then(literal("physics").executes(ctx -> {
                        for (String line : OrbitalMechanics.constants()) ctx.getSource().sendMessage(Text.literal(line));
                        return 1;
                    }))
                    .then(literal("orbit")
                            .then(argument("km", DoubleArgumentType.doubleArg(10.0, 2000.0))
                                    .executes(ctx -> {
                                        double km = DoubleArgumentType.getDouble(ctx, "km");
                                        for (String line : OrbitalMechanics.budget(km,
                                                com.owner.techdemo.a4space.entity.RocketEntity.DRY_KG,
                                                com.owner.techdemo.a4space.entity.RocketEntity.MAX_PROP_KG)) {
                                            ctx.getSource().sendMessage(Text.literal(line));
                                        }
                                        return 1;
                                    })))
                    .then(literal("launch").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        ServerWorld sw = src.getWorld();
                        BlockPos center = BlockPos.ofFloored(src.getPosition());
                        boolean found = false;
                        for (int dx = -8; dx <= 8 && !found; dx++)
                            for (int dy = -4; dy <= 6 && !found; dy++)
                                for (int dz = -8; dz <= 8 && !found; dz++)
                                    if (sw.getBlockEntity(center.add(dx, dy, dz)) instanceof LaunchPadBlockEntity pad) {
                                        src.sendMessage(Text.literal(pad.statusLine()));
                                        for (int t = 0; t < 2; t++) {
                                            double[] req = LaunchPadBlockEntity.requiredKg(t);
                                            double[] avail = pad.availableKg(t);
                                            src.sendMessage(Text.literal("§7" + (t == 0 ? "RP-1/LOX" : "LH2/LOX")
                                                    + " §7燃料 §f" + Units.mass(avail[0]) + "/" + Units.mass(req[0])
                                                    + " §7氧化剂 §f" + Units.mass(avail[1]) + "/" + Units.mass(req[1])));
                                        }
                                        found = true;
                                    }
                        if (!found) src.sendMessage(Text.literal("§7附近 8 格内没有发射台"));
                        return 1;
                    }))
                    .then(literal("satellites").executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        ServerWorld sw = src.getWorld();
                        List<SatelliteEntity> list = sw.getEntitiesByClass(SatelliteEntity.class,
                                new Box(BlockPos.ofFloored(src.getPosition())).expand(512.0, 256.0, 512.0), s -> true);
                        src.sendMessage(Text.literal("§b=== 在轨卫星 §7| 共 §f" + list.size() + " 颗 ==="));
                        for (SatelliteEntity sat : list) src.sendMessage(Text.literal(sat.statusLine()));
                        return 1;
                    }))
                    .then(literal("recipes").executes(ctx -> {
                        A3Tech tech = A3Tech.get(ctx.getSource().getWorld());
                        for (int i = 0; i < A4Recipes.ASSEMBLY.length; i++) {
                            A4Recipes.AssemblyRecipe r = A4Recipes.ASSEMBLY[i];
                            ctx.getSource().sendMessage(Text.literal("§7[" + i + "] §f" + r.label()
                                    + " §7| " + r.inputLine()
                                    + " §7| " + r.ticks() + " tick §7| 科技 §f" + A3Tech.NAMES[r.techIdx()]
                                    + (tech.has(r.techIdx()) ? " §a✔" : " §c✖")));
                        }
                        return 1;
                    })));
        });
    }

    private static String launchSatellite(ServerWorld sw, PlayerEntity player, LaunchPadBlockEntity pad, int payload) {
        A3Tech tech = A3Tech.get(sw);
        if (!tech.has("a4s_orbital")) return "§c[发射拒绝] 需先解锁科技「卫星平台与轨道工业」";
        if (!pad.gridReady()) return "§c[发射拒绝] 发射台市电未就绪";
        SatelliteEntity sat = A4Entities.SATELLITE_TYPE.create(sw);
        if (sat == null) return "§c[发射失败] 卫星实体创建失败";
        sat.orbitAltKm = A4Space.TARGET_ORBIT_KM;
        sat.inclinationDeg = 28.0;
        sat.anchorX = pad.getPos().getX() + 0.5;
        sat.anchorZ = pad.getPos().getZ() + 0.5;
        sat.payload = payload;
        sat.ownerUuid = player.getUuid();
        sat.energyKwh = 8.0;
        sat.callsign = "SCT-SAT-" + (sw.getTime() % 10000);
        if (!sw.spawnEntity(sat)) return "§c[发射失败] 卫星实体生成失败";
        return "§a[卫星入轨] " + sat.statusLine();
    }

    private static int detectPayload(World world, BlockPos center) {
        for (int dx = -3; dx <= 3; dx++)
            for (int dy = -2; dy <= 3; dy++)
                for (int dz = -3; dz <= 3; dz++) {
                    net.minecraft.block.Block b = world.getBlockState(center.add(dx, dy, dz)).getBlock();
                    if (b == A4Blocks.MICROGRAVITY_LAB) return A4Space.PAYLOAD_LAB;
                    if (b == A4Blocks.ORBIT_RELAY) return A4Space.PAYLOAD_RELAY;
                }
        return A4Space.PAYLOAD_OBSERVER;
    }

    private static LaunchPadBlockEntity findPad(World world, BlockPos center) {
        for (int dx = -8; dx <= 8; dx++)
            for (int dy = -4; dy <= 6; dy++)
                for (int dz = -8; dz <= 8; dz++)
                    if (world.getBlockEntity(center.add(dx, dy, dz)) instanceof LaunchPadBlockEntity pad) return pad;
        return null;
    }

    private static String fluidOf(Item item) {
        if (item == A4Items.RP1_CANISTER) return A4Space.FLUID_RP1;
        if (item == A4Items.LOX_CANISTER) return A4Space.FLUID_LOX;
        if (item == A4Items.LH2_CANISTER) return A4Space.FLUID_LH2;
        return null;
    }

    private static Item canisterOf(String fluid) {
        return A4Space.FLUID_LOX.equals(fluid) ? A4Items.LOX_CANISTER
                : A4Space.FLUID_LH2.equals(fluid) ? A4Items.LH2_CANISTER : A4Items.RP1_CANISTER;
    }

    private static void giveOrDrop(PlayerEntity player, Item item, int count) {
        if (count <= 0) return;
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
    }

    private static void msg(PlayerEntity p, String s) { p.sendMessage(Text.literal(s), false); }

    private A4Events() {}
}
