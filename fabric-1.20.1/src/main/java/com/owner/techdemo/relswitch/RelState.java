package com.owner.techdemo.relswitch;

import java.util.Locale;

/** 1.3 正式版 — 开关/拉闸器 5 态方块状态。 */
public enum RelState implements net.minecraft.util.StringIdentifiable {
    OPEN("断开", "§7"),
    CLOSED("合闸", "§a"),
    TRIPPED("跳闸/跌落", "§c"),
    TEST("测试", "§e"),
    LOCKED("锁定", "§b");

    public final String label;
    public final String color;

    RelState(String label, String color) {
        this.label = label;
        this.color = color;
    }

    @Override
    public String asString() { return name().toLowerCase(Locale.ROOT); }
}
