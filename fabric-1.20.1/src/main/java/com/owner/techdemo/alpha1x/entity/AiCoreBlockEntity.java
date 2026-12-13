package com.owner.techdemo.alpha1x.entity;

import com.owner.techdemo.alpha1x.Alpha1xBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.1 AI 核心 - 机器人网络的中央调度器。
 * 管理在线机器人数量、任务队列、学习等级。
 */
public class AiCoreBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int robots = 0;
    private int tasksDone = 0;
    private int level = 1;
    private String mode = "AUTO";

    public AiCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xBlockEntities.AI_CORE, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getRobots() { return robots; }
    public int getTasksDone() { return tasksDone; }
    public int getLevel() { return level; }
    public String getMode() { return mode; }

    public void setMode(String m) { this.mode = m.equals("MANUAL") ? "MANUAL" : "AUTO"; markDirty(); }
    public void addRobot() {
        robots++;
        level = 1 + robots / 4 + tasksDone / 50;
        markDirty();
    }
    public void taskDone() {
        tasksDone++;
        energy.insert(500, false);
        level = 1 + robots / 4 + tasksDone / 50;
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, AiCoreBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(50, false);
        if (be.mode.equals("AUTO") && be.robots > 0 && world.getTime() % 100 == 0 && be.energy.getEnergy() >= 100) {
            be.energy.extract(100, false);
            be.taskDone();
        }
    }

    public String report() {
        return "§b[AI 核心] §fLv." + level + " 模式 " + mode + "\n"
                + "§7在线机器人: §f" + robots + " | 已完成任务: §f" + tasksDone;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.putInt("Robots", robots); nbt.putInt("TasksDone", tasksDone);
        nbt.putInt("Level", level); nbt.putString("Mode", mode); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt); this.robots = nbt.getInt("Robots"); this.tasksDone = nbt.getInt("TasksDone");
        this.level = nbt.getInt("Level"); this.mode = nbt.getString("Mode"); energy.readNbt(nbt);
    }
}
