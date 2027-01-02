package com.owner.techdemo.a3industry;

import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.PersistentState;

import java.util.Arrays;

/**
 * 1.3 Alpha 3 — StarCore Comprehensive 独有科技树（世界级持久化）。
 *
 * 与旧版 1.2 「研究台」完全独立：本科技树是 1.3 四网工业化进程的专属分支，
 * 以「研究点 RP」+「企业币」双重门控，RP 只能由研究装置真实消耗市电生成，
 * 不可凭空获得；装配配方与载具总装严格校验前置科技。
 */
public final class A3Tech extends PersistentState {

    public static final String KEY = "starcoretech_a3_tech";
    public static final int COUNT = 72; // Alpha 3 首发 8 + Alpha 4 航天 4 + Alpha 5 深空 4 + Alpha 6 半导体 4 + Beta 1 闭环 4 + Beta 2 数字孪生 4 + Beta 4 机械传动 4 + Prerelease 2 重工业产线 4 + Prerelease 3 实用机械 4 + Prerelease 4 影像与绿石 4 + Prerelease 5 化工仓储电气 4 + Prerelease 6 化学与 SSAA 4 + 1.3 正式版 拉闸与交互 4 + 2.0 原型 1 重载运输 4 + 2.0 原型 2 实体铁路与多方块 4 + 2.0 原型 3 结构与光追 4 + 2.0 原型 4 场物理 4

