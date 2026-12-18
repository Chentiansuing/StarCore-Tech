package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 空间锚点 - 记录坐标与锚定状态 */
public class SpatialAnchorBlockEntity extends BlockEntity {
    private int x = 0;
    private int y = 0;
    private int z = 0;
    private boolean anchored = false;
    public SpatialAnchorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.SPATIAL_ANCHOR, pos, state); }
    public int getX() { return x; }
    public void setX(int v) { this.x = v; markDirty(); }
    public int getY() { return y; }
    public void setY(int v) { this.y = v; markDirty(); }
    public int getZ() { return z; }
    public void setZ(int v) { this.z = v; markDirty(); }
    public boolean getAnchored() { return anchored; }
    public boolean isAnchored() { return anchored; }
    public void setAnchored(boolean v) { this.anchored = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, SpatialAnchorBlockEntity be) {
        if (world.isClient) return;
        if (be.anchored) return;
        be.x = pos.getX(); be.y = pos.getY(); be.z = pos.getZ(); be.anchored = true; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("x", x);
        nbt.putInt("y", y);
        nbt.putInt("z", z);
        nbt.putBoolean("anchored", anchored);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.x = nbt.getInt("x");
        this.y = nbt.getInt("y");
        this.z = nbt.getInt("z");
        this.anchored = nbt.getBoolean("anchored");
    }
}
