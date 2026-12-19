package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 调试终端 - 扫描周围方块实体数量与类型 */
public class DevDebugTerminalBlockEntity extends BlockEntity {
    private int scanned = 0;
    private int machines = 0;
    private int ticks = 0;
    public DevDebugTerminalBlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_DEBUG_TERMINAL, pos, state); }
    public int getScanned() { return scanned; }
    public void setScanned(int v) { this.scanned = v; markDirty(); }
    public int getMachines() { return machines; }
    public void setMachines(int v) { this.machines = v; markDirty(); }
    public int getTicks() { return ticks; }
    public void setTicks(int v) { this.ticks = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevDebugTerminalBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0,m=0;
        for (int dx=-6;dx<=6;dx++) for (int dy=-3;dy<=3;dy++) for (int dz=-6;dz<=6;dz++) {
            if (!world.getBlockState(pos.add(dx,dy,dz)).isAir()) n++;
            if (world.getBlockEntity(pos.add(dx,dy,dz)) != null) m++;
        }
        be.scanned = n; be.machines = m; be.ticks++; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("scanned", scanned);
        nbt.putInt("machines", machines);
        nbt.putInt("ticks", ticks); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.scanned = nbt.getInt("scanned");
        this.machines = nbt.getInt("machines");
        this.ticks = nbt.getInt("ticks"); }
}
