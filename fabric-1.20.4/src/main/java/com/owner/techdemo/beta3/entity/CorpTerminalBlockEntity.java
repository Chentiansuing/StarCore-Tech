package com.owner.techdemo.beta3.entity;

import com.owner.techdemo.beta3.Beta3BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

/** 公司终端 - 管理公司资金（代币）、等级、员工，是公司系列的核心 */
public class CorpTerminalBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private String companyName = "未命名公司";
    private int balance = 0;
    private int level = 1;
    private int employees = 0;

    public CorpTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(Beta3BlockEntities.CORP_TERMINAL, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public String getCompanyName() { return companyName; }
    public int getBalance() { return balance; }
    public int getLevel() { return level; }
    public int getEmployees() { return employees; }

    public void setCompanyName(String n) { this.companyName = n; markDirty(); }
    /** 存取代币（corp_coin） */
    public void deposit(int amount) { this.balance += amount; updateLevel(); markDirty(); }
    public boolean withdraw(int amount) {
        if (balance < amount) return false;
        balance -= amount; markDirty(); return true;
    }
    public void hire(int n) { this.employees += n; updateLevel(); markDirty(); }

    /** 等级 = 1 + 资金/1000 + 员工/5 */
    private void updateLevel() {
        this.level = 1 + balance / 1000 + employees / 5;
    }

    public String report() {
        return "§b[公司终端] §f" + companyName + " §7Lv." + level + "\n"
                + "§7资金: §6" + balance + " 代币\n"
                + "§7员工: §f" + employees + " | 库存 " + countItems() + "/" + SLOTS;
    }

    private int countItems() {
        int n = 0;
        for (int i=0;i<SLOTS;i++) if (!inventory.getStack(i).isEmpty()) n++;
        return n;
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("CompanyName", companyName); nbt.putInt("Balance", balance);
        nbt.putInt("Level", level); nbt.putInt("Employees", employees);
        nbt.put("Inventory", inventory.toNbtList());
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.companyName = nbt.getString("CompanyName"); this.balance = nbt.getInt("Balance");
        this.level = nbt.getInt("Level"); this.employees = nbt.getInt("Employees");
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
    }
}
