package com.owner.techdemo.ponder;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 思索教程注册表 —— 对标 Create 的 Ponder Categories。
 * 每个条目 = 标题 + 分类 + 多页教程文本。
 */
public final class PonderRegistry {

    /** 教程条目 */
    public record Entry(String title, String category, String[] pages) {}

    private static final Map<Block, Entry> BY_BLOCK = new LinkedHashMap<>();
    private static final Map<String, Entry> BY_NAME = new LinkedHashMap<>();

    // Create 风格分类
    public static final String KINETIC_SOURCES = "机械动力源/Kinetic Sources";
    public static final String KINETIC_BLOCKS = "机械传动/Kinetic Blocks";
    public static final String APPLIANCES = "机械器具/Kinetic Appliances";
    public static final String FLUID = "流体系统/Fluid Manipulators";
    public static final String ITEMS = "物品运输/Item Transportation";
    public static final String LOGIC = "红石逻辑/Logic Components";
    public static final String POWER = "电力系统/Power System";
    public static final String STORAGE = "物品存储/Storage";

    static {
        // ===== 机械动力源（Create 核心分类）=====
        reg("water_wheel", KINETIC_SOURCES, "水车 · Water Wheel",
                "§b水车§0 是最经典的动力源。§n\n\n把水车放在流动的水旁——水流推动轮叶旋转，持续产出 §640 能量/t§0。\n\n§e要点§0: 必须接触流动的水（不是静止水）。");
        reg("windmill_fan", KINETIC_SOURCES, "风车风扇 · Windmill Fan",
                "§b风车风扇§0 利用高处风力发电。\n\n§n工作原理§0: 越高的地方风越强——放在 Y>100 时产出 §630 能量/t§0。\n\n§e建议§0: 搭个高塔，顶部放风车。");
        reg("steam_engine", KINETIC_SOURCES, "蒸汽机 · Steam Engine",
                "§b蒸汽机§0 是工业时代的心脏。\n\n燃烧产生蒸汽驱动活塞，产出 §660 能量/t§0。\n\n§e连接§0: 用§6钢缆§0把动力传到充电头或机器。");
        reg("factory_power", KINETIC_SOURCES, "工厂供电器 · Factory Power Supply",
                "§b工厂供电器§0 是大规模能源中枢。\n\n产出 §6200 能量/t§0，容量 500 万。\n\n§e用途§0: 为整条自动化产线供电。");

        // ===== 机械传动 =====
        reg("large_gear", KINETIC_BLOCKS, "大型齿轮 · Large Gear",
                "§b大型齿轮§0 是传动网络的核心节点。\n\n§n传动规则§0: 相邻的动力传动轴、粉碎轮、水车会连成一个网络。\n\n§e试试§0: §6右击齿轮§0查看相邻机械部件数量！");
        reg("power_axle", KINETIC_BLOCKS, "动力传动轴 · Power Axle",
                "§b动力传动轴§0 用来长距离传递旋转动力。\n\n像 Create 的传动轴一样，把轴一个接一个连起来，动力就能传遍工厂。\n\n§e提示§0: 轴可以穿过齿轮改变方向。");
        reg("steel_cable", KINETIC_BLOCKS, "钢缆 · Steel Cable",
                "§b钢缆§0 是能量的神经。\n\n把发电机的能量通过钢缆网络送到远处的电池和机器。\n\n§e布局§0: 钢缆互相连接形成能量总线。");
        reg("connector", KINETIC_BLOCKS, "连接器 · Connector",
                "§b连接器§0 是能量网络的接线盒。\n\n用于把两条独立的钢缆线路接在一起，或作为网络中继点。");

        // ===== 机械器具 =====
        reg("crusher_wheel", APPLIANCES, "粉碎轮 · Crusher Wheel",
                "§b粉碎轮§0 是 Create 风格的加工器具。\n\n接上传动网络后高速旋转，粉碎放入的物料。\n\n§e注意§0: 需要相邻有动力源才有转速。");
        reg("excavator", APPLIANCES, "挖掘器 · Excavator",
                "§b挖掘器§0 自动采掘方块。\n\n消耗 §650 能量§0 产出一枚圆石（模拟挖掘）。\n\n§e扩展§0: 把产出接到传送带或吸附漏斗实现全自动。");
        reg("advanced_furnace", APPLIANCES, "高级熔炉 · Advanced Furnace",
                "§b高级熔炉§0 是能量驱动的高效熔炉。\n\n6 格输入，烧炼速度是普通自动熔炉的 §63 倍§0。\n\n§e供电§0: 用电池或充电头供能。");

        // ===== 流体系统 =====
        reg("oil_drum", FLUID, "油桶 · Oil Drum",
                "§b油桶§0 存储 16 桶流体。\n\n§n操作§0: 用流体容器 interact 存入/取出。数据自动 NBT 持久化。\n\n§e提示§0: 配合管道组成流体网络。");
        reg("pipe", FLUID, "管道 · Pipe",
                "§b管道§0 是流体运输的血管。\n\n把管道一个接一个连起来，就能把流体从储罐输送到远处的机器。");
        reg("fluid_tank", FLUID, "流体储罐 · Fluid Tank",
                "§b流体储罐§0 容量 8 桶，支持插入/提取。\n\n是流体系统的中枢存储设备。");

        // ===== 物品运输 =====
        reg("conveyor", ITEMS, "传送带 · Conveyor Belt",
                "§b传送带§0 自动运输掉落物。\n\n§n工作方式§0: 站在上面的物品会被沿着朝向推动。\n\n§e方向§0: 传送带记录 facing 方向。");
        reg("advanced_hopper", ITEMS, "高级漏斗 · Advanced Hopper",
                "§b高级漏斗§0 有 9 格缓存。\n\n每 tick 从上方容器/掉落物提取物品，向下方容器输出。\n\n§e提示§0: 比原版漏斗容量更大。");
        reg("vacuum_hopper", ITEMS, "吸附漏斗 · Vacuum Hopper",
                "§b吸附漏斗§0 主动吸取半径 3 格内的所有掉落物。\n\n§e对比§0: 普通漏斗只能吸正上方的物品，吸附漏斗能吸一整片！");
        reg("cart", ITEMS, "车斗 · Cart",
                "§b车斗§0 提供 27 格移动存储。\n\n右击打开 GUI，方便在运输途中整理物品。");

        // ===== 红石逻辑 =====
        reg("fast_redstone", LOGIC, "高速红石粉 · Fast Redstone",
                "§b高速红石粉§0 输出恒定 15 级红石信号。\n\n§n特点§0: 零延迟、满强度——适合需要瞬时响应的红石工程。");
        reg("fast_redstone_repeater", LOGIC, "高速红石中继器 · Fast Repeater",
                "§b高速红石中继器§0 输出恒强 15 级信号。\n\n比原版中继器更快、更稳定。");
        reg("pull_rope", LOGIC, "拉绳 · Pull Rope",
                "§b拉绳§0 检测到红石信号时全服广播触发消息。\n\n§e用途§0: 做机关触发提示、警报器。");

        // ===== 电力系统 =====
        reg("battery_tier1", POWER, "一级电池 · Tier 1 Battery",
                "§b一级电池§0 容量 5 万能量，自发充电 §620/t§0。\n\n§e充电§0: 用充电头从相邻电池抽电给它充电。");
        reg("battery_tier2", POWER, "二级电池 · Tier 2 Battery",
                "§b二级电池§0 容量 20 万能量，自发充电 §680/t§0。\n\n是一级电池的 §64 倍§0容量。");
        reg("charger", POWER, "充电头 · Charger",
                "§b充电头§0 从相邻电池抽取能量并存储。\n\n§n链路§0: 发电机 → 钢缆 → 电池 → 充电头 → 机器。");

        // ===== 存储 =====
        reg("mega_shared_chest", STORAGE, "超大型共享箱 · Mega Shared Chest",
                "§b超大型共享箱§0 提供 §6108 格§0存储（6×9）。\n\n还能设置 owner 字段锁定。\n\n§e对比§0: 原版箱子 27 格，这是它的 4 倍！");
        reg("large_chest", STORAGE, "大箱子 · Large Chest",
                "§b大箱子§0 提供 54 格存储——原版箱子的 2 倍。\n\n数据自动 NBT 持久化。");
           PonderRegistryExtra.registerAll();
    }

