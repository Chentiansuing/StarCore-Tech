package com.owner.techdemo.greenstone.entity;

import com.owner.techdemo.greenstone.GreenstoneBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 绿石活塞 - 由绿石信号驱动的强力活塞，推力计数与行程记录 */
public class GreenstonePistonBlockEntity extends BlockEntity {
    private boolean extended = false;
    private int pushes = 0;
    private int force = 15;
    public GreenstonePistonBlockEntity(BlockPos pos, BlockState state) { super(GreenstoneBlockEntities.GREENSTONE_PISTON, pos, state); }
    public boolean getExtended() { return extended; }
    public boolean isExtended() { return extended; }
    public void setExtended(boolean v) { this.extended = v; markDirty(); }
    public int getPushes() { return pushes; }
    public void setPushes(int v) { this.pushes = v; markDirty(); }
    public int getForce() { return force; }
    public void setForce(int v) { this.force = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GreenstonePistonBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int s = com.owner.techdemo.greenstone.GreenstoneNetwork.signalAt(world, pos.down());
        boolean now = s > 0;
        if (now && !be.isExtended()) { be.setExtended(true); be.setPushes(be.getPushes()+1); }
        else if (!now && be.isExtended()) be.setExtended(false);
        be.setForce(s); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putBoolean("extended", extended);
        nbt.putInt("pushes", pushes);
        nbt.putInt("force", force); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.extended = nbt.getBoolean("extended");
        this.pushes = nbt.getInt("pushes");
        this.force = nbt.getInt("force"); }
}
