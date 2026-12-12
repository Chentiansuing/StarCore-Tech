package com.owner.techdemo.storage;

/**
 * 存储等级枚举 - 统一描述物品/能量/流体存储的三个层级。
 */
public enum StorageTier {
    BASIC("基础", 1),
    ADVANCED("高级", 4),
    ULTIMATE("终极", 16);

    private final String chineseName;
    private final int multiplier;

    StorageTier(String chineseName, int multiplier) {
        this.chineseName = chineseName;
        this.multiplier = multiplier;
    }

    public String getChineseName() {
        return chineseName;
    }

    public int getMultiplier() {
        return multiplier;
    }

    public int scale(int baseValue) {
        return baseValue * multiplier;
    }
}
