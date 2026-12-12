package com.owner.techdemo.multiblock;

import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 多方块结构框架 - Demo 2 基础。
 * 用相对坐标描述结构，为后续大型机器/反应堆提供检测逻辑的骨架。
 */
public final class MultiblockPattern {

    private final List<BlockPos> offsets = new ArrayList<>();

    public MultiblockPattern add(int x, int y, int z) {
        offsets.add(new BlockPos(x, y, z));
        return this;
    }

    public List<BlockPos> getOffsets() {
        return Collections.unmodifiableList(offsets);
    }

    public int size() {
        return offsets.size();
    }

    /** 3x3 的空心反应堆框架（9 格去掉中心 = 8 格） */
    public static MultiblockPattern reactorFrame() {
        MultiblockPattern pattern = new MultiblockPattern();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x != 0 || z != 0) {
                    pattern.add(x, 0, z);
                }
            }
        }
        return pattern;
    }

    /** 把结构的相对坐标映射到世界坐标 */
    public List<BlockPos> resolve(BlockPos origin) {
        List<BlockPos> result = new ArrayList<>(offsets.size());
        for (BlockPos offset : offsets) {
            result.add(origin.add(offset));
        }
        return result;
    }
}
