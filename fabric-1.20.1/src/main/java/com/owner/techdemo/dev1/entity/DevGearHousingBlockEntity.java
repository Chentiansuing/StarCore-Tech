package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 齿轮外壳 - 保护传动系统，降低负载 */
public class DevGearHousingBlockEntity extends BlockEntity {
    private int integrity = 100;
    private int damping = 20;
    private boolean sealed = true;
    public DevGearHousingBlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_GEAR_HOUSING, pos, state); }
    public int getIntegrity() { return integrity; }
    public void setIntegrity(int v) { this.integrity = v; markDirty(); }
    public int getDamping() { return damping; }
    public void setDamping(int v) { this.damping = v; markDirty(); }
    public boolean getSealed() { return sealed; }
    public boolean isSealed() { return sealed; }
    public void setSealed(boolean v) { this.sealed = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevGearHousingBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.integrity = Math.min(100, be.integrity + 1); be.damping = 20; be.sealed = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("integrity", integrity);
        nbt.putInt("damping", damping);
        nbt.putBoolean("sealed", sealed); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.integrity = nbt.getInt("integrity");
        this.damping = nbt.getInt("damping");
        this.sealed = nbt.getBoolean("sealed"); }
}
