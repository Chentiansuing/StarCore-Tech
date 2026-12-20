package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 托卡马克反应堆 - 磁约束聚变，温度/等离子体/约束 */
public class TokamakReactorBlockEntity extends BlockEntity {
    private int temperature = 150000000;
    private int plasma = 0;
    private int confinement = 100;
    private boolean stable = false;
    public TokamakReactorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.TOKAMAK_REACTOR, pos, state); }
    public int getTemperature() { return temperature; }
    public void setTemperature(int v) { this.temperature = v; markDirty(); }
    public int getPlasma() { return plasma; }
    public void setPlasma(int v) { this.plasma = v; markDirty(); }
    public int getConfinement() { return confinement; }
    public void setConfinement(int v) { this.confinement = v; markDirty(); }
    public boolean getStable() { return stable; }
    public boolean isStable() { return stable; }
    public void setStable(boolean v) { this.stable = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, TokamakReactorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int mag=0;
        for (int dx=-4;dx<=4;dx++) for (int dy=-2;dy<=2;dy++) for (int dz=-4;dz<=4;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof MagneticCoilBlockEntity) mag++;
        }
        be.plasma = mag * 12; be.temperature = (int) Math.min(1_000_000_000L, 150000000L + (long) mag * 5000000L);
        be.confinement = Math.min(100, mag * 10 + 20); be.stable = mag >= 6;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("temperature", temperature);
        nbt.putInt("plasma", plasma);
        nbt.putInt("confinement", confinement);
        nbt.putBoolean("stable", stable);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.temperature = nbt.getInt("temperature");
        this.plasma = nbt.getInt("plasma");
        this.confinement = nbt.getInt("confinement");
        this.stable = nbt.getBoolean("stable");
    }
}
