package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/** 税务终端：交易税入国库，潜行右键可把国库分红给在线玩家。 */
public class TaxBlockEntity extends BlockEntity {
    public TaxBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.TAX, pos, state);
    }
}
