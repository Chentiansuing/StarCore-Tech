package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/** 交易所终端：行情与成交全部走世界级 EconLedger。 */
public class MarketBlockEntity extends BlockEntity {
    public MarketBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.MARKET, pos, state);
    }
}
