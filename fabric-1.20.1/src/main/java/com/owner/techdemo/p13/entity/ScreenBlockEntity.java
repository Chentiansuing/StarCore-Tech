package com.owner.techdemo.p13.entity;

import com.owner.techdemo.p13.P13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 1: 屏幕 - 显示联网设备总数与系统状态的可编程终端 */
public class ScreenBlockEntity extends BlockEntity {
    private int lines = 0;
    private int page = 0;
    private int refresh = 0;
    private boolean online = true;
    public ScreenBlockEntity(BlockPos pos, BlockState state) { super(P13BlockEntities.SCREEN, pos, state); }
    public int getLines() { return lines; }
    public void setLines(int v) { this.lines = v; markDirty(); }
    public int getPage() { return page; }
    public void setPage(int v) { this.page = v; markDirty(); }
    public int getRefresh() { return refresh; }
    public void setRefresh(int v) { this.refresh = v; markDirty(); }
    public boolean getOnline() { return online; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean v) { this.online = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ScreenBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int n=0;
        for (int dx=-6;dx<=6;dx+=2) for (int dz=-6;dz<=6;dz+=2) {
            if (world.getBlockEntity(pos.add(dx,0,dz))!=null) n++; }
        be.setLines(n); be.setRefresh(be.getRefresh()+1);
        be.setOnline(n>0); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("lines", lines);
        nbt.putInt("page", page);
        nbt.putInt("refresh", refresh);
        nbt.putBoolean("online", online); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.lines = nbt.getInt("lines");
        this.page = nbt.getInt("page");
        this.refresh = nbt.getInt("refresh");
        this.online = nbt.getBoolean("online"); }
}
