package com.owner.techdemo.alpha4.entity;

import com.owner.techdemo.alpha4.Alpha4BlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** 自动建造器 - 消耗库存中的方块物品，在前方放置方块（自动建造） */
public class AutoBuilderBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    private final SimpleInventory inventory = new SimpleInventory(SLOTS);
    private boolean running = true;
    private int built = 0;

    public AutoBuilderBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha4BlockEntities.AUTO_BUILDER, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public boolean isRunning() { return running; }
    public void setRunning(boolean v) { this.running = v; markDirty(); }
    public int getBuilt() { return built; }

    public static void tick(World world, BlockPos pos, BlockState state, AutoBuilderBlockEntity be) {
        if (world.isClient || !be.running || world.getTime()%20 != 0) return;
        Direction facing = Direction.NORTH;
        BlockState fs = world.getBlockState(pos);
        if (fs.contains(net.minecraft.block.HorizontalFacingBlock.FACING)) {
            facing = fs.get(net.minecraft.block.HorizontalFacingBlock.FACING);
        }
        BlockPos target = pos.add(facing.getVector());
        if (!world.getBlockState(target).isAir()) return;
        for (int i = 0; i < be.inventory.size(); i++) {
            ItemStack stack = be.inventory.getStack(i);
            if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem bi)) continue;
            BlockState toPlace = bi.getBlock().getDefaultState();
            world.setBlockState(target, toPlace);
            stack.decrement(1);
            be.built++;
            be.markDirty();
            break;
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt); nbt.put("Inventory", inventory.toNbtList());
        nbt.putBoolean("Running", running); nbt.putInt("Built", built);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.running = nbt.getBoolean("Running"); this.built = nbt.getInt("Built");
    }
}
