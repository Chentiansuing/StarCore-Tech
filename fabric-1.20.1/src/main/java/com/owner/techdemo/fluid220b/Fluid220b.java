package com.owner.techdemo.fluid220b;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.registry.Registries;

/** 1.3 Alpha Milestone 2 build 220b — 工艺流体标识与元数据（纯字符串，零 Fluid 注册风险）。 */
public final class Fluid220b {
    public static final String WATER = "minecraft:water";
    public static final String LAVA = "minecraft:lava";
    public static final String MILK = "minecraft:milk";
    public static final String STEAM = "starcoretech:steam";
    public static final String COOLANT = "starcoretech:coolant";
    public static final String ELECTROLYTE = "starcoretech:electrolyte";

    private static final String[] IDS = {WATER, LAVA, MILK, STEAM, COOLANT, ELECTROLYTE};
    private static final String[] NAMES = {"水", "岩浆", "牛奶", "高压蒸汽", "冷却液", "电解液"};

    public static boolean isKnown(String id) {
        if (id == null || id.isEmpty()) return false;
        for (String s : IDS) if (s.equals(id)) return true;
        return false;
    }

    public static String display(String id) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return NAMES[i];
        return id == null || id.isEmpty() ? "空" : id;
    }

    /** 取对应原版桶物品（未知工艺流体返回空桶，不可装桶）。 */
    public static Item bucket(String id) {
        if (WATER.equals(id)) return Items.WATER_BUCKET;
        if (LAVA.equals(id)) return Items.LAVA_BUCKET;
        if (MILK.equals(id)) return Items.MILK_BUCKET;
        return Items.BUCKET;
    }

    /** 从桶物品反推流体 ID；非桶返回空串。 */
    public static String fromBucket(Item item) {
        if (item == Items.WATER_BUCKET) return WATER;
        if (item == Items.LAVA_BUCKET) return LAVA;
        if (item == Items.MILK_BUCKET) return MILK;
        return "";
    }

    /** 从世界方块反推可抽取流体 ID。 */
    public static String fromBlock(net.minecraft.block.BlockState state) {
        if (state.isOf(net.minecraft.block.Blocks.WATER) && state.getFluidState().isStill()) return WATER;
        if (state.isOf(net.minecraft.block.Blocks.LAVA) && state.getFluidState().isStill()) return LAVA;
        return "";
    }

    private Fluid220b() {}
}
