package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities;
import com.owner.techdemo.alpha2factory.FactoryGrid;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.UUID;

/** 自动结算台：按工厂域内实际运转的产线数从国库发放工资；国库不足则停发，绝不凭空造币。 */
public final class PayrollBlockEntity extends FactoryMachineBlockEntity {

    private long paidTotal = 0;
    private int lastActive = 0;
    private UUID payee = null;

    public PayrollBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2FactoryBlockEntities.PAYROLL, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, PayrollBlockEntity be) {
        be.onTick(world, pos);
    }

    @Override public String factoryRole() { return "payroll"; }

    public void setPayee(UUID uuid) { payee = uuid; markDirty(); }
    public UUID getPayee() { return payee; }
    public long getPaidTotal() { return paidTotal; }
    public int getLastActive() { return lastActive; }

    @Override
    protected void onCycle(World world, BlockPos pos) {
        if (!(world instanceof ServerWorld sw)) return;
        FactoryGrid.Domain d = FactoryGrid.at(world, pos);
        lastActive = FactoryGrid.activeMachines(d);
        signal = Math.min(15, lastActive);
        if (lastActive <= 0 || d.ledger == null || payee == null) return;
        long wage = Math.max(1, (long) Math.round(lastActive * 0.25));
        long paid = d.ledger.dividend(payee, wage);
        paidTotal += paid;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        paidTotal = nbt.getLong("paidTotal");
        lastActive = nbt.getInt("lastActive");
        payee = nbt.containsUuid("payee") ? nbt.getUuid("payee") : null;
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putLong("paidTotal", paidTotal);
        nbt.putInt("lastActive", lastActive);
        if (payee != null) nbt.putUuid("payee", payee);
    }
}
