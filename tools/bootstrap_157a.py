#!/usr/bin/env python3
"""build157a Space Age: generate Java sources for 1.20.1 (single version)."""
import os, sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
base = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha1c"
os.makedirs(base + "/entity", exist_ok=True)

def w(rel, content):
    p = os.path.join(base, rel)
    open(p, "w", encoding="utf-8", newline="\n").write(content)
    print("  wrote", rel)

# ---------- Entities ----------
w("entity/RocketPadBlockEntity.java", r'''package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 火箭发射台 - 存燃料 + 能量，倒计时发射 */
public class RocketPadBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int fuel = 0;
    private int countdown = 0;
    private int launches = 0;

    public RocketPadBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.ROCKET_PAD, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getFuel() { return fuel; }
    public int getCountdown() { return countdown; }
    public int getLaunches() { return launches; }
    public void addFuel(int a) { this.fuel = Math.min(1000, fuel + Math.max(0, a)); markDirty(); }

    public static void tick(World world, BlockPos pos, BlockState state, RocketPadBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(200, false);
        if (be.fuel >= 100 && be.energy.getEnergy() >= 50_000) {
            be.countdown++;
            if (be.countdown >= 200) {
                be.fuel -= 100;
                be.energy.extract(50_000, false);
                be.countdown = 0;
                be.launches++;
                be.markDirty();
            }
        } else if (be.countdown > 0) {
            be.countdown--;
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Fuel", fuel); nbt.putInt("Countdown", countdown);
        nbt.putInt("Launches", launches); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.fuel = nbt.getInt("Fuel"); this.countdown = nbt.getInt("Countdown");
        this.launches = nbt.getInt("Launches"); energy.readNbt(nbt);
    }
}
''')

w("entity/OxygenGeneratorBlockEntity.java", r'''package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 氧气发生器 - 耗电生产氧气，为邻近空间站模块供氧 */
public class OxygenGeneratorBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(500_000, 50_000);
    private int oxygen = 0;
    private int produced = 0;
    private int linkedStations = 0;

    public OxygenGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.OXYGEN_GENERATOR, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getOxygen() { return oxygen; }
    public int getProduced() { return produced; }
    public int getLinkedStations() { return linkedStations; }

    public static void tick(World world, BlockPos pos, BlockState state, OxygenGeneratorBlockEntity be) {
        if (world.isClient || world.getTime() % 20 != 0) return;
        be.energy.insert(50, false);
        if (be.energy.getEnergy() >= 100 && be.oxygen < 1000) {
            be.energy.extract(100, false);
            be.oxygen += 10;
            be.produced += 10;
        }
        // 扫描邻近空间站核心
        int linked = 0;
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            if (world.getBlockEntity(pos.add(dx, 0, dz)) instanceof SpaceStationCoreBlockEntity) linked++;
        }
        be.linkedStations = linked;
        if (be.oxygen > 0 && linked > 0) be.oxygen -= Math.min(be.oxygen, linked);
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Oxygen", oxygen); nbt.putInt("Produced", produced);
        nbt.putInt("LinkedStations", linkedStations); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.oxygen = nbt.getInt("Oxygen"); this.produced = nbt.getInt("Produced");
        this.linkedStations = nbt.getInt("LinkedStations"); energy.readNbt(nbt);
    }
}
''')

w("entity/SpaceStationCoreBlockEntity.java", r'''package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 空间站核心 - 轨道站的中枢，记录舱段与生活等级 */
public class SpaceStationCoreBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(2_000_000, 200_000);
    private int modules = 0;
    private int lifeSupport = 0;
    private boolean online = false;

    public SpaceStationCoreBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.SPACE_STATION_CORE, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getModules() { return modules; }
    public int getLifeSupport() { return lifeSupport; }
    public boolean isOnline() { return online; }

    public static void tick(World world, BlockPos pos, BlockState state, SpaceStationCoreBlockEntity be) {
        if (world.isClient || world.getTime() % 40 != 0) return;
        be.energy.insert(100, false);
        int cnt = 0;
        int oxy = 0;
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
            BlockEntity e = world.getBlockEntity(pos.add(dx, 0, dz));
            if (e instanceof OxygenGeneratorBlockEntity g && g.getOxygen() > 0) oxy += g.getOxygen();
            if (e != null && e != be && e.getClass().getName().contains("alpha1c")) cnt++;
        }
        be.modules = cnt;
        be.lifeSupport = Math.min(100, oxy);
        be.online = be.energy.getEnergy() > 10_000 && be.lifeSupport > 0;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Modules", modules); nbt.putInt("LifeSupport", lifeSupport);
        nbt.putBoolean("Online", online); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.modules = nbt.getInt("Modules"); this.lifeSupport = nbt.getInt("LifeSupport");
        this.online = nbt.getBoolean("Online"); energy.readNbt(nbt);
    }
}
''')

