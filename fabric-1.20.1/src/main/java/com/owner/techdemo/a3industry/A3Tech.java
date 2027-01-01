package com.owner.techdemo.a3industry;

import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.PersistentState;

import java.util.Arrays;

/**
 * 1.3 Alpha 3 — StarCore Tech 独有科技树（世界级持久化）。
 *
 * 与旧版 1.2 「研究台」完全独立：本科技树是 1.3 四网工业化进程的专属分支，
 * 以「研究点 RP」+「企业币」双重门控，RP 只能由研究装置真实消耗市电生成，
 * 不可凭空获得；装配配方与载具总装严格校验前置科技。
 */
public final class A3Tech extends PersistentState {

    public static final String KEY = "starcoretech_a3_tech";
    public static final int COUNT = 32; // Alpha 3 首发 8 + Alpha 4 航天 4 + Alpha 5 深空 4 + Alpha 6 半导体 4 + Beta 1 闭环 4 + Beta 2 数字孪生 4 + Beta 4 机械传动 4

    public static final String[] IDS = {
            "a3i_precision", "a3i_combustion", "a3i_magneto", "a3i_metallurgy",
            "a3i_antigrav", "a3i_avionics", "a3i_fusioncell", "a3i_quantum",
            "a4s_cryo", "a4s_propulsion", "a4s_guidance", "a4s_orbital",
            "a5d_fusion", "a5d_isotope", "a5d_lifesupport", "a5d_deepspace",
            "a6s_litho", "a6s_cleanroom", "a6s_fab", "a6s_hpc",
            "b1i_mes", "b1i_automation", "b1i_hpc_sched", "b1i_energy_loop",
            "b2t_sensing", "b2t_twin", "b2t_spc", "b2t_opcua",
            "b4t_shaft", "b4t_gearbox", "b4t_steam", "b4t_casing"
    };
    public static final String[] NAMES = {
            "绿石精密传动", "高压内燃动力", "磁流体耦合", "分子级航空冶金",
            "反重力升力场", "惯性导航与飞控", "微型聚变电芯", "量子总装总线",
            "低温推进与深冷储存", "拉瓦尔喷管与液体火箭发动机", "惯性制导与轨道入轨控制", "卫星平台与轨道工业",
            "磁约束 D-T 聚变堆", "重水分离与同位素增殖", "闭环生命维持与深空通信", "离子推进与深空探测",
            "EUV 光刻与多重曝光", "ISO 洁净室与缺陷控制", "晶圆工序链与先进封装", "液冷超算与高速互连",
            "MES 制造执行与 OEE 闭环", "OHT/AGV 与 CNC 自动化产线", "M/M/c 集群调度与液冷 CDU", "卡诺余热回收与全厂能源路由",
            "振动频谱与红外热像监测", "数字孪生与威布尔预测性维护", "EOQ 备件与六西格玛 SPC", "OPC UA 实时网关",
            "精密轴系与重载轴承", "齿轮箱与行星减速传动", "蒸汽轮机与动力热力单位", "传动机壳与工业美学"
    };
    public static final String[] DESCS = {
            "解锁精密伺服、电控模块与车架装配台",
            "解锁高压内燃机组与地面汽车总装",
            "解锁电驱总成与大扭矩磁耦合传动",
            "解锁航空合金板与飞机机身装配",
            "解锁升力场与涡轮风扇推进",
            "解锁惯性导航仪与自动姿态稳定",
            "解锁聚变电芯与载具高续航供能",
            "解锁总装龙门与飞机最终交付",
            "Alpha 4：解锁低温制冷机、推进剂储罐与液氧/液氢",
            "Alpha 4：解锁涡轮泵、拉瓦尔喷管与液体火箭总装",
            "Alpha 4：解锁制导计算机、发射台与入轨控制",
            "Alpha 4：解锁卫星平台、测控天线与轨道载荷",
            "Alpha 5：解锁托卡马克聚变堆、超导带材与 220 V 并网发电",
            "Alpha 5：解锁同位素分离塔、氘/氚/氦-3 燃料棒与重水流体网",
            "Alpha 5：解锁闭环生命维持、X 波段深空通信阵列与太空电梯锚塔",
            "Alpha 5：解锁离子推进探测器、深空任务控制台与轨道船坞",
            "Alpha 6：解锁 13.5 nm EUV 光刻机、EUV 掩模与多重曝光工艺",
            "Alpha 6：解锁洁净室模块、ULPA 滤芯与泊松良率控制",
            "Alpha 6：解锁刻蚀/沉积/退火/CMP 工序链、测试分选与先进封装",
            "Alpha 6：解锁液冷超算机柜、冷却液分配歧管与高速互连矩阵",
            "Beta 1：解锁 MES 制造执行主控台、OEE/约束理论/工业网关",
            "Beta 1：解锁 OHT 天车、AGV 充电桩、六轴机械臂、CNC 机床、视觉质检与 AS/RS",
            "Beta 1：解锁超算集群调度器、液冷 CDU 与 M/M/c 排队调度",
            "Beta 1：解锁余热回收发电模块、能源路由器与全厂四网闭环",
            "Beta 2：解锁振动监测、红外热像、轴承频谱、超声探伤与油液铁谱",
            "Beta 2：解锁数字孪生主控、卡尔曼估计、PID 闭环与威布尔预测性维护",
            "Beta 2：解锁 EOQ 备件立体库、批次追溯与六西格玛 SPC 过程能力",
            "Beta 2：解锁 OPC UA 确定性实时网关与全厂订单结算",
            "Beta 4：解锁精密钢轴、主传动轴、V 带/滚子链与重载轴承座",
            "Beta 4：解锁齿轮副、行星减速机、摩擦离合器、飞轮与测功机",
            "Beta 4：解锁蒸汽轮机、离心调速器与动力/热力 SI 单位体系",
            "Beta 4：解锁传动机壳、齿轮机壳与全套机壳装饰方块"
    };
    public static final int[] RP_COST = { 12, 20, 24, 32, 45, 40, 60, 80, 120, 150, 180, 220, 280, 260, 340, 420,
            520, 560, 640, 760, 900, 1050, 1200, 1400, 1600, 1800, 2000, 2200,
            2400, 2600, 2800, 3000 };
    public static final long[] COIN_COST = { 150, 300, 420, 650, 1100, 900, 1600, 2400, 4500, 6000, 8000, 12000,
            18000, 16000, 22000, 30000, 38000, 42000, 50000, 65000, 80000, 95000, 110000, 130000,
            150000, 170000, 190000, 210000,
            230000, 250000, 270000, 300000 };
    public static final int[][] REQUIRES = {
            {}, {0}, {0}, {1}, {2, 3}, {3}, {2, 5}, {4, 6},
            {3, 6}, {8, 1}, {9, 5}, {10, 7},
            {11, 6}, {12, 11}, {12, 13}, {14, 13},
            {15, 7}, {16}, {17}, {18, 7},
            {19, 18}, {20}, {20, 19}, {22, 21},
            {23, 20}, {24, 22}, {24, 23}, {26, 25},
            {0}, {28}, {29, 8}, {29}
    };

