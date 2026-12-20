package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 绿石压力板 - 检测上方实体并输出满强度绿石信号 */
public class GreenstonePlateBlockEntity extends BlockEntity {
    private boolean pressed = false;
    private int count = 0;
    public GreenstonePlateBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_PLATE, pos, state); }
    public boolean getPressed() { return pressed; }
    public boolean isPressed() { return pressed; }
    public void setPressed(boolean v) { this.pressed = v; markDirty(); }
    public int getCount() { return count; }
    public void setCount(int v) { this.count = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstonePlateBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n = world.getEntitiesByClass(net.minecraft.entity.Entity.class,
            net.minecraft.util.math.Box.of(pos.up().toCenterPos(), 1.0, 1.0, 1.0), e -> true).size();
        be.setPressed(n > 0); be.setCount(n); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putBoolean("pressed", pressed);
        nbt.putInt("count", count); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.pressed = nbt.getBoolean("pressed");
        this.count = nbt.getInt("count"); }
}
