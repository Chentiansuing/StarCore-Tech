package com.owner.techdemo.a3industry;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.3 Alpha 3 — 装配流水线与实用机器配方表（全部以字符串 ID 延迟解析，零静态初始化风险）。
 *
 * 装配器不凭空造物：每条配方都声明真实输入物品、最小输入功率 kW、耗时 tick、独有科技门槛。
 */
public final class A3Recipes {

    public static final class AssemblyRecipe {
        public final String id;
        public final int kind;          // 0 车架 / 1 动力总成 / 2 航电 / 3 总装龙门
        public final String tech;       // 要求的独有科技 ID
        public final int ticks;
        public final double minKw;
        public final String[] inIds;
        public final int[] inCounts;
        public final String outId;
        public final int outCount;

        AssemblyRecipe(String id, int kind, String tech, int ticks, double minKw,
                       String[] inIds, int[] inCounts, String outId, int outCount) {
            this.id = id;
            this.kind = kind;
            this.tech = tech;
            this.ticks = ticks;
            this.minKw = minKw;
            this.inIds = inIds;
            this.inCounts = inCounts;
            this.outId = outId;
            this.outCount = outCount;
        }

        public String label() { return A3Industry.itemName(outId); }
    }

    public static final List<AssemblyRecipe> ASSEMBLY = new ArrayList<>();

    static {
        String P = "starcoretech:";
        // 车架装配台
        ASSEMBLY.add(new AssemblyRecipe("car_frame", 0, "a3i_precision", 300, 12.0,
                new String[]{P + "t301a_steel_ingot", P + "t301a_alloy_plate", P + "a3i_wheel_set"},
                new int[]{6, 4, 1}, P + "a3i_car_frame", 1));
        ASSEMBLY.add(new AssemblyRecipe("plane_frame", 0, "a3i_metallurgy", 420, 22.0,
                new String[]{P + "a3i_aviation_alloy", P + "t301a_alloy_plate", P + "a3i_servo"},
                new int[]{8, 4, 2}, P + "a3i_plane_frame", 1));
        // 动力总成装配台
        ASSEMBLY.add(new AssemblyRecipe("ice_engine", 1, "a3i_combustion", 320, 14.0,
                new String[]{P + "m113a_motor", P + "t301a_steel_ingot", P + "p58z_coil", P + "a3i_servo"},
                new int[]{1, 4, 2, 2}, P + "a3i_ice_engine", 1));
        ASSEMBLY.add(new AssemblyRecipe("electric_drive", 1, "a3i_magneto", 360, 18.0,
                new String[]{P + "m113a_motor", P + "p58z_coil", P + "a3i_fusion_cell"},
                new int[]{2, 4, 1}, P + "a3i_electric_drive", 1));
        ASSEMBLY.add(new AssemblyRecipe("turbofan", 1, "a3i_antigrav", 480, 28.0,
                new String[]{P + "t301a_alloy_plate", P + "a3i_aviation_alloy", P + "p58z_coil", P + "a3i_servo"},
                new int[]{6, 4, 4, 2}, P + "a3i_turbofan", 1));
        // 航电装配台
        ASSEMBLY.add(new AssemblyRecipe("motor_controller", 2, "a3i_precision", 200, 6.0,
                new String[]{P + "a2f_chip", "minecraft:redstone", P + "a2f_bus_module"},
                new int[]{1, 4, 1}, P + "a3i_motor_controller", 1));
        ASSEMBLY.add(new AssemblyRecipe("nav_module", 2, "a3i_avionics", 280, 9.0,
                new String[]{P + "a2f_chip", P + "a3i_motor_controller", P + "pa1x_transistor"},
                new int[]{2, 1, 4}, P + "a3i_nav_module", 1));
        // 总装龙门（载具点火钥匙 = 可驾驶实体生成凭证）
        ASSEMBLY.add(new AssemblyRecipe("car_ice", 3, "a3i_combustion", 600, 30.0,
                new String[]{P + "a3i_car_frame", P + "a3i_ice_engine", P + "a3i_motor_controller",
                        P + "a3i_wheel_set", P + "a3i_fusion_cell"},
                new int[]{1, 1, 1, 2, 1}, P + "a3i_car_key", 1));
        ASSEMBLY.add(new AssemblyRecipe("car_ev", 3, "a3i_fusioncell", 560, 32.0,
                new String[]{P + "a3i_car_frame", P + "a3i_electric_drive", P + "a3i_motor_controller",
                        P + "a3i_fusion_cell"},
                new int[]{1, 1, 1, 2}, P + "a3i_car_key", 1));
        ASSEMBLY.add(new AssemblyRecipe("plane_jet", 3, "a3i_quantum", 800, 48.0,
                new String[]{P + "a3i_plane_frame", P + "a3i_turbofan", P + "a3i_nav_module",
                        P + "a3i_aviation_alloy", P + "a3i_fusion_cell"},
                new int[]{1, 1, 1, 4, 2}, P + "a3i_plane_key", 1));
    }

    /** 离心分离配方（输入 ID → 输出 ID，1:1 物料守恒，需要 ≥6000 RPM）。 */
    public static final String[][] CENTRIFUGE = {
            {"minecraft:gravel", "minecraft:flint"},
            {"minecraft:clay_ball", "minecraft:terracotta"}
    };

    /** 压缩配方（9 → 1，与标准方块压缩一致，需要 ≥120 kPa）。 */
    public static final String[][] COMPRESS = {
            {"minecraft:iron_ingot", "minecraft:iron_block"},
            {"minecraft:copper_ingot", "minecraft:copper_block"},
            {"minecraft:gold_ingot", "minecraft:gold_block"}
    };

    public static List<AssemblyRecipe> forKind(int kind) {
        List<AssemblyRecipe> out = new ArrayList<>();
        for (AssemblyRecipe r : ASSEMBLY) if (r.kind == kind) out.add(r);
        return out;
    }

    public static AssemblyRecipe byId(String id) {
        for (AssemblyRecipe r : ASSEMBLY) if (r.id.equals(id)) return r;
        return null;
    }

    /** 延迟解析物品，避免静态初始化触碰注册表。 */
    public static Item item(String id) {
        return Registries.ITEM.get(new Identifier(id));
    }

    public static ItemStack stack(String id, int count) {
        return new ItemStack(item(id), count);
    }

    /** 检查库存（前 inSlots 槽）是否满足配方，但不消耗。 */
    public static boolean matches(net.minecraft.inventory.Inventory inv, AssemblyRecipe r, int inSlots) {
        for (int i = 0; i < r.inIds.length; i++) {
            Item need = item(r.inIds[i]);
            int got = 0;
            for (int s = 0; s < inSlots; s++) {
                ItemStack st = inv.getStack(s);
                if (!st.isEmpty() && st.getItem() == need) got += st.getCount();
            }
            if (got < r.inCounts[i]) return false;
        }
        return true;
    }

    /** 从库存真实扣除配方输入。 */
    public static void consume(net.minecraft.inventory.Inventory inv, AssemblyRecipe r, int inSlots) {
        for (int i = 0; i < r.inIds.length; i++) {
            Item need = item(r.inIds[i]);
            int left = r.inCounts[i];
            for (int s = 0; s < inSlots && left > 0; s++) {
                ItemStack st = inv.getStack(s);
                if (st.isEmpty() || st.getItem() != need) continue;
                int take = Math.min(left, st.getCount());
                st.decrement(take);
                left -= take;
            }
        }
        inv.markDirty();
    }

    private A3Recipes() {}
}
