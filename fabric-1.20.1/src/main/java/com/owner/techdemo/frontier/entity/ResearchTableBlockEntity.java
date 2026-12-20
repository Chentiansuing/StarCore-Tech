package com.owner.techdemo.frontier.entity;

import com.owner.techdemo.frontier.FrontierBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1 — 研究台：科技树 + 解锁系统。
 *
 * 玩家消耗知识点（击杀/挖掘/冶炼积累）解锁科技节点，
 * 解锁后开放对应机器配方/加成。进度 NBT 持久化。
 */
public class ResearchTableBlockEntity extends BlockEntity {

    // 科技节点：id / 名称 / 成本
    public static final String[] TECH_IDS = {
        "basic_metallurgy", "advanced_furnace", "nano_basics", "fusion_theory", "quantum_storage"
    };
    public static final String[] TECH_NAMES = {
        "基础冶金", "高级熔炉", "纳米基础", "聚变理论", "量子存储"
    };
    public static final int[] TECH_COSTS = { 50, 150, 400, 1000, 2500 };

    private int knowledge = 0;
    private int unlockedMask = 0; // bitmask：第 n 位表示第 n 个科技已解锁
    private int cycles = 0;

    public ResearchTableBlockEntity(BlockPos pos, BlockState state) {
        super(FrontierBlockEntities.RESEARCH_TABLE, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, ResearchTableBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 200 != 0) return; // 每 10 秒 +1 知识（被动积累）
        be.knowledge = Math.min(1_000_000, be.knowledge + 1);
        be.cycles++;
        be.markDirty();
    }

    /** 尝试解锁科技，返回是否成功 */
    public boolean unlock(int index) {
        if (index < 0 || index >= TECH_IDS.length) return false;
        if (isUnlocked(index)) return false;
        if (knowledge < TECH_COSTS[index]) return false;
        knowledge -= TECH_COSTS[index];
        unlockedMask |= (1 << index);
        markDirty();
        return true;
    }

    public boolean isUnlocked(int index) {
        return (unlockedMask & (1 << index)) != 0;
    }

    public int getKnowledge() { return knowledge; }
    public void addKnowledge(int amount) { this.knowledge = Math.min(1_000_000, knowledge + amount); markDirty(); }
    public int getUnlockedMask() { return unlockedMask; }
    public int getUnlockedCount() { return Integer.bitCount(unlockedMask); }
    public int getCycles() { return cycles; }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Knowledge", knowledge);
        nbt.putInt("Unlocked", unlockedMask);
        nbt.putInt("Cycles", cycles);
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        knowledge = nbt.getInt("Knowledge");
        unlockedMask = nbt.getInt("Unlocked");
        cycles = nbt.getInt("Cycles");
    }
}
