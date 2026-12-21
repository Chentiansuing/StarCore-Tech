package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains113a.Mains113aBlocks;
import com.owner.techdemo.mains58z.MainsDevice;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FuseBoxBlockEntity extends BlockEntity implements MainsDevice {
    public static final double RATING_A = 25.0;

    private boolean blown = false;
    private int blownCount = 0;

    public FuseBoxBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.FUSE_BOX, pos, state);
    }

    public boolean isBlown() { return blown; }
    public int getBlownCount() { return blownCount; }

    @Override
    public boolean mainsConducts(World world, BlockPos pos) {
        return !blown;
    }

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return blown ? 0.0 : 0.05;
    }

    @Override
    public double mainsProtectionRating() {
        return RATING_A;
    }

    @Override
    public boolean mainsTrip(World world, BlockPos pos) {
        if (blown) return false;
        blown = true;
        blownCount++;
        markDirty();
        sync(world, pos);
        return true;
    }

    public void replaceFuse(World world, BlockPos pos) {
        blown = false;
        markDirty();
        sync(world, pos);
    }

    private void sync(World world, BlockPos pos) {
        if (world == null) return;
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == Mains113aBlocks.FUSE_BOX) {
            BlockState ns = s.with(Mains113aBlocks.FuseBoxBlock.BLOWN, blown);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("blown", blown);
        nbt.putInt("blownCount", blownCount);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        blown = nbt.getBoolean("blown");
        blownCount = nbt.getInt("blownCount");
    }
}
