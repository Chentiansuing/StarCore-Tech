package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 机器人大脑 - AI 决策与学习计数 */
public class RobotBrainBlockEntity extends BlockEntity {
    private int decisions = 0;
    private int learning = 0;
    private int iq = 100;
    private boolean awake = true;
    public RobotBrainBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.ROBOT_BRAIN, pos, state); }
    public int getDecisions() { return decisions; }
    public void setDecisions(int v) { this.decisions = v; markDirty(); }
    public int getLearning() { return learning; }
    public void setLearning(int v) { this.learning = v; markDirty(); }
    public int getIq() { return iq; }
    public void setIq(int v) { this.iq = v; markDirty(); }
    public boolean getAwake() { return awake; }
    public boolean isAwake() { return awake; }
    public void setAwake(boolean v) { this.awake = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, RobotBrainBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        if (be.awake) { be.decisions += 2; be.learning++; be.markDirty(); }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("decisions", decisions);
        nbt.putInt("learning", learning);
        nbt.putInt("iq", iq);
        nbt.putBoolean("awake", awake);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.decisions = nbt.getInt("decisions");
        this.learning = nbt.getInt("learning");
        this.iq = nbt.getInt("iq");
        this.awake = nbt.getBoolean("awake");
    }
}