    public static final String[] IDS = {
            "a3i_precision", "a3i_combustion", "a3i_magneto", "a3i_metallurgy",
            "a3i_antigrav", "a3i_avionics", "a3i_fusioncell", "a3i_quantum",
            "a4s_cryo", "a4s_propulsion", "a4s_guidance", "a4s_orbital",
            "a5d_fusion", "a5d_isotope", "a5d_lifesupport", "a5d_deepspace",
            "a6s_litho", "a6s_cleanroom", "a6s_fab", "a6s_hpc",
            "b1i_mes", "b1i_automation", "b1i_hpc_sched", "b1i_energy_loop",
            "b2t_sensing", "b2t_twin", "b2t_spc", "b2t_opcua",
            "b4t_shaft", "b4t_gearbox", "b4t_steam", "b4t_casing",
            "pr2_mining", "pr2_forge", "pr2_rolling", "pr2_plant",
            "pr3_zipline", "pr3_press", "pr3_elevator", "pr3_workshop",
            "pr4_photo", "pr4_disc", "pr4_calc", "pr4_greenstone",
            "pr5_chemical", "pr5_warehouse", "pr5_power", "pr5_grid",
            "pr6_screen", "pr6_salt", "pr6_chem", "pr6_ssaa",
            "rel_knife", "rel_protect", "rel_estop", "rel_interlock",
            "p20_traction", "p20_rail", "p20_logistics", "p20_braking",
            "p20b_entity", "p20b_network", "p20b_multiblock", "p20b_dispatch",
            "p30_material", "p30_beam", "p30_stability", "p30_raytrace",
            "tf4_gravity", "tf4_magnet", "tf4_seismic", "tf4_field"
    };
    public static final String[] NAMES = {
            "绿石精密传动", "高压内燃动力", "磁流体耦合", "分子级航空冶金",
            "反重力升力场", "惯性导航与飞控", "微型聚变电芯", "量子总装总线",
            "低温推进与深冷储存", "拉瓦尔喷管与液体火箭发动机", "惯性制导与轨道入轨控制", "卫星平台与轨道工业",
            "磁约束 D-T 聚变堆", "重水分离与同位素增殖", "闭环生命维持与深空通信", "离子推进与深空探测",
            "EUV 光刻与多重曝光", "ISO 洁净室与缺陷控制", "晶圆工序链与先进封装", "液冷超算与高速互连",
            "MES 制造执行与 OEE 闭环", "OHT/AGV 与 CNC 自动化产线", "M/M/c 集群调度与液冷 CDU", "卡诺余热回收与全厂能源路由",
            "振动频谱与红外热像监测", "数字孪生与威布尔预测性维护", "EOQ 备件与六西格玛 SPC", "OPC UA 实时网关",
            "精密轴系与重载轴承", "齿轮箱与行星减速传动", "蒸汽轮机与动力热力单位", "传动机壳与工业美学",
            "矿山采选与邦德破碎功耗", "高炉炼铁与连铸凝固", "热连轧与淬火精密钢", "混凝土厂房与铁路出货结算",
            "滑索重力滑行与滑轮组机械利益", "粉碎轮与液压压制工艺",
            "电梯曳引与对重平衡系统", "车间管理器与声学门禁联动",
            "影像光学与相片冲印收录", "光盘刻录与数据归档存储",
            "电子公式计算器与 SI 单位换算", "绿石增强电路与全设备 7 态状态机",
            "反应釜动力学与精馏换热单元", "立体库堆垛与 AGV 分拣物流",
            "柴油燃气并网发电与余热回收", "变压器保护与无功补偿电能质量",
            "矿石筛网与传动粉碎轮粉碎功耗", "粗盐提取细盐与蒸发结晶衡算",
            "完整化学系统与 118 元素周期表", "SSAA 邮件报表 / 工业打印机 / 待办清单",
            "拉闸器与刀闸触头温升、电弧能量与短路分断", "跌落熔断 I²t 与漏电保护",
            "急停链条响应与一键产线锁断", "旋钮四档、按钮脉冲与门锁联锁",
            "粘着牵引力、均衡速度与轴重", "重轨道岔与铁路信号联锁",
            "装车站/卸车机/称重桥与调度群控", "列车制动距离与弯道超高",
            "可驾驶实体机车、货厢车钩与 Nadal 脱轨校核", "轨道图寻路、道岔分支与信号闭塞",
            "多方块结构引擎与整备库/轨道衡/铺设机/装车塔", "计轴器与调度终端自动发车",
            "9 种真实工程材料与型钢截面库", "弯曲剪切挠度与 1.2G+1.4Q 荷载组合",
            "欧拉压杆屈曲与 2D 桁架有限元", "labPBR 光追材质与 CPU 软件路径追踪",
            "局部重力场与落体/单摆 SI 物理", "N52/电磁铁/超导磁体与洛伦兹力",
            "隔震支座与调谐质量阻尼器抗震设计", "固定绳锚固/螺栓预紧/线缆压降与插口"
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
            "Beta 4：解锁传动机壳、齿轮机壳与全套机壳装饰方块",
            "Prerelease 2：解锁凿岩台车、斗轮挖掘机、颚/圆锥破、磁选浮选与带式输送机",
            "Prerelease 2：解锁高炉、热风炉、转炉、连铸机与铁精粉→生铁→钢坯工序",
            "Prerelease 2：解锁加热炉、粗/精轧机、淬火槽、回火炉与 Beta 4 精密件直通",
            "Prerelease 2：解锁混凝土搅拌站、预制模具、起重吊装与铁路装车楼企业币出货",
            "Prerelease 3：解锁滑索/锚点、定滑轮/动滑轮/滑轮组、绞盘、系绳与吊钩",
            "Prerelease 3：解锁粉碎轮、液压压制器、装载漏斗、笔刷与机械摆臂",
            "Prerelease 3：解锁电梯轿厢/导轨/驱动/配重/呼叫面板/电梯门与重力输送",
            "Prerelease 3：解锁车间管理器、显示器、声响感应器、门铃对讲器与猫眼",
            "Prerelease 4：解锁数码相机、摄影棚、暗房冲洗台、相框/相册/照片墙、幻灯机与 8 张实景相片",
            "Prerelease 4：解锁光盘刻录机/读取器/复制机/光盘库/修复机与 CD/DVD/BD 三级介质",
            "Prerelease 4：解锁电子公式计算器、公式键盘、单位换算台与递归下降表达式求值",
            "Prerelease 4：解锁 18 个绿石增强方块、14 种新矿石与全设备 7 态运行状态机",
            "Prerelease 5：解锁反应釜/精馏塔/换热器/泵/压缩机/储罐与工业化工品链",
            "Prerelease 5：解锁立体货架/堆垛机/码垛/分拣/AGV 与铁路月台企业币出货",
            "Prerelease 5：解锁柴油/燃气机组并网发电、余热锅炉与冷水机组",
            "Prerelease 5：解锁变压器/开关柜/继电保护/无功补偿/智能电表与短路校核",
            "Prerelease 6：解锁矿石筛网/高频振动筛/滚筒筛/传动粉碎轮（τω、μN、邦德功耗）",
            "Prerelease 6：解锁粗盐溶解→饱和盐水→精滤→蒸发结晶→离心→细盐干燥全链",
            "Prerelease 6：解锁化学合成/滴定/pH/隔膜电解/元素周期表与 25 条配平方程式",
            "Prerelease 6：解锁工业打印机/SSAA 邮件报警报表/待办清单与 EULA 2",
            "1.3 正式版：解锁拉闸器/负荷开关/隔离开关/防爆拉闸器（合闸直接向市电网馈电）",
            "1.3 正式版：解锁跌落式熔断器/漏电保护器/热继/相序与缺相保护",
            "1.3 正式版：解锁急停按钮（一键锁断 12 格产线）与声光报警",
            "1.3 正式版：解锁旋钮选择器/按钮盒/接地开关/门锁联锁/液位压力流量开关",
            "2.0 原型 1：解锁柴油/电力机车与矿用自卸车，实时牵引计算",
            "2.0 原型 1：解锁重轨/道岔/信号灯/道口栏杆/机车转盘",
            "2.0 原型 1：解锁装车站/卸车机/称重桥/加油机/调度塔群控",
            "2.0 原型 1：解锁制动试验台/检修台与弯道超高校核",
            "2.0 原型 2：解锁柴油/电力机车钥匙与货厢挂签，生成可驾驶实体列车与 27 格货厢",
            "2.0 原型 2：解锁轨道图寻路、道岔分支与信号闭塞，支持目的地自动发车",
            "2.0 原型 2：解锁结构钢框架与整备库/轨道衡/轨枕铺设机/装车塔多方块核心",
            "2.0 原型 2：解锁计轴器、闭塞信号与调度终端，实现自动寻路发车",
            "2.0 原型 3：解锁 I20a/H300/RC/GL24h 等 22 种真实承重构件与 9 种工程材料",
            "2.0 原型 3：解锁弯曲/剪切/挠度验算、1.2G+1.4Q 荷载组合与超载坍塌",
            "2.0 原型 3：解锁欧拉屈曲、2D 桁架有限元与地基沉降校核",
            "2.0 原型 3：解锁 labPBR 光追材质、R 键 CPU 软件路径追踪预览",
            "2.0 原型 4：解锁重力板/重力升降机/重力仪，可调 0.2g~2.0g 局部重力",
            "2.0 原型 4：解锁 N52/电磁铁/超导磁体/磁力夹具/霍尔传感器与励磁线圈",
            "2.0 原型 4：解锁固定绳/螺丝/抗震结构/工业插口线缆与场发生器",
            "2.0 原型 4：解锁场发生器合成重力与磁场并接入四网"
    };

