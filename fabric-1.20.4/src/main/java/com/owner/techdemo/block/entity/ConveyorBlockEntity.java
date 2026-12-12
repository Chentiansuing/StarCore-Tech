package com.owner.techdemo.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * 传送带方块实体 - 记录朝向（推进方向）。
 * 后续迭代接入物品实体推进逻辑。
 */
public class ConveyorBlockEntity extends BlockEntity {

    private Direction facing = Direction.NORTH;

    public ConveyorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONVEYOR, pos, state);
    }

    public Direction getFacing() {
        return facing;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Facing", facing.getId());
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Facing")) {
            this.facing = Direction.byId(nbt.getInt("Facing"));
        }
    }
}
