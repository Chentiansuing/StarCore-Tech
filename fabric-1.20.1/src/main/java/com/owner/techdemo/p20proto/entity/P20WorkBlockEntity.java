package com.owner.techdemo.p20proto.entity;

import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.p20proto.P20BlockEntities;
import com.owner.techdemo.p20proto.P20Blocks;
import com.owner.techdemo.p20proto.P20Mechanics;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.Locale;

/**
 * 2.0 原型 1 — 重载运输工位：机车启停/牵引计算、道岔扳道、信号循环、
 * 道口栏杆、调度塔一键发车、装车/卸车/称重与制动试验。
 */
public final class P20WorkBlockEntity extends BlockEntity implements Inventory, MainsDevice {

    private final SimpleInventory inventory = new SimpleInventory(9);
    public final int kind;
    public boolean enabled = false;
    public int progress = 0;
    public int signal = 0;
    public double speedMs = 0.0;
    public double lastForceKn = 0.0;
    public double lastPowerKw = 0.0;
    public double processedCount = 0.0;
    public String lastDetail = "";

    public P20WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(P20BlockEntities.WORK, pos, state);
        this.kind = kind;
    }

    /** 电力机车与调度/信号设备消耗市电。 */
    @Override
    public double mainsDemand(World world, BlockPos pos) {
        if (kind == 1 && enabled) return P20Mechanics.LOCO_POWER_KW * 1000.0 / MainsGrid.NOMINAL_V;
        return kind >= 6 && kind <= 19 && enabled ? 2500.0 / MainsGrid.NOMINAL_V : 0.0;
    }

    public void syncSignal() {
        if (world == null || pos == null) return;
        net.minecraft.block.BlockState cur = world.getBlockState(pos);
        if (cur.getBlock() instanceof P20Blocks.WorkBlock && cur.get(P20Blocks.SIGNAL) != signal) {
            world.setBlockState(pos, cur.with(P20Blocks.SIGNAL, signal));
        }
        markDirty();
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient) return;
        switch (kind) {
            case 0, 1, 2 -> {
                double mass = kind == 2 ? P20Mechanics.TRUCK_MASS_KG + P20Mechanics.TRUCK_PAYLOAD_KG
                        : P20Mechanics.LOCO_MASS_KG;
                double grade = P20Mechanics.GRADE_PCT / 100.0;
                double target = enabled ? P20Mechanics.equilibriumSpeedMs(
                        kind == 2 ? P20Mechanics.LOCO_POWER_KW * 1.5 : P20Mechanics.LOCO_POWER_KW, mass, grade) : 0.0;
                speedMs += Math.max(-0.6, Math.min(0.6, target - speedMs));
                double res = P20Mechanics.totalResistanceN(mass, grade, speedMs);
                double adh = P20Mechanics.adhesionForceN(P20Mechanics.MU_DRY, mass);
                lastForceKn = Math.min(res, adh) / 1000.0;
                lastPowerKw = P20Mechanics.tractionPowerKw(res, speedMs);
                lastDetail = String.format(Locale.ROOT, "制动距离 %.0f m | 轴重 %.1f kN",
                        P20Mechanics.brakingDistanceM(speedMs, P20Mechanics.BRAKE_DECEL, 1.5),
                        P20Mechanics.axleLoadKn(mass, kind == 2 ? 6 : 6));
            }
            case 3, 4, 5, 10, 16, 17, 18, 19 -> {
                lastPowerKw = 0;
                lastDetail = "静态承载/基础设施";
            }
            case 6, 7, 8 -> {
                lastDetail = signal == 0 ? "定位/红" : signal == 1 ? "反位/黄" : signal == 2 ? "绿灯/通行" : "闪烁/注意";
                lastForceKn = signal;
            }
            case 9 -> lastDetail = "转盘角度 " + (signal * 45) + "°";
            case 11 -> lastDetail = "柴油加注 45 L/min";
            case 12 -> lastDetail = "称重桥 " + String.format(Locale.ROOT, "%.1f t",
                    (P20Mechanics.LOCO_MASS_KG + 4 * 80_000.0) / 1000.0);
            case 13, 14 -> {
                if (enabled && !getStack(0).isEmpty()) {
                    lastPowerKw = 145.0;
                    if (progress++ >= 80) {
                        progress = 0;
                        getStack(0).decrement(1);
                        processedCount++;
                        markDirty();
                    }
                }
                lastDetail = kind == 13 ? "装车速率 1200 t/h" : "卸车速率 950 t/h";
            }
            case 15 -> lastDetail = "调度中心";
            default -> lastDetail = "";
        }
    }

    /** 右键即操作：发车/停车、扳道、信号切换、道口栏杆、调度群控。 */
    public void interact(PlayerEntity player, boolean sneaking, World world, BlockPos pos) {
        if (sneaking) {
            player.sendMessage(Text.literal(statusLine()), false);
            return;
        }
        String name = Registries.BLOCK.getId(getCachedState().getBlock()).getPath();
        switch (kind) {
            case 0, 1, 2 -> {
                enabled = !enabled;
                player.sendMessage(Text.literal("§b[" + name + "] " + (enabled ? "§a发车" : "§7停车/制动")
                        + " §7| 牵引力 §f" + String.format(Locale.ROOT, "%.0f kN", lastForceKn)
                        + " §7| 功率 §f" + String.format(Locale.ROOT, "%.0f kW", lastPowerKw)
                        + " §7| " + lastDetail), false);
            }
            case 6, 7, 8, 9 -> {
                signal = (signal + 1) % 4;
                syncSignal();
                player.sendMessage(Text.literal("§b[" + name + "] → " + lastDetail
                        + " §7| 红石 §f" + signal * 5), false);
            }
            case 15 -> {
                int n = dispatch((ServerWorld) world, pos, !enabled);
                enabled = !enabled;
                player.sendMessage(Text.literal("§b[调度塔] 已向 " + n + " 台机车下发"
                        + (enabled ? "§a发车" : "§7停车") + "指令"), false);
            }
            case 3 -> {
                // 平板车：接收集装箱
                ItemStack in = getStack(0);
                player.sendMessage(Text.literal("§b[平板车] 载重 " + (in.isEmpty() ? "空" : in.getCount() + " 件")
                        + " §7| 最大轴重 25 t"), false);
            }
            default -> player.sendMessage(Text.literal(statusLine()), false);
        }
        markDirty();
    }

    private static int dispatch(ServerWorld sw, BlockPos c, boolean go) {
        int n = 0;
        for (int dx = -16; dx <= 16; dx++)
            for (int dy = -4; dy <= 4; dy++)
                for (int dz = -16; dz <= 16; dz++) {
                    BlockEntity be = sw.getBlockEntity(c.add(dx, dy, dz));
                    if (be instanceof P20WorkBlockEntity m && m.kind <= 2) {
                        m.enabled = go;
                        m.markDirty();
                        n++;
                    }
                }
        return n;
    }

    public String statusLine() {
        String name = Registries.BLOCK.getId(getCachedState().getBlock()).getPath();
        return "§b[2.0 原型] §f" + name + " §7| " + (kind <= 2 ? "速度 §a"
                + String.format(Locale.ROOT, "%.1f km/h", speedMs * 3.6)
                + " §7| 牵引 §a" + String.format(Locale.ROOT, "%.0f kN", lastForceKn)
                + " §7| 功率 §a" + String.format(Locale.ROOT, "%.0f kW", lastPowerKw)
                : "档位 §a" + signal + " §7| 功率 §a" + String.format(Locale.ROOT, "%.1f kW", lastPowerKw))
                + " §7| " + (enabled ? "§a运行" : "§7停机")
                + (lastDetail.isEmpty() ? "" : " §7| " + lastDetail)
                + " §7| 累计 §f" + (int) processedCount;
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putInt("progress", progress);
        nbt.putInt("signal", signal);
        nbt.putDouble("speedMs", speedMs);
        nbt.putDouble("lastForceKn", lastForceKn);
        nbt.putDouble("lastPowerKw", lastPowerKw);
        nbt.putDouble("processed", processedCount);
        nbt.putString("lastDetail", lastDetail);
        NbtList list = new NbtList();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack s = inventory.getStack(i);
            if (!s.isEmpty()) {
                NbtCompound c = new NbtCompound();
                c.putInt("Slot", i);
                s.writeNbt(c);
                list.add(c);
            }
        }
        nbt.put("inventory", list);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = nbt.getBoolean("enabled");
        progress = nbt.getInt("progress");
        signal = nbt.getInt("signal");
        speedMs = nbt.getDouble("speedMs");
        lastForceKn = nbt.getDouble("lastForceKn");
        lastPowerKw = nbt.getDouble("lastPowerKw");
        processedCount = nbt.getDouble("processed");
        lastDetail = nbt.getString("lastDetail");
        if (nbt.contains("inventory")) {
            inventory.clear();
            NbtList list = nbt.getList("inventory", NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < list.size(); i++) {
                NbtCompound c = list.getCompound(i);
                int slot = c.getInt("Slot");
                if (slot >= 0 && slot < inventory.size()) inventory.setStack(slot, ItemStack.fromNbt(c));
            }
        }
    }

    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.isEmpty(); }
    @Override public ItemStack getStack(int slot) { return inventory.getStack(slot); }
    @Override public ItemStack removeStack(int slot, int amount) { return inventory.removeStack(slot, amount); }
    @Override public ItemStack removeStack(int slot) { return inventory.removeStack(slot); }
    @Override public void setStack(int slot, ItemStack stack) { inventory.setStack(slot, stack); markDirty(); }
    @Override public boolean canPlayerUse(PlayerEntity player) { return true; }
    @Override public void clear() { inventory.clear(); }
}
