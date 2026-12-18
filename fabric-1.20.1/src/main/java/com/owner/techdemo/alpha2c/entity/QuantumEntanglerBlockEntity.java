package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 量子纠缠器 - 链路配对与同步计数 */
public class QuantumEntanglerBlockEntity extends BlockEntity {
    private int link = 0;
    private int pairs = 0;
    private int syncs = 0;
    private boolean stable = true;
    public QuantumEntanglerBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.QUANTUM_ENTANGLER, pos, state); }
    public int getLink() { return link; }
    public void setLink(int v) { this.link = v; markDirty(); }
    public int getPairs() { return pairs; }
    public void setPairs(int v) { this.pairs = v; markDirty(); }
    public int getSyncs() { return syncs; }
    public void setSyncs(int v) { this.syncs = v; markDirty(); }
    public boolean getStable() { return stable; }
    public boolean isStable() { return stable; }
    public void setStable(boolean v) { this.stable = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumEntanglerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-6;dx<=6;dx++) for (int dy=-3;dy<=3;dy++) for (int dz=-6;dz<=6;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e != null && e.getClass().getName().contains("alpha2c")) n++;
        }
        be.pairs=n/2; be.syncs+=be.pairs; be.stable=n>0; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("link", link);
        nbt.putInt("pairs", pairs);
        nbt.putInt("syncs", syncs);
        nbt.putBoolean("stable", stable);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.link = nbt.getInt("link");
        this.pairs = nbt.getInt("pairs");
        this.syncs = nbt.getInt("syncs");
        this.stable = nbt.getBoolean("stable");
    }
}