    /** 公开注册入口（供 PonderRegistryExtra 批量补全教程） */
    public static void regPublic(String name, String category, String title, String pagesText) { reg(name, category, title, pagesText); }

    private static void reg(String name, String category, String title, String pagesText) {
        String[] pages = splitPages(pagesText);
        Entry e = new Entry(title, category, pages);
        BY_NAME.put(name, e);
    }

    /** 按 \n\n 分段，每段控制 ~200 字符一页 */
    private static String[] splitPages(String text) {
        String[] chunks = text.split("\n\n");
        java.util.List<String> pages = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String c : chunks) {
            String seg = c.trim();
            if (seg.isEmpty()) continue;
            if (cur.length() + seg.length() > 220 && cur.length() > 0) {
                pages.add(cur.toString()); cur.setLength(0);
            }
            if (cur.length() > 0) cur.append("\n\n");
            cur.append(seg);
        }
        if (cur.length() > 0) pages.add(cur.toString());
        return pages.toArray(new String[0]);
    }

    /** 生成教程书 */
    public static ItemStack bookFor(String name) {
        Entry e = BY_NAME.get(name);
        if (e == null) return fallback(name);
        // 把标题+分类并入第一页；修正原实现 new String[N+1] 却只填 N 个、留下一个 null 页导致 quote(null) NPE
        String[] src = e.pages();
        if (src == null || src.length == 0) return fallback(name); // 空教程兜底
        String[] pages = new String[src.length];
        pages[0] = "§b§l" + e.title() + "\n\n§7分类: " + e.category() + "\n\n§0" + src[0];
        System.arraycopy(src, 1, pages, 1, src.length - 1);
        return PonderBook.create(e.title(), "StarCore Tech · 思索", pages);
    }

    private static ItemStack fallback(String name) {
        return PonderBook.create("思索 · " + name, "StarCore Tech",
                new String[]{"§b" + name + "\n\n§0暂无思索条目。\n\n这个方块还在研究中……"});
    }

    public static boolean has(String name) { return BY_NAME.containsKey(name); }
    public static java.util.Set<String> names() { return BY_NAME.keySet(); }

    private PonderRegistry() {}
}
