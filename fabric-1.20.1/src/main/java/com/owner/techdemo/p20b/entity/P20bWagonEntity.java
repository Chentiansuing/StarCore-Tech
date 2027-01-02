package com.owner.techdemo.p20b.entity;

import com.owner.techdemo.p20b.P20bMechanics;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Locale;
import java.util.UUID;

/**
 * 2.0 原型 2 — 真实实体货厢（车钩弹簧阻尼跟随 + 27 格货物库存 + 载重影响列车动力学）。
 */
public final class P20bWagonEntity extends Entity implements Inventory {

    public static final EntityType<P20bWagonEntity> TYPE = EntityType.Builder
            .create(P20bWagonEntity::new, SpawnGroup.MISC)
            .setDimensions(1.8F, 2.0F)
            .maxTrackingRange(16)
            .trackingTickInterval(1)
            .build("p20b_wagon");

    public final SimpleInventory inventory = new SimpleInventory(27);
    public UUID leaderUuid = null;
    public int wagonType = 0; // 0=敞车 1=罐车 2=平车
    public double speedMs = 0.0;
    public double couplerStretchM = 0.0;
    public double lastCouplerKn = 0.0;
    public double odometerKm = 0.0;

    public P20bWagonEntity(EntityType<P20bWagonEntity> type, World world) {
        super(type, world);
        this.ignoreCameraFrustum = true;
    }

    /** 按货物 Estimated 密度换算实载质量（kg）。 */
    public double cargoMassKg() {
        double kg = 0;
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack s = inventory.getStack(i);
            if (!s.isEmpty()) kg += s.getCount() * 12.5; // 平均每件 12.5 kg（矿/锭/部件综合）
        }
        return Math.min(P20bMechanics.WAGON_PAYLOAD_KG, kg);
    }

    public double totalMassKg() { return P20bMechanics.WAGON_TARE_KG + cargoMassKg(); }

    /** 被机车或前一节货厢牵引：按车钩弹簧阻尼平滑跟随。 */
    public void follow(Entity leader, double dt) {
        if (leader == null || leader.isRemoved()) { leaderUuid = null; speedMs = 0; return; }
        Vec3d front = leader.getPos();
        float yaw = leader.getYaw();
        double rad = Math.toRadians(yaw);
        Vec3d target = new Vec3d(front.x + Math.sin(rad) * P20bLocomotiveEntity.COUPLER_SPACING_M,
                front.y, front.z - Math.cos(rad) * P20bLocomotiveEntity.COUPLER_SPACING_M);
        Vec3d diff = target.subtract(getPos());
        double dist = Math.hypot(diff.x, diff.z);
        double stretch = Math.max(0.0, dist - P20bLocomotiveEntity.COUPLER_SPACING_M);
        this.couplerStretchM = stretch;
        double accel = leader instanceof P20bLocomotiveEntity lo ? (lo.speedMs - speedMs) / Math.max(dt, 0.01) : 0.0;
        double forceN = P20bMechanics.couplerBufferN(stretch, stretch / Math.max(dt, 0.01));
        double couplerLimit = P20bMechanics.couplerForceN(totalMassKg(), Math.max(-1.0, accel), 0.0);
        this.lastCouplerKn = Math.min(P20bMechanics.MAX_COUPLER_FORCE_N, Math.max(forceN, couplerLimit)) / 1000.0;
        if (couplerLimit > P20bMechanics.MAX_COUPLER_FORCE_N) {
            // 超钩断钩保护
            leaderUuid = null;
            if (leader instanceof P20bLocomotiveEntity lo) lo.wagonIds.remove(getUuid());
            speedMs = 0;
            return;
        }
        double speed = Math.min(1.2, dist * 4.0);
        setVelocity(diff.x * speed, 0, diff.z * speed);
        move(net.minecraft.entity.MovementType.SELF, getVelocity());
        setYaw(turnToward(getYaw(), leader.getYaw(), 9.0F));
        speedMs = Math.hypot(getVelocity().x, getVelocity().z);
        odometerKm += speedMs * dt / 1000.0;
    }

    private static float turnToward(float current, float target, float maxStep) {
        float d = ((target - current + 540.0F) % 360.0F) - 180.0F;
        return current + Math.max(-maxStep, Math.min(maxStep, d));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || leaderUuid == null) return;
        if (getWorld() instanceof ServerWorld sw) {
            Entity e = sw.getEntity(leaderUuid);
            if (e == null) { leaderUuid = null; speedMs = 0; return; }
            if (e instanceof P20bWagonEntity w) w.follow(this, 1.0 / 20.0);
        }
    }

    /** 装车塔调用：向库存插入一叠物品，返回是否全部装入。 */
    public boolean insert(ItemStack stack) {
        if (stack.isEmpty()) return false;
        int left = stack.getCount();
        for (int i = 0; i < inventory.size() && left > 0; i++) {
            ItemStack cur = inventory.getStack(i);
            if (cur.isEmpty()) {
                inventory.setStack(i, stack.split(left));
                left = 0;
            } else if (cur.isOf(stack.getItem()) && cur.getCount() < cur.getMaxCount()) {
                int take = Math.min(left, cur.getMaxCount() - cur.getCount());
                cur.increment(take);
                stack.decrement(take);
                left -= take;
            }
        }
        return left == 0;
    }

    public void interact(PlayerEntity player, boolean sneaking) {
        if (sneaking) {
            if (leaderUuid != null) {
                leaderUuid = null;
                if (player != null) player.sendMessage(Text.literal("§7[货厢] 已手动解挂"), false);
            } else if (player != null) {
                player.sendMessage(Text.literal(String.format(Locale.ROOT,
                        "§b[货厢] #%d | 载货 %.1f / 70.0 t | 车钩 %.0f kN | %d 格库存",
                        getId(), cargoMassKg() / 1000.0, lastCouplerKn, inventory.size())), false);
            }
        } else if (player != null) {
            player.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory(
                    (syncId, inv, p) -> new net.minecraft.screen.GenericContainerScreenHandler(
                            net.minecraft.screen.ScreenHandlerType.GENERIC_9X3, syncId, inv, inventory, 3),
                    Text.literal("2.0 实体货厢")));
        }
    }

    @Override public int size() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.isEmpty(); }
    @Override public ItemStack getStack(int slot) { return inventory.getStack(slot); }
    @Override public ItemStack removeStack(int slot, int amount) { return inventory.removeStack(slot, amount); }
    @Override public ItemStack removeStack(int slot) { return inventory.removeStack(slot); }
    @Override public void setStack(int slot, ItemStack stack) { inventory.setStack(slot, stack); }
    @Override public void clear() { inventory.clear(); }
    @Override public boolean canPlayerUse(PlayerEntity player) { return true; }
    @Override public void markDirty() {}

    @Override
    public boolean canBeHitByProjectile() { return true; }

    @Override
    protected void initDataTracker() {}

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.containsUuid("leader")) leaderUuid = nbt.getUuid("leader");
        wagonType = nbt.getInt("wagonType");
        speedMs = nbt.getDouble("speedMs");
        odometerKm = nbt.getDouble("odometerKm");
        inventory.readNbtList(nbt.getList("inventory", net.minecraft.nbt.NbtElement.COMPOUND_TYPE));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (leaderUuid != null) nbt.putUuid("leader", leaderUuid);
        nbt.putInt("wagonType", wagonType);
        nbt.putDouble("speedMs", speedMs);
        nbt.putDouble("odometerKm", odometerKm);
        nbt.put("inventory", inventory.toNbtList());
    }
}
