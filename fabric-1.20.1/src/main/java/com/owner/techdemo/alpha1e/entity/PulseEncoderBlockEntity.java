package com.owner.techdemo.alpha1e.entity;

import com.owner.techdemo.alpha1e.Alpha1eBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** build203a: 脉冲编码器 - 读取输入强度编码为 BCD，输出对应脉冲串 */
public class PulseEncoderBlockEntity extends BlockEntity {
    private int input = 0;
    private int encoded = 0;
    private int emitted = 0;
    public PulseEncoderBlockEntity(BlockPos pos, BlockState state) { super(Alpha1eBlockEntities.PULSE_ENCODER, pos, state); }
    public int getInput() { return input; }
    public int getEncoded() { return encoded; }
    public int getEmitted() { return emitted; }
    public static void tick(World world, BlockPos pos, BlockState state, PulseEncoderBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        be.input = world.getReceivedRedstonePower(pos);
        int v = Math.max(0, Math.min(15, be.input));
        be.encoded = ((v / 8) % 2) * 1000 + ((v / 4) % 2) * 100 + ((v / 2) % 2) * 10 + (v % 2);
        if (be.input > 0) be.emitted++;
        world.updateComparators(pos, state.getBlock());
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("input", input);
        nbt.putInt("encoded", encoded);
        nbt.putInt("emitted", emitted);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.input = nbt.getInt("input");
        this.encoded = nbt.getInt("encoded");
        this.emitted = nbt.getInt("emitted");
    }
}