    public double rp;
    public final boolean[] unlocked = new boolean[COUNT];
    public double researchKwh;   // 研究装置累计耗电（kWh）
    public int unlockCount;

    public static A3Tech get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(A3Tech::fromNbt, A3Tech::new, KEY);
    }

    public static A3Tech fromNbt(NbtCompound nbt) {
        A3Tech t = new A3Tech();
        t.rp = nbt.getDouble("rp");
        t.researchKwh = nbt.getDouble("researchKwh");
        t.unlockCount = nbt.getInt("unlockCount");
        for (int i = 0; i < COUNT; i++) {
            t.unlocked[i] = nbt.getBoolean("tech_" + i);
        }
        return t;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putDouble("rp", rp);
        nbt.putDouble("researchKwh", researchKwh);
        nbt.putInt("unlockCount", unlockCount);
        for (int i = 0; i < COUNT; i++) nbt.putBoolean("tech_" + i, unlocked[i]);
        return nbt;
    }

    /** 研究装置消耗真实市电后累积 RP。 */
    public void addRp(double amount, double kwhSpent) {
        if (amount <= 0) return;
        rp += amount;
        researchKwh += Math.max(0, kwhSpent);
        markDirty();
    }

    public boolean has(int idx) {
        return idx >= 0 && idx < COUNT && unlocked[idx];
    }

    public boolean has(String id) {
        int idx = idIndex(id);
        return idx >= 0 && has(idx);
    }

    public static int idIndex(String id) {
        for (int i = 0; i < COUNT; i++) if (IDS[i].equals(id)) return i;
        return -1;
    }

    /** 是否所有前置科技已解锁。 */
    public boolean prereqsMet(int idx) {
        if (idx < 0 || idx >= COUNT) return false;
        for (int p : REQUIRES[idx]) if (!unlocked[p]) return false;
        return true;
    }

    /** 真实扣除 RP 与企业币解锁科技；返回消息给玩家。 */
    public String unlock(ServerWorld world, int idx, PlayerEntity player) {
        if (idx < 0 || idx >= COUNT) return "§c未知科技编号";
        if (unlocked[idx]) return "§7该科技已解锁：§f" + NAMES[idx];
        if (!prereqsMet(idx)) {
            StringBuilder req = new StringBuilder();
            for (int p : REQUIRES[idx]) req.append(NAMES[p]).append(" ");
            return "§c前置科技未解锁：§f" + req;
        }
        if (rp < RP_COST[idx]) return "§c研究点不足：§f" + Units.fmt(rp) + " / " + RP_COST[idx] + " RP";
        EconLedger ledger = EconLedger.get(world);
        if (ledger.balance(player.getUuid()) < COIN_COST[idx]) {
            return "§c企业币不足：§f" + ledger.balance(player.getUuid()) + " / " + COIN_COST[idx] + " 币";
        }
        rp -= RP_COST[idx];
        ledger.withdraw(player.getUuid(), COIN_COST[idx]);
        unlocked[idx] = true;
        unlockCount++;
        markDirty();
        ledger.markDirty();
        return "§a科技解锁成功：§f" + NAMES[idx] + " §a(" + (idx + 1) + "/" + COUNT + ")";
    }

    public String[] list() {
        String[] out = new String[COUNT + 2];
        out[0] = "§b=== StarCore Tech 独有科技树 §7| §f" + Units.fmt(rp) + " RP §7| 已解锁 §f" + unlockCount + "/" + COUNT;
        for (int i = 0; i < COUNT; i++) {
            String mark = unlocked[i] ? "§a✔" : prereqsMet(i) ? "§e○" : "§c✖";
            String req = REQUIRES[i].length == 0 ? "无"
                    : String.join("+", Arrays.stream(REQUIRES[i]).mapToObj(k -> NAMES[k]).toArray(String[]::new));
            out[i + 1] = mark + " §e" + i + " §f" + NAMES[i]
                    + " §7| " + RP_COST[i] + " RP + " + COIN_COST[i] + " 币 §7| 前置 " + req
                    + " §8| " + DESCS[i];
        }
        out[COUNT + 1] = "§7/starcoremain tech unlock <编号> §f- 解锁科技（需站在研究装置旁供电积累 RP）";
        return out;
    }

    public Text statusText() {
        return Text.literal("§b[独有科技] §f" + unlockCount + "/" + COUNT
                + " 已解锁 §7| §f" + Units.fmt(rp) + " RP §7| 研究耗电 §f" + Units.kwh(researchKwh));
    }

    private A3Tech() {}
}
