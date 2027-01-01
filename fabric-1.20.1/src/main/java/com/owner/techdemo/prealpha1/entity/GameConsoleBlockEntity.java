/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class GameConsoleBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int score = 0;
    private int level = 1;
    private int lives = 3;
    private boolean playing = false;
    private int ticksPlayed = 0;
    private int coins = 0;
    private int prevPower = 0;

    public GameConsoleBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(PreAlpha1BlockEntities.GAME_CONSOLE, pos, state);
    }

    public int getScore() {
        return this.score;
    }

    public void setScore(int v) {
        this.score = v;
        this.markDirty();
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(int v) {
        this.level = v;
        this.markDirty();
    }

    public int getLives() {
        return this.lives;
    }

    public void setLives(int v) {
        this.lives = v;
        this.markDirty();
    }

    public boolean getPlaying() {
        return this.playing;
    }

    public boolean isPlaying() {
        return this.playing;
    }

    public void setPlaying(boolean v) {
        this.playing = v;
        this.markDirty();
    }

    public int getCoins() {
        return this.coins;
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, GameConsoleBlockEntity be) {
        if (world.isClient) {
            return;
        }
        int power = world.getEmittedRedstonePower(pos, net.minecraft.util.math.Direction.DOWN);
        if (power > 0 && be.prevPower == 0) {
            ++be.coins;
            if (!be.playing) {
                be.playing = true;
                be.lives = 3;
                be.score = 0;
                be.level = 1;
                be.ticksPlayed = 0;
            }
            be.markDirty();
        }
        be.prevPower = power;
        if (!be.playing) {
            return;
        }
        if (world.getTime() % 5L == 0L) {
            be.ticksPlayed += 5;
            be.score += 10 * be.level;
            if (be.ticksPlayed % 200 == 0) {
                ++be.level;
                be.lives = Math.min(9, be.lives + 1);
            }
            if (be.ticksPlayed % 1000 == 0) {
                --be.lives;
                if (be.lives <= 0) {
                    be.playing = false;
                    be.lives = 0;
                }
            }
            be.markDirty();
        }
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("score", this.score);
        nbt.putInt("level", this.level);
        nbt.putInt("lives", this.lives);
        nbt.putBoolean("playing", this.playing);
        nbt.putInt("ticksPlayed", this.ticksPlayed);
        nbt.putInt("coins", this.coins);
        nbt.putInt("prevPower", this.prevPower);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.score = nbt.getInt("score");
        this.level = nbt.getInt("level");
        this.lives = nbt.getInt("lives");
        this.playing = nbt.getBoolean("playing");
        this.ticksPlayed = nbt.getInt("ticksPlayed");
        this.coins = nbt.getInt("coins");
        this.prevPower = nbt.getInt("prevPower");
    }
}

