package com.owner.techdemo.alpha2b.entity;

import com.owner.techdemo.alpha2b.Alpha2bBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Alpha2 build51a: 程序编码器 - 把配方/指令写入程序卡 */
public class ProgramEncoderBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int programs = 0;
    private int encoded = 0;
    private int slots = 9;
    public ProgramEncoderBlockEntity(BlockPos pos, BlockState state) { super(Alpha2bBlockEntities.PROGRAM_ENCODER, pos, state); }
    public int getPrograms() { return programs; }
    public void setPrograms(int v) { this.programs = v; markDirty(); }
    public int getEncoded() { return encoded; }
    public void setEncoded(int v) { this.encoded = v; markDirty(); }
    public int getSlots() { return slots; }
    public void setSlots(int v) { this.slots = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, ProgramEncoderBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++) if(!be.inventory.getStack(i).isEmpty()) c++;
        be.programs = c; be.encoded = c; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("programs", programs);
        nbt.putInt("encoded", encoded);
        nbt.putInt("slots", slots);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.programs = nbt.getInt("programs");
        this.encoded = nbt.getInt("encoded");
        this.slots = nbt.getInt("slots");
    }
}
