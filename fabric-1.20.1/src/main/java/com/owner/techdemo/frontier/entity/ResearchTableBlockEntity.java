/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.frontier.entity;

import com.owner.techdemo.frontier.FrontierBlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class ResearchTableBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    public static final String[] TECH_IDS = new String[]{"basic_metallurgy", "advanced_furnace", "nano_basics", "fusion_theory", "quantum_storage"};
    public static final String[] TECH_NAMES = new String[]{"\u57fa\u7840\u51b6\u91d1", "\u9ad8\u7ea7\u7194\u7089", "\u7eb3\u7c73\u57fa\u7840", "\u805a\u53d8\u7406\u8bba", "\u91cf\u5b50\u5b58\u50a8"};
    public static final int[] TECH_COSTS = new int[]{50, 150, 400, 1000, 2500};
    private int knowledge = 0;
    private int unlockedMask = 0;
    private int cycles = 0;

    public ResearchTableBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(FrontierBlockEntities.RESEARCH_TABLE, pos, state);
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, ResearchTableBlockEntity be) {
        if (world.isClient) {
            return;
        }
        if (world.getTime() % 200L != 0L) {
            return;
        }
        be.knowledge = Math.min(1000000, be.knowledge + 1);
        ++be.cycles;
        be.markDirty();
    }

    public boolean unlock(int index) {
        if (index < 0 || index >= TECH_IDS.length) {
            return false;
        }
        if (this.isUnlocked(index)) {
            return false;
        }
        if (this.knowledge < TECH_COSTS[index]) {
            return false;
        }
        this.knowledge -= TECH_COSTS[index];
        this.unlockedMask |= 1 << index;
        this.markDirty();
        return true;
    }

    public boolean isUnlocked(int index) {
        return (this.unlockedMask & 1 << index) != 0;
    }

    public int getKnowledge() {
        return this.knowledge;
    }

    public void addKnowledge(int amount) {
        this.knowledge = Math.min(1000000, this.knowledge + amount);
        this.markDirty();
    }

    public int getUnlockedMask() {
        return this.unlockedMask;
    }

    public int getUnlockedCount() {
        return Integer.bitCount(this.unlockedMask);
    }

    public int getCycles() {
        return this.cycles;
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Knowledge", this.knowledge);
        nbt.putInt("Unlocked", this.unlockedMask);
        nbt.putInt("Cycles", this.cycles);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.knowledge = nbt.getInt("Knowledge");
        this.unlockedMask = nbt.getInt("Unlocked");
        this.cycles = nbt.getInt("Cycles");
    }
}

