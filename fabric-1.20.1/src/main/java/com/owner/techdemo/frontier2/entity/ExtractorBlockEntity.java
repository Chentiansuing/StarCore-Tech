package com.owner.techdemo.frontier2.entity;

import com.owner.techdemo.frontier2.Frontier2BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/**
 * 1.2 Beta 1 build20a — 物品提取器（定向抽取 + 红石调速）。
 *
 * 从 facing 方向的容器每次抽 1 个物品，暂存后投给背面容器；
 * 红石信号越强抽得越快。与传送带/冶炼厂配合组成完整产线。
 */
public class ExtractorBlockEntity extends BlockEntity {

    private Direction facing = Direction.NORTH;
    private int extracted = 0;
    private ItemStack held = ItemStack.EMPTY;

    public ExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(Frontier2BlockEntities.EXTRACTOR, pos, state);
    }

    public Direction getFacing() { return facing; }
    public void setFacing(Direction d) { facing = d; markDirty(); }
    public int getExtracted() { return extracted; }
    public ItemStack getHeld() { return held; }

    public static void tick(World world, BlockPos pos, BlockState state, ExtractorBlockEntity be) {
        if (world.isClient) return;
        int power = world.getReceivedRedstonePower(pos);
        int interval = Math.max(2, 20 - power * 2);
        if (world.getTime() % interval != 0) return;

        BlockPos from = pos.offset(be.facing);
        BlockPos to = pos.offset(be.facing.getOpposite());
        BlockEntity fbe = world.getBlockEntity(from);

        // 抽出
        if (be.held.isEmpty() && fbe instanceof Inventory src) {
            for (int i = 0; i < src.size(); i++) {
                ItemStack s = src.getStack(i);
                if (s.isEmpty()) continue;
                be.held = s.copy(); be.held.setCount(1);
                s.decrement(1);
                be.markDirty();
                break;
            }
        }

        // 投出
        if (!be.held.isEmpty()) {
            BlockEntity tbe = world.getBlockEntity(to);
            if (tbe instanceof Inventory dst) {
                for (int i = 0; i < dst.size(); i++) {
                    ItemStack slot = dst.getStack(i);
                    if (slot.isEmpty()) { dst.setStack(i, be.held.copy()); be.held = ItemStack.EMPTY; be.extracted++; be.markDirty(); break; }
                    if (slot.getItem() == be.held.getItem() && slot.getCount() < slot.getMaxCount()) {
                        slot.increment(1); be.held = ItemStack.EMPTY; be.extracted++; be.markDirty(); break;
                    }
                }
            }
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putString("facing", facing.getName());
        nbt.putInt("extracted", extracted);
        if (!held.isEmpty()) nbt.put("held", held.writeNbt(new NbtCompound()));
    }

    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        Direction d = Direction.byName(nbt.getString("facing"));
        facing = d == null ? Direction.NORTH : d;
        extracted = nbt.getInt("extracted");
        held = nbt.contains("held", 10) ? ItemStack.fromNbt(nbt.getCompound("held")) : ItemStack.EMPTY;
    }
}
