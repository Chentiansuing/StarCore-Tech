package com.owner.techdemo.thermal301a;

import com.owner.techdemo.fluid220b.Fluid220b;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** 1.3 Alpha Milestone 2 build 301a — 热工冶金与化工系统常量与物料表。 */
public final class Thermal301a {

    /** 环境温度（°C）；低于此温度视为无蓄热。 */
    public static final double AMBIENT = 20.0;
    /** 每格导热管的热传导损耗（°C/格）。 */
    public static final double PIPE_LOSS = 2.5;
    /** 热网允许的最高温度（°C）。 */
    public static final double MAX_TEMP = 1600.0;
    /** 岩浆桶注入蓄热器时释放的热量（kJ）。 */
    public static final double LAVA_BUCKET_KJ = 9000.0;

    /** 判断流体是否可作为淬火介质（冷却液或水）。 */
    public static boolean isQuenchMedium(String id) {
        return Fluid220b.COOLANT.equals(id) || Fluid220b.WATER.equals(id);
    }

    /** 显示温度，带 °C 单位。 */
    public static String temp(double c) { return String.format("%.1f°C", c); }

    /** 新物品与原版原料的友好名称（用于设备右键说明）。 */
    public static String display(Item item) {
        if (item == Items.RAW_IRON) return "粗铁";
        if (item == Items.RAW_COPPER) return "粗铜";
        if (item == Items.IRON_INGOT) return "铁锭";
        if (item == Items.COPPER_INGOT) return "铜锭";
        if (item == Items.COAL) return "煤炭";
        if (item == Items.HONEY_BOTTLE) return "蜂蜜瓶";
        if (item == Items.GLASS_BOTTLE) return "玻璃瓶";
        if (item == Items.SUGAR) return "糖";
        if (item == Items.BRICKS) return "砖块";
        if (item == Items.MAGMA_CREAM) return "岩浆膏";
        if (item == Items.BLAZE_ROD) return "烈焰棒";
        if (item == Items.REDSTONE) return "红石粉";
        return item.getName().getString();
    }

    private Thermal301a() {}
}
