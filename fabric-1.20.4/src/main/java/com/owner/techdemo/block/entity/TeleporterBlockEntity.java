package com.owner.techdemo.block.entity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/**
 * 传送器方块实体 - 存储目标坐标与是否激活。
 * 后续迭代接入实体传送逻辑。
 */
public class TeleporterBlockEntity extends BlockEntity {

    private BlockPos target = null;
    private boolean active = false;

    public TeleporterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TELEPORTER, pos, state);
    }

    public BlockPos getTarget() {
        return target;
    }

    public void setTarget(BlockPos target) {
        this.target = target;
        markDirty();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("Active", active);
        if (target != null) {
            nbt.putInt("TargetX", target.getX());
            nbt.putInt("TargetY", target.getY());
            nbt.putInt("TargetZ", target.getZ());
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.active = nbt.getBoolean("Active");
        if (nbt.contains("TargetX") && nbt.contains("TargetY") && nbt.contains("TargetZ")) {
            this.target = new BlockPos(nbt.getInt("TargetX"), nbt.getInt("TargetY"), nbt.getInt("TargetZ"));
        }
    }
}
