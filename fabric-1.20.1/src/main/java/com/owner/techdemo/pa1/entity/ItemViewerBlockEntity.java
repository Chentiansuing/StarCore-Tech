package com.owner.techdemo.pa1.entity;

import com.owner.techdemo.pa1.PA1BlockEntities;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/** 物品查看器 - 存储"上次扫描的容器内容摘要"，配合右键显示 */
public class ItemViewerBlockEntity extends BlockEntity {
    private String lastScan = "无数据";

    public ItemViewerBlockEntity(BlockPos pos, BlockState state) {
        super(PA1BlockEntities.ITEM_VIEWER, pos, state);
    }

    public String getLastScan() { return lastScan; }
    public void setLastScan(String text) { this.lastScan = text; markDirty(); }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("LastScan", lastScan);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.lastScan = nbt.getString("LastScan");
    }
}
