package com.owner.techdemo.a5deepspace;

import com.owner.techdemo.a3industry.A3Items;
import com.owner.techdemo.a3industry.A3Tech;
import com.owner.techdemo.a4space.A4Items;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** 1.3 Alpha 5 — 深空探测器与轨道站总装配方（严格校验科技、物料与耗时）。 */
public final class A5Recipes {

    public record AssemblyRecipe(String label, Item out, int techIdx, int ticks, int payload,
                                 Item[] in, int[] counts) {
        public String inputLine() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < in.length; i++) {
                if (i > 0) sb.append(" + ");
                sb.append(counts[i]).append("×").append(
                        com.owner.techdemo.a3industry.A3Industry.itemName(in[i]));
            }
            return sb.toString();
        }
    }

    /** 探测器总装（PROBE_ASSEMBLER）：payload 对应 A5DeepSpace.PROBE_*。 */
    public static final AssemblyRecipe[] PROBE = {
            new AssemblyRecipe("勘测型深空探测器", A5Items.PROBE_KEY, 14, 600, A5DeepSpace.PROBE_SURVEY,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.SOLAR_PANEL, A4Items.GUIDANCE_CORE,
                            A5Items.ION_THRUSTER, A5Items.SUPERCONDUCTOR },
                    new int[] { 2, 2, 1, 1, 2 }),
            new AssemblyRecipe("科学型深空探测器", A5Items.PROBE_KEY, 14, 800, A5DeepSpace.PROBE_SCIENCE,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.SOLAR_PANEL, A4Items.GUIDANCE_CORE,
                            A5Items.ION_THRUSTER, A5Items.DEUTERIUM_CELL },
                    new int[] { 2, 3, 1, 1, 4 }),
            new AssemblyRecipe("中继型深空探测器", A5Items.PROBE_KEY, 15, 700, A5DeepSpace.PROBE_RELAY,
                    new Item[] { A3Items.AVIATION_ALLOY, A4Items.SOLAR_PANEL, A5Blocks.DEEP_SPACE_ARRAY.asItem(),
                            A5Items.ION_THRUSTER, A5Items.SUPERCONDUCTOR },
                    new int[] { 2, 2, 1, 1, 1 })
    };

    /** 轨道船坞总装（ORBITAL_SHIPYARD）。 */
    public static final AssemblyRecipe[] SHIPYARD = {
            new AssemblyRecipe("深空轨道站核心舱", A5Items.STATION_KEY, 15, 1200, -1,
                    new Item[] { A3Items.AVIATION_ALLOY, A5Items.SUPERCONDUCTOR, A5Blocks.FUSION_COIL.asItem(),
                            A4Items.GUIDANCE_CORE, A5Items.HELIUM3_CELL },
                    new int[] { 6, 4, 2, 1, 2 }),
            new AssemblyRecipe("小行星采样返回舱", A5Items.ORE_CAPSULE, 13, 500, -1,
                    new Item[] { Items.IRON_INGOT, A5Items.SUPERCONDUCTOR, A5Items.ION_THRUSTER },
                    new int[] { 4, 1, 1 })
    };

    public static String techName(int idx) {
        return idx >= 0 && idx < A3Tech.COUNT ? A3Tech.NAMES[idx] : "?";
    }

    private A5Recipes() {}
}
