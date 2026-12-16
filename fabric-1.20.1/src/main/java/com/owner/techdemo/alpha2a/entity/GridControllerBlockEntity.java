package com.owner.techdemo.alpha2a.entity;

import com.owner.techdemo.alpha2a.Alpha2aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build15a: 电网控制器 - 协调发电/储能/负载，平衡电网 */
public class GridControllerBlockEntity extends BlockEntity {
    private int generation = 0;
    private int load = 0;
    private boolean balanced = false;
    private int ticks = 0;
    public GridControllerBlockEntity(BlockPos pos, BlockState state) { super(Alpha2aBlockEntities.GRID_CONTROLLER, pos, state); }
    public int getGeneration() { return generation; }
    public void setGeneration(int v) { this.generation = v; markDirty(); }
    public int getLoad() { return load; }
    public void setLoad(int v) { this.load = v; markDirty(); }
    public boolean getBalanced() { return balanced; }
    public boolean isBalanced() { return balanced; }
    public int getTicks() { return ticks; }
    public void setTicks(int v) { this.ticks = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, GridControllerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int gen=0, load=0;
        for (int dx=-10;dx<=10;dx++) for (int dy=-4;dy<=4;dy++) for (int dz=-10;dz<=10;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof GasTurbineGen2BlockEntity g) gen += g.getOutput();
            if (e instanceof SolarArrayGen2BlockEntity s) gen += s.getOutput();
            if (e instanceof GridBatteryBankBlockEntity b) gen += b.getCharge()>0 ? b.getRate()/2 : 0;
        }
        be.setGeneration(gen); be.load = load; be.balanced = gen > 0; be.ticks++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("generation", generation);
        nbt.putInt("load", load);
        nbt.putBoolean("balanced", balanced);
        nbt.putInt("ticks", ticks);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.generation = nbt.getInt("generation");
        this.load = nbt.getInt("load");
        this.balanced = nbt.getBoolean("balanced");
        this.ticks = nbt.getInt("ticks");
    }
}
