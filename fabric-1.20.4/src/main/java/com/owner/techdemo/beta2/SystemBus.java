package com.owner.techdemo.beta2;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Beta 2 跨系统生态总线 —— 让成就/网络/能量/配方/升级系统互相触发。
 * 一个轻量事件总线：各系统 emit 事件，订阅者（包括成就系统）响应。
 */
public final class SystemBus {

    /** 事件类型 */
    public enum Event {
        MACHINE_PLACED, ITEM_CRAFTED, NETWORK_FORMED, PORTAL_ACTIVATED,
        UPGRADE_INSTALLED, CHUNK_MINED, DIMENSION_ENTERED, CART_DELIVERED
    }

    /** 事件载荷 */
    public record Payload(Event event, World world, BlockPos pos, PlayerEntity player, Object data) {}

    private static final List<Consumer<Payload>> LISTENERS = new ArrayList<>();

    /** 订阅事件 */
    public static void subscribe(Consumer<Payload> listener) {
        LISTENERS.add(listener);
    }

    /** 发出事件（所有订阅者依次响应） */
    public static void emit(Event event, World world, BlockPos pos, PlayerEntity player, Object data) {
        if (world == null || world.isClient) return;
        Payload p = new Payload(event, world, pos, player, data);
        for (Consumer<Payload> l : LISTENERS) {
            try { l.accept(p); }
            catch (Exception e) { System.err.println("[StarCore] SystemBus listener error: " + e.getMessage()); }
        }
    }

    /** 便捷 emit（无玩家/数据） */
    public static void emit(Event event, World world, BlockPos pos) {
        emit(event, world, pos, null, null);
    }

    /** 全局统计（跨系统累计） */
    public static final class Stats {
        public static int machinesPlaced = 0;
        public static int itemsCrafted = 0;
        public static int networksFormed = 0;
        public static int portalsActivated = 0;
        public static int upgradesInstalled = 0;
        public static int chunksMined = 0;
        public static int dimensionVisits = 0;
        public static int cartDeliveries = 0;

        public static void record(Event e) {
            switch (e) {
                case MACHINE_PLACED -> machinesPlaced++;
                case ITEM_CRAFTED -> itemsCrafted++;
                case NETWORK_FORMED -> networksFormed++;
                case PORTAL_ACTIVATED -> portalsActivated++;
                case UPGRADE_INSTALLED -> upgradesInstalled++;
                case CHUNK_MINED -> chunksMined++;
                case DIMENSION_ENTERED -> dimensionVisits++;
                case CART_DELIVERED -> cartDeliveries++;
            }
        }

        public static String report() {
            return "§b[生态总线统计]\n"
                    + "§7机器放置: §f" + machinesPlaced + "\n"
                    + "§7物品加工: §f" + itemsCrafted + "\n"
                    + "§7网络组建: §f" + networksFormed + "\n"
                    + "§7传送门激活: §f" + portalsActivated + "\n"
                    + "§7升级安装: §f" + upgradesInstalled + "\n"
                    + "§7方块挖掘: §f" + chunksMined + "\n"
                    + "§7维度访问: §f" + dimensionVisits + "\n"
                    + "§7矿车送达: §f" + cartDeliveries;
        }
    }

    private SystemBus() {}
}
