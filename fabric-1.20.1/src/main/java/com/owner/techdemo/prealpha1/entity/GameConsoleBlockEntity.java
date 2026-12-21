package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 1.3 build43a: 游戏机 —— 真投币启动 + 分数随游玩时间增长 + 关卡/生命状态机 */
public class GameConsoleBlockEntity extends BlockEntity {
    private int score = 0;
    private int level = 1;
    private int lives = 3;
    private boolean playing = false;
    private int ticksPlayed = 0;
    private int coins = 0;
    private int prevPower = 0;

    public GameConsoleBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.GAME_CONSOLE, pos, state); }
    public int getScore() { return score; }
    public void setScore(int v) { this.score = v; markDirty(); }
    public int getLevel() { return level; }
    public void setLevel(int v) { this.level = v; markDirty(); }
    public int getLives() { return lives; }
    public void setLives(int v) { this.lives = v; markDirty(); }
    public boolean getPlaying() { return playing; }
    public boolean isPlaying() { return playing; }
    public void setPlaying(boolean v) { this.playing = v; markDirty(); }
    public int getCoins() { return coins; }

    public static void tick(World world, BlockPos pos, BlockState state, GameConsoleBlockEntity be) {
        if (world.isClient) return;
        int power = world.getEmittedRedstonePower(pos, Direction.DOWN);
        if (power > 0 && be.prevPower == 0) { // 投币（红石上升沿）
            be.coins++;
            if (!be.playing) { be.playing = true; be.lives = 3; be.score = 0; be.level = 1; be.ticksPlayed = 0; }
            be.markDirty();
        }
        be.prevPower = power;
        if (!be.playing) return;
        // 游戏进行：分数随真实时间增长，每 200 tick 升一级，生命耗尽结束
        if (world.getTime() % 5 == 0) {
            be.ticksPlayed += 5;
            be.score += 10 * be.level;
            if (be.ticksPlayed % 200 == 0) { be.level++; be.lives = Math.min(9, be.lives + 1); }
            // 每 1000 tick 掉一条命（模拟失误）
            if (be.ticksPlayed % 1000 == 0) { be.lives--; if (be.lives <= 0) { be.playing = false; be.lives = 0; } }
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("score", score); nbt.putInt("level", level); nbt.putInt("lives", lives);
        nbt.putBoolean("playing", playing); nbt.putInt("ticksPlayed", ticksPlayed); nbt.putInt("coins", coins);
        nbt.putInt("prevPower", prevPower);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        score = nbt.getInt("score"); level = nbt.getInt("level"); lives = nbt.getInt("lives");
        playing = nbt.getBoolean("playing"); ticksPlayed = nbt.getInt("ticksPlayed"); coins = nbt.getInt("coins");
        prevPower = nbt.getInt("prevPower");
    }
}