w("entity/DeepSpaceRadarBlockEntity.java", r'''package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.text.Text;

/** build157a: 深空雷达 - 耗电扫描，累积信号强度，发现"深空信号" */
import net.minecraft.text.Text;

public class DeepSpaceRadarBlockEntity extends BlockEntity {
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int signal = 0;
    private int scans = 0;
    private int discovered = 0;

    public DeepSpaceRadarBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.DEEP_SPACE_RADAR, pos, state);
    }

    public EnergyStorage getEnergyStorage() { return energy; }
    public int getSignal() { return signal; }
    public int getScans() { return scans; }
    public int getDiscovered() { return discovered; }

    public static void tick(World world, BlockPos pos, BlockState state, DeepSpaceRadarBlockEntity be) {
        if (world.isClient || world.getTime() % 100 != 0) return;
        be.energy.insert(100, false);
        if (be.energy.getEnergy() < 1000) return;
        be.energy.extract(1000, false);
        be.scans++;
        be.signal = world.random.nextInt(101);
        if (be.signal > 90) be.discovered++;
        be.markDirty();
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Signal", signal); nbt.putInt("Scans", scans);
        nbt.putInt("Discovered", discovered); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        this.signal = nbt.getInt("Signal"); this.scans = nbt.getInt("Scans");
        this.discovered = nbt.getInt("Discovered"); energy.readNbt(nbt);
    }
}
''')

w("entity/LunarExtractorBlockEntity.java", r'''package com.owner.techdemo.alpha1c.entity;

import com.owner.techdemo.alpha1c.Alpha1cBlockEntities;
import com.owner.techdemo.energy.EnergyStorage;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** build157a: 月球提取器 - 耗电从月壤提取月石锭 */
public class LunarExtractorBlockEntity extends BlockEntity {
    private final SimpleInventory inventory = new SimpleInventory(9);
    private final EnergyStorage energy = new EnergyStorage(1_000_000, 100_000);
    private int progress = 0;
    private int produced = 0;

    public LunarExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(Alpha1cBlockEntities.LUNAR_EXTRACTOR, pos, state);
    }

    public SimpleInventory getInventory() { return inventory; }
    public EnergyStorage getEnergyStorage() { return energy; }
    public int getProgress() { return progress; }
    public int getProduced() { return produced; }

    public static void tick(World world, BlockPos pos, BlockState state, LunarExtractorBlockEntity be) {
        if (world.isClient) return;
        be.energy.insert(100, false);
        ItemStack input = be.inventory.getStack(0);
        if (input.isEmpty() || be.energy.getEnergy() < 1000) return;
        String id = Registries.ITEM.getId(input.getItem()).getPath();
        if (!id.contains("lunar")) return;
        be.energy.extract(1000, false);
        be.progress += 100;
        if (be.progress >= 5000) {
            be.progress = 0;
            input.decrement(1);
            Item moonstone = Registries.ITEM.get(new Identifier("starcoretech", "moonstone_ingot"));
            be.inventory.addStack(new ItemStack(moonstone));
            be.produced++;
            be.markDirty();
        }
    }

    @Override protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Inventory", inventory.toNbtList());
        nbt.putInt("Progress", progress); nbt.putInt("Produced", produced); energy.writeNbt(nbt);
    }
    @Override public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("Inventory", 9)) inventory.readNbtList(nbt.getList("Inventory", 10));
        this.progress = nbt.getInt("Progress"); this.produced = nbt.getInt("Produced"); energy.readNbt(nbt);
    }
}
''')
print("alpha1c entities done")
