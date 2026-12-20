package com.owner.techdemo.alpha2d.entity;

import com.owner.techdemo.alpha2d.Alpha2dBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build152a: 粒子对撞机 - 亮度/对撞/事件 */
public class ParticleColliderBlockEntity extends BlockEntity {
    private int luminosity = 0;
    private int collisions = 0;
    private int events = 0;
    private boolean running = false;
    public ParticleColliderBlockEntity(BlockPos pos, BlockState state) { super(Alpha2dBlockEntities.PARTICLE_COLLIDER, pos, state); }
    public int getLuminosity() { return luminosity; }
    public void setLuminosity(int v) { this.luminosity = v; markDirty(); }
    public int getCollisions() { return collisions; }
    public void setCollisions(int v) { this.collisions = v; markDirty(); }
    public int getEvents() { return events; }
    public void setEvents(int v) { this.events = v; markDirty(); }
    public boolean getRunning() { return running; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ParticleColliderBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.luminosity = Math.min(1000, be.luminosity + 5);
        be.collisions = Math.min(1_000_000_000, be.collisions + be.luminosity / 10); be.events = Math.min(1_000_000_000, be.events + be.luminosity / 50);
        be.running = be.luminosity > 0; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("luminosity", luminosity);
        nbt.putInt("collisions", collisions);
        nbt.putInt("events", events);
        nbt.putBoolean("running", running);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.luminosity = nbt.getInt("luminosity");
        this.collisions = nbt.getInt("collisions");
        this.events = nbt.getInt("events");
        this.running = nbt.getBoolean("running");
    }
}
