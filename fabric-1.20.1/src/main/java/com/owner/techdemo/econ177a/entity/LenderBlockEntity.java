package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/** 信贷终端：借款额度与债务由 EconLedger 统一记录，按日计息。 */
public class LenderBlockEntity extends BlockEntity {
    public LenderBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.LENDER, pos, state);
    }
}
