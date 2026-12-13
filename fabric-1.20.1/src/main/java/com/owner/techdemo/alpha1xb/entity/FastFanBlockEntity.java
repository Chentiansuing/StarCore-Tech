package com.owner.techdemo.alpha1xb.entity;

import com.owner.techdemo.alpha1xb.Alpha1xbBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** build110a: 快风扇 - 对前方 5 格内的实体施加定向推力 */
public class FastFanBlockEntity extends BlockEntity {
    private int pushes = 0;

    public FastFanBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1xbBlockEntities.FAST_FAN, pos, state);
    }

    public int getPushes() { return pushes; }

    public static void tick(World world, BlockPos pos, BlockState state, FastFanBlockEntity be) {
        if (world.isClient || world.getTime() % 5 != 0) return;
        net.minecraft.util.math.Direction dir = state.getOrEmpty(net.minecraft.block.HorizontalFacingBlock.FACING)
                .orElse(net.minecraft.util.math.Direction.NORTH);
        Vec3d v = Vec3d.of(dir.getVector());
        net.minecraft.util.math.Box box = new net.minecraft.util.math.Box(pos).expand(1).offset(v.multiply(2));
        for (Entity e : world.getEntitiesByClass(Entity.class, box, entity -> !entity.isSpectator())) {
            e.addVelocity(v.x * 0.08, 0.02, v.z * 0.08);
            be.pushes++;
        }
        if (be.pushes > 0) be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt); nbt.putInt("Pushes", pushes); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt); this.pushes = nbt.getInt("Pushes"); }
}
