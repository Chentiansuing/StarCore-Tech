package com.owner.techdemo.alpha1.entity;

import com.owner.techdemo.alpha1.Alpha1BlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 充电头 - 从相邻电池抽电，向下/上方电池输送，形成充能链路 */
public class ChargerBlockEntity extends BlockEntity {
    public static final int CAP = 100_000;
    private final EnergyStorage energy = new EnergyStorage(CAP, 10_000);

    public ChargerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1BlockEntities.CHARGER, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }

    public static void tick(World world, BlockPos pos, BlockState state, ChargerBlockEntity be) {
        if (world.isClient) return;
        // 从相邻 6 面抽电（简化：任意相邻 TieredBattery）
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            BlockEntity near = world.getBlockEntity(pos.add(d.getVector()));
            if (near instanceof com.owner.techdemo.alpha1.entity.TieredBatteryBlockEntity battery) {
                int got = battery.getEnergyStorage().extract(100, false);
                if (got > 0) { be.energy.insert(got, false); break; }
            }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt); energy.writeNbt(nbt); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt); energy.readNbt(nbt); }
}
