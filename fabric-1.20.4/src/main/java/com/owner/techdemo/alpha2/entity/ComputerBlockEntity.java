package com.owner.techdemo.alpha2.entity;

import com.owner.techdemo.alpha2.Alpha2BlockEntities;
import com.owner.techdemo.network.NetworkNode;
import com.owner.techdemo.network.NetworkSnapshot;
import com.owner.techdemo.network.NetworkType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 电脑方块实体 - 数据网络节点，缓存网络诊断信息（GUI 显示） */
public class ComputerBlockEntity extends BlockEntity implements NetworkNode {
    private int networkSize = 0;
    private int produced = 0;
    private int consumed = 0;
    private String lastCommand = "";
    private int boots = 0;

    public ComputerBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2BlockEntities.COMPUTER, pos, state);
    }

    @Override public NetworkType getNetworkType() { return NetworkType.DATA; }
    @Override public boolean isSource() { return true; } // 电脑是数据网络服务器

    @Override
    public void networkTick(World world, BlockPos pos, NetworkSnapshot snapshot) {
        this.networkSize = snapshot.size();
        this.produced = snapshot.getProduced();
        this.consumed = snapshot.getConsumed();
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, ComputerBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        be.boots++;
        com.owner.techdemo.network.NetworkManager.tickNetwork(world, pos, NetworkType.DATA);
    }

    public int getNetworkSize() { return networkSize; }
    public int getProduced() { return produced; }
    public int getConsumed() { return consumed; }
    public String getLastCommand() { return lastCommand; }
    public int getBoots() { return boots; }
    public void setLastCommand(String cmd) { this.lastCommand = cmd; markDirty(); }

    /** 生成诊断报告（GUI 显示用） */
    public String diagnostic() {
        return "§b[星核电脑 v2.0]\n\n§7网络节点数: §f" + networkSize
                + "\n§7产出: §f" + produced + " / §7消耗: §f" + consumed
                + "\n§7运行周期: §f" + boots
                + "\n§7上次命令: §f" + (lastCommand.isEmpty() ? "无" : lastCommand);
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("NetSize", networkSize); nbt.putInt("Produced", produced);
        nbt.putInt("Consumed", consumed); nbt.putString("LastCmd", lastCommand);
        nbt.putInt("Boots", boots);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.networkSize = nbt.getInt("NetSize"); this.produced = nbt.getInt("Produced");
        this.consumed = nbt.getInt("Consumed"); this.lastCommand = nbt.getString("LastCmd");
        this.boots = nbt.getInt("Boots");
    }
}
