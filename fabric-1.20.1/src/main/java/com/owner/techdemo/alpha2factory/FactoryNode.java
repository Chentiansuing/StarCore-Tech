package com.owner.techdemo.alpha2factory;

/** 1.3 Alpha 2 — 工厂域节点统一接口。 */
public interface FactoryNode {

    /** 节点角色名（调度器 / 遥测 / 继电器 / 出货仓 / 订单 / 结算 / 联锁）。 */
    default String factoryRole() { return "node"; }

    /** 节点是否参与工厂总控。 */
    default boolean factoryEnabled() { return true; }

    /** 节点向工厂域输出的红石信号（0..15）。 */
    default int factorySignal() { return 0; }
}
