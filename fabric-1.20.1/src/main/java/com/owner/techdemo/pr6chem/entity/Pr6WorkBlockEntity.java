package com.owner.techdemo.pr6chem.entity;

import com.owner.techdemo.pr6chem.ChemElements;
import com.owner.techdemo.pr6chem.ChemMechanics;
import com.owner.techdemo.pr6chem.ChemReactions;
import com.owner.techdemo.pr6chem.Pr6BlockEntities;
import com.owner.techdemo.pr6chem.Pr6Ssaa;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 1.3 Prerelease 6 — 32 工位真实逻辑：
 * 矿石筛网 / 传动粉碎轮 / 粗盐→细盐全工艺 / 化学合成与滴定 / 元素周期表 /
 * 工业打印机 / SSAA 邮件报警与报表 / 待办看板。
 */
public final class Pr6WorkBlockEntity extends Pr6MachineBlockEntity {

    public final int kind;
    public long lastMailAt = 0;

    private static final String M = "starcoretech:";
    private static final Map<Integer, Map<String, String>> PROCESS = new HashMap<>();
    private static void put(int kind, String in, String out) {
        PROCESS.computeIfAbsent(kind, k -> new HashMap<>()).put(in, out);
    }

    static {
        // 矿石筛网与传动粉碎轮
        put(0, M + "pr4_raw_rocksalt", M + "pr6i_ore_concentrate");
        put(0, M + "pr4_raw_lithium", M + "pr6i_ore_concentrate");
        put(0, M + "pr4_raw_bauxite", M + "pr6i_ore_concentrate");
        put(0, M + "pr4_raw_tungsten", M + "pr6i_ore_concentrate");
        put(1, M + "pr6i_ore_concentrate", M + "pr6i_ore_concentrate");
        put(2, M + "pr6i_ore_tailings", M + "pr6i_ore_concentrate");
        put(3, M + "pr6i_ore_concentrate", M + "pr6i_coarse_salt");
        put(3, M + "pr4_raw_rocksalt", M + "pr6i_coarse_salt");
        // 粗盐提取细盐完整链
        put(4, M + "pr6i_coarse_salt", M + "pr6i_brine");
        put(5, M + "pr6i_brine", M + "pr6i_brine");
        put(6, M + "pr6i_brine", M + "pr6i_filtered_brine");
        put(7, M + "pr6i_filtered_brine", M + "pr6i_fine_salt");
        put(8, M + "pr6i_fine_salt", M + "pr6i_fine_salt");
        put(9, M + "pr6i_fine_salt", M + "pr6i_refined_salt");
        put(10, M + "pr6i_refined_salt", M + "pr6i_refined_salt");
        put(11, M + "pr6i_refined_salt", M + "pr6i_refined_salt");
        // 完整化学系统
        put(12, M + "pr6i_refined_salt", M + "pr6i_caustic_soda");
        put(12, M + "pr6i_hcl", M + "pr6i_soda_ash");
        put(13, M + "pr6i_hcl", M + "pr6i_reaction_kit");
        put(14, M + "pr6i_hcl", M + "pr6i_element_card");
        put(15, M + "pr6i_filtered_brine", M + "pr6i_caustic_soda");
        put(16, M + "pr6i_hcl", M + "pr6i_chlorine");
        put(17, M + "pr6i_chlorine", M + "pr6i_hydrogen");
        put(18, M + "pr6i_brine", M + "pr6i_refined_salt");
        put(19, M + "pr6i_brine", M + "pr6i_filtered_brine");
        put(20, M + "pr6i_element_card", M + "pr6i_element_card");
        put(21, M + "pr6i_reaction_kit", M + "pr6i_element_card");
        // 打印机 / SSAA / 待办
        put(22, M + "pr6i_csv_disc", M + "pr6i_printed_report");
        put(22, M + "pr6i_element_card", M + "pr6i_printed_report");
        put(23, M + "pr6i_printed_report", M + "pr6i_csv_disc");
        put(24, M + "pr6i_printed_report", M + "pr6i_csv_disc");
        put(25, M + "pr6i_csv_disc", M + "pr6i_csv_disc");
        put(26, M + "pr6i_csv_disc", M + "pr6i_printed_report");
        put(27, M + "pr6i_printed_report", M + "pr6i_csv_disc");
        put(28, M + "pr6i_printed_report", M + "pr6i_printed_report");
        put(29, M + "pr6i_printed_report", M + "pr6i_csv_disc");
        put(30, M + "pr6i_element_card", M + "pr6i_printed_report");
        put(31, M + "pr6i_hcl", M + "pr6i_reaction_kit");
    }

