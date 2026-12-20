package com.owner.techdemo.alpha1g.entity;

import com.owner.techdemo.alpha1g.Alpha1gBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build379a: 模式编码器 - 存储合成模式槽位与结果计数 */
public class NetPatternEncoderBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int patterns = 0;
    private int encoded = 0;
    private int slots = 9;
    public NetPatternEncoderBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.NET_PATTERN_ENCODER, pos, state); }
    public int getPatterns() { return patterns; }
    public void setPatterns(int v) { this.patterns = v; markDirty(); }
    public int getEncoded() { return encoded; }
    public void setEncoded(int v) { this.encoded = v; markDirty(); }
    public int getSlots() { return slots; }
    public void setSlots(int v) { this.slots = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NetPatternEncoderBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++) if(!be.inventory.getStack(i).isEmpty()) c++;
        be.patterns = c; be.encoded = c; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("patterns", patterns);
        nbt.putInt("encoded", encoded);
        nbt.putInt("slots", slots);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.patterns = nbt.getInt("patterns");
        this.encoded = nbt.getInt("encoded");
        this.slots = nbt.getInt("slots");
    }
}
