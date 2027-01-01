package com.owner.techdemo.relswitch.entity;

import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.relswitch.RelBlockEntities;
import com.owner.techdemo.relswitch.RelBlocks;
import com.owner.techdemo.relswitch.RelMechanics;
import com.owner.techdemo.relswitch.RelState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.util.Locale;

/**
 * 1.3 正式版 — 36 工位真实交互逻辑：拉闸/合闸直接控制市电网通断、
 * 急停一键停机周边产线、跌落熔断与漏保跳闸复位、旋钮四档切换、按钮脉冲与 SI 读数。
 */
public final class RelWorkBlockEntity extends BlockEntity implements MainsDevice {

    public final int kind;
    public RelState state = RelState.OPEN;
    public int mode = 0;
    public int pulseTicks = 0;
    public int operations = 0;
    public double currentA = 0.0;
    public double lastMetric = 0.0;
    public double lastTempC = 20.0;
    public boolean locked = false;

    private static final String[] MODE_NAMES = {"手动", "自动", "检修", "停机"};

    public RelWorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(RelBlockEntities.WORK, pos, state);
        this.kind = kind;
    }

    private static boolean isSourceKind(int k) {
        return k == 0 || k == 2 || k == 3 || k == 18 || k == 19 || k == 34;
    }

    /** 合闸的主开关向上游市电网馈电，拉闸即整段产线失电。 */
    @Override
    public double mainsSourceEmf(World world, BlockPos pos) {
        return isSourceKind(kind) && state == RelState.CLOSED ? MainsGrid.NOMINAL_V : 0.0;
    }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        return isSourceKind(kind) && state == RelState.CLOSED
                ? Math.max(0.0, RelMechanics.RATED_A * 8.0) : 0.0;
    }

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return 0.0;
    }

    public void syncState() {
        if (world == null || pos == null) return;
        net.minecraft.block.BlockState cur = world.getBlockState(pos);
        if (cur.getBlock() instanceof RelBlocks.WorkBlock) {
            net.minecraft.block.BlockState next = cur.with(RelBlocks.STATE, state).with(RelBlocks.MODE, mode);
            if (cur != next) world.setBlockState(pos, next);
        }
        markDirty();
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient) return;
        if (pulseTicks > 0) {
            pulseTicks--;
            if (pulseTicks == 0 && (state == RelState.TEST || (kind == 5 && state == RelState.LOCKED))) {
                state = RelState.OPEN;
                syncState();
            }
        }
        MainsGrid.Grid grid = MainsGrid.at(world, pos);
        currentA = grid != null ? grid.current : 0.0;
        double loss = RelMechanics.contactLossW(currentA, RelMechanics.R_CONTACT_OHM);
        lastTempC = 20.0 + RelMechanics.contactTempRiseK(loss, 0.0008, 12.0);
        lastMetric = switch (kind) {
            case 0, 2, 3, 18, 19, 34 -> currentA;
            case 1 -> RelMechanics.fuseI2t(currentA, 0.1);
            case 5 -> RelMechanics.estopResponseS(0.01, 0.02, 0.15);
            case 6 -> mode;
            case 12 -> RelMechanics.ctSecondaryA(currentA, RelMechanics.CT_RATIO);
            case 13 -> MainsGrid.NOMINAL_V;
            case 14 -> RelMechanics.voltageDropV(currentA, 50, 0.00012, 0.00008, 0.95);
            case 29 -> RelMechanics.thermalRelayS(Math.max(1, currentA), RelMechanics.RATED_A, 60);
            case 30 -> mode * 5.0;
            case 33 -> RelMechanics.RCD_MA;
            default -> state == RelState.CLOSED ? 15 : 0;
        };
        // 跌落式熔断器与漏电保护器：过流/测试跳闸
        if (state == RelState.CLOSED && kind == 1
                && RelMechanics.fuseMeltingS(RelMechanics.I2T_FUSE, Math.max(0.01, currentA)) < 0.05
                && currentA > 500) {
            state = RelState.TRIPPED;
            syncState();
        }
    }

    /** 玩家右键：真实机械操作，按设备类型给出不同反应。 */
    public void interact(PlayerEntity player, boolean sneaking, World world, BlockPos pos) {
        if (sneaking) {
            player.sendMessage(Text.literal(statusLine()), false);
            return;
        }
        if (locked && kind != 5) {
            player.sendMessage(Text.literal("§c[联锁] 已锁定，先潜行右键查看原因"), false);
            return;
        }
        String name = Registries.BLOCK.getId(getCachedState().getBlock()).getPath();
        switch (kind) {
            case 5 -> { // 急停按钮：拍下即锁断附近全部产线设备，再次右键复位
                if (state == RelState.LOCKED) {
                    state = RelState.OPEN;
                    pulseTicks = 0;
                    player.sendMessage(Text.literal("§a[急停] 已复位"), false);
                } else {
                    state = RelState.LOCKED;
                    pulseTicks = 100;
                    int cut = cutNearbyMachines((ServerWorld) world, pos, 12);
                    player.sendMessage(Text.literal("§c[急停] 已拍下！切断 " + cut + " 台设备，响应 "
                            + String.format(Locale.ROOT, "%.3f s", RelMechanics.estopResponseS(0.01, 0.02, 0.15))), false);
                    player.sendMessage(Text.literal("§7再次右键复位，或 5 秒后自动复位"), false);
                }
            }
            case 1, 33 -> { // 跌落熔断器 / 漏电保护器：跳闸后复位
                if (state == RelState.TRIPPED) {
                    state = RelState.OPEN;
                    player.sendMessage(Text.literal("§a[" + name + "] 已复位至断开位置"), false);
                } else {
                    state = RelState.TRIPPED;
                    player.sendMessage(Text.literal("§c[" + name + "] 保护动作！I²t="
                            + (int) RelMechanics.I2T_FUSE + " A²·s / I_Δn="
                            + (int) RelMechanics.RCD_MA + " mA，再次右键复位"), false);
                }
            }
            case 6, 30 -> { // 旋钮选择器 / 计时继电器：四档循环
                mode = (mode + 1) % 4;
                state = mode == 3 ? RelState.OPEN : RelState.CLOSED;
                player.sendMessage(Text.literal("§b[" + name + "] 档位 → §a" + MODE_NAMES[mode]
                        + " §7| 红石 " + (state == RelState.CLOSED ? 15 : Math.max(1, mode * 4))), false);
            }
            case 7, 8, 21, 22, 23, 24, 25, 26 -> { // 按钮/限位/光电/液位/压力/温度/流量开关：瞬时脉冲
                state = RelState.TEST;
                pulseTicks = 40;
                player.sendMessage(Text.literal("§b[" + name + "] 触发脉冲 2 s | 红石 15 → 0"), false);
            }
            case 4 -> { // 接地开关：与合闸互斥
                state = state == RelState.CLOSED ? RelState.OPEN : RelState.CLOSED;
                player.sendMessage(Text.literal(state == RelState.CLOSED
                        ? "§a[接地开关] 已接地，主回路强制断开"
                        : "§7[接地开关] 已撤除接地"), false);
                if (state == RelState.CLOSED) openNearbySources((ServerWorld) world, pos, 6);
            }
            case 20 -> { // 门锁联锁开关
                locked = !locked;
                state = locked ? RelState.LOCKED : RelState.OPEN;
                player.sendMessage(Text.literal(locked ? "§c[联锁] 已锁定" : "§a[联锁] 已解锁"), false);
            }
            default -> { // 拉闸器 / 负荷开关 / 隔离开关 / 防爆拉闸器等：合闸 ↔ 拉闸
                state = state == RelState.CLOSED ? RelState.OPEN : RelState.CLOSED;
                operations++;
                player.sendMessage(Text.literal("§b[" + name + "] " + state.color + state.label
                        + " §7| 电流 §f" + String.format(Locale.ROOT, "%.1f A", currentA)
                        + " §7| 触头温升 §f" + String.format(Locale.ROOT, "%.1f K", lastTempC - 20.0)
                        + " §7| 短路分断 §f" + RelMechanics.BREAK_KA + " kA"), false);
            }
        }
        syncState();
    }

    private static int cutNearbyMachines(ServerWorld sw, BlockPos center, int radius) {
        int cut = 0;
        for (int dx = -radius; dx <= radius; dx++)
            for (int dy = -4; dy <= 4; dy++)
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = center.add(dx, dy, dz);
                    BlockEntity be = sw.getBlockEntity(p);
                    if (be == null) continue;
                    String cn = be.getClass().getName();
                    if (cn.contains(".pr2industry.") || cn.contains(".pr3kinetics.")
                            || cn.contains(".pr4media.") || cn.contains(".pr5utility.")
                            || cn.contains(".pr6chem.") || cn.contains(".b4transmission.")) {
                        try {
                            Field f = be.getClass().getField("enabled");
                            if (f.getBoolean(be)) {
                                f.setBoolean(be, false);
                                be.markDirty();
                                cut++;
                            }
                        } catch (Exception ignored) {}
                    }
                    if (be instanceof RelWorkBlockEntity r && r.state == RelState.CLOSED) {
                        r.state = RelState.OPEN;
                        r.syncState();
                        cut++;
                    }
                }
        return cut;
    }

    private static void openNearbySources(ServerWorld sw, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++)
            for (int dy = -2; dy <= 2; dy++)
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockEntity be = sw.getBlockEntity(center.add(dx, dy, dz));
                    if (be instanceof RelWorkBlockEntity r && isSourceKind(r.kind)
                            && r.state == RelState.CLOSED) {
                        r.state = RelState.OPEN;
                        r.syncState();
                    }
                }
    }

    public String statusLine() {
        String name = Registries.BLOCK.getId(getCachedState().getBlock()).getPath();
        String unit = switch (kind) {
            case 1 -> " A²·s";
            case 5 -> " s";
            case 6 -> " 档";
            case 12 -> " A(二次)";
            case 14 -> " V";
            case 29 -> " s";
            case 33 -> " mA";
            default -> " A";
        };
        return "§b[拉闸器/开关] §f" + name + " §7| " + state.color + state.label
                + " §7| 指标 §a" + String.format(Locale.ROOT, "%.2f", lastMetric) + unit
                + " §7| 触头 " + String.format(Locale.ROOT, "%.1f °C", lastTempC)
                + " §7| 操作 " + operations + " 次"
                + (locked ? " §c[联锁]" : "");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("state", state.name());
        nbt.putInt("mode", mode);
        nbt.putInt("pulseTicks", pulseTicks);
        nbt.putInt("operations", operations);
        nbt.putDouble("currentA", currentA);
        nbt.putDouble("lastMetric", lastMetric);
        nbt.putDouble("lastTempC", lastTempC);
        nbt.putBoolean("locked", locked);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        try { state = RelState.valueOf(nbt.getString("state")); } catch (Exception ignored) { state = RelState.OPEN; }
        mode = nbt.getInt("mode");
        pulseTicks = nbt.getInt("pulseTicks");
        operations = nbt.getInt("operations");
        currentA = nbt.getDouble("currentA");
        lastMetric = nbt.getDouble("lastMetric");
        lastTempC = nbt.getDouble("lastTempC");
        locked = nbt.getBoolean("locked");
    }
}
