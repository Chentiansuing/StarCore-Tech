package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 图形处理器GPU - 并行计算单元 */
public class ComputeGpuBlockEntity extends BlockEntity {
    private int shaders = 0;
    private int vram = 4096;
    private int rendered = 0;
    private boolean active = true;
    public ComputeGpuBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.COMPUTE_GPU, pos, state); }
    public int getShaders() { return shaders; }
    public void setShaders(int v) { this.shaders = v; markDirty(); }
    public int getVram() { return vram; }
    public void setVram(int v) { this.vram = v; markDirty(); }
    public int getRendered() { return rendered; }
    public void setRendered(int v) { this.rendered = v; markDirty(); }
    public boolean getActive() { return active; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ComputeGpuBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        if (be.active) { be.shaders += 8; be.rendered += 16; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("shaders", shaders);
        nbt.putInt("vram", vram);
        nbt.putInt("rendered", rendered);
        nbt.putBoolean("active", active);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.shaders = nbt.getInt("shaders");
        this.vram = nbt.getInt("vram");
        this.rendered = nbt.getInt("rendered");
        this.active = nbt.getBoolean("active");
    }
}
