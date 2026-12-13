package com.owner.techdemo.alpha1x.entity;

import com.owner.techdemo.alpha1x.Alpha1xBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.1 无人机平台 - 定时发射无人机，向邻近 AI 核心报告完成任务 */
public class DronePadBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(200_000, 20_000);
    private int launches = 0;
    private int linkedCore = 0; // 邻近 AI 核心数量

    public DronePadBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xBlockEntities.DRONE_PAD, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getLaunches() { return launches; }
    public int getLinkedCore() { return linkedCore; }

    private void scanCore(World world, BlockPos pos) {
        linkedCore = 0;
        for (int dx=-4; dx<=4; dx++) for (int dz=-4; dz<=4; dz++) {
            if (world.getBlockEntity(pos.add(dx,0,dz)) instanceof AiCoreBlockEntity) linkedCore++;
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, DronePadBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(30, false);
        if (world.getTime() % 60 == 0) be.scanCore(world, pos);
        if (be.linkedCore > 0 && be.energy.getEnergy() >= 500 && world.random.nextInt(20) == 0) {
            be.energy.extract(500, false);
            be.launches++;
            for (int dx=-4; dx<=4; dx++) for (int dz=-4; dz<=4; dz++) {
                BlockEntity e = world.getBlockEntity(pos.add(dx,0,dz));
                if (e instanceof AiCoreBlockEntity core) { core.taskDone(); break; }
            }
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putInt("Launches", launches); nbt.putInt("LinkedCore", linkedCore); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); this.launches = nbt.getInt("Launches"); this.linkedCore = nbt.getInt("LinkedCore"); energy.readNbt(nbt);
    }
}
