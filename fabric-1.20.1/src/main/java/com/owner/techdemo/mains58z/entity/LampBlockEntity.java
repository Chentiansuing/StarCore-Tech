package com.owner.techdemo.mains58z.entity;

import com.owner.techdemo.mains58z.MainsBlockEntities;
import com.owner.techdemo.mains58z.MainsBlocks;
import com.owner.techdemo.mains58z.MainsGrid;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 1.3 build58z — 电灯（0.3A 负载）：通电（≥100V 且有电流）且开关打开时点亮（LIT 状态 → 光照等级 15）。
 * 右键切换开关。电压跌落 <100V 时自动熄灭。
 */
public class LampBlockEntity extends BlockEntity {
    private boolean enabled = true;
    private boolean lit = false;

    public LampBlockEntity(BlockPos pos, BlockState state) {
        super(MainsBlockEntities.LAMP, pos, state);
    }

    public boolean isEnabled() { return enabled; }
    public boolean isLit() { return lit; }

    public void toggle() {
        enabled = !enabled;
        markDirty();
    }

    private void syncState() {
        if (world == null || world.isClient) return;
        BlockState s = world.getBlockState(pos);
        if (s.getBlock() == MainsBlocks.LAMP) {
            BlockState ns = s.with(MainsBlocks.LampBlock.LIT, lit);
            if (ns != s) world.setBlockState(pos, ns);
        }
    }

    public static void tick(World world, BlockPos pos, BlockState state, LampBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 10 != 0) return;
        MainsGrid.Grid g = MainsGrid.at(world, pos);
        double v = g.voltageAt(pos);
        boolean now = be.enabled && v >= 100.0 && g.current > 0.001;
        if (now != be.lit) {
            be.lit = now;
            be.markDirty();
            be.syncState();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putBoolean("lit", lit);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = !nbt.contains("enabled") || nbt.getBoolean("enabled");
        lit = nbt.getBoolean("lit");
    }
}
