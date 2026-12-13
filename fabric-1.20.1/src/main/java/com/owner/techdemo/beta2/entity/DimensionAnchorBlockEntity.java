package com.owner.techdemo.beta2.entity;

import com.owner.techdemo.beta2.Beta2BlockEntities;
import com.owner.techdemo.beta2.dimension.TechDimension;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/** 维度锚点 - 右击在 主世界 ↔ 科技维度 之间往返 */
public class DimensionAnchorBlockEntity extends BlockEntity {
    private int uses = 0;

    public DimensionAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(Beta2BlockEntities.DIMENSION_ANCHOR, pos, state);
    }

    public int getUses() { return uses; }

    /** 切换维度（由右击事件调用） */
    public void teleport(net.minecraft.entity.Entity entity) {
        if (TechDimension.inDimension(getPos())) {
            TechDimension.exit(world, entity);
        } else {
            TechDimension.enter(world, entity);
        }
        uses++;
        markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt); nbt.putInt("Uses", uses); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt); this.uses = nbt.getInt("Uses"); }
}
