#!/usr/bin/env python3
"""Pre-release 3: rewrite CorpDropMixin with a bytecode-verified injection point."""
import sys
root = sys.argv[1] if len(sys.argv) > 1 else "."

CODE = '''package com.owner.techdemo.beta3.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Beta 3 MixinExtras 展示 —— @WrapOperation 招牌注解。
 *
 * Pre-release 3 崩溃修复：
 * 旧版包装 `ServerWorld.spawnEntity`，但 javap 反编译证明 dropStacks 字节码里
 * 根本没有该调用（实际是 getDroppedStacks + List.forEach + invokedynamic），
 * required mixin 注入失败 -> 游戏崩溃。
 * 现在包装真实存在的 `Block.getDroppedStacks`（已用 javap 验证此 6 参重载存在），
 * 拿到掉落列表后追加公司代币。
 */
@Mixin(Block.class)
public abstract class CorpDropMixin {

    @WrapOperation(
            method = "dropStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getDroppedStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;")
    )
    private static List<ItemStack> starcoretech$corpCoinDrop(
            BlockState state, ServerWorld world, BlockPos pos, BlockEntity blockEntity,
            Entity miner, ItemStack tool, Operation<List<ItemStack>> original) {
        List<ItemStack> drops = original.call(state, world, pos, blockEntity, miner, tool);
        // 只有玩家亲手挖掘、6% 概率才追加代币（防刷石机刷币）
        if (drops != null && miner instanceof net.minecraft.entity.player.PlayerEntity
                && world.random.nextInt(100) < 6) {
            drops.add(new ItemStack(
                    net.minecraft.registry.Registries.ITEM.get(
                            new net.minecraft.util.Identifier("starcoretech", "corp_coin"))));
        }
        return drops;
    }
}
'''

for v in ("fabric-1.20.1",):
    p = f"{root}/{v}/src/main/java/com/owner/techdemo/beta3/mixin/CorpDropMixin.java"
    open(p, "w", encoding="utf-8").write(CODE)
    print(v, "mixin rewritten")
