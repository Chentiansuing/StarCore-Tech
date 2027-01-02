package com.owner.techdemo.p30struct.entity;

import com.owner.techdemo.mains58z.MainsDevice;
import com.owner.techdemo.mains58z.MainsGrid;
import com.owner.techdemo.p30struct.P30BlockEntities;
import com.owner.techdemo.p30struct.P30Blocks;
import com.owner.techdemo.p30struct.StructNetwork;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Locale;

/** 2.0 原型 3 — 结构构件实时受力状态、红石输出与施工荷载交互。 */
public final class P30WorkBlockEntity extends BlockEntity implements MainsDevice {

    public final int kind;
    public boolean enabled = true;
    public double extraLoadKn = 0.0;
    public double loadKn = 0.0;
    public double sigmaMpa = 0.0;
    public double deflectionMm = 0.0;
    public double safetyFactor = 99.0;
    public double bucklingKn = 0.0;
    public double footingKpa = 0.0;
    public double strainMicro = 0.0;
    public int stressLevel = 0;
    public String detail = "未分析";
    public int redstoneLevel = 0;

    public P30WorkBlockEntity(BlockPos pos, net.minecraft.block.BlockState state, int kind) {
        super(P30BlockEntities.WORK, pos, state);
        this.kind = kind;
    }

    @Override
    public double mainsDemand(World world, BlockPos pos) {
        return enabled && P30Blocks.isP30Mains(world.getBlockState(pos).getBlock())
                ? 60.0 / MainsGrid.NOMINAL_V : 0.0;
    }

    public void tick(World world, BlockPos pos) {
        if (world.isClient || !enabled) return;
        long t = world.getTime();
        if (t % 40 == (pos.getX() + pos.getZ() & 3) * 10 + kind % 4) {
            var res = StructNetwork.analyzeArea(world, pos, 8).get(pos);
            if (res != null) {
                loadKn = res.loadN() / 1000.0;
                sigmaMpa = res.sigmaPa() / 1e6;
                deflectionMm = res.deflectionM() * 1000.0;
                safetyFactor = res.safetyFactor();
                bucklingKn = res.bucklingN() / 1000.0;
                footingKpa = res.footingKpa();
                strainMicro = StructMechanicsMicro.from(sigmaMpa, P30Blocks.SPECS[kind].mat().E);
                stressLevel = res.stressLevel();
                detail = res.note();
                redstoneLevel = stressLevel * 5;
                syncState();
            }
        }
        if (t % 200 == 0 && world instanceof ServerWorld sw) {
            StructNetwork.collapseOverloaded(sw, pos, 8);
        }
    }

    private void syncState() {
        if (world == null || pos == null) return;
        var cur = world.getBlockState(pos);
        if (cur.getBlock() instanceof P30Blocks.WorkBlock && cur.get(P30Blocks.STRESS) != stressLevel) {
            world.setBlockState(pos, cur.with(P30Blocks.STRESS, stressLevel));
        }
        markDirty();
    }

    public void interact(PlayerEntity player, boolean sneaking) {
        if (sneaking) {
            extraLoadKn = Math.round((extraLoadKn + 1.0) * 10.0) / 10.0;
            if (extraLoadKn > 8.0) extraLoadKn = 0.0;
            player.sendMessage(Text.literal("§e[施工荷载] §f" + extraLoadKn
                    + " kN（潜行右键循环 +1.0 kN，可用于实测超载坍塌）"), false);
            markDirty();
            return;
        }
        P30Blocks.Spec s = P30Blocks.SPECS[kind];
        player.sendMessage(Text.literal("§b[" + s.label() + "] §f" + s.mat().label + " §7| "
                + s.section().label()), false);
        player.sendMessage(Text.literal(String.format(Locale.ROOT,
                "§f荷载 §a%.1f kN §7| σ §a%.2f MPa §7| δ §a%.2f mm §7| ε §a%.0f με §7| SF §a%.2f",
                loadKn, sigmaMpa, deflectionMm, strainMicro, safetyFactor)), false);
        player.sendMessage(Text.literal("§7" + detail
                + (bucklingKn > 0 ? String.format(Locale.ROOT, " | Pcr=%.0f kN", bucklingKn) : "")
                + (footingKpa > 0 ? String.format(Locale.ROOT, " | q=%.1f kPa", footingKpa) : "")), false);
    }

    public String statusLine() {
        return String.format(Locale.ROOT, "§b[%s] §fσ=%.2f MPa δ=%.2f mm SF=%.2f %s",
                P30Blocks.SPECS[kind].label(), sigmaMpa, deflectionMm, safetyFactor,
                stressLevel >= 2 ? "§c[超限]" : stressLevel == 1 ? "§e[警戒]" : "§a[安全]");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putBoolean("enabled", enabled);
        nbt.putDouble("extraLoadKn", extraLoadKn);
        nbt.putDouble("safetyFactor", safetyFactor);
        nbt.putInt("stressLevel", stressLevel);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        enabled = nbt.getBoolean("enabled");
        extraLoadKn = nbt.getDouble("extraLoadKn");
        safetyFactor = nbt.getDouble("safetyFactor");
        stressLevel = nbt.getInt("stressLevel");
    }

    /** 避免额外工具类：直接按 σ/E 算微应变。 */
    private static final class StructMechanicsMicro {
        static double from(double sigmaMpa, double EPa) {
            return sigmaMpa * 1e6 / Math.max(1.0, EPa) * 1e6;
        }
    }
}
