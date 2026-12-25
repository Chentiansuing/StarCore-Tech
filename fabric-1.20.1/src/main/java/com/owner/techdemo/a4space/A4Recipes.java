package com.owner.techdemo.a4space;

import com.owner.techdemo.a3industry.A3Blocks;
import com.owner.techdemo.a3industry.A3Items;
import net.minecraft.item.Item;

/** 1.3 Alpha 4 — 火箭总装架 5 条真实装配配方（严格校验科技、物料与耗时）。 */
public final class A4Recipes {

    public record AssemblyRecipe(String label, Item out, int techIdx, int ticks, Item[] in, int[] counts) {
        public String inputLine() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < in.length; i++) {
                if (i > 0) sb.append(" + ");
                sb.append(counts[i]).append("×").append(A3IndustryName.of(in[i]));
            }
            return sb.toString();
        }
    }

    /** 名称查询辅助（避免直接依赖 A3Industry 的 itemName 静态方法重载歧义）。 */
    private static final class A3IndustryName {
        static String of(Item item) {
            return com.owner.techdemo.a3industry.A3Industry.itemName(item);
        }
    }

    public static final AssemblyRecipe[] ASSEMBLY = {
            new AssemblyRecipe("RP-1/LOX 液体火箭", A4Items.ROCKET_KEY, 9, 600,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.TURBOPUMP, A4Items.NOZZLE,
                            A4Items.GUIDANCE_CORE, A4Items.HEAT_SHIELD, A3Items.FUSION_CELL },
                    new int[] { 4, 2, 1, 1, 2, 1 }),
            new AssemblyRecipe("LH2/LOX 重型液体火箭", A4Items.ROCKET_KEY, 8, 800,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.TURBOPUMP, A4Items.NOZZLE,
                            A4Items.GUIDANCE_CORE, A4Items.HEAT_SHIELD, A4Items.LH2_CANISTER },
                    new int[] { 4, 2, 2, 1, 2, 2 }),
            new AssemblyRecipe("对地遥感卫星", A4Items.SATELLITE_KEY, 11, 400,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.SOLAR_PANEL, A4Items.GUIDANCE_CORE,
                            A4Blocks.EARTH_OBSERVER.asItem() },
                    new int[] { 2, 2, 1, 1 }),
            new AssemblyRecipe("轨道遥测中继卫星", A4Items.SATELLITE_KEY, 11, 400,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.SOLAR_PANEL, A4Items.GUIDANCE_CORE,
                            A4Blocks.ORBIT_RELAY.asItem() },
                    new int[] { 2, 2, 1, 1 }),
            new AssemblyRecipe("微重力实验卫星", A4Items.SATELLITE_KEY, 11, 400,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.SOLAR_PANEL, A4Items.GUIDANCE_CORE,
                            A4Blocks.MICROGRAVITY_LAB.asItem() },
                    new int[] { 2, 2, 1, 1 })
    };

    private A4Recipes() {}
}
