package com.owner.techdemo.demo1.entity;

import com.owner.techdemo.demo1.Demo1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.2 Demo 1: 智能传送带枢纽 - 分流/合流统计 */
public class DemoConveyorHubBlockEntity extends BlockEntity {
    private int items = 0;
    private int inbound = 0;
    private int outbound = 0;
    private boolean flowing = false;
    public DemoConveyorHubBlockEntity(BlockPos pos, BlockState state) { super(Demo1BlockEntities.DEMO_CONVEYOR_HUB, pos, state); }
    public int getItems() { return items; }
    public void setItems(int v) { this.items = v; markDirty(); }
    public int getInbound() { return inbound; }
    public void setInbound(int v) { this.inbound = v; markDirty(); }
    public int getOutbound() { return outbound; }
    public void setOutbound(int v) { this.outbound = v; markDirty(); }
    public boolean getFlowing() { return flowing; }
    public boolean isFlowing() { return flowing; }
    public void setFlowing(boolean v) { this.flowing = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, DemoConveyorHubBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.inbound += 4; be.outbound += 4; be.items += 4;
        be.flowing = true; be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("items", items);
        nbt.putInt("inbound", inbound);
        nbt.putInt("outbound", outbound);
        nbt.putBoolean("flowing", flowing); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.items = nbt.getInt("items");
        this.inbound = nbt.getInt("inbound");
        this.outbound = nbt.getInt("outbound");
        this.flowing = nbt.getBoolean("flowing"); }
}
