package com.owner.techdemo.p20b;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.p20b.entity.P20bLocomotiveEntity;
import com.owner.techdemo.p20b.entity.P20bWagonEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

/** 2.0 原型 2 — 实体生成钥匙与车钩部件。 */
public final class P20bItems {

    public static final Item DIESEL_LOCO_KEY = new SpawnItem(false, false);
    public static final Item ELECTRIC_LOCO_KEY = new SpawnItem(true, false);
    public static final Item WAGON_KEY = new SpawnItem(false, true);
    public static final Item COUPLER = new Item(new Item.Settings());

    public static void register() {
        reg("p20bi_diesel_loco_key", DIESEL_LOCO_KEY);
        reg("p20bi_electric_loco_key", ELECTRIC_LOCO_KEY);
        reg("p20bi_wagon_key", WAGON_KEY);
        reg("p20bi_coupler", COUPLER);
    }

    private static void reg(String id, Item item) {
        Registry.register(Registries.ITEM, TechDemo.id(id), item);
    }

    public static final class SpawnItem extends Item {
        private final boolean electric;
        private final boolean wagon;

        public SpawnItem(boolean electric, boolean wagon) {
            super(new Item.Settings());
            this.electric = electric;
            this.wagon = wagon;
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            if (ctx.getWorld().isClient || ctx.getPlayer() == null) return ActionResult.PASS;
            ServerWorld sw = (ServerWorld) ctx.getWorld();
            BlockPos p = ctx.getBlockPos().up();
            if (wagon) {
                P20bWagonEntity w = P20bWagonEntity.TYPE.create(sw);
                if (w == null) return ActionResult.PASS;
                w.setPosition(p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5);
                sw.spawnEntity(w);
                ctx.getPlayer().sendMessage(Text.literal("§a[2.0] 已生成实体货厢 #" + w.getId()
                        + "（右键机车潜行挂接 / 右键货厢开 27 格库存）"), false);
            } else {
                P20bLocomotiveEntity lo = P20bLocomotiveEntity.TYPE.create(sw);
                if (lo == null) return ActionResult.PASS;
                lo.setPosition(p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5);
                lo.electric = electric;
                lo.syncFromItem(ctx.getStack());
                sw.spawnEntity(lo);
                ctx.getPlayer().sendMessage(Text.literal("§a[2.0] 已生成实体"
                        + (electric ? "电力" : "柴油") + "机车 #" + lo.getId()
                        + "（右键上车驾驶，潜行右键挂接货厢）"), false);
            }
            if (!ctx.getPlayer().isCreative()) ctx.getStack().decrement(1);
            return ActionResult.SUCCESS;
        }
    }

    private P20bItems() {}
}
