package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 物质压缩机 - 把物质压缩成致密态 */
public class MatterCompressorBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int factor = 8;
    private int processed = 0;
    private int energy = 0;
    private boolean running = false;
    public MatterCompressorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.MATTER_COMPRESSOR, pos, state); }
    public int getFactor() { return factor; }
    public void setFactor(int v) { this.factor = v; markDirty(); }
    public int getProcessed() { return processed; }
    public void setProcessed(int v) { this.processed = v; markDirty(); }
    public int getEnergy() { return energy; }
    public void setEnergy(int v) { this.energy = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, MatterCompressorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        be.running = c>0;
        if (be.running) { be.energy+=c; be.processed += c/be.factor; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("factor", factor);
        nbt.putInt("processed", processed);
        nbt.putInt("energy", energy);
        nbt.putBoolean("running", running);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.factor = nbt.getInt("factor");
        this.processed = nbt.getInt("processed");
        this.energy = nbt.getInt("energy");
        this.running = nbt.getBoolean("running");
    }
}
