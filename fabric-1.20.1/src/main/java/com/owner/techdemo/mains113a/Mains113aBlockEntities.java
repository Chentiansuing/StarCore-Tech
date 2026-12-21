package com.owner.techdemo.mains113a;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.mains113a.entity.AlarmBlockEntity;
import com.owner.techdemo.mains113a.entity.ContactorBlockEntity;
import com.owner.techdemo.mains113a.entity.CrusherBlockEntity;
import com.owner.techdemo.mains113a.entity.ElectricFurnaceBlockEntity;
import com.owner.techdemo.mains113a.entity.FanBlockEntity;
import com.owner.techdemo.mains113a.entity.FridgeBlockEntity;
import com.owner.techdemo.mains113a.entity.FuseBoxBlockEntity;
import com.owner.techdemo.mains113a.entity.PumpBlockEntity;
import com.owner.techdemo.mains113a.entity.VariacBlockEntity;
import com.owner.techdemo.mains113a.entity.WelderBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** 1.3 build 113a — 市电二期方块实体类型（10 台设备；高压线 / 母线槽为无实体导体） */
public final class Mains113aBlockEntities {
    public static final BlockEntityType<ContactorBlockEntity> CONTACTOR = BlockEntityType.Builder
            .create(ContactorBlockEntity::new, Mains113aBlocks.CONTACTOR).build(null);
    public static final BlockEntityType<FuseBoxBlockEntity> FUSE_BOX = BlockEntityType.Builder
            .create(FuseBoxBlockEntity::new, Mains113aBlocks.FUSE_BOX).build(null);
    public static final BlockEntityType<VariacBlockEntity> VARIAC = BlockEntityType.Builder
            .create(VariacBlockEntity::new, Mains113aBlocks.VARIAC).build(null);
    public static final BlockEntityType<ElectricFurnaceBlockEntity> ELECTRIC_FURNACE = BlockEntityType.Builder
            .create(ElectricFurnaceBlockEntity::new, Mains113aBlocks.ELECTRIC_FURNACE).build(null);
    public static final BlockEntityType<FanBlockEntity> FAN = BlockEntityType.Builder
            .create(FanBlockEntity::new, Mains113aBlocks.FAN).build(null);
    public static final BlockEntityType<FridgeBlockEntity> FRIDGE = BlockEntityType.Builder
            .create(FridgeBlockEntity::new, Mains113aBlocks.FRIDGE).build(null);
    public static final BlockEntityType<PumpBlockEntity> PUMP = BlockEntityType.Builder
            .create(PumpBlockEntity::new, Mains113aBlocks.PUMP).build(null);
    public static final BlockEntityType<WelderBlockEntity> WELDER = BlockEntityType.Builder
            .create(WelderBlockEntity::new, Mains113aBlocks.WELDER).build(null);
    public static final BlockEntityType<CrusherBlockEntity> CRUSHER = BlockEntityType.Builder
            .create(CrusherBlockEntity::new, Mains113aBlocks.CRUSHER).build(null);
    public static final BlockEntityType<AlarmBlockEntity> ALARM = BlockEntityType.Builder
            .create(AlarmBlockEntity::new, Mains113aBlocks.ALARM).build(null);

    public static void register() {
        reg("m113a_contactor", CONTACTOR);
        reg("m113a_fuse_box", FUSE_BOX);
        reg("m113a_variac", VARIAC);
        reg("m113a_electric_furnace", ELECTRIC_FURNACE);
        reg("m113a_fan", FAN);
        reg("m113a_fridge", FRIDGE);
        reg("m113a_pump", PUMP);
        reg("m113a_welder", WELDER);
        reg("m113a_crusher", CRUSHER);
        reg("m113a_alarm", ALARM);
    }

    private static void reg(String id, BlockEntityType<?> type) {
        Registry.register(Registries.BLOCK_ENTITY_TYPE, TechDemo.id(id), type);
    }

    private Mains113aBlockEntities() {}
}
