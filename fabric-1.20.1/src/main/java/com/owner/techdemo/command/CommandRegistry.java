package com.owner.techdemo.command;

import java.util.*;

/**
 * 1.2 Beta 1.1 build191a — 统一命令注册表（Command update）。
 *
 * 把散落在 30+ 个 Events 类里的命令元数据收敛到一个可查询的注册表：
 * 类别 / 名称 / 描述 / 用法 / 别名。驱动 /starcoremain help|list|search 数据化帮助。
 * 其他模块可在静态初始化时 register() 自己的命令，无需改动主命令代码。
 */
public final class CommandRegistry {

    public static final class Entry {
        public final String name;      // 命令根名（如 "fusion"）
        public final String category;  // 类别（如 "能源"）
        public final String desc;      // 简短描述
        public final String usage;     // 用法示例
        public final String alias;     // 短别名（可空）

        public Entry(String name, String category, String desc, String usage, String alias) {
            this.name = name; this.category = category; this.desc = desc; this.usage = usage; this.alias = alias;
        }
    }

    private static final Map<String, Entry> COMMANDS = new LinkedHashMap<>();

    public static void register(String name, String category, String desc, String usage, String alias) {
        COMMANDS.putIfAbsent(name, new Entry(name, category, desc, usage, alias));
    }

    public static Collection<Entry> all() { return COMMANDS.values(); }

    public static Entry get(String name) { return COMMANDS.get(name); }

    /** 按类别分组（保持注册顺序） */
    public static Map<String, List<Entry>> byCategory() {
        Map<String, List<Entry>> groups = new LinkedHashMap<>();
        for (Entry e : COMMANDS.values()) groups.computeIfAbsent(e.category, k -> new ArrayList<>()).add(e);
        return groups;
    }

    /** 按关键词搜索命令名或描述 */
    public static List<Entry> search(String keyword) {
        String q = keyword.toLowerCase();
        List<Entry> out = new ArrayList<>();
        for (Entry e : COMMANDS.values()) {
            if (e.name.toLowerCase().contains(q) || e.desc.toLowerCase().contains(q)
                    || e.category.toLowerCase().contains(q) || e.usage.toLowerCase().contains(q)) out.add(e);
        }
        return out;
    }

    public static int count() { return COMMANDS.size(); }
    public static int categoryCount() { return byCategory().size(); }

    /** 预置当前全部系统命令（数据来自各版本实际注册） */
    public static void bootstrap() {
        // 基础（1.3 Alpha 4.1：全部命令统一收拢到 /starcoremain）
        register("starcoremain", "核心", "全模组唯一命令总入口：帮助/列表/搜索/统计/版本/全部子系统", "/starcoremain help", "");
        register("starcore", "核心", "已合并入 /starcoremain starcore", "/starcoremain starcore info", "");
        register("github", "核心", "打开项目地址（需在配置开启）", "/starcoremain github", "");
        // Alpha 系列
        register("farm", "农业", "智能农场管理", "/starcoremain farm status", "");
        register("redstone", "红石", "红石逻辑与随机器控制", "/starcoremain redstone status", "");
        register("space", "太空", "太空纪元系统", "/starcoremain space status", "");
        register("deepspace", "深空", "深空探测与聚变能源：霍曼转移、D-T 聚变、光行时与探测器", "/starcoremain deepspace", "");
        register("compute", "计算", "计算机/处理器状态", "/starcoremain compute status", "");
        register("network", "网络", "网络存储与节点管理", "/starcoremain network status", "");
        // Alpha2 系列
        register("fusion", "能源", "聚变能源与粒子物理", "/starcoremain fusion status", "");
        register("quantum", "能源", "量子存储与物质压缩", "/starcoremain quantum status", "");
        register("grid", "能源", "智能电网状态", "/starcoremain grid status", "");
        register("chemistry", "化工", "化学/生态肥料系统", "/starcoremain chemistry status", "");
        // Beta 系列
        register("frontier", "工业", "多方块冶炼厂/科技树/采矿", "/starcoremain frontier status", "");
        register("dyn", "工业", "动态机械：传送带/能量管道/旋转轴", "/starcoremain dyn status", "");
        register("steam", "能源", "蒸汽动力闭环", "/starcoremain steam status", "");
        register("spd", "工业", "高速马达与传动链", "/starcoremain spd chain", "");
        register("ctl", "监控", "中央监控台：全系统汇总", "/starcoremain ctl status", "");
        register("logi", "物流", "智能物流仓储", "/starcoremain logi status", "");
        // 开发者/其他
        register("dev", "开发", "开发者工作集与诊断 API", "/starcoremain dev api", "");
        register("demo", "演示", "智能制造 Demo", "/starcoremain demo status", "");
        register("nano", "科技", "纳米科技与分子制造", "/starcoremain nano status", "");
        register("beta", "测试", "Beta 测试工具", "/starcoremain beta status", "");
        register("corp", "公司", "公司系统", "/starcoremain corp info", "");
        register("ai", "智能", "AI 核心与机器人", "/starcoremain ai status", "");
        register("eco", "生态", "生态与气候系统", "/starcoremain eco status", "");
        register("radar", "探测", "雷达扫描", "/starcoremain radar scan", "");
    }

    private CommandRegistry() {}
}