    public Pr6WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(Pr6BlockEntities.WORK, pos, state, 9);
        this.kind = kind;
    }

    private static Item item(String id) { return Registries.ITEM.get(new Identifier(id)); }
    private static String idOf(Item it) {
        Identifier id = Registries.ITEM.getId(it);
        return id.getNamespace() + ":" + id.getPath();
    }

    @Override
    protected double ratedKw() {
        return switch (kind) {
            case 20, 28 -> 0.4;   // 元素周期表展台 / 待办看板
            case 14, 13, 29 -> 0.8;
            case 7, 15, 19 -> 18.0;
            case 3 -> 13.2;       // 传动粉碎轮
            case 24, 25, 26, 27 -> 1.2;
            case 31 -> 0.0;
            default -> 4.5;
        };
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient || !enabled) { lastPowerKw = 0; return; }
        ServerWorld sw = (ServerWorld) world;
        computeMetric(sw, pos);

        // SSAA 报警/报表：按 60 秒节流，避免刷屏
        if ((kind == 24 || kind == 27) && processedCount > 0 && lastMetric >= 99.0
                && System.currentTimeMillis() - lastMailAt > 60_000L) {
            lastMailAt = System.currentTimeMillis();
            String rcpt = recipient.isEmpty() ? null : recipient;
            if (kind == 24) {
                Pr6Ssaa.sendAlert("pr6_mail_alert @ " + pos.toShortString(),
                        statusLine(), rcpt);
            } else {
                Pr6Ssaa.sendDelayedReport("Pr6 批量产线日报 " + pos.toShortString(),
                        "station,metric,processed\npr6_bulk_report_machine,"
                                + String.format(Locale.ROOT, "%.2f", lastMetric) + "," + (int) processedCount + "\n",
                        5000L, rcpt);
            }
            markDirty();
        }

        Map<String, String> map = PROCESS.get(kind);
        if (map == null) return;
        ItemStack in = getStack(0);
        String outId = in.isEmpty() ? null : map.get(idOf(in.getItem()));
        if (outId == null) { progress = 0; lastPowerKw = 0; return; }
        lastPowerKw = ratedKw();
        if (kind >= 4 && kind <= 19) {
            Pr6MachineBlockEntity.consumeFluid(sw, pos, "water", 30);
            Pr6MachineBlockEntity.dumpHeat(sw, pos, lastPowerKw * 0.15);
        }
        if (progress++ >= 80) {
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

    private void computeMetric(ServerWorld sw, BlockPos pos) {
        switch (kind) {
            case 0 -> {
                lastMetric = ChemMechanics.screenThroughputTh(ChemMechanics.SCREEN_AREA_M2, 0.45, 1650.0, 0.88);
                lastDetail = String.format(Locale.ROOT, "20目 %.3f mm | 效率 %.1f%%",
                        ChemMechanics.meshToMm(20), ChemMechanics.screeningEfficiencyPct(1000, 912));
            }
            case 1 -> {
                lastMetric = ChemMechanics.meshToMm(60);
                lastDetail = String.format(Locale.ROOT, "60目 | 效率 %.1f%%", ChemMechanics.screeningEfficiencyPct(1000, 964));
            }
            case 2 -> { lastMetric = 8.4; lastDetail = "滚筒转速 rpm"; }
            case 3 -> {
                lastMetric = ChemMechanics.wheelPowerKw(ChemMechanics.CRUSH_TORQUE_NM, ChemMechanics.CRUSH_RPM);
                lastDetail = String.format(Locale.ROOT, "v=%.2f m/s | F=%.1f kN | 邦德 %.2f kWh/t",
                        ChemMechanics.wheelSpeedMs(ChemMechanics.CRUSH_RPM, ChemMechanics.CRUSH_WHEEL_R_M),
                        ChemMechanics.crushForceN(ChemMechanics.CRUSH_MU, ChemMechanics.CRUSH_NORMAL_N) / 1000.0,
                        ChemMechanics.bondKwhT(12.7, 1800, 25000));
            }
            case 4 -> {
                lastTempC = 20.0;
                lastMetric = ChemMechanics.naclSolubility(lastTempC);
                lastDetail = "g NaCl / 100 g H2O";
            }
            case 5 -> { lastMetric = ChemMechanics.RHO_BRINE; lastDetail = "kg/m³ 饱和盐水"; }
            case 6 -> { lastMetric = 99.4; lastDetail = "% 除杂率"; }
            case 7 -> {
                lastMetric = ChemMechanics.evaporationKw(0.042);
                lastTempC = 104.5;
                lastDetail = "kW 蒸发负荷";
            }
            case 8 -> { lastMetric = 1250.0; lastDetail = "g 分离因数"; }
            case 9 -> { lastMetric = 98.5; lastTempC = 110.0; lastDetail = "% 干基纯度"; }
            case 10 -> { lastMetric = 60.0; lastDetail = "目 细盐分级"; }
            case 11 -> { lastMetric = 1200.0; lastDetail = "kg 库容"; }
            case 12 -> {
                lastTempC = 85.0;
                lastMetric = ChemReactions.byName("氯碱电解").theoreticalProductG("NaCl", 1000, "NaOH");
                lastDetail = "g NaOH / 1 kg NaCl 理论";
            }
            case 13 -> { lastMetric = ChemMechanics.ph(0.001); lastDetail = "0.001 mol/L HCl"; }
            case 14 -> {
                lastMetric = ChemMechanics.neutralizePh(0.1, 0.08, 1, 1);
                lastDetail = "pH 中和终点 | 缓冲 " + String.format(Locale.ROOT, "%.2f", ChemMechanics.bufferPh(4.76, 0.1, 0.1));
            }
            case 15 -> {
                lastMetric = ChemMechanics.electrolysisMassG(1200, 3600, 40.0, 1);
                lastDetail = "g NaOH/h @ 1.2 kA 法拉第";
            }
            case 16 -> { lastMetric = ChemMechanics.gasVolumeM3(1, 298.15, 101.325); lastDetail = "m³/mol 理想气体"; }
            case 17 -> { lastMetric = 50.0; lastDetail = "m³ 储气柜"; }
            case 18 -> {
                lastMetric = ChemMechanics.boilingElevationK(2, 5.4, ChemMechanics.KB_BOIL_WATER);
                lastDetail = "K 沸点升高";
            }
            case 19 -> {
                lastMetric = ChemMechanics.raoultPressureKpa(0.92, 101.325);
                lastDetail = "kPa Raoult 蒸气压";
            }
            case 20 -> { lastMetric = 118; lastDetail = "IUPAC 元素"; }
            case 21 -> { lastMetric = 25; lastDetail = "条配平方程式"; }
            case 22, 29, 30 -> { lastMetric = 1; lastDetail = "打印完成"; }
            case 23 -> lastDetail = "CSV 报表归档";
            case 24 -> lastMetric = 99.6; // 阈值触发报警邮件
            case 25 -> { lastMetric = com.owner.smtpapi.SmtpApi.getPending().size(); lastDetail = "SSAA 待发队列"; }
            case 26 -> lastDetail = "HTML 模板就绪";
            case 27 -> lastMetric = 99.6;
            case 28 -> lastDetail = "待办 " + com.owner.techdemo.pr6chem.Pr6Todo.load().size() + " 项";
            case 31 -> { lastMetric = 45.0; lastDetail = "L/min 洗眼喷淋"; }
            default -> lastMetric = ratedKw();
        }
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putLong("lastMailAt", lastMailAt);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        lastMailAt = nbt.getLong("lastMailAt");
    }

    public String statusLine() {
        String unit = switch (kind) {
            case 0, 1 -> " t/h";
            case 3, 7 -> " kW";
            case 4 -> " g/100g";
            case 5 -> " kg/m³";
            case 6, 9, 24, 27 -> " %";
            case 12, 15 -> " g/h";
            case 14 -> " pH";
            case 16 -> " m³/mol";
            case 19 -> " kPa";
            case 20 -> " 元素";
            case 25 -> " 封";
            default -> "";
        };
        String name = Registries.BLOCK.getId(getCachedState().getBlock()).getPath();
        return "§b[Pr6 " + (kind < 4 ? "筛分" : kind < 12 ? "制盐" : kind < 22 ? "化学" : "SSAA/打印") + "] §f" + name
                + " §7| 指标 §a" + String.format(Locale.ROOT, "%.2f", lastMetric) + unit
                + " §7| 功率 §e" + String.format(Locale.ROOT, "%.2f kW", lastPowerKw)
                + (lastDetail.isEmpty() ? "" : " §7| " + lastDetail)
                + " §7| " + (enabled ? "§a运行" : "§7停机") + " §7| 累计 §f" + (int) processedCount;
    }

    /** 右键交互：普通右键看实时 SI 指标（打印机/警报/周期表额外触发功能），潜行右键启停。 */
    public void interact(PlayerEntity player, boolean sneaking, World world, BlockPos pos) {
        if (sneaking) {
            toggle();
            player.sendMessage(Text.literal("§b[Pr6] " + (enabled ? "§a已启用" : "§7已停机")), false);
            return;
        }
        player.sendMessage(Text.literal(statusLine()), false);
        String rcpt = recipient.isEmpty() ? null : recipient;
        switch (kind) {
            case 20 -> {
                // 元素周期表展台：客户端键位/命令提示（GUI 由 SctClient 的 P 键打开）
                player.sendMessage(Text.literal("§b[元素周期表] §f118 种 IUPAC 元素 | 按 §nY§f 打开完整周期表交互界面"), false);
            }
            case 22 -> {
                String csv = "station,metric,processed,detail\npr6_industrial_printer,"
                        + String.format(Locale.ROOT, "%.2f", lastMetric) + "," + (int) processedCount + ","
                        + "\"" + lastDetail.replace("\"", "'") + "\"\n";
                Pr6Ssaa.sendReport("Pr6 工业打印报表 " + pos.toShortString(), csv, rcpt);
                player.sendMessage(Text.literal("§a[打印机] 已生成 CSV 报表并经 SSAA 异步投递"), false);
            }
            case 24 -> {
                Pr6Ssaa.sendAlert("pr6_mail_alert @ " + pos.toShortString(), statusLine(), rcpt);
                player.sendMessage(Text.literal("§a[邮件警报器] 已通过 SSAA 高优先级队列发送报警邮件"), false);
            }
            case 25 -> {
                for (String l : Pr6Ssaa.statsLines()) player.sendMessage(Text.literal(l), false);
            }
            case 26 -> {
                Pr6Ssaa.sendChemistryReport(rcpt);
                player.sendMessage(Text.literal("§a[模板工作站] 已发送化学系统 HTML 校核报表"), false);
            }
            case 28 -> {
                for (String l : com.owner.techdemo.pr6chem.Pr6Todo.summaryLines())
                    player.sendMessage(Text.literal(l), false);
                player.sendMessage(Text.literal("§7按 §nT§7 打开待办清单界面"), false);
            }
            default -> {}
        }
    }
}
