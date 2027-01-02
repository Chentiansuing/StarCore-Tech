package com.owner.techdemo.p20b;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.p20b.entity.P20bLocomotiveEntity;
import com.owner.techdemo.p20b.entity.P20bWagonEntity;
import com.owner.techdemo.p20b.entity.P20bWorkBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 2.0 原型 2 — 结构方块交互与 /starcoremain p20b 命令树。 */
public final class P20bEvents {

    public static final String[] FLOW = {
            "[生成] 用柴油/电力机车钥匙或货厢挂签右键地面，生成真正可驾驶/可挂接的实体列车",
            "[驾驶] 右键机车上车：W 牵引、S 倒车、Space 紧急制动、Shift 撒砂增粘着；潜行右键挂接/解挂货厢",
            "[结构] 用 p20b_frame 按模板搭出整备库/轨道衡/铺设机/装车塔，右键核心校验并激活",
            "[调度] 轨道图自动寻路：调度终端或 /starcoremain p20b dispatch <x> <y> <z> 下发目的地"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (world.getBlockEntity(pos) instanceof P20bWorkBlockEntity m
                    && P20bBlocks.isP20b(world.getBlockState(pos).getBlock())) {
                m.interact(player, player.isSneaking());
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("p20b")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== 2.0 原型 2 · 实体化重载铁路与多方块结构 ===",
                                "§f真实 Entity + 轨道图寻路 + 多方块结构引擎",
                                "§7/starcoremain p20b physics|network|multiblock|spawn|dispatch|recipes|status"
                        });
                        return 1;
                    });
            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), P20bMechanics.report());
                return 1;
            }));
            root.then(literal("network").executes(ctx -> {
                ServerWorld sw = worldOf(ctx.getSource());
                if (sw == null) return 1;
                send(ctx.getSource(), P20bRailNetwork.report(sw, BlockPos.ofFloored(ctx.getSource().getPosition())));
                return 1;
            }));
            root.then(literal("multiblock").executes(ctx -> {
                send(ctx.getSource(), new String[]{
                        "§b=== 2.0 多方块结构模板 ===",
                        "§f" + P20bMultiblocks.describe(0),
                        "§f" + P20bMultiblocks.describe(1),
                        "§f" + P20bMultiblocks.describe(2),
                        "§f" + P20bMultiblocks.describe(3)
                });
                return 1;
            }));
            root.then(literal("spawn").then(literal("diesel").executes(ctx ->
                    spawn(ctx.getSource(), false, false)))
                    .then(literal("electric").executes(ctx ->
                            spawn(ctx.getSource(), true, false)))
                    .then(literal("wagon").executes(ctx ->
                            spawn(ctx.getSource(), false, true))));
            root.then(literal("dispatch")
                    .then(argument("x", IntegerArgumentType.integer())
                            .then(argument("y", IntegerArgumentType.integer())
                                    .then(argument("z", IntegerArgumentType.integer()).executes(ctx -> {
                                        ServerWorld sw = worldOf(ctx.getSource());
                                        if (sw == null) return 1;
                                        BlockPos at = BlockPos.ofFloored(ctx.getSource().getPosition());
                                        P20bLocomotiveEntity lo = nearestLoco(sw, at);
                                        if (lo == null) {
                                            ctx.getSource().sendMessage(Text.literal("§7附近 32 格内没有实体机车"));
                                            return 1;
                                        }
                                        BlockPos dest = new BlockPos(
                                                IntegerArgumentType.getInteger(ctx, "x"),
                                                IntegerArgumentType.getInteger(ctx, "y"),
                                                IntegerArgumentType.getInteger(ctx, "z"));
                                        lo.setDestination(sw, dest);
                                        return 1;
                                    })))));
            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== 2.0 原型 2 上手流程 ==="));
                for (String line : FLOW) src.sendMessage(Text.literal("§f" + line));
                return 1;
            }));
            root.then(literal("status").executes(ctx -> {
                ServerWorld sw = worldOf(ctx.getSource());
                if (sw == null) return 1;
                BlockPos c = BlockPos.ofFloored(ctx.getSource().getPosition());
                var box = new net.minecraft.util.math.Box(c).expand(24.0);
                int locos = sw.getEntitiesByClass(P20bLocomotiveEntity.class, box, x -> true).size();
                int wagons = sw.getEntitiesByClass(P20bWagonEntity.class, box, x -> true).size();
                ctx.getSource().sendMessage(Text.literal("§b[2.0 实体] §f24 格内实体机车 §a" + locos
                        + " §7| 货厢 §a" + wagons));
                for (var lo : sw.getEntitiesByClass(P20bLocomotiveEntity.class, box, x -> true))
                    ctx.getSource().sendMessage(Text.literal(lo.hudLine()));
                return 1;
            }));
            StarCoreMainCommands.add(root);
        });
    }

    private static int spawn(ServerCommandSource src, boolean electric, boolean wagon) {
        ServerWorld sw = worldOf(src);
        if (sw == null) return 1;
        BlockPos p = BlockPos.ofFloored(src.getPosition()).offset((src.getPlayer() != null ? src.getPlayer().getHorizontalFacing() : net.minecraft.util.math.Direction.NORTH), 2).up();
        if (wagon) {
            P20bWagonEntity w = P20bWagonEntity.TYPE.create(sw);
            if (w == null) return 1;
            w.setPosition(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            sw.spawnEntity(w);
            src.sendMessage(Text.literal("§a[2.0] 已生成实体货厢 #" + w.getId()));
        } else {
            P20bLocomotiveEntity lo = P20bLocomotiveEntity.TYPE.create(sw);
            if (lo == null) return 1;
            lo.setPosition(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            lo.electric = electric;
            lo.syncFromItem(electric ? P20bItems.ELECTRIC_LOCO_KEY.getDefaultStack()
                    : P20bItems.DIESEL_LOCO_KEY.getDefaultStack());
            sw.spawnEntity(lo);
            src.sendMessage(Text.literal("§a[2.0] 已生成实体" + (electric ? "电力" : "柴油")
                    + "机车 #" + lo.getId()));
        }
        return 1;
    }

    private static P20bLocomotiveEntity nearestLoco(ServerWorld sw, BlockPos c) {
        P20bLocomotiveEntity best = null;
        double bd = 33.0;
        for (var lo : sw.getEntitiesByClass(P20bLocomotiveEntity.class,
                new net.minecraft.util.math.Box(c).expand(32.0), x -> true)) {
            double d = lo.getBlockPos().getManhattanDistance(c);
            if (d < bd) { bd = d; best = lo; }
        }
        return best;
    }

    private static void send(ServerCommandSource src, String[] lines) {
        for (String line : lines) src.sendMessage(Text.literal(line));
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        if (src.getWorld() != null) return src.getWorld();
        return src.getServer() != null ? src.getServer().getWorld(World.OVERWORLD) : null;
    }

    private P20bEvents() {}
}
