package com.owner.techdemo.beta1.entity;

import com.owner.techdemo.beta1.Beta1BlockEntities;
import com.owner.techdemo.beta1.Beta1Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** 传送门核心 - 检测 4x4 框架，激活后传送实体到配对坐标 */
public class PortalCoreBlockEntity extends BlockEntity {
    private boolean active = false;
    private int targetX, targetY, targetZ;
    private int teleports = 0;

    public PortalCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Beta1BlockEntities.PORTAL_CORE, pos, state);
        this.targetX = pos.getX(); this.targetY = pos.getY(); this.targetZ = pos.getZ();
    }

    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; markDirty(); }
    public BlockPos getTarget() { return new BlockPos(targetX, targetY, targetZ); }
    public void setTarget(BlockPos p) { this.targetX = p.getX(); this.targetY = p.getY(); this.targetZ = p.getZ(); markDirty(); }
    public int getTeleports() { return teleports; }

    /** 检测周围框架是否完整（3x3 边框） */
    public boolean checkFrame(World world, BlockPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (!world.getBlockState(pos.add(dx, 0, dz)).isOf(Beta1Blocks.PORTAL_FRAME)) return false;
            }
        }
        return true;
    }

    public static void tick(World world, BlockPos pos, BlockState state, PortalCoreBlockEntity be) {
        if (world.isClient || world.getTime()%5 != 0) return;
        if (!be.active) return;
        // 传送门上方实体传送到目标坐标
        Box box = new Box(pos.getX(), pos.getY()+1, pos.getZ(), pos.getX()+1, pos.getY()+3, pos.getZ()+1);
        for (Entity e : world.getEntitiesByClass(Entity.class, box, entity -> !(entity instanceof net.minecraft.entity.player.PlayerEntity))) {
            BlockPos t = be.getTarget();
            e.teleport(t.getX()+0.5, t.getY()+1, t.getZ()+0.5);
            be.teleports++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("Active", active);
        nbt.putInt("TX", targetX); nbt.putInt("TY", targetY); nbt.putInt("TZ", targetZ);
        nbt.putInt("Teleports", teleports);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.active = nbt.getBoolean("Active");
        this.targetX = nbt.getInt("TX"); this.targetY = nbt.getInt("TY"); this.targetZ = nbt.getInt("TZ");
        this.teleports = nbt.getInt("Teleports");
    }
}
