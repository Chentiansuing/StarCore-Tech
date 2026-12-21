package com.owner.techdemo.plc.entity;

import com.owner.techdemo.plc.PlcBlockEntities;
import com.owner.techdemo.plc.PlcVm;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build43a — PLC 控制器方块实体：读六向红石输入 → 执行程序 → 输出红石。
 * 程序以文本存 NBT，可用 /plc program 命令写入。
 */
public class PlcBlockEntity extends BlockEntity {
    private String source = DEFAULT_PROGRAM;
    private int stepsPerTick = 8;
    private boolean running = true;
    private transient PlcVm vm;

    /** 默认程序：IN R0(端口0) → 放大 3 倍 → OUT(端口1)，并计数循环 */
    public static final String DEFAULT_PROGRAM =
            "loop:\n" +
            "IN R0, 0\n" +
            "LOAD R1, 3\n" +
            "MUL R0, R1\n" +
            "OUT 1, R0\n" +
            "JMP loop";

    public PlcBlockEntity(BlockPos pos, BlockState state) { super(PlcBlockEntities.PLC, pos, state); ensureVm(); }

    private void ensureVm() {
        if (vm == null) { vm = PlcVm.create(); vm.compile(source); }
    }

    public String getSource() { return source; }
    public void setSource(String s) { this.source = s == null ? "" : s; ensureVm(); vm.compile(source); markDirty(); }
    public int getStepsPerTick() { return stepsPerTick; }
    public void setStepsPerTick(int v) { this.stepsPerTick = Math.max(1, Math.min(64, v)); markDirty(); }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public int getReg(int i) { ensureVm(); return vm.getReg(i); }
    public int getOutput(int port) { ensureVm(); return vm.getOutput(port); }
    public long getCycles() { ensureVm(); return vm.getCycles(); }
    public int getPc() { ensureVm(); return vm.getPc(); }
    public int getProgramSize() { ensureVm(); return vm.programSize(); }

    public static void tick(World world, BlockPos pos, BlockState state, PlcBlockEntity be) {
        if (world.isClient) return;
        be.ensureVm();
        if (!be.running) return;
        // 读六向红石输入到端口
        for (int i = 0; i < PlcVm.PORT_COUNT; i++) {
            Direction d = Direction.values()[i];
            int power = world.getEmittedRedstonePower(pos.offset(d), d.getOpposite());
            be.vm.setInput(i, power);
        }
        // 执行程序（输出强度由 PlcBlock.getStrongRedstonePower 从 vm 直接读取）
        be.vm.step(be.stepsPerTick);
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("source", source);
        nbt.putInt("stepsPerTick", stepsPerTick);
        nbt.putBoolean("running", running);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        source = nbt.getString("source");
        if (source.isEmpty()) source = DEFAULT_PROGRAM;
        stepsPerTick = nbt.getInt("stepsPerTick");
        if (stepsPerTick <= 0) stepsPerTick = 8;
        running = !nbt.contains("running") || nbt.getBoolean("running");
        vm = null; // 下次 ensureVm 时用新 source 重编译
    }
}
