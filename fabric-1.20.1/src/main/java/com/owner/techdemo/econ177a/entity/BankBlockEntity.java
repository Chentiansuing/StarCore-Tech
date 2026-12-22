package com.owner.techdemo.econ177a.entity;

import com.owner.techdemo.econ177a.EconBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

/** 银行终端：账户余额持久化在世界级 EconLedger 中，本实体只标识终端。 */
public class BankBlockEntity extends BlockEntity {
    public BankBlockEntity(BlockPos pos, BlockState state) {
        super(EconBlockEntities.BANK, pos, state);
    }
}
