package com.owner.techdemo.pa1.entity;

import com.owner.techdemo.pa1.PA1BlockEntities;

import com.owner.techdemo.pa1.PA1Logic;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 爆炸发生器 - 红石脉冲触发可配置当量的爆炸，带冷却 */
public class ExplosionGeneratorBlockEntity extends BlockEntity {
    private float power = 4.0F;
    private int cooldown = 0;

    public ExplosionGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(PA1BlockEntities.EXPLOSION_GENERATOR, pos, state);
    }

    public float getPower() { return power; }
    public void setPower(float power) { this.power = Math.max(0.5F, Math.min(20.0F, power)); markDirty(); }

    /** 红石触发接口 */
    public void trigger() {
        if (cooldown <= 0 && world != null) {
            PA1Logic.explode(world, pos, power);
            cooldown = 60; // 3秒冷却
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, ExplosionGeneratorBlockEntity be) {
        if (world.isClient) return;
        if (be.cooldown > 0) be.cooldown--;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putFloat("Power", power);
        nbt.putInt("Cooldown", cooldown);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.power = nbt.getFloat("Power");
        this.cooldown = nbt.getInt("Cooldown");
    }
}
