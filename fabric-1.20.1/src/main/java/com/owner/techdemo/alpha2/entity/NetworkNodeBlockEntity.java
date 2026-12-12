package com.owner.techdemo.alpha2.entity;

import com.owner.techdemo.alpha2.Alpha2BlockEntities;
import com.owner.techdemo.network.NetworkNode;
import com.owner.techdemo.network.NetworkSnapshot;
import com.owner.techdemo.network.NetworkType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 通用网络节点方块实体 - 导线/管道/电缆/机械部件用，实现 NetworkNode */
public class NetworkNodeBlockEntity extends BlockEntity implements NetworkNode {
    private final NetworkType type;
    private final boolean source;
    private int lastNetworkSize = 0;
    private int transferred = 0;

    public NetworkNodeBlockEntity(BlockPos pos, BlockState state, NetworkType type, boolean source,
                                  net.minecraft.block.entity.BlockEntityType<?> beType) {
        super(beType, pos, state);
        this.type = type;
        this.source = source;
    }

    @Override public NetworkType getNetworkType() { return type; }
    @Override public boolean isSource() { return source; }

    @Override
    public void networkTick(World world, BlockPos pos, NetworkSnapshot snapshot) {
        this.lastNetworkSize = snapshot.size();
        this.transferred = snapshot.perNode();
        markDirty();
    }

    public int getLastNetworkSize() { return lastNetworkSize; }
    public int getTransferred() { return transferred; }

    /** 网络重算 ticker：每20tick触发 BFS */
    public static void tick(World world, BlockPos pos, BlockState state, NetworkNodeBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        com.owner.techdemo.network.NetworkManager.tickNetwork(world, pos, be.type);
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("NetType", type.ordinal());
        nbt.putInt("NetSize", lastNetworkSize);
        nbt.putInt("Transferred", transferred);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.lastNetworkSize = nbt.getInt("NetSize");
        this.transferred = nbt.getInt("Transferred");
    }
}
