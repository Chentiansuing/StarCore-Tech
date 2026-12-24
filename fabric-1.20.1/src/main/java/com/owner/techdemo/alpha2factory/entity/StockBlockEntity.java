package com.owner.techdemo.alpha2factory.entity;

import com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities;
import com.owner.techdemo.alpha2factory.FactoryStock;
import com.owner.techdemo.econ177a.EconLedger;
import com.owner.techdemo.thermal301a.entity.ThermalMachineBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 出货仓：从相邻产线/容器吸收真实产物记入工厂库存，并按动态行情自动售货变现。 */
public final class StockBlockEntity extends FactoryMachineBlockEntity {

    private int autoSell = 1;

    public StockBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha2FactoryBlockEntities.STOCK, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, StockBlockEntity be) {
        be.onTick(world, pos);
    }

    @Override public String factoryRole() { return "stock"; }

    public void toggleAutoSell() { autoSell = autoSell > 0 ? 0 : 1; markDirty(); }
    public boolean isAutoSell() { return autoSell > 0; }

    @Override
    protected void onCycle(World world, BlockPos pos) {
        if (!(world instanceof ServerWorld sw)) return;
        FactoryStock stock = FactoryStock.get(sw);
        EconLedger ledger = EconLedger.get(sw);

        for (Direction dir : Direction.values()) {
            BlockEntity be = world.getBlockEntity(pos.offset(dir));
            if (!(be instanceof Inventory inv)) continue;
            int slot = outputSlotOf(be, inv);
            if (slot < 0 || slot >= inv.size()) continue;
            ItemStack stack = inv.getStack(slot);
            if (stack.isEmpty()) continue;
            String id = Registries.ITEM.getId(stack.getItem()).toString();
            stack.decrement(1);
            if (stack.isEmpty()) inv.setStack(slot, ItemStack.EMPTY);
            inv.markDirty();
            be.markDirty();
            stock.add(id, 1);
        }

        if (autoSell > 0) {
            for (String id : new java.util.ArrayList<>(stock.view().keySet())) {
                if (stock.count(id) < 1 || ledger.entry(id) == null) continue;
                int got = stock.take(id, 1);
                if (got <= 0) continue;
                long payout = ledger.sell(FactoryStock.FACTORY_UUID, id, got);
                stock.revenue += payout;
                signal = Math.min(15, signal + 1);
                break;
            }
        }
    }

    private static int outputSlotOf(BlockEntity be, Inventory inv) {
        if (be instanceof ThermalMachineBlockEntity tm) return tm.outputSlot();
        for (int i = inv.size() - 1; i >= 0; i--) {
            if (!inv.getStack(i).isEmpty()) return i;
        }
        return -1;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        autoSell = nbt.getInt("autoSell");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("autoSell", autoSell);
    }
}
