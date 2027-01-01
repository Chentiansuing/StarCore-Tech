package com.owner.techdemo.relswitch;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.owner.techdemo.command.StarCoreMainCommands;
import com.owner.techdemo.relswitch.entity.RelWorkBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 正式版 — 拉闸器/开关交互与 /starcoremain rel 命令集。 */
public final class RelEvents {

    public static final String[] FLOW = {
            "[拉闸] 右键拉闸器/负荷开关/隔离开关合闸或拉闸；合闸直接向市电网馈电，拉闸整段产线失电",
            "[急停] 急停按钮一键切断 12 格内全部产线设备，响应 0.180 s；再次右键或 5 秒自动复位",
            "[保护] 跌落式熔断器（I²t=18500 A²·s）与漏电保护器（30 mA）跳闸后右键复位",
            "[交互] 旋钮选择器四档循环、按钮盒 2 s 脉冲、接地开关自动断开上游主电源、门锁联锁锁定",
            "[读数] 潜行右键查看触头温升、电流、CT 二次电流、热继反时限与短路分断能力"
    };

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof RelWorkBlockEntity machine)
                    || !RelBlocks.isRel(world.getBlockState(pos).getBlock())) return ActionResult.PASS;
            machine.interact(player, player.isSneaking(), world, pos);
            return ActionResult.SUCCESS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> {
            LiteralArgumentBuilder<ServerCommandSource> root = literal("rel")
                    .executes(ctx -> {
                        send(ctx.getSource(), new String[]{
                                "§b=== 1.3 正式版 · 拉闸器与开关保护 ===",
                                "§f36 方块 + 8 部件：拉闸器 / 跌落熔断器 / 急停 / 旋钮 / 联锁 / 各类保护继电器",
                                "§7/starcoremain rel physics|states|recipes|status"
                        });
                        return 1;
                    });
            root.then(literal("physics").executes(ctx -> {
                send(ctx.getSource(), RelMechanics.report());
                return 1;
            }));
            root.then(literal("states").executes(ctx -> {
                ctx.getSource().sendMessage(Text.literal("§b=== 开关 5 态与红石输出 ==="));
                for (RelState s : RelState.values()) {
                    int rs = s == RelState.CLOSED ? 15 : s == RelState.TEST ? 8 : 0;
                    ctx.getSource().sendMessage(Text.literal("  " + s.color + s.label
                            + " §7| 红石 §f" + rs + " §7| 发光 §f" + (s == RelState.OPEN || s == RelState.LOCKED ? 0 : s == RelState.TRIPPED ? 6 : 10)));
                }
                return 1;
            }));
            root.then(literal("recipes").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                src.sendMessage(Text.literal("§b=== 拉闸器玩法速览 ==="));
                for (String line : FLOW) src.sendMessage(Text.literal("§f" + line));
                return 1;
            }));
            root.then(literal("status").executes(ctx -> {
                ServerCommandSource src = ctx.getSource();
                ServerWorld sw = worldOf(src);
                if (sw == null) return 1;
                BlockPos c = BlockPos.ofFloored(src.getPosition());
                boolean found = false;
                for (int dx = -12; dx <= 12; dx++)
                    for (int dy = -4; dy <= 6; dy++)
                        for (int dz = -12; dz <= 12; dz++) {
                            if (sw.getBlockEntity(c.add(dx, dy, dz)) instanceof RelWorkBlockEntity m) {
                                src.sendMessage(Text.literal(m.statusLine()));
                                found = true;
                            }
                        }
                if (!found) src.sendMessage(Text.literal("§7附近 12 格内没有拉闸器/开关"));
                return 1;
            }));
            StarCoreMainCommands.add(root);
        });
    }

    private static void send(ServerCommandSource src, String[] lines) {
        for (String line : lines) src.sendMessage(Text.literal(line));
    }

    private static ServerWorld worldOf(ServerCommandSource src) {
        return src.getWorld() != null ? src.getWorld() : src.getServer().getWorld(World.OVERWORLD);
    }

    private RelEvents() {}
}
