package com.owner.techdemo.pr4media.entity;

import com.owner.techdemo.pr4media.Pr4BlockEntities;
import com.owner.techdemo.pr4media.Pr4Blocks;
import com.owner.techdemo.pr4media.Pr4Mechanics;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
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
 * 1.3 Prerelease 4 — 64 工位真实逻辑：影像拍摄/冲洗/扫描、光盘刻录/读取/复制、
 * 电子公式计算器（递归下降求值）、14 种矿石、绿石电路、7 态运行状态机。
 */
public final class Pr4WorkBlockEntity extends Pr4MachineBlockEntity {

    public final int kind;
    public String expression = "42*9.80665+sqrt(2)*pi";
    private static final String[] PRESET_FORMULAS = {
            "42*9.80665+sqrt(2)*pi",
            "P=tau*omega: 42*(2*pi*600/60)",
            "E=0.5*I*omega^2: 0.5*3.76*(2*pi*600/60)^2",
            "Bond: 10*12.7*(1/sqrt(12000)-1/sqrt(250000))",
            "FOV=2*atan(36/(2*35)) in deg: 2*atan(36/70)*180/pi",
            "EV100=log2((2.8^2)/(1/125))",
            "GS capacitor: 0.5*0.0022*48^2",
            "f_c=1/(2*pi*120*0.0022)"
    };

