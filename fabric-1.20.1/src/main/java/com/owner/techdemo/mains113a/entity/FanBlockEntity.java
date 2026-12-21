package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains113a.Mains113aBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

public class FanBlockEntity extends Mains113aBlockEntity {
    public FanBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.FAN, pos, state);
    }

    @Override
    public double ratedAmps() { return 2.0; }

    @Override
    public double minVoltage() { return 100.0; }

    public static void tick(World world, BlockPos pos, BlockState state, FanBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 5 != 0) return;
        boolean on = be.refreshPower(world, pos);
        if (!on) return;
        Direction facing = state.contains(Mains113aBlocks.FanBlock.FACING)
                ? state.get(Mains113aBlocks.FanBlock.FACING) : Direction.NORTH;
        BlockPos front = pos.offset(facing, 2);
        Box box = new Box(front).expand(1.2, 1.2, 1.2);
        List<Entity> list = world.getEntitiesByClass(Entity.class, box, e -> e.isAlive() && !e.isSpectator());
        if (list.isEmpty()) return;
        for (Entity e : list) {
            e.addVelocity(facing.getOffsetX() * 0.06, 0.015, facing.getOffsetZ() * 0.06);
            e.velocityModified = true;
        }
        be.countWork();
    }
}
