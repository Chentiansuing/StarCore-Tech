package com.owner.techdemo.mains113a.entity;

import com.owner.techdemo.mains113a.Mains113aBlockEntities;
import com.owner.techdemo.mains58z.MainsDevice;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class VariacBlockEntity extends BlockEntity implements MainsDevice {
    public static final int TAPS = 6;

    private int tap = 0;

    public VariacBlockEntity(BlockPos pos, BlockState state) {
        super(Mains113aBlockEntities.VARIAC, pos, state);
    }

    public int getTap() { return tap; }

    public double getRatio() {
        return 1.0 - 0.1 * tap;
    }

    public int cycleTap() {
        tap = (tap + 1) % TAPS;
        markDirty();
        return tap;
    }

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return 0.1;
    }

    @Override
    public double mainsVoltageRatio() {
        return getRatio();
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("tap", tap);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        tap = Math.floorMod(nbt.getInt("tap"), TAPS);
    }
}
