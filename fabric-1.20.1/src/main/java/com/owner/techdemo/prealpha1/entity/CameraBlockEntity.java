package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 摄像机 - 扫描视野内实体并统计，可旋转朝向，接红石触发拍照 */
public class CameraBlockEntity extends BlockEntity {
    private int entities = 0;
    private int shots = 0;
    private int range = 12;
    private int facing = 0;
    public CameraBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.CAMERA, pos, state); }
    public int getEntities() { return entities; }
    public void setEntities(int v) { this.entities = v; markDirty(); }
    public int getShots() { return shots; }
    public void setShots(int v) { this.shots = v; markDirty(); }
    public int getRange() { return range; }
    public void setRange(int v) { this.range = v; markDirty(); }
    public int getFacing() { return facing; }
    public void setFacing(int v) { this.facing = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, CameraBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n = world.getEntitiesByClass(net.minecraft.entity.Entity.class,
            net.minecraft.util.math.Box.of(pos.toCenterPos(),be.getRange(),be.getRange(),be.getRange()),
            e -> !(e instanceof net.minecraft.entity.ItemEntity)).size();
        be.setEntities(n);
        int rs = world.getEmittedRedstonePower(pos.down(), net.minecraft.util.math.Direction.DOWN);
        if (rs>0) be.setShots(be.getShots()+1);
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("entities", entities);
        nbt.putInt("shots", shots);
        nbt.putInt("range", range);
        nbt.putInt("facing", facing); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.entities = nbt.getInt("entities");
        this.shots = nbt.getInt("shots");
        this.range = nbt.getInt("range");
        this.facing = nbt.getInt("facing"); }
}
