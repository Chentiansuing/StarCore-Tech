/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.Inventory
 *  net.minecraft.inventory.SimpleInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.nbt.NbtCompound
 *  net.minecraft.nbt.NbtElement
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.BlockState
 */
package com.owner.techdemo.prealpha1.entity;

import com.owner.techdemo.prealpha1.PreAlpha1BlockEntities;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;

public class AssemblyMachineToolBlockEntity
extends net.minecraft.block.entity.BlockEntity {
    private int progress = 0;
    private int crafted = 0;
    private int speed = 10;
    private boolean running = false;
    private final net.minecraft.inventory.SimpleInventory buffer = new net.minecraft.inventory.SimpleInventory(9);

    public AssemblyMachineToolBlockEntity(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        super(PreAlpha1BlockEntities.ASSEMBLY_MACHINE_TOOL, pos, state);
    }

    public int getProgress() {
        return this.progress;
    }

    public void setProgress(int v) {
        this.progress = v;
        this.markDirty();
    }

    public int getCrafted() {
        return this.crafted;
    }

    public void setCrafted(int v) {
        this.crafted = v;
        this.markDirty();
    }

    public int getSpeed() {
        return this.speed;
    }

    public void setSpeed(int v) {
        this.speed = v;
        this.markDirty();
    }

    public boolean getRunning() {
        return this.running;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean v) {
        this.running = v;
        this.markDirty();
    }

    public static void tick(net.minecraft.world.World world, net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state, AssemblyMachineToolBlockEntity be) {
        if (world.isClient) {
            return;
        }
        int interval = Math.max(1, 20 - be.speed);
        if (world.getTime() % (long)interval != 0L) {
            return;
        }
        boolean hasInput = false;
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
            net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
            if (e instanceof net.minecraft.inventory.Inventory) {
                net.minecraft.inventory.Inventory inv = (net.minecraft.inventory.Inventory)e;
                for (int i = 0; i < inv.size(); ++i) {
                    net.minecraft.item.ItemStack s = inv.getStack(i);
                    if (s.isEmpty()) continue;
                    net.minecraft.item.ItemStack one = s.copy();
                    one.setCount(1);
                    if (!AssemblyMachineToolBlockEntity.insert((net.minecraft.inventory.Inventory)be.buffer, one)) continue;
                    s.decrement(1);
                    hasInput = true;
                    break;
                }
            }
            if (hasInput) break;
        }
        if (hasInput || !be.buffer.isEmpty()) {
            be.running = true;
            be.progress += 10;
            if (be.progress >= 100) {
                be.progress = 0;
                ++be.crafted;
                block2: for (int i = 0; i < be.buffer.size(); ++i) {
                    net.minecraft.item.ItemStack s = be.buffer.getStack(i);
                    if (s.isEmpty()) continue;
                    net.minecraft.item.ItemStack out = s.copy();
                    out.setCount(Math.min(out.getMaxCount(), s.getCount() + 1));
                    for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
                        net.minecraft.inventory.Inventory inv;
                        net.minecraft.block.entity.BlockEntity e = world.getBlockEntity(pos.offset(d));
                        if (!(e instanceof net.minecraft.inventory.Inventory) || !AssemblyMachineToolBlockEntity.insert(inv = (net.minecraft.inventory.Inventory)e, out)) continue;
                        be.buffer.setStack(i, net.minecraft.item.ItemStack.EMPTY);
                        break block2;
                    }
                    break;
                }
            }
            be.markDirty();
        } else {
            be.running = false;
            be.markDirty();
        }
    }

    private static boolean insert(net.minecraft.inventory.Inventory inv, net.minecraft.item.ItemStack stack) {
        for (int i = 0; i < inv.size(); ++i) {
            net.minecraft.item.ItemStack slot = inv.getStack(i);
            if (slot.isEmpty()) {
                inv.setStack(i, stack.copy());
                stack.setCount(0);
                return true;
            }
            if (slot.getItem() != stack.getItem() || slot.getCount() >= slot.getMaxCount()) continue;
            int n = Math.min(slot.getMaxCount() - slot.getCount(), stack.getCount());
            slot.increment(n);
            stack.decrement(n);
            return true;
        }
        return false;
    }

    protected void writeNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("progress", this.progress);
        nbt.putInt("crafted", this.crafted);
        nbt.putInt("speed", this.speed);
        nbt.putBoolean("running", this.running);
        net.minecraft.nbt.NbtCompound inv = new net.minecraft.nbt.NbtCompound();
        for (int i = 0; i < this.buffer.size(); ++i) {
            net.minecraft.item.ItemStack s = this.buffer.getStack(i);
            if (s.isEmpty()) continue;
            inv.put("s" + i, (net.minecraft.nbt.NbtElement)s.writeNbt(new net.minecraft.nbt.NbtCompound()));
        }
        nbt.put("buffer", (net.minecraft.nbt.NbtElement)inv);
    }

    public void readNbt(net.minecraft.nbt.NbtCompound nbt) {
        super.readNbt(nbt);
        this.progress = nbt.getInt("progress");
        this.crafted = nbt.getInt("crafted");
        this.speed = nbt.getInt("speed");
        this.running = nbt.getBoolean("running");
        net.minecraft.nbt.NbtCompound inv = nbt.getCompound("buffer");
        for (int i = 0; i < this.buffer.size(); ++i) {
            if (!inv.contains("s" + i, 10)) continue;
            this.buffer.setStack(i, net.minecraft.item.ItemStack.fromNbt((net.minecraft.nbt.NbtCompound)inv.getCompound("s" + i)));
        }
    }
}

