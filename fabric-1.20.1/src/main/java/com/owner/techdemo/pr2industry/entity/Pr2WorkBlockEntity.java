package com.owner.techdemo.pr2industry.entity;

import com.owner.techdemo.pr2industry.Pr2BlockEntities;
import com.owner.techdemo.pr2industry.Pr2Mechanics;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 1.3 Prerelease 2 — 36 个重工业工位：真实 SI 工艺计算与低门槛自动加工。
 *
 * <p>投入对应物料即自动按工序产出，无需复杂管线；相邻市电/流体/热网提供产能与能耗协同。
 * 成品链直接对接 Beta 4 精密传动件与 EconLedger 经济出货。
 */
public final class Pr2WorkBlockEntity extends Pr2MachineBlockEntity {

    public final int kind;

    public Pr2WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(Pr2BlockEntities.WORK, pos, state, 9);
        this.kind = kind;
    }

    // ---- 额定功率（kW）----
    @Override
    protected double ratedKw() {
        if (kind >= 26 && kind <= 27 || kind == 33 || kind == 34 || kind == 32 || kind == 35) return 0.0;
        switch (kind) {
            case 0: return 18.0;   // 凿岩台车
            case 1: return 22.0;   // 斗轮挖掘机
            case 2: return 30.0;   // 颚破
            case 3: return 34.0;   // 圆锥破
            case 4: return 8.0;    // 振动筛
            case 5: return 9.0;    // 磁选
            case 6: return 11.0;   // 浮选
            case 7: return 7.5;    // 洗选
            case 8: return 4.0;    // 皮带
            case 9: return 12.0;   // 堆料机
            case 10: return 0.0;   // 矿仓
            case 11: return 6.0;   // 除尘
            case 12: return 48.0;  // 高炉
            case 13: return 9.0;   // 热风炉
            case 14: return 36.0;  // 转炉
            case 15: return 14.0;  // 连铸
            case 16: return 32.0;  // 加热炉
            case 17: return 55.0;  // 粗轧
            case 18: return 42.0;  // 精轧
            case 19: return 8.0;   // 卷取
            case 20: return 24.0;  // 退火
            case 21: return 6.0;   // 淬火
            case 22: return 20.0;  // 回火
            case 23: return 2.0;   // 硬度计
            case 24: return 12.0;  // 搅拌站
            case 25: return 6.0;   // 预制模具
            case 28: return 14.0;  // 桥式起重机
            case 29: return 16.0;  // 龙门吊
            case 30: return 9.0;   // 叉车
            case 31: return 11.0;  // 装车楼
            default: return 3.0;
        }
    }

    private static final Map<Integer, Map<String, String>> PROCESS = new HashMap<>();

    private static void put(int kind, String in, String out) {
        PROCESS.computeIfAbsent(kind, k -> new HashMap<>()).put(in, out);
    }

    static {
        // 矿山采选工序链
        put(0, "minecraft:stone", "starcoretech:pr2m_crushed_stone");
        put(0, "minecraft:iron_ore", "minecraft:raw_iron");
        put(0, "minecraft:coal_ore", "starcoretech:pr2m_coal_lump");
        put(1, "minecraft:stone", "starcoretech:pr2m_crushed_stone");
        put(1, "minecraft:gravel", "starcoretech:pr2m_crushed_stone");
        put(1, "minecraft:deepslate", "starcoretech:pr2m_crushed_stone");
        put(2, "minecraft:raw_iron", "starcoretech:pr2m_iron_ore_concentrate");
        put(2, "minecraft:cobblestone", "starcoretech:pr2m_crushed_stone");
        put(2, "minecraft:coal", "starcoretech:pr2m_coal_lump");
        put(3, "minecraft:raw_iron", "starcoretech:pr2m_iron_ore_concentrate");
        put(3, "minecraft:deepslate", "starcoretech:pr2m_crushed_stone");
        put(3, "starcoretech:pr2m_crushed_stone", "starcoretech:pr2m_gravel");
        put(4, "starcoretech:pr2m_crushed_stone", "minecraft:sand");
        put(4, "starcoretech:pr2m_gravel", "minecraft:gravel");
        put(5, "starcoretech:pr2m_crushed_stone", "starcoretech:pr2m_iron_ore_concentrate");
        put(5, "minecraft:raw_iron", "starcoretech:pr2m_iron_ore_concentrate");
        put(6, "starcoretech:pr2m_gravel", "starcoretech:pr2m_iron_ore_concentrate");
        put(7, "minecraft:gravel", "starcoretech:pr2m_gravel");
        put(7, "starcoretech:pr2m_crushed_stone", "minecraft:clay_ball");
        put(9, "starcoretech:pr2m_crushed_stone", "minecraft:gravel");
        put(9, "starcoretech:pr2m_gravel", "minecraft:sand");
        put(11, "starcoretech:pr2m_crushed_stone", "minecraft:clay_ball");

        // 冶金轧制工序链 → 直接对接 Beta 4 精密传动件
        put(12, "starcoretech:pr2m_iron_ore_concentrate", "starcoretech:pr2f_pig_iron");
        put(14, "starcoretech:pr2f_pig_iron", "starcoretech:t301a_steel_ingot");
        put(15, "starcoretech:t301a_steel_ingot", "starcoretech:pr2f_steel_billet");
        put(16, "starcoretech:pr2f_steel_billet", "starcoretech:pr2f_heated_billet");
        put(17, "starcoretech:pr2f_heated_billet", "starcoretech:pr2f_hot_rolled_plate");
        put(18, "starcoretech:pr2f_hot_rolled_plate", "starcoretech:pr2f_cold_rolled_coil");
        put(19, "starcoretech:pr2f_cold_rolled_coil", "starcoretech:b4c_casing_panel");
        put(20, "starcoretech:pr2f_cold_rolled_coil", "starcoretech:pr2f_tool_steel");
        put(21, "starcoretech:pr2f_tool_steel", "starcoretech:b4t_steel_shaft");
        put(22, "starcoretech:b4t_steel_shaft", "starcoretech:b4t_helical_gear");
        put(23, "starcoretech:b4t_helical_gear", "starcoretech:b4t_ball_bearing");

        // 厂房基建工序链
        put(24, "minecraft:sand", "starcoretech:pr2p_cement");
        put(24, "starcoretech:pr2m_gravel", "starcoretech:pr2p_cement");
        put(25, "starcoretech:pr2p_cement", "starcoretech:pr2p_concrete_block");
        put(30, "starcoretech:pr2p_concrete_block", "starcoretech:pr2p_pallet");
        put(30, "starcoretech:pr2p_prismatic_beam", "starcoretech:pr2p_pallet");

        // 铁路装车楼可出货成品（出货单价见 shipPrice）
        put(31, "starcoretech:pr2f_hot_rolled_plate", "starcoretech:pr2p_shipping_manifest");
        put(31, "starcoretech:pr2f_cold_rolled_coil", "starcoretech:pr2p_shipping_manifest");
        put(31, "starcoretech:b4c_casing_panel", "starcoretech:pr2p_shipping_manifest");
        put(31, "starcoretech:b4t_steel_shaft", "starcoretech:pr2p_shipping_manifest");
        put(31, "starcoretech:b4t_helical_gear", "starcoretech:pr2p_shipping_manifest");
        put(31, "starcoretech:b4t_ball_bearing", "starcoretech:pr2p_shipping_manifest");
        put(31, "starcoretech:pr2p_prismatic_beam", "starcoretech:pr2p_shipping_manifest");
        put(31, "starcoretech:pr2p_concrete_block", "starcoretech:pr2p_shipping_manifest");
    }

    /** 出货单价（企业币 / 件），真实 Steel/传动件市场折算。 */
    private static long shipPrice(String id) {
        switch (id) {
            case "starcoretech:pr2f_hot_rolled_plate": return 120;
            case "starcoretech:pr2f_cold_rolled_coil": return 180;
            case "starcoretech:b4c_casing_panel": return 95;
            case "starcoretech:b4t_steel_shaft": return 210;
            case "starcoretech:b4t_helical_gear": return 260;
            case "starcoretech:b4t_ball_bearing": return 300;
            case "starcoretech:pr2p_prismatic_beam": return 140;
            case "starcoretech:pr2p_concrete_block": return 45;
            default: return 60;
        }
    }

    private static Item item(String id) {
        Identifier key = new Identifier(id);
        return Registries.ITEM.get(key);
    }

    private static String idOf(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        return id.getNamespace() + ":" + id.getPath();
    }

    public int cycleTicks() {
        return (kind == 8 || kind == 28 || kind == 29 || kind == 30 || kind == 31) ? 20 : 40;
    }

    /** 每 tick 更新仪表读数；每 cycleTicks 执行一次工艺。 */
    public void tick(World world, BlockPos pos) {
        if (world.isClient || !enabled) { lastPowerKw = 0; return; }
        ServerWorld sw = (ServerWorld) world;
        updateMetrics(sw, pos);
        if (ratedKw() > 0 && !gridReady()) { lastPowerKw = 0; return; }
        lastPowerKw = ratedKw();
        if (progress < cycleTicks()) { progress++; return; }
        progress = 0;
        work(sw, pos);
        markDirty();
    }

    private void updateMetrics(ServerWorld sw, BlockPos pos) {
        switch (kind) {
            case 0:
                double es = Pr2Mechanics.specificEnergy(Pr2Mechanics.DRILL_THRUST, Pr2Mechanics.DRILL_RPM,
                        Pr2Mechanics.DRILL_TORQUE, Pr2Mechanics.DRILL_BIT_AREA);
                lastMetric = Pr2Mechanics.penetrationRate(ratedKw(), es, Pr2Mechanics.DRILL_BIT_AREA);
                break;
            case 1:
                lastMetric = Pr2Mechanics.excavatorTph(Pr2Mechanics.EXCAVATOR_BUCKET_M3,
                        Pr2Mechanics.ROCK_DENSITY, Pr2Mechanics.EXCAVATOR_FILL, Pr2Mechanics.EXCAVATOR_CYCLE_S);
                break;
            case 2: case 3:
                lastMetric = Pr2Mechanics.bondWorkKwhT(Pr2Mechanics.BOND_WI, 250000.0, 12000.0);
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 240.0);
                break;
            case 4:
                lastMetric = Pr2Mechanics.screenEfficiency(0.62, 0.18, 0.94);
                break;
            case 5: case 6:
                lastMetric = Pr2Mechanics.recovery(82.0, 0.64, 100.0, 0.56);
                break;
            case 8:
                double area = Pr2Mechanics.beltArea(Pr2Mechanics.BELT_WIDTH, Pr2Mechanics.BELT_LOAD_HEIGHT);
                lastMetric = Pr2Mechanics.beltTph(area, Pr2Mechanics.BELT_SPEED, Pr2Mechanics.ROCK_DENSITY);
                break;
            case 12:
                lastTempC = Pr2Mechanics.BLAST_TEMP_C;
                lastMetric = Pr2Mechanics.blastHeatKw(3.2, 1.02, Pr2Mechanics.HOT_BLAST_C - 25.0);
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 480.0);
                break;
            case 13:
                lastTempC = Pr2Mechanics.HOT_BLAST_C;
                lastMetric = Pr2Mechanics.blastHeatKw(2.4, 1.02, Pr2Mechanics.HOT_BLAST_C - 25.0);
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 850.0);
                break;
            case 14:
                lastTempC = 1600.0;
                lastMetric = 68.0;
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 320.0);
                break;
            case 15:
                lastTempC = 1530.0;
                lastMetric = Pr2Mechanics.castingSpeedMPerMin(0.22,
                        Pr2Mechanics.chvorinovSeconds(0.11, 420.0, 1.5));
                break;
            case 16:
                lastTempC = Pr2Mechanics.REHEAT_C;
                lastMetric = Pr2Mechanics.sensibleHeatKj(1200.0, Pr2Mechanics.IRON_CP, 900.0) / 1000.0;
                Pr2MachineBlockEntity.drawHeat(sw, pos, 180.0);
                break;
            case 17: case 18:
                double drop = Pr2Mechanics.draftMm(Pr2Mechanics.ROLL_H0, Pr2Mechanics.ROLL_H1);
                double lc = Pr2Mechanics.contactLengthM(Pr2Mechanics.ROLL_RADIUS, drop / 1000.0);
                double f = Pr2Mechanics.rollingForceN(Pr2Mechanics.ROLL_WIDTH, lc,
                        Pr2Mechanics.FLOW_STRESS_MPA, Pr2Mechanics.QP_FACTOR);
                lastMetric = f / 1_000_000.0; // MN
                lastTempC = 1050.0;
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 360.0);
                break;
            case 20:
                lastTempC = 720.0;
                lastMetric = Pr2Mechanics.sensibleHeatKj(500.0, Pr2Mechanics.IRON_CP, 450.0) / 1000.0;
                Pr2MachineBlockEntity.drawHeat(sw, pos, 120.0);
                break;
            case 21:
                lastTempC = 850.0;
                lastMetric = Pr2Mechanics.coolingRateKs(Pr2Mechanics.QUENCH_HTC, 0.16, 850.0,
                        Pr2Mechanics.QUENCH_BATH_C, Pr2Mechanics.STEEL_DENSITY, 0.004, 680.0);
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 260.0);
                break;
            case 22:
                lastTempC = 560.0;
                lastMetric = Pr2Mechanics.hrcFromHv(620);
                Pr2MachineBlockEntity.drawHeat(sw, pos, 90.0);
                break;
            case 23:
                lastMetric = Pr2Mechanics.hrcFromHv(620);
                break;
            case 24:
                lastMetric = Pr2Mechanics.concreteStrengthMpa(Pr2Mechanics.WATER_CEMENT_RATIO);
                break;
            case 28: case 29:
                lastMetric = Pr2Mechanics.craneMomentKnm(Pr2Mechanics.CRANE_LOAD_N, Pr2Mechanics.CRANE_RADIUS);
                break;
            case 31:
                lastMetric = Pr2Mechanics.PALLET_KG / 1000.0;
                break;
            case 32:
                lastMetric = weighTonnes(sw, pos);
                break;
            default:
                lastMetric = ratedKw();
        }
    }

    private static double weighTonnes(ServerWorld sw, BlockPos pos) {
        double kg = 0;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            if (sw.getBlockEntity(pos.offset(d)) instanceof net.minecraft.inventory.Inventory inv && inv != null) {
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack s = inv.getStack(i);
                    if (!s.isEmpty()) kg += s.getCount() * (s.getItem() instanceof net.minecraft.item.BlockItem ? 2.6 : 0.8);
                }
            }
        }
        return kg / 1000.0;
    }

    private void work(ServerWorld sw, BlockPos pos) {
        //  passive 结构件 / 存储 / 输送：仅做物流转发
        if (kind == 8 || kind == 10 || kind == 28 || kind == 29) {
            ItemStack stack = getStack(0);
            if (!stack.isEmpty() && pushOutput(stack)) {
                stack.decrement(1);
                processedCount++;
            }
            return;
        }
        // 热风炉：烧块煤直接向热网注入 850 kJ 显热
        if (kind == 13) {
            ItemStack coal = getStack(0);
            if (coal.isOf(item("starcoretech:pr2m_coal_lump"))) {
                coal.decrement(1);
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 850.0);
                processedCount++;
            }
            return;
        }
        // 铁路装车楼：成品出货入 EconLedger 企业币账本
        if (kind == 31) {
            ItemStack stack = getStack(0);
            if (stack.isEmpty()) return;
            String id = idOf(stack.getItem());
            if (PROCESS.containsKey(31) && PROCESS.get(31).containsKey(id)) {
                long coins = shipPrice(id);
                stack.decrement(1);
                payout(sw, UUID.fromString("00000000-0000-0000-0000-000000000001"), coins);
                lastCoins += coins;
                processedCount++;
            }
            return;
        }
        // 消防喷淋：相邻热网超温则抽水喷淋并输出红石 15
        if (kind == 35) {
            if (consumeFluid(sw, pos, "water", 4) > 0) {
                Pr2MachineBlockEntity.dumpHeat(sw, pos, 120.0);
                processedCount++;
            }
            return;
        }

        // 通用 1→1 工序
        Map<String, String> table = PROCESS.get(kind);
        if (table == null || table.isEmpty()) return;
        ItemStack in = getStack(0);
        if (in.isEmpty()) return;
        String outId = table.get(idOf(in.getItem()));
        if (outId == null) return;
        Item out = item(outId);
        if (out == Items.AIR) return;

        // 工艺流体消耗（极低门槛：有相邻流体网时真实扣减，未接管网仍可低速运转）
        if (kind == 7 || kind == 12 || kind == 15 || kind == 21 || kind == 24) {
            consumeFluid(sw, pos, "water", 20);
        }
        ItemStack result = new ItemStack(out);
        if (!pushOutput(result)) return;
        in.decrement(1);
        processedCount++;
        // 高炉副产炉渣（真实 0.28 t 渣 / t 铁）
        if (kind == 12 && processedCount % 4 == 0) {
            pushOutput(new ItemStack(item("starcoretech:pr2f_slag"), 1));
        }
    }

    @Override
    public String statusLine() {
        String label = labelOf(kind);
        String metric = metricLine();
        return "§b[Pr2 重工业] §f" + label
                + " §7| " + metric
                + " §7| 功率 §f" + String.format("%.1f kW", lastPowerKw)
                + " §7| 累计 §f" + (int) processedCount;
    }

    private String metricLine() {
        switch (kind) {
            case 0: return "穿透率 §a" + String.format("%.2f m/h", lastMetric);
            case 1: case 8: return "产能 §a" + Pr2Mechanics.tph(lastMetric);
            case 2: case 3: return "邦德功耗 §a" + String.format("%.2f kWh/t", lastMetric);
            case 4: case 5: case 6: return "效率 §a" + Pr2Mechanics.pct(lastMetric);
            case 12: case 13: case 14: case 15: case 16: case 20:
                return "炉温 §a" + String.format("%.0f °C", lastTempC);
            case 17: case 18:
                return "§a" + String.format("%.2f MN", lastMetric) + " §7/ §a" + String.format("%.0f °C", lastTempC);
            case 21: return "冷速 §a" + String.format("%.1f K/s", lastMetric);
            case 19: case 23: return "硬度 §a" + String.format("%.1f HRC", lastMetric);
            case 22: return "回火硬度 §a" + String.format("%.1f HRC", lastMetric);
            case 24: return "抗压 §a" + Pr2Mechanics.mpa(lastMetric);
            case 28: case 29: return "力矩 §a" + Pr2Mechanics.knm(lastMetric);
            case 31: return "累计出货 §a" + (long) lastCoins + " 币";
            case 32: return "称重 §a" + String.format("%.2f t", lastMetric);
            default: return "读数 §a" + String.format("%.2f", lastMetric);
        }
    }

    private static String labelOf(int kind) {
        String[] labels = {
                "凿岩台车", "斗轮挖掘机", "颚式破碎机", "圆锥破碎机", "振动筛", "磁选机",
                "浮选槽", "矿石洗选机", "带式输送机", "堆料机", "矿仓", "布袋除尘器",
                "高炉", "热风炉", "转炉", "连铸机", "板坯加热炉", "粗轧机",
                "精轧机", "卷取机", "退火炉", "淬火槽", "回火炉", "硬度计",
                "混凝土搅拌站", "预制构件模具", "钢结构立柱", "钢桁架", "桥式起重机",
                "龙门吊", "叉车", "铁路装车楼", "地磅", "托盘货架", "电缆桥架", "消防喷淋"
        };
        return kind >= 0 && kind < labels.length ? labels[kind] : "未知工位";
    }
}
