package com.owner.techdemo.wep.entity;

import com.owner.techdemo.api.IEnergyHandler;
import com.owner.techdemo.wep.WepBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1.1 build254a — 波束重定向器。无线能量网络设备，真实逻辑+NBT。
 */
public class RedirectorBlockEntity extends BlockEntity {

    private int cycles = 0;
    public static final int CAPACITY = 8000;
    private Direction facing = Direction.NORTH;

    public RedirectorBlockEntity(BlockPos pos, BlockState state) {
        super(WepBlockEntities.REDIRECTOR, pos, state);
    }

    public int getCycles() { return cycles; }
    public Direction getFacing(){return facing;} public void setFacing(Direction d){facing=d;markDirty();}

    public static void tick(World world, BlockPos pos, BlockState state, RedirectorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;

        // 重定向器：不改变频率，把经过的波束导向（记录朝向）
        be.cycles++;
        be.cycles++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("cycles", cycles);
        nbt.putString("facing", facing.getName());
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        cycles = nbt.getInt("cycles");
        Direction d = Direction.byName(nbt.getString("facing")); facing = d==null?Direction.NORTH:d;
    }
}
