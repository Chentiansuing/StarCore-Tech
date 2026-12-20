package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Pre-Alpha 1 build 11a: 游戏机 - 内置小游戏状态机，分数/关卡/剩余生命，红石投币 */
public class GameConsoleBlockEntity extends BlockEntity {
    private int score = 0;
    private int level = 1;
    private int lives = 3;
    private boolean playing = false;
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
    public static void tick(World world, BlockPos pos, BlockState state, GameConsoleBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int coin = world.getEmittedRedstonePower(pos.down(), net.minecraft.util.math.Direction.DOWN);
        if (coin>0 && be.getLives()>0) {
            be.setScore(be.getScore()+10);
            if (be.getScore()%100==0) be.setLevel(be.getLevel()+1);
            be.setPlaying(true);
        } else be.setPlaying(false);
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("score", score);
        nbt.putInt("level", level);
        nbt.putInt("lives", lives);
        nbt.putBoolean("playing", playing); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.score = nbt.getInt("score");
        this.level = nbt.getInt("level");
        this.lives = nbt.getInt("lives");
        this.playing = nbt.getBoolean("playing"); }
}
