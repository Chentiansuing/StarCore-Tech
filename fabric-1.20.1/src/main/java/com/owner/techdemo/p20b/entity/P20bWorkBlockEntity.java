package com.owner.techdemo.p20b.entity;

import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.p20b.P20bBlocks;
import com.owner.techdemo.p20b.P20bMultiblocks;
import com.owner.techdemo.p20b.P20bRailNetwork;
import com.owner.techdemo.p20b.P20bBlockEntities;
import com.owner.techdemo.p20b.P20bMechanics;
import com.owner.techdemo.p20proto.P20Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Locale;

/** 2.0 原型 2 — 多方块核心 / 计轴器 / 闭塞信号 / 调度终端的公共逻辑。 */
public final class P20bWorkBlockEntity extends BlockEntity implements Inventory, MainsDevice {

    public final int kind;
    public boolean enabled = true;
    public int signal = 0;
    public int progress = 0;
    public int frameCount = 0;
    public int missing = -1;
    public double lastMetric = 0.0;
    public int axleCount = 0;
    public double processedCount = 0.0;
    public String lastDetail = "未校验";
    public final SimpleInventory inventory = new SimpleInventory(9);

    public P20bWorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(P20bBlockEntities.WORK, pos, state);
        this.kind = kind;
    }

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return enabled ? (kind <= 3 ? 12_000.0 : 600.0) / MainsGrid.NOMINAL_V : 0.0;
    }

    public void syncSignal() {
        if (world == null || pos == null) return;
        var cur = world.getBlockState(pos);
        if (cur.getBlock() instanceof P20bBlocks.WorkBlock && cur.get(P20Blocks.SIGNAL) != signal) {
            world.setBlockState(pos, cur.with(P20Blocks.SIGNAL, signal));
        }
        markDirty();
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient || !enabled || !(world instanceof ServerWorld sw)) return;
        if (kind <= 3) {
            progress++;
            if (progress % 40 == 0 || missing == -1) {
                missing = P20bMultiblocks.missing(sw, pos, kind, P20bBlocks.FRAME);
                frameCount = P20bMultiblocks.template(kind).size() - missing;
                if (missing == 0) {
                    lastDetail = P20bMultiblocks.run(sw, pos, kind, frameCount, progress,
                            inventory, this::markDirty);
                    processedCount++;
                    signal = 2;
                } else {
                    lastDetail = "结构不完整，缺 " + missing + " 块框架";
                    signal = 0;
                }
                syncSignal();
            }
        } else if (kind == 4) {
            // 计轴器：4 格内实体列车通过即计轴
            int axles = 0;
            for (var lo : sw.getEntitiesByClass(P20bLocomotiveEntity.class,
                    new net.minecraft.util.math.Box(pos).expand(4.0), x -> true)) {
                axles += (int) P20bMechanics.AXLES + lo.wagonCount() * 4;
                lastMetric = lo.speedMs * 3.6;
            }
            axleCount = axles;
            signal = axles > 0 ? 2 : 0;
            syncSignal();
        } else if (kind == 5) {
            // 闭塞信号：12 格区间内有实体列车即红灯，否则绿灯
            boolean occupied = !sw.getEntitiesByClass(P20bLocomotiveEntity.class,
                    new net.minecraft.util.math.Box(pos).expand(12.0), x -> true).isEmpty();
            signal = occupied ? 0 : 2;
            lastDetail = occupied ? "区间占用 · 红灯" : "区间空闲 · 绿灯";
            syncSignal();
        } else if (kind == 6) {
            // 调度终端：扫描并显示 16 格内机车
            int n = sw.getEntitiesByClass(P20bLocomotiveEntity.class,
                    new net.minecraft.util.math.Box(pos).expand(16.0), x -> true).size();
            lastMetric = n;
            signal = n > 0 ? 2 : 0;
            syncSignal();
        }
    }

    public void interact(PlayerEntity player, boolean sneaking) {
        if (sneaking) {
            enabled = !enabled;
            player.sendMessage(Text.literal(enabled ? "§a[2.0 结构] 已启用" : "§7[2.0 结构] 已停机"), false);
            syncSignal();
            return;
        }
        if (kind <= 3) {
            player.sendMessage(Text.literal("§b[" + P20bMultiblocks.NAMES[kind] + "] §f" + lastDetail), false);
            player.sendMessage(Text.literal("§7" + P20bMultiblocks.describe(kind)), false);
        } else if (kind == 6 && world instanceof ServerWorld sw) {
            P20bLocomotiveEntity best = null;
            double bd = 17.0;
            for (var lo : sw.getEntitiesByClass(P20bLocomotiveEntity.class,
                    new net.minecraft.util.math.Box(pos).expand(16.0), x -> true)) {
                double d = lo.distanceTo(player);
                if (d < bd) { bd = d; best = lo; }
            }
            if (best == null) {
                player.sendMessage(Text.literal("§7[调度] 16 格内没有实体机车；先用柴油/电力机车钥匙在轨道上生成"), false);
            } else {
                BlockPos target = P20bRailNetwork.findNearestTrack(sw, pos, 24);
                if (target != null && !target.equals(pos)) {
                    best.setDestination(sw, target);
                    player.sendMessage(Text.literal("§a[调度] 已向机车 #" + best.getId()
                            + " 下发自动目的地 " + target.toShortString()), false);
                } else {
                    player.sendMessage(Text.literal("§7[调度] 24 格内未找到可用轨道目标"), false);
                }
            }
        } else {
            player.sendMessage(Text.literal(statusLine()), false);
        }
    }

    public String statusLine() {
        return switch (kind) {
            case 0, 1, 2, 3 -> "§b[2.0 结构] §f" + P20bMultiblocks.NAMES[kind] + " §7| "
                    + (missing == 0 ? "§a已激活" : "§c缺 " + missing + " 框架") + " §7| " + lastDetail;
            case 4 -> "§b[计轴器] §f轴数 §a" + axleCount + " §7| 通过速度 §a"
                    + String.format(Locale.ROOT, "%.1f km/h", lastMetric);
            case 5 -> "§b[闭塞信号] §f" + lastDetail;
            default -> "§b[调度终端] §f16 格内机车 §a" + (int) lastMetric;
        };
    }

    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.isEmpty(); }
    @Override public ItemStack getStack(int slot) { return inventory.getStack(slot); }
    @Override public ItemStack removeStack(int slot, int amount) { return inventory.removeStack(slot, amount); }
    @Override public ItemStack removeStack(int slot) { return inventory.removeStack(slot); }
    @Override public void setStack(int slot, ItemStack stack) { inventory.setStack(slot, stack); markDirty(); }
    @Override public boolean canPlayerUse(PlayerEntity player) { return true; }
    @Override public void clear() { inventory.clear(); markDirty(); }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putInt("signal", signal);
        nbt.putInt("missing", missing);
        nbt.putDouble("lastMetric", lastMetric);
        nbt.putDouble("processedCount", processedCount);
        nbt.put("inventory", inventory.toNbtList());
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = nbt.getBoolean("enabled");
        signal = nbt.getInt("signal");
        missing = nbt.getInt("missing");
        lastMetric = nbt.getDouble("lastMetric");
        processedCount = nbt.getDouble("processedCount");
        inventory.readNbtList(nbt.getList("inventory", net.minecraft.nbt.NbtElement.COMPOUND_TYPE));
    }
}
