package com.owner.techdemo.dev1.entity;

import com.owner.techdemo.dev1.Dev1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Dev 1.0 build221a: 系统监视器 - 显示 FPS/实体/方块统计快照 */
public class DevMonitorBlockEntity extends BlockEntity {
    private int entities = 0;
    private int blockentities = 0;
    private int cycles = 0;
    public DevMonitorBlockEntity(BlockPos pos, BlockState state) { super(Dev1BlockEntities.DEV_MONITOR, pos, state); }
    public int getEntities() { return entities; }
    public void setEntities(int v) { this.entities = v; markDirty(); }
    public int getBlockentities() { return blockentities; }
    public void setBlockentities(int v) { this.blockentities = v; markDirty(); }
    public int getCycles() { return cycles; }
    public void setCycles(int v) { this.cycles = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DevMonitorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.cycles++;
        be.entities = world.getEntitiesByClass(net.minecraft.entity.Entity.class,
            new net.minecraft.util.math.Box(pos.add(-8,-3,-8), pos.add(8,3,8)), e -> true).size();
        be.blockentities = 0;
        for (int dx=-8;dx<=8;dx+=2) for (int dz=-8;dz<=8;dz+=2) {
            if (world.getBlockEntity(pos.add(dx,0,dz)) != null) be.blockentities++;
        }
        be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("entities", entities);
        nbt.putInt("blockentities", blockentities);
        nbt.putInt("cycles", cycles); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.entities = nbt.getInt("entities");
        this.blockentities = nbt.getInt("blockentities");
        this.cycles = nbt.getInt("cycles"); }
}
