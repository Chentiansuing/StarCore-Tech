package com.owner.techdemo.alpha3;

import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Alpha 3 轨道逻辑 - 推动原版矿车、检测、装卸货 */
public final class RailLogic {

    private RailLogic() {}

    /** 动力轨道：推动上方矿车沿指定速度前进 */
    public static void poweredTick(World world, BlockPos pos, double speed) {
        if (world.isClient) return;
        Box box = new Box(pos.getX()+0.1, pos.getY(), pos.getZ()+0.1,
                pos.getX()+0.9, pos.getY()+1.2, pos.getZ()+0.9);
        for (AbstractMinecartEntity cart : world.getEntitiesByClass(
                AbstractMinecartEntity.class, box, e -> true)) {
            net.minecraft.util.math.Vec3d v = cart.getVelocity();
            double len = Math.sqrt(v.x*v.x + v.z*v.z);
            double nx = len > 0.001 ? v.x/len : 0;
            double nz = len > 0.001 ? v.z/len : 0;
            cart.setVelocity(nx*speed, v.y, nz*speed);
        }
    }

    /** 检测轨道：上方有矿车时输出红石强度 */
    public static int detectPower(World world, BlockPos pos) {
        if (world == null) return 0;
        Box box = new Box(pos.getX()+0.1, pos.getY(), pos.getZ()+0.1,
                pos.getX()+0.9, pos.getY()+1.2, pos.getZ()+0.9);
        return world.getEntitiesByClass(AbstractMinecartEntity.class, box, e -> true).isEmpty() ? 0 : 15;
    }

    /** 矿车装载机：把附近掉落物装进矿车 */
    public static void loaderTick(World world, BlockPos pos) {
        if (world.isClient || world.getTime()%10 != 0) return;
        Box box = new Box(pos.getX()-2, pos.getY(), pos.getZ()-2,
                pos.getX()+3, pos.getY()+2, pos.getZ()+3);
        for (AbstractMinecartEntity cart : world.getEntitiesByClass(
                AbstractMinecartEntity.class, box, e -> true)) {
            if (!(cart instanceof net.minecraft.entity.vehicle.StorageMinecartEntity storage)) continue;
            net.minecraft.inventory.Inventory inv = storage; // StorageMinecartEntity implements Inventory
            for (net.minecraft.entity.ItemEntity item : world.getEntitiesByClass(
                    net.minecraft.entity.ItemEntity.class, box, e -> true)) {
                // 找第一个空槽放入
                for (int slot = 0; slot < inv.size(); slot++) {
                    if (inv.getStack(slot).isEmpty()) {
                        inv.setStack(slot, item.getStack().copy());
                        item.discard();
                        inv.markDirty();
                        break;
                    }
                }
                break;
            }
        }
    }

    /** 矿车卸载机：把矿车物品丢到地面 */
    public static void unloaderTick(World world, BlockPos pos) {
        if (world.isClient || world.getTime()%10 != 0) return;
        Box box = new Box(pos.getX()-2, pos.getY(), pos.getZ()-2,
                pos.getX()+3, pos.getY()+2, pos.getZ()+3);
        for (AbstractMinecartEntity cart : world.getEntitiesByClass(
                AbstractMinecartEntity.class, box, e -> true)) {
            if (!(cart instanceof net.minecraft.entity.vehicle.StorageMinecartEntity storage)) continue;
            net.minecraft.inventory.Inventory inv = storage;
            for (int i = 0; i < inv.size(); i++) {
                net.minecraft.item.ItemStack s = inv.getStack(i);
                if (!s.isEmpty()) {
                    net.minecraft.entity.ItemEntity drop = new net.minecraft.entity.ItemEntity(
                            world, pos.getX()+0.5, pos.getY()+1, pos.getZ()+0.5, s.copy());
                    world.spawnEntity(drop);
                    inv.setStack(i, net.minecraft.item.ItemStack.EMPTY);
                    break;
                }
            }
        }
    }
}
