package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains113a.Mains113aBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AlarmBlockEntity extends Mains113aBlockEntity {
    public AlarmBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.ALARM, pos, state);
    }

    @Override
    public double ratedAmps() { return 0.8; }

    @Override
    public double minVoltage() { return 180.0; }

    @Override
    protected void onActiveChanged(World world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == Mains113aBlocks.ALARM) {
            BlockState ns = s.with(Mains113aBlocks.AlarmBlock.SOUNDING, active);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, AlarmBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        boolean on = be.refreshPower(world, pos);
        if (!on) return;
        if (world.getTime() % 20 == 0) {
            world.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.BLOCKS, 2.0F, 1.2F);
            be.countWork();
        }
    }
}
