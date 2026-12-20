package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 绿石灯 - 随信号强度发光的指示灯，实时显示绿石网络状态 */
public class GreenstoneLampBlockEntity extends BlockEntity {
    private int brightness = 0;
    public GreenstoneLampBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_LAMP, pos, state); }
    public int getBrightness() { return brightness; }
    public void setBrightness(int v) { this.brightness = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstoneLampBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int s = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.down());
        be.setBrightness(s); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("brightness", brightness); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.brightness = nbt.getInt("brightness"); }
}
