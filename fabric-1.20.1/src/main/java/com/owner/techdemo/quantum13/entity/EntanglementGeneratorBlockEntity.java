package com.owner.techdemo.quantum13.entity;

import com.owner.techdemo.quantum13.Quantum13BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.3 Prototype 2: 纠缠对生成器 - 与另一台配对，按距离计算纠缠保真度 */
public class EntanglementGeneratorBlockEntity extends BlockEntity {
    private int fidelity = 100;
    private int distance = 0;
    private boolean paired = false;
    public EntanglementGeneratorBlockEntity(BlockPos pos, BlockState state) { super(Quantum13BlockEntities.ENTANGLEMENT_GENERATOR, pos, state); }
    public int getFidelity() { return fidelity; }
    public void setFidelity(int v) { this.fidelity = v; markDirty(); }
    public int getDistance() { return distance; }
    public void setDistance(int v) { this.distance = v; markDirty(); }
    public boolean getPaired() { return paired; }
    public boolean isPaired() { return paired; }
    public void setPaired(boolean v) { this.paired = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, EntanglementGeneratorBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int best=0; int bestDist=0;
        for (int dx=-32;dx<=32;dx+=4) for (int dz=-32;dz<=32;dz+=4) {
            net.minecraft.util.math.BlockPos p = pos.add(dx,0,dz);
            if (p.equals(pos)) continue;
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(p);
            if (e instanceof EntanglementGeneratorBlockEntity other && other != be) {
                int d = (int) Math.sqrt(dx*dx+dz*dz);
                if (d > bestDist) { bestDist=d; best=(int)(com.owner.techdemo.quantum13.QuantumSim.entanglementFidelity(d)*100); }
            }
        }
        be.setDistance(bestDist); be.setFidelity(best); be.setPaired(best>0); be.markDirty();
    }
    @Override protected void writeNbt(NbtCompound nbt) { super.writeNbt(nbt);         nbt.putInt("fidelity", fidelity);
        nbt.putInt("distance", distance);
        nbt.putBoolean("paired", paired); }
    @Override public void readNbt(NbtCompound nbt) { super.readNbt(nbt);         this.fidelity = nbt.getInt("fidelity");
        this.distance = nbt.getInt("distance");
        this.paired = nbt.getBoolean("paired"); }
}
