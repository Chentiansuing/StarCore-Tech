package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import com.owner.techdemo.alpha2d.Alpha2dBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 粒子加速器 - 射频加速，能量/速度/粒子数 */
public class ParticleAcceleratorBlockEntity extends BlockEntity {
    private int energy = 0;
    private int velocity = 0;
    private int particles = 0;
    private boolean active = false;
    public ParticleAcceleratorBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.PARTICLE_ACCELERATOR, pos, state); }
    public int getEnergy() { return energy; }
    public void setEnergy(int v) { this.energy = v; markDirty(); }
    public int getVelocity() { return velocity; }
    public void setVelocity(int v) { this.velocity = v; markDirty(); }
    public int getParticles() { return particles; }
    public void setParticles(int v) { this.particles = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ParticleAcceleratorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int cav=0;
        for (int dx=-6;dx<=6;dx++) for (int dy=-1;dy<=1;dy++) for (int dz=-6;dz<=6;dz++) {
            if (world.getBlockState(pos.add(dx,dy,dz)).getBlock() == Alpha2dBlocks.RF_CAVITY) cav++;
        }
        be.energy = cav * 50; be.velocity = Math.min(299792458, be.velocity + cav * 1000);
        be.particles = Math.min(1_000_000_000, be.particles + cav); be.active = cav > 0; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("energy", energy);
        nbt.putInt("velocity", velocity);
        nbt.putInt("particles", particles);
        nbt.putBoolean("active", active);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.energy = nbt.getInt("energy");
        this.velocity = nbt.getInt("velocity");
        this.particles = nbt.getInt("particles");
        this.active = nbt.getBoolean("active");
    }
}
