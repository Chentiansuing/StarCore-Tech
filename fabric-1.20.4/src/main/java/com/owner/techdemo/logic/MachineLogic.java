package com.owner.techdemo.logic;

import com.owner.techdemo.block.entity.AdvancedHopperBlockEntity;
import com.owner.techdemo.block.entity.ConveyorBlockEntity;
import com.owner.techdemo.block.entity.TeleporterBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

/**
 * Demo 4 功能逻辑集合 - 把 Demo 3 的数据结构真正接上行为。
 */
public final class MachineLogic {

    private MachineLogic() {
    }

    /**
     * 高级漏斗：从正上方容器提取一件物品，输出到正下方容器。
     * 每 tick 调用（可后续加入冷却）。
     */
    public static void hopperTick(World world, BlockPos pos, AdvancedHopperBlockEntity be) {
        if (world.isClient) return;
        Inventory hopper = be.getInventory();
        // 吸收上方 ItemEntity
        Box box = new Box(pos.getX(), pos.getY() + 1, pos.getZ(),
                pos.getX() + 1, pos.getY() + 2, pos.getZ() + 1);
        for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, e -> true)) {
            HopperBlockEntity.extract(hopper, item);
        }
        // 向上方容器提取
        Inventory above = getInventory(world, pos.up());
        if (above != null) {
            for (int i = 0; i < above.size(); i++) {
                ItemStack stack = above.getStack(i);
                if (!stack.isEmpty()) {
                    ItemStack remainder = HopperBlockEntity.transfer(above, hopper, stack.copy(), Direction.DOWN);
                    above.setStack(i, remainder);
                    break;
                }
            }
        }
        // 向下方容器输出
        Inventory below = getInventory(world, pos.down());
        if (below != null) {
            for (int i = 0; i < hopper.size(); i++) {
                ItemStack stack = hopper.getStack(i);
                if (!stack.isEmpty()) {
                    ItemStack remainder = HopperBlockEntity.transfer(hopper, below, stack.copy(), Direction.DOWN);
                    hopper.setStack(i, remainder);
                    break;
                }
            }
        }
    }

    /** 传送带：推动上方的物品实体沿朝向移动 */
    public static void conveyorTick(World world, BlockPos pos, ConveyorBlockEntity be) {
        if (world.isClient) return;
        Direction facing = be.getFacing();
        double speed = 0.15;
        Box box = new Box(pos.getX(), pos.getY() + 1, pos.getZ(),
                pos.getX() + 1, pos.getY() + 1.5, pos.getZ() + 1);
        for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, box, e -> true)) {
            item.setVelocity(
                    facing.getOffsetX() * speed,
                    item.getVelocity().y,
                    facing.getOffsetZ() * speed);
        }
    }

    /** 传送器：把踩在其上的非物品实体传送到目标坐标 */
    public static void teleporterTick(World world, BlockPos pos, TeleporterBlockEntity be) {
        if (world.isClient || !be.isActive() || be.getTarget() == null) return;
        if (!(world instanceof ServerWorld serverWorld)) return;
        Box box = new Box(pos.getX() + 0.1, pos.getY() + 1, pos.getZ() + 0.1,
                pos.getX() + 0.9, pos.getY() + 2, pos.getZ() + 0.9);
        List<Entity> entities = world.getEntitiesByClass(Entity.class, box,
                e -> !(e instanceof ItemEntity));
        for (Entity entity : entities) {
            BlockPos t = be.getTarget();
            entity.teleport(serverWorld, t.getX() + 0.5, t.getY() + 1, t.getZ() + 0.5,
                    java.util.Collections.emptySet(), entity.getYaw(), entity.getPitch());
        }
    }

    private static Inventory getInventory(World world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof Inventory inv ? inv : null;
    }
}
