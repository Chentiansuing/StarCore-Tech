package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 相位调节器 - 调节相位差与稳定度 */
public class PhaseRegulatorBlockEntity extends BlockEntity {
    private int phase = 0;
    private int stability = 100;
    private int adjustments = 0;
    private boolean locked = false;
    public PhaseRegulatorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.PHASE_REGULATOR, pos, state); }
    public int getPhase() { return phase; }
    public void setPhase(int v) { this.phase = v; markDirty(); }
    public int getStability() { return stability; }
    public void setStability(int v) { this.stability = v; markDirty(); }
    public int getAdjustments() { return adjustments; }
    public void setAdjustments(int v) { this.adjustments = v; markDirty(); }
    public boolean getLocked() { return locked; }
    public boolean isLocked() { return locked; }
    public void setLocked(boolean v) { this.locked = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, PhaseRegulatorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        if (!be.locked) { be.phase = (be.phase + 1) % 360; be.adjustments++; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("phase", phase);
        nbt.putInt("stability", stability);
        nbt.putInt("adjustments", adjustments);
        nbt.putBoolean("locked", locked);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.phase = nbt.getInt("phase");
        this.stability = nbt.getInt("stability");
        this.adjustments = nbt.getInt("adjustments");
        this.locked = nbt.getBoolean("locked");
    }
}
