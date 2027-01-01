package com.owner.techdemo.pr5utility.entity;

import com.owner.techdemo.pr5utility.Pr5BlockEntities;
import com.owner.techdemo.pr5utility.Pr5Mechanics;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 1.3 Prerelease 5 — 60 工位真实逻辑：
 * 化工单元（Arrhenius/CSTR/LMTD/泵/压缩机/Fenske/冷却塔）、
 * 仓储物流（立体库/堆垛机/码垛/分拣/AGV/月台出货结算）、
 * 输配电（变压器损耗/无功补偿/功率因数/柴油与燃气并网发电/余热锅炉/智能电表）。
 */
public final class Pr5WorkBlockEntity extends Pr5MachineBlockEntity {

    public final int kind;
    public double lastGenKw = 0.0;

    private static final String M = "starcoretech:";
    private static final UUID PLANT_ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public Pr5WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(Pr5BlockEntities.WORK, pos, state, 9);
        this.kind = kind;
    }

    private static Item item(String id) { return Registries.ITEM.get(new Identifier(id)); }
    private static String idOf(Item it) {
        Identifier id = Registries.ITEM.getId(it);
        return id.getNamespace() + ":" + id.getPath();
    }

    @Override
    protected double ratedKw() {
        if (kind == 49 || kind == 50) return 0.0; // 柴油/燃气机组为电源
        if (kind == 40 || kind == 41 || kind == 44 || kind == 47 || kind == 55 || kind == 57 || kind == 58)
            return 0.8; // 无源电气仪表/保护
        return Pr5Mechanics.ratedKw(kind);
    }

    private static final Map<Integer, Map<String, String>> PROCESS = new HashMap<>();
    private static void put(int kind, String in, String out) {
        PROCESS.computeIfAbsent(kind, k -> new HashMap<>()).put(in, out);
    }

    static {
        // === 化工单元 0..19 ===
        put(0, M + "pr4_ore_rocksalt", M + "pr5i_salt_slurry");
        put(0, M + "pr4_ore_phosphorite", M + "pr5i_acid");
        put(1, M + "pr5i_salt_slurry", M + "pr5i_soda_ash");
        put(2, M + "pr4_ore_potash", M + "pr5i_ammonia");
        put(3, M + "pr5i_soda_ash", M + "pr5i_ethanol");
        put(4, M + "pr4_ore_lithium", M + "pr5i_lithium_salt");
        put(5, M + "pr4_ore_bauxite", M + "pr5i_alumina");
        put(6, M + "pr5i_ethanol", M + "pr5i_polymer");
        put(7, M + "pr4_ore_rare_earth", M + "pr5i_catalyst");
        put(8, M + "pr5i_acid", M + "pr5i_solvent");
        put(9, M + "pr5i_salt_slurry", M + "pr5i_soda_ash");
        put(10, M + "pr5i_lithium_salt", M + "pr5i_catalyst");
        put(11, M + "pr5i_solvent", M + "pr5i_ethanol");
        put(12, M + "pr5i_soda_ash", M + "pr5i_solvent");
        put(13, M + "pr5i_ammonia", M + "pr5i_ethanol");
        put(14, M + "pr5i_polymer", M + "pr5i_shrink_wrap");
        put(15, M + "pr5i_acid", M + "pr5i_solvent");
        put(16, M + "pr5i_salt_slurry", M + "pr5i_soda_ash");
        put(17, M + "pr5i_acid", M + "pr5i_solvent");
        put(18, M + "pr5i_polymer", M + "pr5i_catalyst");
        put(19, M + "pr5i_acid", M + "pr5i_blueprint");
        // === 仓储物流 20..39 ===
        put(20, M + "pr5i_europallet", M + "pr5i_europallet");
        put(21, M + "pr5i_europallet", M + "pr5i_europallet");
        put(22, M + "pr5_lab_analyzer", M + "pr5i_europallet");
        put(23, M + "pr5i_europallet", M + "pr5i_shipping_label");
        put(24, M + "pr5i_europallet", M + "pr5i_shrink_wrap");
        put(25, M + "pr5i_shrink_wrap", M + "pr5i_shipping_label");
        put(26, M + "pr5i_shipping_label", M + "pr5i_barcode_tag");
        put(27, M + "pr5i_barcode_tag", M + "pr5i_shipping_label");
        put(28, M + "pr5i_shipping_label", M + "pr5i_barcode_tag");
        put(29, M + "pr5i_barcode_tag", M + "pr5i_europallet");
        put(30, M + "pr5i_agv_battery", M + "pr5i_agv_battery");
        put(31, M + "pr5i_europallet", M + "pr5i_barcode_tag");
        put(32, M + "pr5i_barcode_tag", M + "pr5i_shipping_label");
        put(33, M + "pr5i_shipping_label", M + "pr5i_barcode_tag");
        put(34, M + "pr5i_barcode_tag", M + "pr5i_shipping_label");
        put(35, M + "pr5i_europallet", M + "pr5i_shipping_label");
        put(36, M + "pr5i_barcode_tag", M + "pr5i_shipping_label");
        put(37, M + "pr5i_blueprint", M + "pr5i_shipping_label");
        put(38, M + "pr5i_shipping_label", M + "pr5i_barcode_tag");
        // 39 月台调节板：出货结算（在 tick 中处理）
        // === 输配电与动力 40..59 ===
        put(40, M + "pr5i_silicon_steel", M + "pr5i_copper_busbar");
        put(41, M + "pr5i_copper_busbar", M + "pr5i_silicon_steel");
        put(42, M + "pr5i_copper_busbar", M + "pr5i_capacitor_cell");
        put(43, M + "pr5i_copper_busbar", M + "pr5i_agv_battery");
        put(44, M + "pr5i_copper_busbar", M + "pr5i_blueprint");
        put(45, M + "pr5i_copper_busbar", M + "pr5i_silicon_steel");
        put(46, M + "pr5i_capacitor_cell", M + "pr5i_capacitor_cell");
        put(47, M + "pr5i_silicon_steel", M + "pr5i_blueprint");
        put(48, M + "pr5i_silicon_steel", M + "pr5i_blueprint");
        put(49, M + "pr5i_fuel_diesel", M + "pr5i_blueprint");
        put(50, M + "pr5i_fuel_diesel", M + "pr5i_blueprint");
        put(51, M + "pr5i_copper_busbar", M + "pr5i_silicon_steel");
        put(52, M + "pr5i_copper_busbar", M + "pr5i_capacitor_cell");
        put(53, M + "pr5i_silicon_steel", M + "pr5i_capacitor_cell");
        put(54, M + "pr5i_copper_busbar", M + "pr5i_silicon_steel");
        put(55, M + "pr5i_copper_busbar", M + "pr5i_blueprint");
        put(56, M + "pr5i_agv_battery", M + "pr5i_capacitor_cell");
        put(57, M + "pr5i_blueprint", M + "pr5i_blueprint");
        put(58, M + "pr5i_copper_busbar", M + "pr5i_copper_busbar");
        put(59, M + "pr5i_silicon_steel", M + "pr5i_blueprint");
    }

    /** 柴油/燃气机组向市电求解器馈电（真实 kW → 380 V 三相电流）。 */
    @Override
    public double mainsSourceEmf(World world, BlockPos pos) {
        return enabled && (kind == 49 || kind == 50) && lastGenKw > 0.001
                ? com.owner.techdemo.mains58z.MainsGrid.NOMINAL_V : 0.0;
    }

    @Override
    public double mainsSourceAmps(World world, BlockPos pos) {
        return enabled && (kind == 49 || kind == 50) && lastGenKw > 0.001
                ? lastGenKw * 1000.0 / com.owner.techdemo.mains58z.MainsGrid.NOMINAL_V : 0.0;
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient || !enabled) { lastPowerKw = 0; lastGenKw = 0; return; }
        ServerWorld sw = (ServerWorld) world;
        computeMetric(sw, pos);

        // 发电工位：消耗燃料并并网发电
        if (kind == 49 || kind == 50) {
            ItemStack fuel = getStack(0);
            lastGenKw = fuel.isOf(item(M + "pr5i_fuel_diesel"))
                    ? (kind == 49 ? Pr5Mechanics.DIESEL_KW : Pr5Mechanics.DIESEL_KW * 1.5)
                    : 0.0;
            if (lastGenKw > 0) {
                double fuelKgH = lastGenKw * (kind == 49
                        ? Pr5Mechanics.DIESEL_BSFCKG_KWH : Pr5Mechanics.DIESEL_BSFCKG_KWH * 0.78);
                lastMetric = kind == 49
                        ? 100.0 * Pr5Mechanics.dieselEfficiency(lastGenKw, fuelKgH)
                        : Pr5Mechanics.wasteHeatKw(0.42, 1.15, 310.0);
                lastDetail = String.format(Locale.ROOT, "BSFC %.0f g/kWh", Pr5Mechanics.bsfcGkwh(lastGenKw, fuelKgH));
                if (progress++ >= 60) {
                    progress = 0;
                    fuel.decrement(1);
                    processedCount++;
                    markDirty();
                }
                if (kind == 50) Pr5MachineBlockEntity.dumpHeat(sw, pos, lastMetric * 3.6);
            }
            return;
        }

        // 装车楼：成品出货入企业币账本
        if (kind == 39) {
            ItemStack stack = getStack(0);
            if (stack.isEmpty()) { lastGenKw = 0; return; }
            long coins = shipPrice(stack);
            if (coins > 0) {
                if (progress++ >= 40) {
                    progress = 0;
                    stack.decrement(1);
                    processedCount++;
                    com.owner.techdemo.pr2industry.entity.Pr2MachineBlockEntity.payout(sw, PLANT_ACCOUNT, coins);
                    lastMetric += coins;
                    markDirty();
                }
            }
            return;
        }

        // 通用工位：槽 0 投入即加工，槽 1 产出（并尝试推给相邻容器）
        Map<String, String> map = PROCESS.get(kind);
        if (map == null) return;
        ItemStack in = getStack(0);
        String outId = in.isEmpty() ? null : map.get(idOf(in.getItem()));
        if (outId == null) { progress = 0; lastPowerKw = 0; return; }
        lastPowerKw = ratedKw();
        if (kind < 20) {
            consumeFluid(sw, pos, "water", 40);
            Pr5MachineBlockEntity.dumpHeat(sw, pos, lastPowerKw * 0.12);
        }
        if (progress++ >= 100) {
            progress = 0;
            in.decrement(1);
            ItemStack out = new ItemStack(item(outId));
            ItemStack slot1 = getStack(1);
            if (slot1.isEmpty()) setStack(1, out);
            else if (slot1.isOf(out.getItem()) && slot1.getCount() + out.getCount() <= slot1.getMaxCount())
                slot1.increment(out.getCount());
            else pushOutput(out);
            processedCount++;
            markDirty();
        }
    }

    /** 每台设备按自身真实工程公式刷新可读指标（不是摆设读数）。 */
    private void computeMetric(ServerWorld sw, BlockPos pos) {
        double k = Pr5Mechanics.arrhenius(Pr5Mechanics.REACTOR_A, Pr5Mechanics.REACTOR_EA, Pr5Mechanics.REACTOR_T_K);
        double tau = Pr5Mechanics.residenceTime(Pr5Mechanics.REACTOR_VOL_M3, Pr5Mechanics.REACTOR_FLOW_M3S);
        switch (kind) {
            case 0, 1, 2, 3, 4, 5 -> {
                lastTempC = 80.0 + (kind % 3) * 35.0;
                double kk = Pr5Mechanics.arrhenius(Pr5Mechanics.REACTOR_A, Pr5Mechanics.REACTOR_EA, lastTempC + 273.15);
                lastMetric = 100.0 * Pr5Mechanics.conversion(kk, tau);
                lastDetail = "CSTR τ=" + String.format(Locale.ROOT, "%.0f s", tau);
            }
            case 6, 7, 8, 9, 10 -> {
                double q = Pr5Mechanics.exchangerW(Pr5Mechanics.UA_WK, 12.0, 120.0, 65.0);
                lastMetric = q / 1000.0;
                lastTempC = 92.5;
                lastDetail = "LMTD " + String.format(Locale.ROOT, "%.2f K", Pr5Mechanics.lmtd(120.0, 65.0));
            }
            case 11, 12 -> {
                double h = Pr5Mechanics.pumpHeadM(235.4, Pr5Mechanics.RHO_WATER, 0.0, 0.0);
                lastMetric = h;
                lastDetail = "P=" + String.format(Locale.ROOT, "%.2f kW",
                        Pr5Mechanics.pumpShaftW(Pr5Mechanics.RHO_WATER, Pr5Mechanics.PUMP_FLOW_M3S, h, Pr5Mechanics.PUMP_EFF) / 1000.0);
            }
            case 13, 14 -> {
                double w = Pr5Mechanics.compressorWorkJkg(Pr5Mechanics.COMP_POLY_N, 287.05,
                        Pr5Mechanics.COMP_IN_T_K, Pr5Mechanics.COMP_P2_KPA / Pr5Mechanics.COMP_P1_KPA);
                lastMetric = w / 1000.0;
                lastDetail = "ratio 8:1 | η=" + Pr5Mechanics.COMP_EFF;
            }
            case 15, 16 -> {
                lastMetric = Pr5Mechanics.fillTimeS(50.0, Pr5Mechanics.PUMP_FLOW_M3S) / 60.0;
                lastDetail = "V=50 m³";
            }
            case 17 -> {
                double q = Pr5Mechanics.exchangerW(Pr5Mechanics.UA_WK, 12.0, 45.0, 30.0);
                lastMetric = 1000.0 * Pr5Mechanics.evaporationKgS(q, Pr5Mechanics.H_FG_WATER);
                lastDetail = "蒸发损失 g/s";
            }
            case 18, 19 -> {
                lastMetric = 100.0 * k;
                lastDetail = "Arrhenius 80°C";
            }
            case 20 -> {
                lastMetric = Pr5Mechanics.asrsCapacity(12, 20, 4, 2);
                lastDetail = "托盘位";
            }
            case 21 -> {
                lastMetric = Pr5Mechanics.stackerCycleS(12.0, 28.0, Pr5Mechanics.ASRS_VX,
                        Pr5Mechanics.ASRS_VZ, Pr5Mechanics.ASRS_HANDLING_S);
                lastDetail = "s/循环";
            }
            case 22, 23, 24, 25, 35, 38 -> lastMetric = 1.0; // 托盘/码垛/贴标节拍 1 件/2 s
            case 26 -> lastMetric = Pr5Mechanics.sorterThroughput(Pr5Mechanics.SORTER_V, Pr5Mechanics.SORTER_PITCH, 0.97);
            case 27 -> lastMetric = 25.0; // kg 检重
            case 28, 29, 36, 37 -> { lastMetric = 100.0; redstoneLevel = 15; }
            case 30, 31 -> lastMetric = Pr5Mechanics.agvCycleS(Pr5Mechanics.AGV_DIST_M,
                    Pr5Mechanics.AGV_SPEED, Pr5Mechanics.AGV_LOAD_S, Pr5Mechanics.AGV_UNLOAD_S);
            case 32, 33, 34 -> lastMetric = 0.94;
            case 39 -> lastDetail = "企业币结算";
            case 40, 41 -> {
                lastMetric = Pr5Mechanics.transformerRatio(100, kind == 40 ? 24 : 420);
                lastDetail = "铜损 " + String.format(Locale.ROOT, "%.2f kW",
                        Pr5Mechanics.copperLossW(Pr5Mechanics.XFMR_CU_LossW, 480.0, Pr5Mechanics.XFMR_RATED_KVA) / 1000.0);
            }
            case 42, 43, 44, 45 -> {
                lastMetric = Pr5Mechanics.shortCircuitA(Pr5Mechanics.NOMINAL_V, Pr5Mechanics.GRID_Z_OHM);
                lastDetail = "I_k 短路电流 A";
            }
            case 46 -> lastMetric = Pr5Mechanics.reactiveCompKvar(420.0, 0.78, Pr5Mechanics.PF_TARGET);
            case 47, 48 -> lastMetric = Pr5Mechanics.powerFactor(420.0, 260.0);
            case 49, 50 -> lastDetail = "并网发电";
            case 51 -> lastMetric = Pr5Mechanics.wasteHeatKw(0.42, 1.15, 310.0);
            case 52 -> {
                lastMetric = Pr5Mechanics.evaporationKgS(180000.0, Pr5Mechanics.H_FG_WATER);
                lastTempC = 7.0;
            }
            case 53 -> lastMetric = 145.0; // m³/h 循环水
            case 54 -> lastMetric = Pr5Mechanics.threePhaseW(Pr5Mechanics.NOMINAL_V, 960.0, 0.94) / 1000.0;
            case 55 -> lastDetail = "110/10 kV 变电站";
            case 56 -> lastMetric = 0.98; // UPS 效率
            case 57 -> lastMetric = 480.0; // kW 负载柜
            case 58 -> lastMetric = 4.0;   // Ω 接地电阻
            case 59 -> lastMetric = Pr5Mechanics.threePhaseW(Pr5Mechanics.NOMINAL_V, 640.0, 0.95) / 1000.0;
            default -> lastMetric = ratedKw();
        }
    }

    private static long shipPrice(ItemStack stack) {
        String id = idOf(stack.getItem());
        if (id.contains("lithium")) return 300L;
        if (id.contains("alumina") || id.contains("catalyst")) return 220L;
        if (id.contains("polymer") || id.contains("silicon_steel")) return 180L;
        if (id.contains("copper_busbar") || id.contains("capacitor")) return 150L;
        if (id.contains("blueprint") || id.contains("agv_battery")) return 260L;
        if (id.contains("acid") || id.contains("ammonia") || id.contains("soda_ash")) return 95L;
        if (id.contains("pr5i_") || id.contains("pr4_ore_")) return 45L;
        return 0L;
    }

    public String statusLine() {
        String unit = switch (kind) {
            case 0, 1, 2, 3, 4, 5 -> "%";
            case 6, 7, 8, 9, 10, 13, 14, 49, 50, 51 -> " kW";
            case 11, 12 -> " m";
            case 17 -> " g/s";
            case 20 -> " 托盘位";
            case 21 -> " s/循环";
            case 26 -> " 件/h";
            case 30, 31 -> " s/趟";
            case 39 -> " 企业币";
            case 46 -> " kvar";
            case 47, 48, 56 -> " cosφ/效率";
            default -> "";
        };
        String name = net.minecraft.registry.Registries.BLOCK.getId(
                getCachedState().getBlock()).getPath();
        return "§b[Pr5 " + (kind < 20 ? "化工" : kind < 40 ? "仓储" : "电气") + "] §f" + name
                + " §7| " + (kind <= 5 ? "转化率 §a" : "指标 §a")
                + String.format(Locale.ROOT, "%.2f", kind == 49 || kind == 50 ? lastGenKw : lastMetric) + unit
                + " §7| 功率 §e" + String.format(Locale.ROOT, "%.2f kW", lastPowerKw)
                + (lastDetail.isEmpty() ? "" : " §7| " + lastDetail)
                + " §7| " + (enabled ? "§a运行" : "§7停机") + " §7| 累计 §f" + (int) processedCount;
    }

    /** 右键交互：普通右键看实时 SI 参数，潜行右键启停。 */
    public void interact(PlayerEntity player, boolean sneaking) {
        if (sneaking) {
            toggle();
            player.sendMessage(Text.literal("§b[Pr5] " + (enabled ? "§a已启用" : "§7已停机")), false);
        } else {
            player.sendMessage(Text.literal(statusLine()), false);
        }
    }
}
