package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 虚空压缩机 - 把物品压缩进虚空存储 */
public class VoidCompressorBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int ratio = 64;
    private int compressed = 0;
    private int input = 0;
    private boolean active = true;
    public VoidCompressorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.VOID_COMPRESSOR, pos, state); }
    public int getRatio() { return ratio; }
    public void setRatio(int v) { this.ratio = v; markDirty(); }
    public int getCompressed() { return compressed; }
    public void setCompressed(int v) { this.compressed = v; markDirty(); }
    public int getInput() { return input; }
    public void setInput(int v) { this.input = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, VoidCompressorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        if (be.active) {
            int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
            be.input=c; be.compressed += c/be.ratio; be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("ratio", ratio);
        nbt.putInt("compressed", compressed);
        nbt.putInt("input", input);
        nbt.putBoolean("active", active);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.ratio = nbt.getInt("ratio");
        this.compressed = nbt.getInt("compressed");
        this.input = nbt.getInt("input");
        this.active = nbt.getBoolean("active");
    }
}
