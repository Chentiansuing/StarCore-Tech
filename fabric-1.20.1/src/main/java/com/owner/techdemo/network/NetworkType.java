package com.owner.techdemo.network;

/** 网络类型 - Alpha 2 统一网络系统 */
public enum NetworkType {
    ENERGY("能量网络", 0),
    FLUID("流体网络", 1),
    DATA("数据网络", 2),
    MECHANICAL("机械网络", 3);

    private final String chineseName;
    private final int color;

    NetworkType(String chineseName, int color) {
        this.chineseName = chineseName;
        this.color = color;
    }

    public String getChineseName() { return chineseName; }
    public int getColor() { return color; }
}
