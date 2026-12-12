package com.owner.techdemo.alpha2.entity;

import com.owner.techdemo.alpha2.Alpha2BlockEntities;
import com.owner.techdemo.network.NetworkNode;
import com.owner.techdemo.network.NetworkSnapshot;
import com.owner.techdemo.network.NetworkType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 机械框架方块实体 - 可建造机械的基本单元，相邻框架组成组装体 */
public class MachineFrameBlockEntity extends BlockEntity implements NetworkNode {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private int assemblySize = 0;
    private boolean powered = false;

    public MachineFrameBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2BlockEntities.MACHINE_FRAME, pos, state);
    }

    @Override public NetworkType getNetworkType() { return NetworkType.MECHANICAL; }

    @Override
    public void networkTick(World world, BlockPos pos, NetworkSnapshot snapshot) {
        this.assemblySize = snapshot.size();
        this.powered = snapshot.getProduced() > snapshot.getConsumed();
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, MachineFrameBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        com.owner.techdemo.network.NetworkManager.tickNetwork(world, pos, NetworkType.MECHANICAL);
    }

    public SimpleInventory getInventory() { return inventory; }
    public int getAssemblySize() { return assemblySize; }
    public boolean isPowered() { return powered; }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("AssemblySize", assemblySize);
        nbt.putBoolean("Powered", powered);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.assemblySize = nbt.getInt("AssemblySize");
        this.powered = nbt.getBoolean("Powered");
    }
}
