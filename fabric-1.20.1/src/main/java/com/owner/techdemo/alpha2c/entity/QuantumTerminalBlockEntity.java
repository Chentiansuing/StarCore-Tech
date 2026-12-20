package com.owner.techdemo.alpha2c.entity;

import com.owner.techdemo.alpha2c.Alpha2cBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build103a: 量子终端 - 显示量子存储网络状态 */
public class QuantumTerminalBlockEntity extends BlockEntity {
    private int view = 0;
    private int refreshes = 0;
    private boolean online = false;
    public QuantumTerminalBlockEntity(BlockPos pos, BlockState state) { super(Alpha2cBlockEntities.QUANTUM_TERMINAL, pos, state); }
    public int getView() { return view; }
    public void setView(int v) { this.view = v; markDirty(); }
    public int getRefreshes() { return refreshes; }
    public void setRefreshes(int v) { this.refreshes = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, QuantumTerminalBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        boolean any=false;
        for (int dx=-8;dx<=8;dx++) for (int dy=-4;dy<=4;dy++) for (int dz=-8;dz<=8;dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx,dy,dz));
            if (e instanceof QuantumStorageCoreBlockEntity) any = true;
        }
        be.online=any; be.refreshes++; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("view", view);
        nbt.putInt("refreshes", refreshes);
        nbt.putBoolean("online", online);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.view = nbt.getInt("view");
        this.refreshes = nbt.getInt("refreshes");
        this.online = nbt.getBoolean("online");
    }
}