    public static final int[] RP_COST = { 12, 20, 24, 32, 45, 40, 60, 80, 120, 150, 180, 220, 280, 260, 340, 420,
            520, 560, 640, 760, 900, 1050, 1200, 1400, 1600, 1800, 2000, 2200,
            2400, 2600, 2800, 3000,
            3200, 3400, 3600, 3800,
            4000, 4200, 4400, 4600,
            4800, 5000, 5200, 5400,
            5600, 5800, 6000, 6200,
            6400, 6600, 6800, 7000,
            7200, 7400, 7600, 7800,
            8000, 8200, 8400, 8600,
            8800, 9000, 9200, 9400,
            9600, 9800, 10000, 10200,
            10400, 10600, 10800, 11000 };
    public static final long[] COIN_COST = { 150, 300, 420, 650, 1100, 900, 1600, 2400, 4500, 6000, 8000, 12000,
            18000, 16000, 22000, 30000, 38000, 42000, 50000, 65000, 80000, 95000, 110000, 130000,
            150000, 170000, 190000, 210000,
            230000, 250000, 270000, 300000,
            320000, 340000, 360000, 380000,
            400000, 420000, 440000, 460000,
            480000, 500000, 520000, 540000,
            560000, 580000, 600000, 620000,
            640000, 660000, 680000, 700000,
            720000, 740000, 760000, 780000,
            800000, 820000, 840000, 860000,
            880000, 900000, 920000, 940000,
            960000, 980000, 1000000, 1020000,
            1040000, 1060000, 1080000, 1100000 };
    public static final int[][] REQUIRES = {
            {}, {0}, {0}, {1}, {2, 3}, {3}, {2, 5}, {4, 6},
            {3, 6}, {8, 1}, {9, 5}, {10, 7},
            {11, 6}, {12, 11}, {12, 13}, {14, 13},
            {15, 7}, {16}, {17}, {18, 7},
            {19, 18}, {20}, {20, 19}, {22, 21},
            {23, 20}, {24, 22}, {24, 23}, {26, 25},
            {0}, {28}, {29, 8}, {29},
            {0}, {32, 3}, {33, 28}, {33, 31},
            {28}, {33, 34}, {31, 35}, {35, 27},
            {39}, {41}, {39, 34}, {38, 42},
            {43, 6}, {43, 44}, {44, 33}, {45, 46},
            {43, 28}, {48, 0}, {49, 12}, {50, 47},
            {45, 46}, {51, 39}, {51, 44}, {52, 53},
            {53, 45}, {56, 0}, {57, 12}, {56, 59},
            {59, 28}, {60, 57}, {60, 56}, {62, 61},
            {0}, {64, 28}, {65, 64}, {66, 50},
            {43, 64}, {43, 66}, {65, 28}, {68, 69}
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
        out[0] = "§b=== StarCore Comprehensive 独有科技树 §7| §f" + Units.fmt(rp) + " RP §7| 已解锁 §f" + unlockCount + "/" + COUNT;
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
