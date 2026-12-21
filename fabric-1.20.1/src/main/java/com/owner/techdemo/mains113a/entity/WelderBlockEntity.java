package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WelderBlockEntity extends Mains113aBlockEntity {
    public WelderBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.WELDER, pos, state);
    }

    @Override
    public double ratedAmps() { return 9.0; }

    @Override
    public double minVoltage() { return 200.0; }

    public static void tick(World world, BlockPos pos, BlockState state, WelderBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        boolean on = be.refreshPower(world, pos);
        if (!on) return;
        Vec3d center = Vec3d.ofCenter(pos);
        boolean repaired = false;
        for (PlayerEntity pl : world.getPlayers()) {
            if (pl.squaredDistanceTo(center) > 16.0) continue;
            if (repair(pl.getMainHandStack())) repaired = true;
            if (repair(pl.getOffHandStack())) repaired = true;
            if (repaired) pl.getInventory().markDirty();
        }
        if (repaired) {
            world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.6F, 1.4F);
            be.countWork();
        }
    }

    private static boolean repair(ItemStack st) {
        if (st.isEmpty() || !st.isDamageable() || st.getDamage() <= 0) return false;
        st.setDamage(Math.max(0, st.getDamage() - 4));
        return true;
    }
}
