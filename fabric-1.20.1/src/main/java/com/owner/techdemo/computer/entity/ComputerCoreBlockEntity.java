package com.owner.techdemo.computer.entity;

import com.owner.techdemo.computer.ComputerBlockEntities;
import com.owner.techdemo.computer.ComputerBlocks;
import com.owner.techdemo.computer.fs.VirtualOS;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.3 build101b — 计算机核心：持有 VirtualOS，多方块结构校验（CPU/内存/硬盘/主板），
 * 算力/内存/存储由硬件决定，联网集群任务分发。
 */
public class ComputerCoreBlockEntity extends BlockEntity {
    private VirtualOS os;
    private boolean powered = false;
    private boolean online = false;
    private int cpuCount = 0, ramCount = 0, diskCount = 0, boardCount = 0;
    private int clusterNodes = 0;
    private int tasksDispatched = 0;
    private String lastOutput = "";
    private int prevPower = 0;

    public ComputerCoreBlockEntity(BlockPos pos, BlockState state) { super(ComputerBlockEntities.COMPUTER_CORE, pos, state); os = new VirtualOS(); }

    public VirtualOS getOs() { return os; }
    public boolean isOnline() { return online; }
    public boolean isPowered() { return powered; }
    public int getCpuCount() { return cpuCount; }
    public int getRamCount() { return ramCount; }
    public int getDiskCount() { return diskCount; }
    public int getBoardCount() { return boardCount; }
    public int getClusterNodes() { return clusterNodes; }
    public int getTasksDispatched() { return tasksDispatched; }
    public String getLastOutput() { return lastOutput; }

    /** 执行 OS 命令（供电且在线时）。 */
    public String exec(String cmd) {
        if (!online) { lastOutput = "§cComputer offline (need power + motherboard)"; return lastOutput; }
        lastOutput = os.execute(cmd);
        markDirty();
        return lastOutput;
    }

    public static void tick(World world, BlockPos pos, BlockState state, ComputerCoreBlockEntity be) {
        if (world.isClient) return;
        // 红石供电检测（上升沿开机）
        int power = world.getEmittedRedstonePower(pos, Direction.DOWN);
        if (power > 0) be.powered = true;
        else if (be.prevPower > 0) be.powered = false;
        be.prevPower = power;

        // 每 20 tick 校验多方块结构
        if (world.getTime() % 20 == 0) be.scanHardware(world, pos);

        // 在线条件：供电 + 至少 1 主板 + 1 CPU
        boolean shouldOnline = be.powered && be.boardCount >= 1 && be.cpuCount >= 1;
        if (shouldOnline != be.online) { be.online = shouldOnline; be.markDirty(); }

        if (be.online) {
            // 算力 = CPU 数 * 10 + 集群节点 * 5；存储 = 硬盘数 * 64KB
            be.os.setCpuPower(be.cpuCount * 10 + be.clusterNodes * 5);
            be.os.getFs().setCapacityKb(Math.max(16, be.diskCount * 64));
            be.os.tick();
            // 集群任务分发：若联网节点 >0，每 200 tick 模拟分发一个计算任务
            if (be.clusterNodes > 0 && world.getTime() % 200 == 0) {
                be.tasksDispatched++;
                be.markDirty();
            }
        }
    }

    /** 扫描六邻硬件方块，统计 CPU/内存/硬盘/主板。 */
    private void scanHardware(World world, BlockPos pos) {
        int cpu = 0, ram = 0, disk = 0, board = 0, cluster = 0;
        for (Direction d : Direction.values()) {
            BlockPos p = pos.offset(d);
            BlockState s = world.getBlockState(p);
            if (s.getBlock() == ComputerBlocks.CPU) cpu++;
            else if (s.getBlock() == ComputerBlocks.RAM) ram++;
            else if (s.getBlock() == ComputerBlocks.DISK) disk++;
            else if (s.getBlock() == ComputerBlocks.MOTHERBOARD) board++;
            else if (s.getBlock() == ComputerBlocks.COMPUTER_CORE) cluster++;
        }
        if (cpu != cpuCount || ram != ramCount || disk != diskCount || board != boardCount || cluster != clusterNodes) {
            cpuCount = cpu; ramCount = ram; diskCount = disk; boardCount = board; clusterNodes = cluster;
            markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("os", os.toNbt());
        nbt.putBoolean("powered", powered); nbt.putBoolean("online", online);
        nbt.putInt("cpu", cpuCount); nbt.putInt("ram", ramCount); nbt.putInt("disk", diskCount); nbt.putInt("board", boardCount);
        nbt.putInt("clusterNodes", clusterNodes); nbt.putInt("tasksDispatched", tasksDispatched);
        nbt.putString("lastOutput", lastOutput); nbt.putInt("prevPower", prevPower);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        os = VirtualOS.fromNbt(nbt.getCompound("os"));
        powered = nbt.getBoolean("powered"); online = nbt.getBoolean("online");
        cpuCount = nbt.getInt("cpu"); ramCount = nbt.getInt("ram"); diskCount = nbt.getInt("disk"); boardCount = nbt.getInt("board");
        clusterNodes = nbt.getInt("clusterNodes"); tasksDispatched = nbt.getInt("tasksDispatched");
        lastOutput = nbt.getString("lastOutput"); prevPower = nbt.getInt("prevPower");
    }
}
