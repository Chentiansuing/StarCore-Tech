package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 空间站核心 - 轨道站的中枢，记录舱段与生活等级 */
public class SpaceStationCoreBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(2_000_000, 200_000);
    private int modules = 0;
    private int lifeSupport = 0;
    private boolean online = false;

    public SpaceStationCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.SPACE_STATION_CORE, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getModules() { return modules; }
    public int getLifeSupport() { return lifeSupport; }
    public boolean isOnline() { return online; }

    public static void tick(World world, BlockPos pos, BlockState state, SpaceStationCoreBlockEntity be) {
        if (world.isClient || world.getTime() % 40 != 0) return;
        be.energy.insert(100, false);
        int cnt = 0;
        int oxy = 0;
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx, 0, dz));
            if (e instanceof OxygenGeneratorBlockEntity g && g.getOxygen() > 0) oxy += g.getOxygen();
            if (e != null && e != be && e.getClass().getName().contains("alpha1c")) cnt++;
        }
        be.modules = cnt;
        be.lifeSupport = Math.min(100, oxy);
        be.online = be.energy.getEnergy() > 10_000 && be.lifeSupport > 0;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Modules", modules); nbt.putInt("LifeSupport", lifeSupport);
        nbt.putBoolean("Online", online); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.modules = nbt.getInt("Modules"); this.lifeSupport = nbt.getInt("LifeSupport");
        this.online = nbt.getBoolean("Online"); energy.readNbt(nbt);
    }
}
