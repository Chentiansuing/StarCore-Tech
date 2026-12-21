package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 电暖器（8A 大功率负载）：电压 ≥180V 且有电流时发热，
 * 每 20 tick 融化 2 格内的冰 / 雪（每次最多改动 4 格）。右键切换开关。
 */
public class HeaterBlockEntity extends BlockEntity {
    private boolean enabled = true;
    private boolean heating = false;
    private int melted = 0;

    public HeaterBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.HEATER, pos, state);
    }

    public boolean isEnabled() { return enabled; }
    public boolean isHeating() { return heating; }
    public int getMelted() { return melted; }

    public void toggle() {
        enabled = !enabled;
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, HeaterBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double v = g.voltageAt(pos);
        boolean now = be.enabled && v >= 180.0 && g.current > 0.001;
        if (now != be.heating) {
            be.heating = now;
            be.markDirty();
        }
        if (now) be.melt(world, pos);
    }

    private void melt(World world, BlockPos pos) {
        int changed = 0;
        for (int dx = -2; dx <= 2 && changed < 4; dx++) {
            for (int dy = -1; dy <= 2 && changed < 4; dy++) {
                for (int dz = -2; dz <= 2 && changed < 4; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    BlockPos p = pos.add(dx, dy, dz);
                    BlockState s = world.getBlockState(p);
                    if (s.isOf(Blocks.ICE) || s.isOf(Blocks.FROSTED_ICE) || s.isOf(Blocks.BLUE_ICE)) {
                        world.setBlockState(p, Blocks.WATER.getDefaultState());
                        changed++;
                    } else if (s.isOf(Blocks.SNOW) || s.isOf(Blocks.SNOW_BLOCK) || s.isOf(Blocks.POWDER_SNOW)) {
                        world.setBlockState(p, Blocks.AIR.getDefaultState());
                        changed++;
                    }
                }
            }
        }
        if (changed > 0) {
            melted += changed;
            markDirty();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putBoolean("heating", heating);
        nbt.putInt("melted", melted);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        heating = nbt.getBoolean("heating");
        melted = nbt.getInt("melted");
    }
}
