package com.owner.techdemo.a3industry;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/** 1.3 Alpha 3 — 统一计量单位、独有科技、载具与装配工业（公共常量与工具）。 */
public final class A3Industry {

    public static final String PREFIX = "a3i_";

    private static final Map<String, String> NAMES = new HashMap<>();

    static {
        NAMES.put("minecraft:coal", "煤炭");
        NAMES.put("minecraft:iron_ingot", "铁锭");
        NAMES.put("minecraft:copper_ingot", "铜锭");
        NAMES.put("minecraft:gold_ingot", "金锭");
        NAMES.put("minecraft:redstone", "红石粉");
        NAMES.put("minecraft:diamond", "钻石");
        NAMES.put("minecraft:gravel", "沙砾");
        NAMES.put("minecraft:clay_ball", "黏土球");
        NAMES.put("minecraft:flint", "燧石");
        NAMES.put("minecraft:iron_block", "铁块");
        NAMES.put("minecraft:wheat", "小麦");
        NAMES.put("minecraft:wheat_seeds", "小麦种子");
        NAMES.put("starcoretech:p58z_coil", "市电线圈");
        NAMES.put("starcoretech:m113a_motor", "工业电动机");
        NAMES.put("starcoretech:t301a_steel_ingot", "淬火钢锭");
        NAMES.put("starcoretech:t301a_alloy_plate", "热工合金板");
        NAMES.put("starcoretech:a2f_chip", "总控芯片");
        NAMES.put("starcoretech:a2f_bus_module", "总线模块");
        NAMES.put("starcoretech:pa1x_transistor", "晶体管");
        NAMES.put("starcoretech:a3i_car_frame", "汽车车架");
        NAMES.put("starcoretech:a3i_plane_frame", "飞机机身");
        NAMES.put("starcoretech:a3i_electric_drive", "电驱总成");
        NAMES.put("starcoretech:a3i_ice_engine", "高压内燃机组");
        NAMES.put("starcoretech:a3i_turbofan", "涡轮风扇");
        NAMES.put("starcoretech:a3i_nav_module", "惯性导航仪");
        NAMES.put("starcoretech:a3i_motor_controller", "电控模块");
        NAMES.put("starcoretech:a3i_car_key", "汽车点火钥匙");
        NAMES.put("starcoretech:a3i_plane_key", "飞机点火钥匙");
        NAMES.put("starcoretech:a3i_aviation_alloy", "航空合金板");
        NAMES.put("starcoretech:a3i_fusion_cell", "微型聚变电芯");
        NAMES.put("starcoretech:a3i_wheel_set", "重载轮组");
        NAMES.put("starcoretech:a3i_servo", "精密伺服");
    }

    public static String itemName(Item item) {
        String id = Registries.ITEM.getId(item).toString();
        return NAMES.getOrDefault(id, id);
    }

    public static String itemName(String id) {
        return NAMES.getOrDefault(id, id);
    }

    public static String idOf(Item item) {
        return Registries.ITEM.getId(item).toString();
    }

    /** 向相邻容器（漏斗/箱子/BE 库存）插入物品，返回剩余未插入数量。 */
    public static int insertInto(World world, BlockPos pos, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof net.minecraft.inventory.Inventory inv)) return stack.getCount();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack cur = inv.getStack(i);
            if (cur.isEmpty()) {
                inv.setStack(i, stack.copy());
                return 0;
            }
            if (ItemStack.canCombine(cur, stack) && cur.getCount() < cur.getMaxCount()) {
                int n = Math.min(stack.getCount(), cur.getMaxCount() - cur.getCount());
                cur.increment(n);
                stack.decrement(n);
                inv.setStack(i, cur);
                if (stack.isEmpty()) return 0;
            }
        }
        return stack.getCount();
    }

    /** 向 Inventory 接口实例插入物品，返回剩余未插入数量。 */
    public static int copyInsert(net.minecraft.inventory.Inventory inv, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack cur = inv.getStack(i);
            if (cur.isEmpty()) {
                inv.setStack(i, stack.copy());
                return 0;
            }
            if (ItemStack.canCombine(cur, stack) && cur.getCount() < cur.getMaxCount()) {
                int n = Math.min(stack.getCount(), cur.getMaxCount() - cur.getCount());
                cur.increment(n);
                stack.decrement(n);
                inv.setStack(i, cur);
                if (stack.isEmpty()) return 0;
            }
        }
        inv.markDirty();
        return stack.getCount();
    }

    /** 把输出槽产物推入四周容器。 */
    public static void pushOutput(World world, BlockPos pos, ItemStack stack) {
        if (stack.isEmpty()) return;
        for (Direction d : Direction.values()) {
            int left = insertInto(world, pos.offset(d), stack);
            if (left < stack.getCount()) {
                stack.setCount(left);
                if (stack.isEmpty()) return;
            }
        }
    }

    public static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private A3Industry() {}
}
