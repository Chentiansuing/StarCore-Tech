package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import com.owner.techdemo.econ177a.EconBlocks;
import com.owner.techdemo.econ177a.EconLedger;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;

/** 行情板：每 100 tick 刷新所跟踪商品的涨跌状态（RISING 方块状态），并按日结算账本。 */
public class PriceBoardBlockEntity extends BlockEntity {
    private int index = 0;
    private double lastPrice = 0.0;
    private boolean rising = false;

    public PriceBoardBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.PRICE_BOARD, pos, state);
    }

    public int getIndex() { return index; }
    public boolean isRising() { return rising; }

    public void cycle() {
        index = (index + 1) % 9;
        markDirty();
    }

    public static void tick(World world, BlockPos pos, BlockState state, PriceBoardBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 100 != 0) return;
        EconLedger ledger = EconLedger.get((ServerWorld) world);
        ledger.settle(world.getTime() / EconLedger.DAY_TICKS);
        EconLedger.MarketEntry e = new ArrayList<>(ledger.entries()).get(be.index);
        boolean now = e.price > be.lastPrice + 1e-6;
        be.lastPrice = e.price;
        if (now != be.rising) {
            be.rising = now;
            be.markDirty();
            BlockState s = world.getBlockState(pos);
            if (s.getBlock() == EconBlocks.PRICE_BOARD) {
                BlockState ns = s.with(EconBlocks.PriceBoardBlock.RISING, now);
                if (ns != s) world.setBlockState(pos, ns);
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("index", index);
        nbt.putDouble("lastPrice", lastPrice);
        nbt.putBoolean("rising", rising);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        index = Math.floorMod(nbt.getInt("index"), 9);
        lastPrice = nbt.getDouble("lastPrice");
        rising = nbt.getBoolean("rising");
    }
}
