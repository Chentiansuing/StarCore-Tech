package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** 1.3 build43a: 摄像机 —— 真扫描视野内实体 + 红石触发拍照（记录快照） */
public class CameraBlockEntity extends BlockEntity {
    private int entities = 0;
    private int shots = 0;
    private int range = 12;
    private int facing = 0;
    private String lastShot = "";
    private int prevPower = 0;

    public CameraBlockEntity(BlockPos pos, BlockState state) { super(PreAlpha1BlockEntities.CAMERA, pos, state); }
    public int getEntities() { return entities; }
    public void setEntities(int v) { this.entities = v; markDirty(); }
    public int getShots() { return shots; }
    public void setShots(int v) { this.shots = v; markDirty(); }
    public int getRange() { return range; }
    public void setRange(int v) { this.range = v; markDirty(); }
    public int getFacing() { return facing; }
    public void setFacing(int v) { this.facing = v; markDirty(); }
    public String getLastShot() { return lastShot; }

    public static void tick(World world, BlockPos pos, BlockState state, CameraBlockEntity be) {
        if (world.isClient) return;
        Direction f = Direction.values()[Math.floorMod(be.facing, 6)];
        Vec3d dir = Vec3d.of(f.getVector());
        Vec3d eye = Vec3d.ofCenter(pos).add(dir.multiply(1.5));
        // 真锥形视野扫描：沿视线方向 range 格内的实体
        Box box = new Box(pos).expand(be.range);
        int count = 0;
        java.util.List<Entity> seen = new java.util.ArrayList<>();
        for (Entity e : world.getEntitiesByClass(Entity.class, box, en -> en.isAlive())) {
            Vec3d to = e.getPos().subtract(eye);
            double along = to.dotProduct(dir);
            if (along <= 0 || along > be.range) continue;
            seen.add(e); count++;
        }
        if (count != be.entities) { be.entities = count; be.markDirty(); }
        // 红石上升沿 = 拍照，记录当时视野内实体名
        int power = world.getEmittedRedstonePower(pos, Direction.UP);
        if (power > 0 && be.prevPower == 0) {
            be.shots++;
            StringBuilder sb = new StringBuilder("shot#" + be.shots + ":[");
            for (int i = 0; i < Math.min(3, seen.size()); i++) {
                if (i > 0) sb.append(",");
                sb.append(seen.get(i).getType().getUntranslatedName());
            }
            sb.append("] x").append(count);
            be.lastShot = sb.toString();
            be.markDirty();
        }
        be.prevPower = power;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("entities", entities); nbt.putInt("shots", shots);
        nbt.putInt("range", range); nbt.putInt("facing", facing);
        nbt.putString("lastShot", lastShot); nbt.putInt("prevPower", prevPower);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        entities = nbt.getInt("entities"); shots = nbt.getInt("shots");
        range = nbt.getInt("range"); facing = nbt.getInt("facing");
        lastShot = nbt.getString("lastShot"); prevPower = nbt.getInt("prevPower");
    }
}
