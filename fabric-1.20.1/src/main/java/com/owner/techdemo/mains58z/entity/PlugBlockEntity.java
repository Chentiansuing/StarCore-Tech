package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 插头：贴在有电的插座旁即「插上」（占 2A 负载），
 * 插上后持续输出 15 强度红石信号，可用来驱动红石电路 / 指示灯。
 */
public class PlugBlockEntity extends BlockEntity {
    private boolean plugged = false;

    public PlugBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.PLUG, pos, state);
    }

    public boolean isPlugged() { return plugged; }

    private void syncState() {
        if (world == null || world.isClient) return;
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == MainsBlocks.PLUG) {
            BlockState ns = s.with(MainsBlocks.PlugBlock.PLUGGED, plugged);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, PlugBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        boolean now = false;
        for (Direction d : Direction.values()) {
            BlockPos n = pos.offset(d);
            if (world.getBlockEntity(n) instanceof SocketBlockEntity s && s.isPowered()) {
                now = true;
                break;
            }
        }
        if (now != be.plugged) {
            be.plugged = now;
            be.markDirty();
            be.syncState();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("plugged", plugged);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        plugged = nbt.getBoolean("plugged");
    }
}
