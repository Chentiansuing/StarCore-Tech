package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 大型齿轮 - 传动枢纽，统计相邻传动件与传递扭矩 */
public class DevLargeGearBlockEntity extends BlockEntity {
    private int teeth = 32;
    private int torque = 0;
    private int links = 0;
    private boolean spinning = false;
    public DevLargeGearBlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_LARGE_GEAR, pos, state); }
    public int getTeeth() { return teeth; }
    public void setTeeth(int v) { this.teeth = v; markDirty(); }
    public int getTorque() { return torque; }
    public void setTorque(int v) { this.torque = v; markDirty(); }
    public int getLinks() { return links; }
    public void setLinks(int v) { this.links = v; markDirty(); }
    public boolean getSpinning() { return spinning; }
    public boolean isSpinning() { return spinning; }
    public void setSpinning(boolean v) { this.spinning = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevLargeGearBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-2;dx<=2;dx++) for (int dy=-1;dy<=1;dy++) for (int dz=-2;dz<=2;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("dev1")) n++;
        }
        be.links = n; be.torque = n * 15; be.spinning = n > 0; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("teeth", teeth);
        nbt.putInt("torque", torque);
        nbt.putInt("links", links);
        nbt.putBoolean("spinning", spinning); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.teeth = nbt.getInt("teeth");
        this.torque = nbt.getInt("torque");
        this.links = nbt.getInt("links");
        this.spinning = nbt.getBoolean("spinning"); }
}
