package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 中子束发生器 - 强度/通量/靶材 */
public class NeutronBeamBlockEntity extends BlockEntity {
    private int intensity = 0;
    private int flux = 0;
    private int target = 0;
    private boolean firing = false;
    public NeutronBeamBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.NEUTRON_BEAM, pos, state); }
    public int getIntensity() { return intensity; }
    public void setIntensity(int v) { this.intensity = v; markDirty(); }
    public int getFlux() { return flux; }
    public void setFlux(int v) { this.flux = v; markDirty(); }
    public int getTarget() { return target; }
    public void setTarget(int v) { this.target = v; markDirty(); }
    public boolean getFiring() { return firing; }
    public boolean isFiring() { return firing; }
    public void setFiring(boolean v) { this.firing = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NeutronBeamBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.intensity = Math.min(100, be.intensity + 2); be.flux = Math.min(1_000_000_000, be.flux + be.intensity * 10);
        be.target = Math.min(1_000_000_000, be.target + be.intensity / 20); be.firing = be.intensity > 0; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("intensity", intensity);
        nbt.putInt("flux", flux);
        nbt.putInt("target", target);
        nbt.putBoolean("firing", firing);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.intensity = nbt.getInt("intensity");
        this.flux = nbt.getInt("flux");
        this.target = nbt.getInt("target");
        this.firing = nbt.getBoolean("firing");
    }
}
