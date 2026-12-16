package com.owner.techdemo.alpha1h.entity;

import com.owner.techdemo.alpha1h.Alpha1hBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build473b: 货运控制器 - 管理轨道网络信号与路线状态 */
public class FreightControllerBlockEntity extends BlockEntity {
    private int route = 1;
    private boolean signal = false;
    private int cycles = 0;
    public FreightControllerBlockEntity(BlockPos pos, BlockState state) { super(Alpha1hBlockEntities.FREIGHT_CONTROLLER, pos, state); }
    public int getRoute() { return route; }
    public void setRoute(int v) { this.route = v; markDirty(); }
    public boolean getSignal() { return signal; }
    public boolean isSignal() { return signal; }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, FreightControllerBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.cycles++;
        be.signal = (be.cycles % 20) < 10;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("route", route);
        nbt.putBoolean("signal", signal);
        nbt.putInt("cycles", cycles);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.route = nbt.getInt("route");
        this.signal = nbt.getBoolean("signal");
        this.cycles = nbt.getInt("cycles");
    }
}
