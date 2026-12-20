package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 绿石火把 - 信号源，向相邻绿石线注入满强度信号 15 */
public class GreenstoneTorchBlockEntity extends BlockEntity {
    private boolean powered = true;
    public GreenstoneTorchBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_TORCH, pos, state); }
    public boolean getPowered() { return powered; }
    public boolean isPowered() { return powered; }
    public void setPowered(boolean v) { this.powered = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneTorchBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        // 源点：保持激活，绿石线 tick 会读取本 BE 的 isPowered()
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putBoolean("powered", powered); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.powered = nbt.getBoolean("powered"); }
}
