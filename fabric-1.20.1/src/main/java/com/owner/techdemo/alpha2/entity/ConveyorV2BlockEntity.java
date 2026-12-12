package com.owner.techdemo.alpha2.entity;

import com.owner.techdemo.alpha2.Alpha2BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 高速传送带方块实体 - 可配置速度，记录推进统计 */
public class ConveyorV2BlockEntity extends BlockEntity {
    private Direction facing = Direction.NORTH;
    private int speed = 2;      // 1-5 档速度
    private int moved = 0;

    public ConveyorV2BlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2BlockEntities.CONVEYOR_V2, pos, state);
    }

    public Direction getFacing() { return facing; }
    public void setFacing(Direction d) { this.facing = d; markDirty(); }
    public int getSpeed() { return speed; }
    public void setSpeed(int s) { this.speed = Math.max(1, Math.min(5, s)); markDirty(); }
    public int getMoved() { return moved; }
    public void incrementMoved() { this.moved++; markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, ConveyorV2BlockEntity be) {
        if (world.isClient) return;
        double v = 0.08 * be.speed;
        net.minecraft.util.math.Box box = new net.minecraft.util.math.Box(
                pos.getX(), pos.getY()+1, pos.getZ(), pos.getX()+1, pos.getY()+1.5, pos.getZ()+1);
        for (net.minecraft.entity.ItemEntity item : world.getEntitiesByClass(
                net.minecraft.entity.ItemEntity.class, box, e -> true)) {
            item.setVelocity(be.facing.getOffsetX()*v, item.getVelocity().y, be.facing.getOffsetZ()*v);
            be.incrementMoved();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Facing", facing.getId()); nbt.putInt("Speed", speed); nbt.putInt("Moved", moved);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Facing")) this.facing = Direction.byId(nbt.getInt("Facing"));
        this.speed = nbt.getInt("Speed"); this.moved = nbt.getInt("Moved");
    }
}
