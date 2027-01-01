package com.owner.techdemo.beta1;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Beta 1 成就系统 - 用代码注册的自定义成就（程序化触发，无需 JSON）。
 * 玩家达成里程碑（放置机器、加工物品、组建网络）时解锁。
 */
public final class Achievements {

    public record AchievementDef(String id, String title, String description, Item icon) {}

    public static final Map<String, AchievementDef> DEFS = new LinkedHashMap<>();
    static {
        add("first_machine", "工业起步", "放置第一台机器", "starcoretech:auto_workbench");
        add("power_tycoon", "电力大亨", "组装工厂成型", "starcoretech:factory_core");
        add("network_master", "网络大师", "数据网络达到 10 节点", "starcoretech:network_core");
        add("recipe_master", "配方大师", "累计加工 100 件物品", "starcoretech:crusher_mk2");
        add("robot_builder", "机械工程师", "自动建造器建造 10 格", "starcoretech:auto_builder");
        add("tutorial_reader", "入门学徒", "阅读游戏内教程", "starcoretech:tech_core");
        add("rail_baron", "铁路大亨", "矿车经过检测轨道", "starcoretech:detector_rail");
        add("beta_tester", "Beta 测试员", "加入 Future-Platform", "starcoretech:tech_core");
        // Beta 3 新增：核电 + 公司
        add("nuclear_engineer", "核电工程师", "启动第一座核反应堆", "starcoretech:reactor_core");
        add("chain_reaction", "链式反应", "反应堆累计发电 100 万", "starcoretech:fuel_rod");
        add("corp_founder", "公司创始人", "建立第一家公司", "starcoretech:corp_terminal");
        add("corp_tycoon", "企业大亨", "公司资金达到 10000 代币", "starcoretech:corp_coin");
        add("corporate_empire", "商业帝国", "公司等级达到 10", "starcoretech:corp_badge");
        add("mixin_master", "Mixin 大师", "通过公司代币掉落发现 MixinExtras", "starcoretech:corp_seal");
        // 1.1 Alpha 1：智慧农业 + 机器人
        add("smart_farmer", "智慧农夫", "部署智能农场自动种植", "starcoretech:smart_farm");
        add("ai_overlord", "AI 主宰", "AI 核心达到 5 级", "starcoretech:ai_core");
        add("drone_pilot", "无人机飞行员", "发射第一架无人机", "starcoretech:drone_pad");
        // build 110a
        add("redstone_tinkerer", "红石工匠", "使用红石随机器", "starcoretech:redstone_randomizer");
        add("aluminum_baron", "铝业大亨", "开采铝矿", "starcoretech:aluminum_ore");
        add("github_visitor", "访客", "通过配置跳转项目地址", "starcoretech:github_portal");
        // build 157a 太空纪元
        add("space_pioneer", "太空先驱", "建造火箭发射台", "starcoretech:rocket_pad");
        add("station_commander", "空间站指挥官", "空间站核心上线", "starcoretech:space_station_core");
        add("deep_space_listener", "深空倾听者", "雷达发现第一个信号源", "starcoretech:deep_space_radar");
        // build 193a 红石特大更新
        add("redstone_architect", "红石架构师", "使用逻辑处理器", "starcoretech:logic_processor");
        add("wireless_engineer", "无线工程师", "搭建无线红石链路", "starcoretech:wireless_transmitter");
        add("pulse_master", "脉冲大师", "发射第一个红石脉冲", "starcoretech:pulse_generator");
        // build 203a 精密控制
        add("control_engineer", "控制工程师", "使用物品阈值开关", "starcoretech:item_threshold_switch");
        add("sequence_programmer", "时序程序员", "编程红石序列器", "starcoretech:sequencer");
        add("logistics_architect", "物流架构师", "部署物品请求终端", "starcoretech:item_request_terminal");
        // build 302a 化工
        add("chemical_engineer", "化学工程师", "使用洗矿机", "starcoretech:ore_washer");
        add("ore_refiner", "矿石精炼师", "产出提纯锭", "starcoretech:purified_ingot");
        add("distillation_master", "蒸馏大师", "运行蒸馏塔", "starcoretech:distillation_tower");
        // build 379a 智能存储网络
        add("network_architect", "网络架构师", "建造网络存储核心", "starcoretech:net_storage_core");
        add("auto_crafter", "自动合成师", "运行自动合成核心", "starcoretech:net_craft_core");
        add("storage_engineer", "存储工程师", "使用存储驱动器", "starcoretech:storage_drive");
        // build 473b 自动物流
        add("rail_dispatcher", "铁路调度员", "建造货运站", "starcoretech:cargo_station");
        add("logistics_master", "物流大师", "部署物流枢纽", "starcoretech:logistics_hub");
        add("sorting_engineer", "分拣工程师", "使用智能分拣机", "starcoretech:logistics_sorter");
        // Alpha2 build15a 智能电网
        add("grid_architect", "电网架构师", "建造电网控制器", "starcoretech:grid_controller");
        add("power_tycoon", "电力大亨", "使用燃气轮机MK2", "starcoretech:gas_turbine_gen2");
        add("grid_guardian", "电网卫士", "部署断路器", "starcoretech:grid_breaker");
        // Alpha2 build51a 计算机
        add("computer_scientist", "计算机科学家", "建造计算核心", "starcoretech:compute_core");
        add("quantum_pioneer", "量子先驱", "运行量子处理器", "starcoretech:quantum_processor");
        add("robot_whisperer", "机器人低语者", "唤醒机器人大脑", "starcoretech:robot_brain");
        // Alpha2 build103a 量子存储
        add("quantum_architect", "量子架构师", "建造量子存储核心", "starcoretech:quantum_storage_core");
        add("singularity_tamer", "奇点驯服者", "约束奇点核心", "starcoretech:singularity_core");
        add("void_compressor", "虚空压缩师", "使用虚空压缩机", "starcoretech:void_compressor");
    }

    private static void add(String id, String title, String desc, String iconId) {
        Item icon = Registries.ITEM.get(new Identifier(iconId));
        DEFS.put(id, new AchievementDef(id, title, desc, icon));
    }

    /** 解锁提示文本（成就面板由原版 advancement 系统承载，此处提供提示） */
    public static Text toast(String id) {
        AchievementDef def = DEFS.get(id);
        if (def == null) return Text.literal("???");
        return Text.literal("§6[成就解锁] §f" + def.title() + " §7- " + def.description());
    }

    /** 给玩家发送成就解锁提示（服务端调用） */
    public static void unlock(net.minecraft.entity.player.PlayerEntity player, String id) {
        if (!DEFS.containsKey(id)) return;
        player.sendMessage(toast(id), false);
    }

    private Achievements() {}
}
