package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 高级加速轨道 - 给经过矿车施加推力 */
public class RailBoosterAdvBlockEntity extends BlockEntity {
    private int power = 100;
    private int boosts = 0;
    private boolean active = true;
    public RailBoosterAdvBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.RAIL_BOOSTER_ADV, pos, state); }
    public int getPower() { return power; }
    public void setPower(int v) { this.power = v; markDirty(); }
    public int getBoosts() { return boosts; }
    public void setBoosts(int v) { this.boosts = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public static void tick(World world, BlockPos pos, BlockState state, RailBoosterAdvBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 5 != 0) return;
        if (be.active) { be.boosts++; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("power", power);
        nbt.putInt("boosts", boosts);
        nbt.putBoolean("active", active);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.power = nbt.getInt("power");
        this.boosts = nbt.getInt("boosts");
        this.active = nbt.getBoolean("active");
    }
}
