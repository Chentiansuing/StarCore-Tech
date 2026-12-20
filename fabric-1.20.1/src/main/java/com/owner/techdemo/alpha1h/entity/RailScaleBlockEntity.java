package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 称重轨道 - 累计经过矿车的载重 */
public class RailScaleBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int weight = 0;
    private int samples = 0;
    private int limit = 1000;
    public RailScaleBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.RAIL_SCALE, pos, state); }
    public int getWeight() { return weight; }
    public void setWeight(int v) { this.weight = v; markDirty(); }
    public int getSamples() { return samples; }
    public void setSamples(int v) { this.samples = v; markDirty(); }
    public int getLimit() { return limit; }
    public void setLimit(int v) { this.limit = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, RailScaleBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        if (c>0) { be.weight += c; be.samples++; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("weight", weight);
        nbt.putInt("samples", samples);
        nbt.putInt("limit", limit);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.weight = nbt.getInt("weight");
        this.samples = nbt.getInt("samples");
        this.limit = nbt.getInt("limit");
    }
}
