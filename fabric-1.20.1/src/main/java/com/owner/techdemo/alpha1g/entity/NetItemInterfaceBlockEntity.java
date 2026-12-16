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

/** build379a: 网络物品接口 - 9 格缓冲，统计吞吐 */
public class NetItemInterfaceBlockEntity extends BlockEntity {
    public final SimpleInventory inventory = new SimpleInventory(9);
    private int transferred = 0;
    private int mode = 0;
    public NetItemInterfaceBlockEntity(BlockPos pos, BlockState state) { super(Alpha1gBlockEntities.NET_ITEM_INTERFACE, pos, state); }
    public int getTransferred() { return transferred; }
    public void setTransferred(int v) { this.transferred = v; markDirty(); }
    public int getMode() { return mode; }
    public void setMode(int v) { this.mode = v; markDirty(); }
    public static void tick(World world, BlockPos pos, BlockState state, NetItemInterfaceBlockEntity be) {
        if (world.isClient) return;
        if (world.getTime() % 20 != 0) return;
        int c=0; for(int i=0;i<be.inventory.size();i++){ItemStack s=be.inventory.getStack(i); if(!s.isEmpty()) c+=s.getCount();}
        be.transferred = c; be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("transferred", transferred);
        nbt.putInt("mode", mode);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.transferred = nbt.getInt("transferred");
        this.mode = nbt.getInt("mode");
    }
}