    public Pr4WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(Pr4BlockEntities.WORK, pos, state, 9);
        this.kind = kind;
    }

    private static Item item(String id) { return Registries.ITEM.get(new Identifier(id)); }
    private static String idOf(Item item) {
        Identifier id = Registries.ITEM.getId(item);
        return id.getNamespace() + ":" + id.getPath();
    }

    @Override
    protected double ratedKw() {
        if (kind >= 30 && kind <= 43) return 0.0; // 矿石
        if (kind >= 62) return 1.2;               // 状态监测
        if (kind == 0 || kind == 3 || kind == 4 || kind == 5 || kind == 10 || kind == 12 || kind == 26 || kind == 28)
            return 0.4;
        if (kind == 46 || kind == 47 || kind == 60) return 12.0;
        if (kind == 24) return 0.8;
        return 2.5;
    }

    private static final Map<Integer, Map<String, String>> PROCESS = new HashMap<>();
    private static void put(int kind, String in, String out) {
        PROCESS.computeIfAbsent(kind, k -> new HashMap<>()).put(in, out);
    }

    static {
        // 影像冲洗与印相
        put(2, "starcoretech:pr4_photo_negative", "starcoretech:pr4_photo_print");
        put(7, "starcoretech:pr4_memory_card", "starcoretech:pr4_photo_print");
        put(8, "starcoretech:pr4_photo_print", "starcoretech:pr4_burned_disc");
        put(9, "starcoretech:pr4_photo_print", "starcoretech:pr4_photo_negative");
        // 光盘刻录 / 复制 / 修复
        put(14, "starcoretech:pr4_blank_cd", "starcoretech:pr4_burned_disc");
        put(14, "starcoretech:pr4_blank_dvd", "starcoretech:pr4_burned_disc");
        put(14, "starcoretech:pr4_blank_bd", "starcoretech:pr4_burned_disc");
        put(16, "starcoretech:pr4_burned_disc", "starcoretech:pr4_burned_disc");
        put(19, "starcoretech:pr4_burned_disc", "starcoretech:pr4_burned_disc");
        // 公式打印
        put(29, "starcoretech:pr4_formula_card", "starcoretech:pr4_photo_paper");
        // 绿石材料深加工
        put(44, "starcoretech:pr4_gs_dust_refined", "starcoretech:pr4_gs_module");
        put(52, "starcoretech:pr4_gs_wafer", "starcoretech:pr4_gs_core");
        put(60, "starcoretech:pr4_gs_coil", "starcoretech:pr4_gs_module");
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient) return;
        ServerWorld sw = (ServerWorld) world;
        if (maintenance) { setState(Pr4Mechanics.State.MAINTENANCE); lastPowerKw = 0; return; }
        if (!enabled) { setState(Pr4Mechanics.State.OFFLINE); lastPowerKw = 0; return; }
        updateMetrics(sw, pos);
        boolean needsPower = ratedKw() > 0;
        boolean ready = !needsPower || gridReady();
        boolean hasInput = !inventory.isEmpty();
        double load = ratedKw() > 0 ? lastPowerKw / ratedKw() : 0.0;
        setState(Pr4Mechanics.evaluate(true, ready, hasInput, load, lastTempC));
        if (!ready) { lastPowerKw = 0; return; }
        lastPowerKw = ratedKw();
        if (progress < 40) { progress++; return; }
        progress = 0;
        work(sw, pos);
        markDirty();
    }

    private void updateMetrics(ServerWorld sw, BlockPos pos) {
        switch (kind) {
            case 0, 10, 12 -> {
                lastMetric = Pr4Mechanics.exposureEvIso(Pr4Mechanics.F_NUMBER,
                        Pr4Mechanics.SHUTTER_S, Pr4Mechanics.ISO);
                lastDetail = String.format("EV %.2f | FOV %.1f°",
                        lastMetric, Pr4Mechanics.fovDeg(Pr4Mechanics.SENSOR_W_MM, Pr4Mechanics.FOCAL_MM));
            }
            case 14 -> lastMetric = Pr4Mechanics.burnSeconds(Pr4Mechanics.CD_MB, Pr4Mechanics.CD_52X_MBS);
            case 15, 17, 22, 23 -> lastMetric = Pr4Mechanics.arealDensityMbIn2(Pr4Mechanics.BD_MB);
            case 24 -> lastDetail = Pr4Mechanics.calculate(expression);
            case 44, 45 -> lastMetric = Pr4Mechanics.capacitorEnergyKj(
                    Pr4Mechanics.GS_CAPACITANCE_F, Pr4Mechanics.GS_VOLTAGE_V);
            case 46, 47 -> {
                lastMetric = Pr4Mechanics.GS_VOLTAGE_V * Pr4Mechanics.GS_VOLTAGE_V / Pr4Mechanics.GS_RESISTANCE_OHM
                        * Pr4Mechanics.GS_EFFICIENCY;
                Pr4MachineBlockEntity.dumpHeat(sw, pos, 60.0);
            }
            case 48 -> lastMetric = Pr4Mechanics.gainDb(8.0);
            case 49 -> lastMetric = Pr4Mechanics.rcCutoffHz(Pr4Mechanics.GS_RESISTANCE_OHM, Pr4Mechanics.GS_CAPACITANCE_F);
            case 50 -> lastMetric = Pr4Mechanics.lcResonanceHz(Pr4Mechanics.GS_INDUCTANCE_H, Pr4Mechanics.GS_CAPACITANCE_F);
            case 56 -> lastMetric = Pr4Mechanics.lensFocalMm(Pr4Mechanics.GS_REFRACTIVE_INDEX, 120.0, -120.0);
            case 60 -> lastMetric = Pr4Mechanics.transformerRatio(10, 40) * Pr4Mechanics.GS_VOLTAGE_V;
            case 62, 63 -> lastMetric = scanStates(sw, pos);
            default -> lastMetric = ratedKw();
        }
    }

    /** 扫描 12 格内全部 Pr2/Pr3/Pr4/B4 设备状态，返回运行数，并把过载率写入 lastTempC。 */
    private int scanStates(ServerWorld sw, BlockPos pos) {
        int total = 0, running = 0, alarm = 0;
        for (int dx = -12; dx <= 12; dx++)
            for (int dy = -4; dy <= 6; dy++)
                for (int dz = -12; dz <= 12; dz++) {
                    BlockEntity be = sw.getBlockEntity(pos.add(dx, dy, dz));
                    Pr4Mechanics.State st = null;
                    if (be instanceof Pr4MachineBlockEntity m) st = m.runtimeState;
                    else if (be instanceof com.owner.techdemo.pr3kinetics.entity.Pr3WorkBlockEntity m)
                        st = m.enabled ? Pr4Mechanics.State.RUNNING : Pr4Mechanics.State.OFFLINE;
                    else if (be instanceof com.owner.techdemo.pr2industry.entity.Pr2MachineBlockEntity m)
                        st = m.enabled ? Pr4Mechanics.State.RUNNING : Pr4Mechanics.State.OFFLINE;
                    else if (be instanceof com.owner.techdemo.b4transmission.entity.B4MachineBlockEntity m)
                        st = m.enabled ? Pr4Mechanics.State.RUNNING : Pr4Mechanics.State.OFFLINE;
                    if (st != null) {
                        total++;
                        if (st == Pr4Mechanics.State.RUNNING) running++;
                        if (st == Pr4Mechanics.State.OVERLOAD || st == Pr4Mechanics.State.OVERHEAT) alarm++;
                    }
                }
        lastTempC = alarm;
        lastDetail = "运行 " + running + "/" + total + " | 报警 " + alarm;
        return alarm > 0 ? 15 : (total == 0 ? 0 : Math.round(running * 15.0f / total));
    }

    private void work(ServerWorld sw, BlockPos pos) {
        Map<String, String> table = PROCESS.get(kind);
        if (table == null || table.isEmpty()) return;
        ItemStack in = getStack(0);
        if (in.isEmpty()) return;
        String outId = table.get(idOf(in.getItem()));
        if (outId == null) return;
        ItemStack out = new ItemStack(item(outId));
        // 相片/光盘携带来源数据 NBT（影像内容、容量、刻录速度等）
        if (outId.endsWith("pr4_photo_print") || outId.endsWith("pr4_photo_negative")) {
            NbtCompound tag = out.getOrCreateNbt();
            tag.putString("photo_scene", lastDetail.isEmpty() ? "工业厂区·曝光 " + String.format("%.2f", Pr4Mechanics.exposureEv(2.8, 1.0 / 125.0)) : lastDetail);
            tag.putInt("photo_variant", Math.floorMod(pos.getX() * 31 + pos.getZ() * 17 + (int) processedCount, 16));
            tag.putDouble("photo_ev", Pr4Mechanics.exposureEvIso(Pr4Mechanics.F_NUMBER, Pr4Mechanics.SHUTTER_S, Pr4Mechanics.ISO));
        } else if (outId.endsWith("pr4_burned_disc")) {
            NbtCompound tag = out.getOrCreateNbt();
            String inId = idOf(in.getItem());
            double cap = inId.endsWith("blank_bd") ? Pr4Mechanics.BD_MB
                    : inId.endsWith("blank_dvd") ? Pr4Mechanics.DVD_MB : Pr4Mechanics.CD_MB;
            double speed = inId.endsWith("blank_bd") ? Pr4Mechanics.BD_4X_MBS
                    : inId.endsWith("blank_dvd") ? Pr4Mechanics.DVD_16X_MBS : Pr4Mechanics.CD_52X_MBS;
            tag.putDouble("disc_capacity_mb", cap);
            tag.putDouble("disc_burn_seconds", Pr4Mechanics.burnSeconds(cap, speed));
            tag.putString("disc_label", "SCT-" + (int) processedCount);
            if (in.getNbt() != null && in.getNbt().contains("photo_scene"))
                tag.putString("disc_data", in.getNbt().getString("photo_scene"));
        }
        if (!pushOutput(out)) return;
        in.decrement(1);
        processedCount++;
    }

    /** 右键交互：拍照、公式计算、光盘读盘、状态监控、维护切换。 */
    public void interact(PlayerEntity player, boolean sneaking) {
        switch (kind) {
            case 0 -> {
                String biome = player.getWorld().getBiome(player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("plains");
                double ev = Pr4Mechanics.exposureEvIso(Pr4Mechanics.F_NUMBER, Pr4Mechanics.SHUTTER_S,
                        Pr4Mechanics.ISO);
                int variant = Math.floorMod(biome.hashCode() + player.getBlockPos().getX(), 16);
                ItemStack photo = new ItemStack(item("starcoretech:pr4_photo_print"));
                NbtCompound tag = photo.getOrCreateNbt();
                tag.putString("photo_scene", biome + " @ " + player.getBlockPos().toShortString());
                tag.putDouble("photo_ev", ev);
                tag.putInt("photo_variant", variant);
                lastDetail = biome + " | EV " + String.format("%.2f", ev);
                if (pushOutput(photo)) processedCount++;
                player.sendMessage(Text.literal("§b[相机] §f拍摄完成：" + lastDetail
                        + " §7| 视场角 " + String.format("%.1f°",
                        Pr4Mechanics.fovDeg(Pr4Mechanics.SENSOR_W_MM, Pr4Mechanics.FOCAL_MM))
                        + " §7| 相片图案 #" + variant), false);
            }
            case 24 -> player.sendMessage(Text.literal("§b[电子公式计算器] §f" + expression + " "
                    + Pr4Mechanics.calculate(expression)), false);
            case 25 -> {
                // 公式键盘：循环预设公式并写入相邻计算器
                int idx = ((int) processedCount) % PRESET_FORMULAS.length;
                String expr = PRESET_FORMULAS[idx];
                for (Direction d : Direction.values()) {
                    if (world != null && world.getBlockEntity(pos.offset(d)) instanceof Pr4WorkBlockEntity m && m.kind == 24) {
                        m.expression = expr;
                        m.lastDetail = Pr4Mechanics.calculate(expr);
                        m.markDirty();
                    }
                }
                expression = expr;
                processedCount++;
                player.sendMessage(Text.literal("§b[公式键盘] §f载入 " + expr + " " + Pr4Mechanics.calculate(expr)), false);
            }
            case 14, 15, 16 -> {
                ItemStack disc = getStack(0);
                NbtCompound tag = disc.getNbt();
                if (tag != null && tag.contains("disc_capacity_mb")) {
                    player.sendMessage(Text.literal("§b[光盘] §f标签 " + tag.getString("disc_label")
                            + " §7| 容量 " + String.format("%.0f MB", tag.getDouble("disc_capacity_mb"))
                            + " §7| 刻录耗时 " + String.format("%.1f s", tag.getDouble("disc_burn_seconds"))
                            + (tag.contains("disc_data") ? " §7| 数据 " + tag.getString("disc_data") : "")), false);
                } else {
                    player.sendMessage(Text.literal("§b[光盘] §f空白盘或已刻录 CD/DVD/BD：" + statusLine()), false);
                }
            }
            case 62, 63 -> {
                scanStates((ServerWorld) world, pos);
                player.sendMessage(Text.literal("§b[状态监控] §f" + lastDetail
                        + " §7| 潜行右键切换相邻设备维护模式"), false);
                if (sneaking) {
                    for (Direction d : Direction.values()) {
                        if (world.getBlockEntity(pos.offset(d)) instanceof Pr4MachineBlockEntity m) {
                            m.maintenance = !m.maintenance;
                            m.markDirty();
                        }
                    }
                }
            }
            default -> player.sendMessage(Text.literal(statusLine()
                    + (lastDetail.isEmpty() ? "" : " §7| " + lastDetail)), false);
        }
        markDirty();
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("expression", expression);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("expression")) expression = nbt.getString("expression");
    }

    @Override
    public String statusLine() {
        String label = LABELS[kind >= 0 && kind < LABELS.length ? kind : 0];
        return runtimeState.color + "[" + runtimeState.label + "] §r§f" + label
                + " §7| " + lastDetail
                + " §7| 功率 §f" + String.format("%.1f kW", lastPowerKw)
                + " §7| 状态红石 §f" + Pr4Mechanics.stateSignal(runtimeState);
    }

    private static final String[] LABELS = {
            "数码相机", "摄影棚", "暗房冲洗台", "相框", "相册", "照片墙", "幻灯机", "数码印相机",
            "相片扫描仪", "相片标注台", "光学实验台", "镜片研磨机", "照度计", "展厅屏",
            "光盘刻录机", "光盘读取器", "光盘复制机", "光盘库", "光盘贴标机", "光盘修复机",
            "激光拾取头", "光盘阵列柜", "数据校验台", "归档服务器",
            "电子公式计算器", "公式键盘", "公式显示屏", "单位换算台", "工程常数铭牌", "公式打印机",
            "铝土矿", "锂辉石矿", "钨锰铁矿", "钛铁矿", "铬铁矿", "镍黄铁矿", "闪锌矿",
            "磷块岩", "钾盐矿", "岩盐矿", "石英矿", "软锰矿", "稀土矿", "石墨矿",
            "绿石电容", "绿石蓄电池", "绿石发电机", "绿石涡轮", "绿石放大器", "绿石滤波器",
            "绿石振荡器", "绿石时钟分频器", "绿石算术逻辑单元", "绿石存储器", "绿石总线",
            "绿石导管", "绿石透镜", "绿石棱镜", "绿石晶体", "绿石电感", "绿石变压器", "绿石中继站",
            "运行状态监测仪", "状态信标"
    };
}
