package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** 工资终端：登记最多 8 名员工，每 120 秒从国库自动发放 50 信用点/人。 */
public class PayrollBlockEntity extends BlockEntity {
    public static final int MAX_EMPLOYEES = 8;
    public static final long PAY_INTERVAL = 1200L;
    public static final long WAGE = 50L;

    private final List<String> employees = new ArrayList<>();
    private long paidTotal = 0;

    public PayrollBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.PAYROLL, pos, state);
    }

    public List<String> getEmployees() { return employees; }
    public long getPaidTotal() { return paidTotal; }

    public boolean add(UUID uuid) {
        String s = uuid.toString();
        if (employees.contains(s) || employees.size() >= MAX_EMPLOYEES) return false;
        employees.add(s);
        markDirty();
        return true;
    }

    public boolean remove(UUID uuid) {
        boolean ok = employees.remove(uuid.toString());
        if (ok) markDirty();
        return ok;
    }

    public static void tick(World world, BlockPos pos, BlockState state, PayrollBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % PAY_INTERVAL != 0 || be.employees.isEmpty()) return;
        ServerWorld sw = (ServerWorld) world;
        EconLedger ledger = EconLedger.get(sw);
        ledger.settle(world.getTime() / EconLedger.DAY_TICKS);
        long paid = 0;
        for (String s : be.employees) {
            try {
                PlayerEntity pl = sw.getServer().getPlayerManager().getPlayer(UUID.fromString(s));
                if (pl == null) continue;
                long n = ledger.dividend(pl.getUuid(), WAGE);
                paid += n;
                if (n > 0) pl.sendMessage(Text.literal("§a[工资] 发放 " + n + " 信用点"));
            } catch (Exception ignored) {}
        }
        if (paid > 0) {
            be.paidTotal += paid;
            be.markDirty();
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        NbtList list = new NbtList();
        for (String s : employees) list.add(net.minecraft.nbt.NbtString.of(s));
        nbt.put("employees", list);
        nbt.putLong("paidTotal", paidTotal);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        employees.clear();
        NbtList list = nbt.getList("employees", NbtElement.STRING_TYPE);
        for (int i = 0; i < list.size(); i++) employees.add(list.getString(i));
        paidTotal = nbt.getLong("paidTotal");
    }
}
