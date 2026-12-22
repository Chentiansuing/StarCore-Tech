package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/** 自动贩卖机：潜行右键切换商品，右键从账户扣款并直接给玩家一件商品。 */
public class VendorBlockEntity extends BlockEntity {
    private int index = 0;

    public VendorBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.VENDOR, pos, state);
    }

    public int getIndex() { return index; }

    public void cycle() {
        index = (index + 1) % 9;
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("index", index);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        index = Math.floorMod(nbt.getInt("index"), 9);
    }
}
