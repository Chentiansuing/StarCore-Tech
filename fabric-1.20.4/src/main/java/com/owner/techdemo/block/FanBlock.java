package com.owner.techdemo.block;

import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;

/**
 * 风扇 - Demo 3 特性方块（旋转造型由纹理表现）。
 */
public class FanBlock extends Block {

    public FanBlock() {
        super(FabricBlockSettings.create().hardness(2.0F).resistance(4.0F).mapColor(MapColor.GRAY));
    }
}
