package com.owner.techdemo.econ177a;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.owner.techdemo.beta3.Beta3Items;
import com.owner.techdemo.econ177a.entity.AuctionBlockEntity;
import com.owner.techdemo.econ177a.entity.PayrollBlockEntity;
import com.owner.techdemo.econ177a.entity.PriceBoardBlockEntity;
import com.owner.techdemo.econ177a.entity.VaultBlockEntity;
import com.owner.techdemo.econ177a.entity.VendorBlockEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** 1.3 build 177a — 经济学交互（右键各终端）与 /econ 命令集。 */
public final class EconEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient) return ActionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            BlockState state = world.getBlockState(pos);
            if (!EconBlocks.isEcon(state.getBlock())) return ActionResult.PASS;
            BlockEntity be = world.getBlockEntity(pos);
            ServerWorld sw = (ServerWorld) world;
            EconLedger ledger = EconLedger.get(sw);
            ledger.settle(world.getTime() / EconLedger.DAY_TICKS);
            UUID uuid = player.getUuid();
            ItemStack held = player.getStackInHand(hand);

            if (be instanceof com.owner.techdemo.econ177a.entity.BankBlockEntity) {
                if (held.isOf(Beta3Items.CORP_COIN)) {
                    long n = ledger.deposit(uuid, held.getCount());
                    held.setCount(0);
                    msg(player, "§a已存入 §6" + n + " §a信用点 §7(余额 " + ledger.balance(uuid) + ")");
                } else if (player.isSneaking()) {
                    long n = ledger.withdraw(uuid, 64);
                    if (n <= 0) msg(player, "§c账户余额不足");
                    else {
                        give(player, new ItemStack(Beta3Items.CORP_COIN, (int) n));
                        msg(player, "§a已取出 §6" + n + " §a代币");
                    }
                } else {
                    msg(player, "§b=== 银行终端 ===");
                    msg(player, "§7余额 §6" + ledger.balance(uuid) + " §7· 债务 §c" + ledger.debt(uuid) + " §7· 信用分 §f" + ledger.creditScore(uuid));
                    msg(player, "§7手持代币右键存款 · 潜行右键取款(最多64)");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof com.owner.techdemo.econ177a.entity.MarketBlockEntity) {
                if (!held.isEmpty()) {
                    String id = Registries.ITEM.getId(held.getItem()).toString();
                    EconLedger.MarketEntry e = ledger.entry(id);
                    if (e == null) {
                        msg(player, "§c该物品不在交易所商品表中（/econ price 查看）");
                    } else {
                        String soldName = held.getName().getString();
                        int qty = held.getCount();
                        long payout = ledger.sell(uuid, id, qty);
                        if (payout > 0) {
                            held.setCount(0);
                            msg(player, "§a卖出 §f" + soldName + " ×" + qty + " §a获得 §6" + payout + " 信用点");
                        }
                    }
                } else if (player.isSneaking()) {
                    EconLedger.MarketEntry e = ledger.selectedEntry(uuid);
                    if (!ledger.buy(uuid, e.id, 1)) msg(player, "§c余额不足或库存不足");
                    else {
                        give(player, new ItemStack(e.item(), 1));
                        msg(player, "§a买入 §f" + e.id + " §a花费 §6" + e.unitPrice() + " 信用点");
                    }
                } else {
                    board(player, ledger);
                    msg(player, "§7手持商品右键卖出 · 潜行右键买入选中商品 §f" + ledger.selectedEntry(uuid).id);
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof VendorBlockEntity v) {
                if (player.isSneaking()) {
                    v.cycle();
                    msg(player, "§e贩卖机商品切换为 §f" + new ArrayList<>(ledger.entries()).get(v.getIndex()).id);
                } else {
                    EconLedger.MarketEntry e = new ArrayList<>(ledger.entries()).get(v.getIndex());
                    if (!ledger.buy(uuid, e.id, 1)) msg(player, "§c余额不足或库存不足");
                    else {
                        give(player, new ItemStack(e.item(), 1));
                        msg(player, "§a购买 §f" + e.id + " §a-§6" + e.unitPrice() + " 信用点");
                    }
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof com.owner.techdemo.econ177a.entity.LenderBlockEntity) {
                if (player.isSneaking()) {
                    long n = ledger.repay(uuid, 500);
                    msg(player, n > 0 ? "§a已还款 §6" + n + " §7(剩余债务 " + ledger.debt(uuid) + ")" : "§7没有可还的债务或余额不足");
                } else if (ledger.borrow(uuid)) {
                    msg(player, "§a贷款 §6" + EconLedger.LOAN_PRINCIPAL + " §a已到账 §7(债务 " + ledger.debt(uuid) + "，每日 5% 利息)");
                } else {
                    msg(player, "§c超出信用额度 §7(额度 " + ledger.loanLimit(uuid) + "，债务 " + ledger.debt(uuid) + ")");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof com.owner.techdemo.econ177a.entity.TaxBlockEntity) {
                if (player.isSneaking()) {
                    List<? extends PlayerEntity> online = sw.getPlayers();
                    if (online.isEmpty()) msg(player, "§c没有在线玩家可分红");
                    else {
                        long each = 0;
                        for (PlayerEntity p : online) each += ledger.dividend(p.getUuid(), 200);
                        msg(player, "§a已向 " + online.size() + " 名玩家发放分红，共 §6" + each + " 信用点");
                    }
                } else {
                    msg(player, "§b=== 税务终端 ===");
                    msg(player, "§7累计交易税 §6" + ledger.taxCollected() + " §7· 利息收入 §6" + ledger.interestCollected());
                    msg(player, "§7国库余额 §6" + ledger.treasury() + " §8(潜行右键按人均 200 上限分红)");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof VaultBlockEntity v) {
                if (held.isOf(Beta3Items.CORP_COIN)) {
                    int amount = held.getCount();
                    int n = 0;
                    for (int k = 0; k < amount; k++) {
                        ItemStack one = held.copy();
                        one.setCount(1);
                        ItemStack rem = v.inventory.addStack(one);
                        int added = 1 - rem.getCount();
                        if (added <= 0) break;
                        held.decrement(added);
                        n += added;
                    }
                    v.inventory.markDirty();
                    msg(player, "§a金库存入 §6" + n + " §a代币 §7(库存合计 " + v.coins() + ")");
                } else if (player.isSneaking()) {
                    int want = 64;
                    ItemStack out = new ItemStack(Beta3Items.CORP_COIN);
                    for (int i = 0; i < v.inventory.size() && want > 0; i++) {
                        ItemStack s = v.inventory.getStack(i);
                        if (!s.isOf(Beta3Items.CORP_COIN)) continue;
                        int take = Math.min(want, s.getCount());
                        out.increment(take);
                        s.decrement(take);
                        want -= take;
                    }
                    v.inventory.markDirty();
                    if (out.isEmpty()) msg(player, "§c金库中没有代币");
                    else {
                        give(player, out);
                        msg(player, "§a从金库取出 §6" + out.getCount() + " §a代币");
                    }
                } else {
                    msg(player, "§b=== 金库 === §7实物代币 §6" + v.coins());
                    msg(player, "§7手持代币右键存入 · 潜行右键取出(最多64)");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof PriceBoardBlockEntity board) {
                if (player.isSneaking()) {
                    board.cycle();
                    msg(player, "§e行情板切换跟踪 §f" + new ArrayList<>(ledger.entries()).get(board.getIndex()).id);
                } else {
                    EconLedger.MarketEntry e = new ArrayList<>(ledger.entries()).get(board.getIndex());
                    msg(player, "§b=== 行情 §f" + e.id + " ===");
                    msg(player, "§7现价 §6" + e.unitPrice() + " §7· 基准 §f" + (int) e.base + " §7· 涨跌 " + (e.changePercent() >= 0 ? "§a+" : "§c") + String.format("%.1f", e.changePercent()) + "%");
                    msg(player, "§7库存 §f" + e.stock + " §7· 成交量 §f" + e.volume + " §8(潜行右键切换商品)");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof PayrollBlockEntity payroll) {
                if (player.isSneaking()) {
                    msg(player, payroll.remove(uuid) ? "§e已注销工资名单" : "§7你不在工资名单中");
                } else if (payroll.add(uuid)) {
                    msg(player, "§a已登记工资名单 §7(每 60 秒发放 " + PayrollBlockEntity.WAGE + " 信用点)");
                } else {
                    msg(player, "§b=== 工资终端 ===");
                    msg(player, "§7在册员工 §f" + payroll.getEmployees().size() + "/" + PayrollBlockEntity.MAX_EMPLOYEES + " §7· 累计发放 §6" + payroll.getPaidTotal());
                    msg(player, "§7右键登记 · 潜行右键注销");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof AuctionBlockEntity auction) {
                if (!held.isEmpty()) {
                    String id = Registries.ITEM.getId(held.getItem()).toString();
                    EconLedger.MarketEntry e = ledger.entry(id);
                    long unit = e == null ? 10 : e.unitPrice();
                    long price = Math.max(1, unit * held.getCount() * 6 / 5);
                    int qty = held.getCount();
                    String listedName = held.getName().getString();
                    if (auction.list(held, price, player)) {
                        held.setCount(0);
                        msg(player, "§a已挂单 §7" + listedName + " ×" + qty + " §7要价 §6" + price);
                    } else {
                        msg(player, "§c挂单失败 §7(最多 " + AuctionBlockEntity.MAX_LOTS + " 个)");
                    }
                } else if (player.isSneaking()) {
                    AuctionBlockEntity.Lot lot = auction.buyCheapest(player, ledger);
                    if (lot == null) msg(player, "§c没有买得起的挂单");
                    else {
                        give(player, lot.stack);
                        msg(player, "§a成交 §7" + Registries.ITEM.getId(lot.stack.getItem()) + " ×" + lot.stack.getCount() + " §a-§6" + lot.price + " 信用点 §7(卖家 " + lot.ownerName + ")");
                    }
                } else {
                    msg(player, "§b=== 拍卖行 === §7挂单 §f" + auction.getLots().size() + " §7· 成交 §f" + auction.getDeals());
                    for (AuctionBlockEntity.Lot lot : auction.getLots()) {
                        msg(player, "§7- §f" + lot.stack.getName().getString() + " ×" + lot.stack.getCount() + " §6" + lot.price + " §8(" + lot.ownerName + ")");
                    }
                    msg(player, "§7手持物品右键挂单 · 潜行右键买入最低价挂单");
                }
                return ActionResult.SUCCESS;
            }
            if (be instanceof com.owner.techdemo.econ177a.entity.MintBlockEntity) {
                if (held.isOf(Items.GOLD_INGOT)) {
                    int n = held.getCount();
                    held.setCount(0);
                    ledger.mint(uuid, n * 32L, n * 16L);
                    msg(player, "§a熔铸 §6" + n + " §a金锭 → 国库 +" + (n * 32) + " §7· 个人 +" + (n * 16) + " 信用点");
                } else {
                    msg(player, "§b=== 铸币机 ===");
                    msg(player, "§7国库 §6" + ledger.treasury() + " §7· 手持金锭右键铸币 §f(1 金锭 = 32 国库 + 16 个人)");
                }
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
        registerCommands();
    }

    private static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            com.owner.techdemo.command.StarCoreMainCommands.add(literal("econ")
                .executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    send(src, "§b=== 星核经济学 · build 177a ===");
                    send(src, "§7/starcoremain econ balance §f- 余额/债务/信用分");
                    send(src, "§7/starcoremain econ pay <玩家> <数量> §f- 转账");
                    send(src, "§7/starcoremain econ price §f- 全部商品行情");
                    send(src, "§7/starcoremain econ select <商品ID> §f- 设置交易所选中商品");
                    send(src, "§7/starcoremain econ rank §f- 富豪榜  §7/starcoremain econ treasury §f- 国库");
                    return 1;
                })
                .then(literal("balance").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    UUID uuid = src.getPlayer().getUuid();
                    EconLedger l = EconLedger.get(src.getWorld());
                    send(src, "§7余额 §6" + l.balance(uuid) + " §7· 债务 §c" + l.debt(uuid) + " §7· 信用分 §f" + l.creditScore(uuid) + " §7· 贷款额度 §f" + l.loanLimit(uuid));
                    return 1;
                }))
                .then(literal("pay").then(argument("name", StringArgumentType.word())
                    .then(argument("amount", IntegerArgumentType.integer(1)).executes(ctx -> {
                        ServerCommandSource src = ctx.getSource();
                        PlayerEntity from = src.getPlayer();
                        String name = StringArgumentType.getString(ctx, "name");
                        int amount = IntegerArgumentType.getInteger(ctx, "amount");
                        PlayerEntity to = src.getServer().getPlayerManager().getPlayer(name);
                        if (to == null) { send(src, "§c找不到玩家 " + name); return 0; }
                        EconLedger l = EconLedger.get(src.getWorld());
                        if (!l.pay(from.getUuid(), to.getUuid(), amount)) { send(src, "§c余额不足"); return 0; }
                        send(src, "§a已向 " + name + " 转账 §6" + amount);
                        to.sendMessage(Text.literal("§a收到来自 " + from.getName().getString() + " 的转账 §6" + amount));
                        return 1;
                    }))))
                .then(literal("price").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    board(src, EconLedger.get(src.getWorld()));
                    return 1;
                }))
                .then(literal("select").then(argument("id", StringArgumentType.word()).executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    String id = StringArgumentType.getString(ctx, "id");
                    EconLedger l = EconLedger.get(src.getWorld());
                    if (l.entry(id) == null) { send(src, "§c无此商品（/econ price 查看）"); return 0; }
                    l.select(src.getPlayer().getUuid(), id);
                    send(src, "§a交易所选中商品：" + id);
                    return 1;
                })))
                .then(literal("rank").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    EconLedger l = EconLedger.get(src.getWorld());
                    send(src, "§b=== 富豪榜 ===");
                    int rank = 1;
                    for (Map.Entry<UUID, Long> e : l.ranking()) {
                        if (rank > 5) break;
                        PlayerEntity p = src.getServer().getPlayerManager().getPlayer(e.getKey());
                        send(src, "§7" + rank++ + ". §f" + (p == null ? e.getKey().toString().substring(0, 8) : p.getName().getString()) + " §6" + e.getValue());
                    }
                    return 1;
                }))
                .then(literal("treasury").executes(ctx -> {
                    ServerCommandSource src = ctx.getSource();
                    EconLedger l = EconLedger.get(src.getWorld());
                    send(src, "§7国库 §6" + l.treasury() + " §7· 累计税 §6" + l.taxCollected() + " §7· 利息收入 §6" + l.interestCollected());
                    return 1;
                }))
            );
        });
    }

    private static void msg(PlayerEntity player, String s) {
        player.sendMessage(Text.literal(s));
    }

    private static void send(ServerCommandSource src, String s) {
        src.sendMessage(Text.literal(s));
    }

    private static void give(PlayerEntity player, ItemStack stack) {
        player.getInventory().offerOrDrop(stack);
    }

    private static void board(PlayerEntity player, EconLedger ledger) {
        msg(player, "§b=== 交易所行情 ===");
        for (EconLedger.MarketEntry e : ledger.entries()) {
            msg(player, "§7" + e.id + " §6" + e.unitPrice() + " §7库存 " + e.stock + " " + (e.changePercent() >= 0 ? "§a+" : "§c") + String.format("%.1f", e.changePercent()) + "%");
        }
    }

    private static void board(ServerCommandSource src, EconLedger ledger) {
        send(src, "§b=== 交易所行情 ===");
        for (EconLedger.MarketEntry e : ledger.entries()) {
            send(src, "§7" + e.id + " §6" + e.unitPrice() + " §7库存 " + e.stock + " " + (e.changePercent() >= 0 ? "§a+" : "§c") + String.format("%.1f", e.changePercent()) + "%");
        }
    }

    private EconEvents() {}
}
