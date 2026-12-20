package com.owner.techdemo.alpha1f.entity;

import com.owner.techdemo.alpha1f.Alpha1fBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build302a: 气体液化器 - 加压液化，压力越高产液越快 */
public class GasLiquefierBlockEntity extends BlockEntity {
    private int pressure = 0;
    private int liquid = 0;
    private int cycles = 0;    public int getPressure() { return pressure; }
    public int getLiquid() { return liquid; }
    public int getCycles() { return cycles; }
    public GasLiquefierBlockEntity(BlockPos pos, BlockState state) { super(Alpha1fBlockEntities.GAS_LIQUEFIER, pos, state); }

    public static void tick(World world, BlockPos pos, BlockState state, GasLiquefierBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int power = world.getReceivedRedstonePower(pos);
        be.pressure = Math.min(100, be.pressure + power);
        if (be.pressure >= 50) {
            be.pressure -= 50; be.liquid += 100; be.cycles++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("pressure", pressure);
        nbt.putInt("liquid", liquid);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.pressure = nbt.getInt("pressure");
        this.liquid = nbt.getInt("liquid");
        this.cycles = nbt.getInt("cycles");
    }
}
