package com.owner.techdemo.pr3kinetics.entity;

import com.owner.techdemo.pr3kinetics.Pr3BlockEntities;
import com.owner.techdemo.pr3kinetics.Pr3Mechanics;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/**
 * 1.3 Prerelease 3 — 52 种 Create 风格实用机械工位：真实 SI 参数、物品转运与交互。
 */
public final class Pr3WorkBlockEntity extends Pr3MachineBlockEntity {

    public final int kind;
    public int pulseTicks = 0;

    public Pr3WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(Pr3BlockEntities.WORK, pos, state, 9);
        this.kind = kind;
    }

    private static Item item(String id) { return Registries.ITEM.get(new Identifier(id)); }
    private static String idOf(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        return id.getNamespace() + ":" + id.getPath();
    }

    @Override
    protected double ratedKw() {
        if (kind == 1 || kind == 2 || kind == 3 || kind == 11 || kind == 13 || kind == 16
                || kind == 17 || kind == 20 || kind == 22 || kind == 24 || kind == 27
                || kind == 28 || kind == 29 || kind == 31 || kind == 32 || kind == 33
                || kind == 34 || kind == 35 || kind == 36 || kind == 37 || kind == 38
                || kind == 44 || kind == 47 || kind == 49 || kind == 50 || kind == 51) return 0.0;
        switch (kind) {
            case 0: return 0.0;   // 滑索靠重力
            case 4: return 7.5;   // 粉碎轮
            case 5: return 0.6;   // 显示器
            case 6: return 1.2;   // 装载漏斗
            case 7: return 2.4;   // 笔刷
            case 8: return 12.0;  // 压制器
            case 9: return 1.8;   // 车间管理器
            case 10: return 3.0;  // 电梯轿厢照明
            case 12: return 22.0; // 电梯驱动主机
            case 14: return 0.4;  // 呼叫面板
            case 15: return 0.8;  // 电梯门
            case 18: return 0.5;  // 门铃对讲器
            case 19: return 0.3;  // 声响感应器
            case 21: return 4.5;  // 绞盘
            case 25: return 0.0;  // 吊钩
            case 26: return 0.6;  // 传送带漏斗
            case 30: return 3.5;  // 机械摆臂
            case 39: return 0.9;  // 警示灯
            case 40: return 1.5;  // 气压喇叭
            case 41: return 3.2;  // 排气扇
            case 42: return 4.0;  // 工业吸尘器
            case 43: return 2.0;  // 分拣器
            case 45: return 0.8;  // 自动门
            case 46: return 1.2;  // 安全联锁门
            case 48: return 0.6;  // 车间台灯
            default: return 0.0;
        }
    }

    private static final Map<Integer, Map<String, String>> PROCESS = new HashMap<>();
    private static void put(int kind, String in, String out) {
        PROCESS.computeIfAbsent(kind, k -> new HashMap<>()).put(in, out);
    }

    static {
        // 粉碎轮：对撞双轮把矿石碾成碎石/砂（接 Pr2 破碎链）
        put(4, "minecraft:cobblestone", "starcoretech:pr2m_crushed_stone");
        put(4, "minecraft:stone", "starcoretech:pr2m_crushed_stone");
        put(4, "minecraft:raw_iron", "starcoretech:pr2m_iron_ore_concentrate");
        put(4, "starcoretech:pr2m_crushed_stone", "minecraft:sand");
        // 压制器：液压把金属锭压成板材/精密件
        put(8, "minecraft:iron_ingot", "starcoretech:pr2f_hot_rolled_plate");
        put(8, "starcoretech:t301a_steel_ingot", "starcoretech:pr2f_cold_rolled_coil");
        put(8, "starcoretech:pr2f_hot_rolled_plate", "starcoretech:b4c_casing_panel");
        put(8, "starcoretech:pr2f_cold_rolled_coil", "starcoretech:pr2f_tool_steel");
        // 笔刷 / 吸尘器：清扫回收
        put(7, "minecraft:sand", "starcoretech:pr2m_gravel");
        put(7, "starcoretech:pr2m_crushed_stone", "minecraft:clay_ball");
        put(42, "starcoretech:pr2m_crushed_stone", "minecraft:sand");
        // 装载漏斗 / 传送带漏斗 / 滑槽 / 滚筒：定量转运
        put(6, "starcoretech:pr2m_iron_ore_concentrate", "starcoretech:pr2f_pig_iron");
        put(26, "starcoretech:pr2m_crushed_stone", "starcoretech:pr2m_crushed_stone");
        put(49, "minecraft:cobblestone", "starcoretech:pr2m_crushed_stone");
        put(50, "starcoretech:pr2m_crushed_stone", "starcoretech:pr2m_gravel");
        // 机械摆臂：相邻工位接力
        put(30, "starcoretech:pr2f_steel_billet", "starcoretech:pr2f_heated_billet");
        put(30, "starcoretech:b4t_steel_shaft", "starcoretech:b4t_helical_gear");
        // 分拣器
        put(43, "starcoretech:pr2f_slag", "minecraft:cobblestone");
    }

    public int cycleTicks() { return (kind == 6 || kind == 26 || kind == 30 || kind == 49 || kind == 50) ? 20 : 40; }

    /** 读取相邻真实工程设备的读数（Pr3 / Pr2 / Beta 4 传动），无相邻设备则返回 null。 */
    private String neighborReading(ServerWorld sw, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockEntity be = sw.getBlockEntity(pos.offset(d));
            if (be instanceof Pr3WorkBlockEntity m && m != this) return m.statusLine();
            if (be instanceof com.owner.techdemo.pr2industry.entity.Pr2WorkBlockEntity m) return m.statusLine();
            if (be instanceof com.owner.techdemo.b4transmission.entity.B4WorkBlockEntity m) return m.statusLine();
        }
        return null;
    }

    /** 读取相邻转速（rad/s → RPM）与轴功率，供转速表/检修仪表使用。 */
    private double neighborRpm(ServerWorld sw, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (sw.getBlockEntity(pos.offset(d)) instanceof com.owner.techdemo.b4transmission.entity.B4MachineBlockEntity m
                    && m.lastRpm > 0) return m.lastRpm;
            if (sw.getBlockEntity(pos.offset(d)) instanceof Pr3WorkBlockEntity m && m != this && m.lastMetric > 0)
                return m.lastMetric;
        }
        return 0.0;
    }

    /** 扫描 12 格内全部 Pr2/Pr3/B4 设备，统计功率、运行数、累计产出与 OEE 近似。 */
    private int[] workshopScan(ServerWorld sw, BlockPos pos, boolean toggleAll) {
        int count = 0, running = 0;
        double totalKw = 0.0, done = 0.0;
        for (int dx = -12; dx <= 12; dx++)
            for (int dy = -4; dy <= 6; dy++)
                for (int dz = -12; dz <= 12; dz++) {
                    BlockEntity be = sw.getBlockEntity(pos.add(dx, dy, dz));
                    if (be instanceof Pr3WorkBlockEntity m && m.kind != 9 && m.kind != 5) {
                        count++;
                        if (m.enabled) running++;
                        totalKw += m.lastPowerKw;
                        done += m.processedCount;
                        if (toggleAll) m.toggle();
                    } else if (be instanceof com.owner.techdemo.pr2industry.entity.Pr2MachineBlockEntity m) {
                        count++;
                        if (m.enabled) running++;
                        totalKw += m.lastPowerKw;
                        done += m.processedCount;
                        if (toggleAll) m.toggle();
                    } else if (be instanceof com.owner.techdemo.b4transmission.entity.B4MachineBlockEntity m) {
                        count++;
                        if (m.enabled) running++;
                        totalKw += m.lastPowerKw;
                        done += m.processedCount;
                        if (toggleAll) m.toggle();
                    }
                }
        double availability = count <= 0 ? 0.0 : (double) running / count;
        double performance = totalKw <= 1e-6 ? 0.0 : Math.min(1.0, done / (count * 40.0));
        lastMetric = availability * performance; // OEE 近似 A × P
        lastPowerKw = totalKw;
        redstoneLevel = availability < 0.5 ? 15 : (int) Math.round(availability * 15);
        return new int[]{count, running, (int) done};
    }

    public void toggleWorkshop(ServerWorld sw, BlockPos pos) {
        workshopScan(sw, pos, true);
    }

    public void tick(World world, BlockPos pos) {
        if (pulseTicks > 0) {
            pulseTicks--;
            if (pulseTicks == 0) redstoneLevel = 0;
        }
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
            case 2, 3, 24 -> lastMetric = Pr3Mechanics.pulleyPullN(250.0,
                    kind == 3 || kind == 24 ? 2 : 1, Pr3Mechanics.ROPE_MU);
            case 0 -> lastMetric = Pr3Mechanics.ziplineSpeed(
                    Pr3Mechanics.ziplineAccel(18.0, Pr3Mechanics.ZIPLINE_MU), 24.0);
            case 4 -> {
                lastMetric = Pr3Mechanics.crushingForceN(Pr3Mechanics.STEEL_MU, Pr3Mechanics.CRUSH_FORCE);
                Pr3MachineBlockEntity.dumpHeat(sw, pos, 120.0);
            }
            case 8 -> {
                lastMetric = Pr3Mechanics.pressForceKn(Pr3Mechanics.PRESS_PRESSURE, Pr3Mechanics.PRESS_AREA);
                Pr3MachineBlockEntity.dumpHeat(sw, pos, 180.0);
                Pr3MachineBlockEntity.consumeFluid(sw, pos, "coolant", 5);
            }
            case 5, 32 -> {
                // 显示器 / 检修仪表：真实读取相邻工程设备读数
                String read = neighborReading(sw, pos);
                lastMetric = read != null ? 1.0 : 0.0;
                redstoneLevel = read != null ? 15 : 0;
            }
            case 9 -> workshopScan(sw, pos, false); // 车间管理器：真实扫描 12 格设备
            case 10, 12 -> {
                // 电梯：按轿厢货物 + 650 kg 乘客与对重差算真实曳引功率，并数垂直导轨层数
                double cargoKg = weighKg(sw, pos);
                int floors = 1;
                for (int dy = 1; dy <= 64; dy++) {
                    if (sw.getBlockState(pos.up(dy)).isOf(com.owner.techdemo.pr3kinetics.Pr3Blocks.ELEVATOR_RAIL)) floors++;
                    else break;
                }
                lastMetric = Pr3Mechanics.elevatorPowerKw(650.0 + cargoKg,
                        Pr3Mechanics.ELEVATOR_CW_KG, Pr3Mechanics.ELEVATOR_SPEED, Pr3Mechanics.ELEVATOR_EFF);
                redstoneLevel = Math.min(15, floors);
            }
            case 18 -> { if (pulseTicks == 0) redstoneLevel = 0; }
            case 19 -> {
                // 声响感应器：真检测 8 格内玩家移动噪声，按距离衰减算 dB SPL
                double maxPa = 0.0;
                for (PlayerEntity p : sw.getPlayers()) {
                    double r = Math.max(0.3, Math.sqrt(p.getBlockPos().getSquaredDistance(pos)));
                    if (r > 8.0) continue;
                    double speed = p.getVelocity().length();
                    if (speed < 0.01) continue;
                    double db = 52.0 + 20.0 * Math.log10(1.0 + speed * 6.0)
                            - Pr3Mechanics.distanceAttenuationDb(1.0, r);
                    maxPa = Math.max(maxPa, Pr3Mechanics.P0 * Math.pow(10.0, db / 20.0));
                }
                double db = Pr3Mechanics.soundLevelDb(maxPa);
                lastMetric = db;
                redstoneLevel = (int) Math.min(15, Math.max(0, Math.round((db - 40.0) / 4.0)));
            }
            case 21 -> lastMetric = Pr3Mechanics.winchTorqueNm(2500.0, Pr3Mechanics.WINCH_DRUM_R);
            case 33 -> lastMetric = neighborRpm(sw, pos); // 转速表：真读相邻轴 RPM
            case 34 -> {
                // 压力表：真读相邻流体网压力（kPa）
                double kpa = 0.0;
                for (Direction d : Direction.values()) {
                    BlockPos np = pos.offset(d);
                    if (com.owner.techdemo.fluid220b.Fluid220bBlocks.isFluid(sw.getBlockState(np).getBlock())) {
                        com.owner.techdemo.fluid220b.FluidGrid.Grid g = com.owner.techdemo.fluid220b.FluidGrid.at(sw, np);
                        if (g != null) kpa = Math.max(kpa, g.pressureAt(np));
                    }
                }
                lastMetric = kpa;
                redstoneLevel = (int) Math.min(15, Math.round(kpa / 30.0));
            }
            case 35 -> {
                double kg = weighKg(sw, pos);
                lastMetric = kg;
                redstoneLevel = (int) Math.min(15, Math.round(kg / 100.0));
            }
            case 40 -> lastMetric = Pr3Mechanics.soundLevelDb(0.63);
            case 41 -> {
                lastMetric = 95.0;
                Pr3MachineBlockEntity.dumpHeat(sw, pos, 60.0);
            }
            case 44 -> {
                // 机械计数器：真统计相邻容器库存件数
                int items = 0;
                for (Direction d : Direction.values()) {
                    if (sw.getBlockEntity(pos.offset(d)) instanceof net.minecraft.inventory.Inventory inv) {
                        for (int i = 0; i < inv.size(); i++) items += inv.getStack(i).getCount();
                    }
                }
                lastMetric = items + processedCount;
            }
            case 47 -> lastMetric = weighKg(sw, pos);
            default -> lastMetric = ratedKw();
        }
    }

    private static double weighKg(ServerWorld sw, BlockPos pos) {
        double kg = 0;
        for (Direction d : Direction.values()) {
            if (sw.getBlockEntity(pos.offset(d)) instanceof net.minecraft.inventory.Inventory inv) {
                for (int i = 0; i < inv.size(); i++) {
                    ItemStack s = inv.getStack(i);
                    if (!s.isEmpty()) kg += s.getCount() * 1.2;
                }
            }
        }
        return kg;
    }

    private void work(ServerWorld sw, BlockPos pos) {
        // 被动物流：漏斗/机械摆臂/滚筒/滑槽向前转运
        if (kind == 6 || kind == 26 || kind == 30 || kind == 49 || kind == 50 || kind == 43) {
            ItemStack s = getStack(0);
            if (!s.isEmpty() && pushOutput(s)) { s.decrement(1); processedCount++; }
            return;
        }
        // 气压喇叭：耗气发声，触发声响感应
        if (kind == 40) {
            Pr3MachineBlockEntity.consumeFluid(sw, pos, "air", 20);
            redstoneLevel = 15;
            processedCount++;
            return;
        }
        // 排气扇：抽热网热量
        if (kind == 41) {
            Pr3MachineBlockEntity.drawHeat(sw, pos, 45.0);
            processedCount++;
            return;
        }
        // 工业吸尘器：收回附近掉落物
        if (kind == 42) {
            var items = sw.getEntitiesByClass(net.minecraft.entity.ItemEntity.class,
                    new net.minecraft.util.math.Box(pos).expand(4.0), e -> e.isAlive());
            for (var e : items) {
                ItemStack s = e.getStack();
                if (pushOutput(s)) { e.discard(); processedCount++; if (processedCount % 8 == 0) break; }
            }
            return;
        }
        Map<String, String> table = PROCESS.get(kind);
        if (table == null || table.isEmpty()) return;
        ItemStack in = getStack(0);
        if (in.isEmpty()) return;
        String outId = table.get(idOf(in.getItem()));
        if (outId == null) return;
        Item out = item(outId);
        if (!pushOutput(new ItemStack(out))) return;
        in.decrement(1);
        processedCount++;
    }

    /** 右键交互：滑索、电梯、门铃、猫眼、仪表与车间总览。 */
    public void interact(PlayerEntity player, boolean sneaking) {
        String line = statusLine();
        switch (kind) {
            case 0 -> {
                double angle = 18.0;
                double a = Pr3Mechanics.ziplineAccel(angle, Pr3Mechanics.ZIPLINE_MU);
                double v = Pr3Mechanics.ziplineSpeed(a, 24.0);
                Direction d = player.getHorizontalFacing();
                player.setVelocity(d.getOffsetX() * Math.max(0.5, v * 0.35), 0.06,
                        d.getOffsetZ() * Math.max(0.5, v * 0.35));
                player.velocityModified = true;
                player.sendMessage(Text.literal("§b[滑索] §f沿索出发 | 倾角 " + angle + "° | 理论末端 "
                        + String.format("%.2f m/s", v) + " | 抵达动能 "
                        + String.format("%.2f kJ", Pr3Mechanics.ziplineEnergyKj(70.0, v))), false);
            }
            case 10, 14 -> {
                double cargoKg = world instanceof ServerWorld ? weighKg((ServerWorld) world, pos) : 0.0;
                double p = Pr3Mechanics.elevatorPowerKw(650.0 + cargoKg, Pr3Mechanics.ELEVATOR_CW_KG,
                        Pr3Mechanics.ELEVATOR_SPEED, Pr3Mechanics.ELEVATOR_EFF);
                player.setVelocity(player.getVelocity().x, sneaking ? -Pr3Mechanics.ELEVATOR_SPEED : Pr3Mechanics.ELEVATOR_SPEED,
                        player.getVelocity().z);
                player.velocityModified = true;
                player.sendMessage(Text.literal("§b[电梯] §f" + (sneaking ? "下行" : "上行")
                        + " 1.6 m/s | 载荷 " + String.format("%.0f kg", 650.0 + cargoKg)
                        + " | 曳引功率 " + String.format("%.2f kW", p)
                        + " | 平衡系数 " + String.format("%.2f",
                        Pr3Mechanics.balanceRatio(Pr3Mechanics.ELEVATOR_CW_KG, Pr3Mechanics.ELEVATOR_RATED_KG))), false);
            }
            case 18 -> {
                redstoneLevel = 15;
                pulseTicks = 40;
                if (world instanceof ServerWorld sw) {
                    for (PlayerEntity near : sw.getPlayers()) {
                        if (near.getBlockPos().getSquaredDistance(pos) < 144) {
                            near.sendMessage(Text.literal("§e[门铃] §f" + player.getName().getString()
                                    + " 在 " + pos.toShortString() + " 按响了门铃对讲器"), false);
                        }
                    }
                }
                player.sendMessage(Text.literal("§a[门铃] 已呼叫附近玩家并输出 2 秒红石脉冲"), false);
            }
            case 20 -> {
                Direction f = player.getHorizontalFacing().getOpposite();
                BlockPos ahead = pos.offset(f, 2);
                if (world != null) {
                    var ents = world.getEntitiesByClass(net.minecraft.entity.Entity.class,
                            new net.minecraft.util.math.Box(ahead).expand(2.0), x -> true);
                    StringBuilder sb = new StringBuilder("§b[猫眼] §f门外 " + ents.size() + " 个实体");
                    for (var e : ents.subList(0, Math.min(4, ents.size()))) {
                        sb.append(" | ").append(e.getName().getString());
                    }
                    player.sendMessage(Text.literal(sb.toString()), false);
                }
            }
            case 36 -> { toggle(); player.sendMessage(Text.literal("§b[拉绳开关] §f" + (enabled ? "已拉下（开）" : "已复位（关）")), false); }
            case 37 -> { toggle(); player.sendMessage(Text.literal("§b[配电开关盒] §f" + (enabled ? "已合闸" : "已断开")), false); }
            case 5, 32, 33, 34, 44 -> {
                String read = world instanceof ServerWorld ? neighborReading((ServerWorld) world, pos) : null;
                player.sendMessage(Text.literal(read != null ? "§b[仪表] §f相邻设备：" + read : "§7[仪表] 相邻无可读工程设备"), false);
            }
            case 9 -> {
                if (world instanceof ServerWorld sw) {
                    int[] s = workshopScan(sw, pos, false);
                    player.sendMessage(Text.literal("§b[车间管理器] §f设备 " + s[0] + " 台 §7| 运行 " + s[1]
                            + " §7| 总功率 §a" + String.format("%.1f kW", lastPowerKw)
                            + " §7| OEE≈§a" + String.format("%.1f%%", lastMetric * 100)
                            + " §7| 潜行右键统一启停"), false);
                }
            }
            default -> player.sendMessage(Text.literal(line), false);
        }
        markDirty();
    }

    @Override
    public String statusLine() {
        String label = LABELS[kind >= 0 && kind < LABELS.length ? kind : 0];
        return "§b[Pr3 机械] §f" + label + " §7| " + metricLine()
                + " §7| 功率 §f" + String.format("%.1f kW", lastPowerKw)
                + " §7| 累计 §f" + (int) processedCount;
    }

    private String metricLine() {
        return switch (kind) {
            case 2, 3, 24 -> "所需拉力 §a" + String.format("%.1f N", lastMetric);
            case 0 -> "末端速度 §a" + String.format("%.2f m/s", lastMetric);
            case 4 -> "破碎摩擦 §a" + String.format("%.2f kN", lastMetric / 1000.0);
            case 8 -> "压制力 §a" + String.format("%.1f kN", lastMetric);
            case 9 -> "OEE≈§a" + String.format("%.1f%%", lastMetric * 100);
            case 10, 12 -> "曳引功率 §a" + String.format("%.2f kW", lastMetric);
            case 33 -> "转速 §a" + String.format("%.1f RPM", lastMetric);
            case 19, 40 -> "声压级 §a" + String.format("%.1f dB", lastMetric);
            case 21 -> "绞盘扭矩 §a" + String.format("%.1f N·m", lastMetric);
            case 34 -> "表压 §a" + String.format("%.0f kPa", lastMetric);
            case 35, 47 -> "称重 §a" + String.format("%.1f kg", lastMetric);
            case 44 -> "计数 §a" + (int) lastMetric;
            default -> "读数 §a" + String.format("%.2f", lastMetric);
        };
    }

    private static final String[] LABELS = {
            "滑索", "滑索锚点", "定滑轮", "动滑轮", "粉碎轮", "显示器", "装载漏斗", "笔刷",
            "压制器", "车间管理器", "电梯轿厢", "电梯导轨", "电梯驱动主机", "电梯配重",
            "电梯呼叫面板", "电梯门", "钩子", "系绳", "门铃对讲器", "声响感应器", "猫眼",
            "绳索绞盘", "绳索卷筒", "铸铁配重块", "滑轮组", "吊钩", "传送带漏斗", "抽屉",
            "工具架", "蓝图板", "机械摆臂", "折叠梯", "检修仪表", "转速表", "压力表",
            "称重传感器", "拉绳开关", "配电开关盒", "工业指示灯", "警示灯", "气压喇叭",
            "排气扇", "工业吸尘器", "物品分拣器", "机械计数器", "自动门", "安全联锁门",
            "地台秤", "车间台灯", "无动力滚筒", "滑槽", "绳梯"
    };
}
