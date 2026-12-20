package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 火箭发射台 - 存燃料 + 能量，倒计时发射 */
public class RocketPadBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int fuel = 0;
    private int countdown = 0;
    private int launches = 0;

    public RocketPadBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.ROCKET_PAD, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getFuel() { return fuel; }
    public int getCountdown() { return countdown; }
    public int getLaunches() { return launches; }
    public void addFuel(int a) { this.fuel = Math.min(1000, fuel + Math.max(0, a)); markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, RocketPadBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(200, false);
        if (be.fuel >= 100 && be.energy.getEnergy() >= 50_000) {
            be.countdown++;
            if (be.countdown >= 200) {
                be.fuel -= 100;
                be.energy.extract(50_000, false);
                be.countdown = 0;
                be.launches++;
                be.markDirty();
            }
        } else if (be.countdown > 0) {
            be.countdown--;
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Fuel", fuel); nbt.putInt("Countdown", countdown);
        nbt.putInt("Launches", launches); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.fuel = nbt.getInt("Fuel"); this.countdown = nbt.getInt("Countdown");
        this.launches = nbt.getInt("Launches"); energy.readNbt(nbt);
    }
}
