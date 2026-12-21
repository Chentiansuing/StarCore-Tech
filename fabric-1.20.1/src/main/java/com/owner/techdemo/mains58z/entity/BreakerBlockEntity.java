package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 断路器（空气开关）：额定 16A。
 * 断开状态切断所在回路；回路负载超过 16A 时自动跳闸（tripped），排除故障后右键复位。
 */
public class BreakerBlockEntity extends BlockEntity {
    private boolean closed = true;
    private boolean tripped = false;

    public BreakerBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.BREAKER, pos, state);
    }

    /** 是否导通（闭合且未跳闸） */
    public boolean isConducting() { return closed && !tripped; }
    public boolean isClosed() { return closed; }
    public boolean isTripped() { return tripped; }

    /** 过流跳闸（由 MainsGrid 求解时调用） */
    public void trip() {
        if (tripped) return;
        tripped = true;
        markDirty();
        syncState();
    }

    /** 右键：跳闸 → 复位；否则切换通断 */
    public void toggle() {
        if (tripped) {
            tripped = false;
            closed = true;
        } else {
            closed = !closed;
        }
        markDirty();
        syncState();
    }

    /** 供命令直接复位 */
    public void reset() {
        tripped = false;
        closed = true;
        markDirty();
        syncState();
    }

    private void syncState() {
        if (world == null || world.isClient) return;
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == MainsBlocks.BREAKER) {
            BlockState ns = s.with(MainsBlocks.BreakerBlock.CLOSED, closed).with(MainsBlocks.BreakerBlock.TRIPPED, tripped);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, BreakerBlockEntity be) {
        if (world.isClient) return;
        // 方块状态被外部（命令/结构）改动时，以方块状态为准回写 BE，防止字段不同步
        if (world.getTime() % 40 != 0) return;
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == MainsBlocks.BREAKER) {
            boolean c = s.get(MainsBlocks.BreakerBlock.CLOSED);
            boolean t = s.get(MainsBlocks.BreakerBlock.TRIPPED);
            if (c != be.closed || t != be.tripped) {
                be.closed = c;
                be.tripped = t;
                be.markDirty();
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("closed", closed);
        nbt.putBoolean("tripped", tripped);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        closed = nbt.getBoolean("closed");
        tripped = nbt.getBoolean("tripped");
    }
}
