package com.owner.techdemo;

import com.owner.techdemo.block.ModBlocks;
import com.owner.techdemo.block.TechCoreBlock;
import com.owner.techdemo.block.entity.ModBlockEntities;
import com.owner.techdemo.item.EnergyChipItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * StarCore Comprehensive - 科技 / 自动化模组入口 (Fabric 1.20.1)
 */
public class TechDemo implements ModInitializer {

    public static final String MOD_ID = "starcoretech";

    public static final Block TECH_CORE = new TechCoreBlock();
    public static final Item ENERGY_CHIP = new EnergyChipItem();

    @Override
    public void onInitialize() {
        com.owner.techdemo.client.RegistrationProgress.mark("核心方块与物品");
        // Demo 1: 核心方块 / 物品
        Registry.register(Registries.BLOCK, id("tech_core"), TECH_CORE);
        Registry.register(Registries.ITEM, id("tech_core"), new BlockItem(TECH_CORE, new Item.Settings()));
        Registry.register(Registries.ITEM, id("energy_chip"), ENERGY_CHIP);

        // Demo 3: 10 个新方块及其方块物品
        ModBlocks.register();

        // Demo 2 + 3: 方块实体类型
        ModBlockEntities.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Pre-Alpha 基础机械");
        // Pre-Alpha 1: 方块 / 物品 / 方块实体 / 事件
        com.owner.techdemo.pa1.PA1Blocks.register();
        com.owner.techdemo.pa1.PA1BlockEntities.register();
        com.owner.techdemo.pa1.PA1Items.register();
        com.owner.techdemo.pa1.PA1Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Alpha 1 电力与传动");
        // Alpha 1: 电力/传动/工具/载具/GUI/配置/命令/多语言
        com.owner.techdemo.alpha1.Alpha1Blocks.register();
        com.owner.techdemo.alpha1.Alpha1BlockEntities.register();
        com.owner.techdemo.alpha1.Alpha1Items.register();
        com.owner.techdemo.alpha1.Alpha1Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Alpha 2 网络与传送带");
        // Alpha 2: 网络系统 / 电脑 / 可建造机械 / 传送带
        com.owner.techdemo.alpha2.Alpha2Blocks.register();
        com.owner.techdemo.alpha2.Alpha2BlockEntities.register();
        com.owner.techdemo.alpha2.Alpha2Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Alpha 3 组合机械");
        // Alpha 3: 组合机械 / 自动轨道 / 大量功能方块
        com.owner.techdemo.alpha3.Alpha3Blocks.register();
        com.owner.techdemo.alpha3.Alpha3BlockEntities.register();
        com.owner.techdemo.alpha3.Alpha3Events.register();

        // Alpha 4: 配方系统 / 多方块 GUI / 机械臂 / 载具
        com.owner.techdemo.alpha4.Alpha4Blocks.register();
        com.owner.techdemo.alpha4.Alpha4BlockEntities.register();
        com.owner.techdemo.alpha4.Alpha4Events.register();

        // Beta 1 (Future-Platform): 成就/传送门/升级站/量子存储/自动采矿
        com.owner.techdemo.beta1.Beta1Blocks.register();
        com.owner.techdemo.beta1.Beta1BlockEntities.register();
        com.owner.techdemo.beta1.Beta1Items.register();
        com.owner.techdemo.beta1.Beta1Events.register();

        // Beta 2 (Future-Platform): 生态总线 / 维度 / 升级实装
        com.owner.techdemo.beta2.Beta2Blocks.register();
        com.owner.techdemo.beta2.Beta2BlockEntities.register();
        com.owner.techdemo.beta2.Beta2Events.register();

        // Beta 3 (Future-Platform): 核电站 / 公司系列 80 种 / MixinExtras
        com.owner.techdemo.beta3.Beta3Blocks.register();
        com.owner.techdemo.beta3.Beta3BlockEntities.register();
        com.owner.techdemo.beta3.Beta3Items.register();
        com.owner.techdemo.beta3.Beta3Events.register();

        // 1.1 Alpha 1 (Future-Platform): 智慧农业 + 机器人
        com.owner.techdemo.alpha1x.Alpha1xBlocks.register();
        com.owner.techdemo.alpha1x.Alpha1xBlockEntities.register();
        com.owner.techdemo.alpha1x.Alpha1xEvents.register();

        // 1.1 Alpha 1 build 110a: 核电/传动/红石/铝/物流/虚构道具
        com.owner.techdemo.alpha1xb.Alpha1xbBlocks.register();
        com.owner.techdemo.alpha1xb.Alpha1xbBlockEntities.register();
        com.owner.techdemo.alpha1xb.Alpha1xbItems.register();
        com.owner.techdemo.alpha1xb.Alpha1xbEvents.register();

        // 1.1 build 157a: 太空纪元
        com.owner.techdemo.alpha1c.Alpha1cBlocks.register();
        com.owner.techdemo.alpha1c.Alpha1cBlockEntities.register();
        com.owner.techdemo.alpha1c.Alpha1cItems.register();
        com.owner.techdemo.alpha1c.Alpha1cEvents.register();

        // 1.1 build 193a: 红石特大更新
        com.owner.techdemo.alpha1d.Alpha1dBlocks.register();
        com.owner.techdemo.alpha1d.Alpha1dBlockEntities.register();
        com.owner.techdemo.alpha1d.Alpha1dEvents.register();

        // 1.1 build 203a: 精密控制与物流时序
        com.owner.techdemo.alpha1e.Alpha1eBlocks.register();
        com.owner.techdemo.alpha1e.Alpha1eBlockEntities.register();
        com.owner.techdemo.alpha1e.Alpha1eEvents.register();

        // 1.1 build 302a: 矿石深加工与化工流水线
        com.owner.techdemo.alpha1f.Alpha1fBlocks.register();
        com.owner.techdemo.alpha1f.Alpha1fBlockEntities.register();
        com.owner.techdemo.alpha1f.Alpha1fItems.register();
        com.owner.techdemo.alpha1f.Alpha1fEvents.register();

        // 1.1 build 379a: 智能存储网络
        com.owner.techdemo.alpha1g.Alpha1gBlocks.register();
        com.owner.techdemo.alpha1g.Alpha1gBlockEntities.register();
        com.owner.techdemo.alpha1g.Alpha1gItems.register();
        com.owner.techdemo.alpha1g.Alpha1gEvents.register();

        // 1.1 build 473b: 自动物流与铁路
        com.owner.techdemo.alpha1h.Alpha1hBlocks.register();
        com.owner.techdemo.alpha1h.Alpha1hBlockEntities.register();
        com.owner.techdemo.alpha1h.Alpha1hEvents.register();

        // Alpha2 build15a: 先进发电与智能电网
        com.owner.techdemo.alpha2a.Alpha2aBlocks.register();
        com.owner.techdemo.alpha2a.Alpha2aBlockEntities.register();
        com.owner.techdemo.alpha2a.Alpha2aEvents.register();

        // Alpha2 build51a: 计算机与数据处理
        com.owner.techdemo.alpha2b.Alpha2bBlocks.register();
        com.owner.techdemo.alpha2b.Alpha2bBlockEntities.register();
        com.owner.techdemo.alpha2b.Alpha2bEvents.register();

        // Alpha2 build103a: 量子存储与物质压缩
        com.owner.techdemo.alpha2c.Alpha2cBlocks.register();
        com.owner.techdemo.alpha2c.Alpha2cBlockEntities.register();
        com.owner.techdemo.alpha2c.Alpha2cEvents.register();

        // Alpha2 build172a: 聚变能源与粒子物理
        com.owner.techdemo.alpha2d.Alpha2dBlocks.register();
        com.owner.techdemo.alpha2d.Alpha2dBlockEntities.register();
        com.owner.techdemo.alpha2d.Alpha2dEvents.register();

        // Alpha2 build172a: 独立创造标签页（不再挤在红石组）
        com.owner.techdemo.item.StarCoreItemGroup.register();

        // Dev 1.0 build221a: 开发者工作集 + 马达/大型齿轮
        com.owner.techdemo.dev1.Dev1Blocks.register();
        com.owner.techdemo.dev1.Dev1BlockEntities.register();
        com.owner.techdemo.dev1.Dev1Events.register();

        // 1.2 Demo 1: 智能制造 4.0
        com.owner.techdemo.demo1.Demo1Blocks.register();
        com.owner.techdemo.demo1.Demo1BlockEntities.register();
        com.owner.techdemo.demo1.Demo1Events.register();

        // 1.2 Alpha 1 build13a: 纳米科技与分子制造
        com.owner.techdemo.nano1.Nano1Blocks.register();
        com.owner.techdemo.nano1.Nano1BlockEntities.register();
        com.owner.techdemo.nano1.Nano1Events.register();

        // 1.2 Beta 1: 前沿工业系统（多方块冶炼厂 + 科技树 + 深层采矿）
        com.owner.techdemo.frontier.FrontierIds.register();
        com.owner.techdemo.frontier.FrontierBlocks.register();
        com.owner.techdemo.frontier.FrontierBlockEntities.register();
        com.owner.techdemo.frontier.FrontierEvents.register();

        // 1.2 Beta 1 build20a: 动态机械与机器联动
        com.owner.techdemo.frontier2.Frontier2Blocks.register();
        com.owner.techdemo.frontier2.Frontier2BlockEntities.register();
        com.owner.techdemo.frontier2.Frontier2Events.register();

        // 1.2 Beta 1 build64a: 蒸汽动力闭环（接 20a 能量网络）
        com.owner.techdemo.steampower.SteamPowerBlocks.register();
        com.owner.techdemo.steampower.SteamPowerBlockEntities.register();
        com.owner.techdemo.steampower.SteamPowerEvents.register();

        // 1.2 Beta 1 build109a: 高速马达与传动系统（IRotarySource 接传动轴链）
        com.owner.techdemo.highspeed.HighSpeedBlocks.register();
        com.owner.techdemo.highspeed.HighSpeedBlockEntities.register();
        com.owner.techdemo.highspeed.HighSpeedEvents.register();

        // 1.2 Beta 1.1 build30a: 中央监控台（汇总能量网/蒸汽网/传动链）
        com.owner.techdemo.control.ControlIds.register();
        com.owner.techdemo.control.ControlBlocks.register();
        com.owner.techdemo.control.ControlBlockEntities.register();
        com.owner.techdemo.control.ControlEvents.register();

        // 1.2 Beta 1.1 build83a: 智能物流仓储（统一账本 + 自动存取 + 请求终端）
        com.owner.techdemo.loginet.LogiNetIds.register();
        com.owner.techdemo.loginet.LogiNetBlocks.register();
        com.owner.techdemo.loginet.LogiNetBlockEntities.register();
        com.owner.techdemo.loginet.LogiNetEvents.register();

        // 1.2 Beta 1.1 build254a: 无线能量传输网络（频率配对+距离衰减+视线遮挡）
        com.owner.techdemo.wep.WepBlocks.register();
        com.owner.techdemo.wep.WepBlockEntities.register();
        com.owner.techdemo.wep.WepEvents.register();

        // 1.3 Prototype 1: 绿石系统（真正的红石升级）
        com.owner.techdemo.greenstone.GreenstoneBlocks.register();
        com.owner.techdemo.greenstone.GreenstoneBlockEntities.register();
        com.owner.techdemo.greenstone.GreenstoneEvents.register();

        // 1.3 Prototype 1: 新型科技机械（热度火把/海拔计/温度计/无人机/机器人/传动盒/屏幕/传送带/吸附臂）
        com.owner.techdemo.p13.P13Blocks.register();
        com.owner.techdemo.p13.P13BlockEntities.register();
        com.owner.techdemo.p13.P13Events.register();

        // 1.3 Prototype 2: 量子计算（真实量子门模拟）
        com.owner.techdemo.quantum13.Quantum13Blocks.register();
        com.owner.techdemo.quantum13.Quantum13BlockEntities.register();
        com.owner.techdemo.quantum13.Quantum13Events.register();

        // 1.3 Pre-Alpha 1 build 11a: 传动杆/记录器/摄像机/机箱/游戏机/组装机床/组装机器/晶体管
        com.owner.techdemo.prealpha1.PreAlpha1Blocks.register();
        com.owner.techdemo.prealpha1.PreAlpha1BlockEntities.register();
        com.owner.techdemo.prealpha1.PreAlpha1Events.register();

        // 1.3 build43a: PLC 可编程逻辑控制器（真指令虚拟机）
        com.owner.techdemo.plc.PlcBlocks.register();
        com.owner.techdemo.plc.PlcBlockEntities.register();
        com.owner.techdemo.plc.PlcEvents.register();

        // 1.3 build101b: 全面电脑系统（高级机箱 + 多方块计算机 + OS + 集群）
        com.owner.techdemo.computer.ComputerBlocks.register();
        com.owner.techdemo.computer.ComputerBlockEntities.register();
        com.owner.techdemo.computer.ComputerIds.register();
        com.owner.techdemo.computer.ComputerEvents.register();

        // 1.3 Alpha Milestone 1 (Interim Alpha 2) build58z: 市电系统（插座/插头/电线/电表/断路器/配电箱/变压器/稳压器/逆变器/蓄电池/电灯/电暖器/交流发电机）
        com.owner.techdemo.mains58z.MainsBlocks.register();
        com.owner.techdemo.mains58z.MainsBlockEntities.register();
        com.owner.techdemo.mains58z.MainsItems.register();
        com.owner.techdemo.mains58z.MainsEvents.register();
        com.owner.techdemo.mains113a.Mains113aBlocks.register();
        com.owner.techdemo.mains113a.Mains113aBlockEntities.register();
        com.owner.techdemo.mains113a.Mains113aItems.register();
        com.owner.techdemo.mains113a.Mains113aEvents.register();
        com.owner.techdemo.econ177a.EconBlocks.register();
        com.owner.techdemo.econ177a.EconBlockEntities.register();
        com.owner.techdemo.econ177a.EconEvents.register();
        com.owner.techdemo.fluid220b.Fluid220bBlocks.register();
        com.owner.techdemo.fluid220b.Fluid220bBlockEntities.register();
        com.owner.techdemo.fluid220b.Fluid220bItems.register();
        com.owner.techdemo.fluid220b.Fluid220bEvents.register();

        // 1.3 Alpha Milestone 2 (Interim Alpha 3) build301a: 热工冶金与化工（导热管/蓄热器/电弧炉/感应炉/热交换器/热电发电机/淬火炉/精炼炉/反应釜/蒸馏塔）
        com.owner.techdemo.thermal301a.Thermal301aBlocks.register();
        com.owner.techdemo.thermal301a.Thermal301aBlockEntities.register();
        com.owner.techdemo.thermal301a.Thermal301aItems.register();
        com.owner.techdemo.thermal301a.Thermal301aEvents.register();

        // 1.3 Alpha 2: 四网联调与工厂总控（总线/调度器/遥测台/优先继电器/出货仓/订单终端/结算台/安全联锁器）
        com.owner.techdemo.alpha2factory.Alpha2FactoryBlocks.register();
        com.owner.techdemo.alpha2factory.Alpha2FactoryBlockEntities.register();
        com.owner.techdemo.alpha2factory.Alpha2FactoryItems.register();
        com.owner.techdemo.alpha2factory.Alpha2FactoryEvents.register();

        // 1.3 Alpha 3: 统一 SI 计量单位 / 独有科技树 / 可驾驶飞机汽车 / 装配流水线 / 实用机器
        com.owner.techdemo.a3industry.A3Blocks.register();
        com.owner.techdemo.a3industry.A3BlockEntities.register();
        com.owner.techdemo.a3industry.A3Items.register();
        com.owner.techdemo.a3industry.A3Entities.register();
        com.owner.techdemo.a3industry.A3Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Alpha 4 航天与轨道工业");
        // 1.3 Alpha 4: 航天与轨道工业（发射台 / 推进剂 / 低温制冷 / 测控天线 / 火箭与卫星）
        com.owner.techdemo.a4space.A4Blocks.register();
        com.owner.techdemo.a4space.A4BlockEntities.register();
        com.owner.techdemo.a4space.A4Items.register();
        com.owner.techdemo.a4space.A4Entities.register();
        com.owner.techdemo.a4space.A4Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Alpha 5 深空与聚变工业");
        // 1.3 Alpha 5: 深空与聚变工业（托卡马克 / 同位素 / 生命维持 / 深空通信 / 太空电梯 / 离子探测器）
        com.owner.techdemo.a5deepspace.A5Blocks.register();
        com.owner.techdemo.a5deepspace.A5BlockEntities.register();
        com.owner.techdemo.a5deepspace.A5Items.register();
        com.owner.techdemo.a5deepspace.A5Entities.register();
        com.owner.techdemo.a5deepspace.A5Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Alpha 6 半导体与超算工业");
        // 1.3 Alpha 6: 半导体与超算工业（EUV 光刻 / 洁净室 / 晶圆工序链 / 先进封装 / 液冷超算）
        com.owner.techdemo.a6semiconductor.A6Blocks.register();
        com.owner.techdemo.a6semiconductor.A6BlockEntities.register();
        com.owner.techdemo.a6semiconductor.A6Items.register();
        com.owner.techdemo.a6semiconductor.A6Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Beta 1 全域工业闭环");
        // 1.3 Beta 1: 全域工业闭环（MES / OHT / AGV / 机械臂 / CNC / 视觉质检 / AS/RS / 集群调度 / CDU / 余热回收）
        com.owner.techdemo.b1integration.B1Blocks.register();
        com.owner.techdemo.b1integration.B1BlockEntities.register();
        com.owner.techdemo.b1integration.B1Items.register();
        com.owner.techdemo.b1integration.B1Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Beta 2 预测性维护");
        // 1.3 Beta 2: 预测性维护与数字孪生（威布尔可靠性 / 振动频谱 / 卡尔曼滤波 / PID / EOQ / SPC）
        com.owner.techdemo.b2twin.B2Blocks.register();
        com.owner.techdemo.b2twin.B2BlockEntities.register();
        com.owner.techdemo.b2twin.B2Items.register();
        com.owner.techdemo.b2twin.B2Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Beta 4 机械传动与热工动力");
        // 1.3 Beta 4: 机械传动与热工动力
        com.owner.techdemo.b4transmission.B4Blocks.register();
        com.owner.techdemo.b4transmission.B4BlockEntities.register();
        com.owner.techdemo.b4transmission.B4Items.register();
        com.owner.techdemo.b4transmission.B4Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Prerelease 2 矿山采选与重工业");
        // 1.3 Prerelease 2: 矿山采选 / 冶金轧制 / 厂房物流（纯科技重工业闭环）
        com.owner.techdemo.pr2industry.Pr2Blocks.register();
        com.owner.techdemo.pr2industry.Pr2BlockEntities.register();
        com.owner.techdemo.pr2industry.Pr2Items.register();
        com.owner.techdemo.pr2industry.Pr2Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Prerelease 3 实用机械与车间套件");
        // 1.3 Prerelease 3: Create 风格实用机械套件（52 方块）
        com.owner.techdemo.pr3kinetics.Pr3Blocks.register();
        com.owner.techdemo.pr3kinetics.Pr3BlockEntities.register();
        com.owner.techdemo.pr3kinetics.Pr3Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Prerelease 4 影像数据与绿石增强");
        // 1.3 Prerelease 4: 影像 / 光盘 / 公式计算 / 运行状态 / 矿石 / 绿石增强
        com.owner.techdemo.pr4media.Pr4Blocks.register();
        com.owner.techdemo.pr4media.Pr4BlockEntities.register();
        com.owner.techdemo.pr4media.Pr4Items.register();
        com.owner.techdemo.pr4media.Pr4Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Prerelease 5 化工/仓储/输配电");
        // 1.3 Prerelease 5: 化工单元 / 仓储物流 / 输配电与动力
        com.owner.techdemo.pr5utility.Pr5Blocks.register();
        com.owner.techdemo.pr5utility.Pr5BlockEntities.register();
        com.owner.techdemo.pr5utility.Pr5Items.register();
        com.owner.techdemo.pr5utility.Pr5Events.register();

        com.owner.techdemo.client.RegistrationProgress.mark("Prerelease 6 完整化学与 SSAA 集成");

        // 1.3 Prerelease 6: 完整化学 / 元素周期表 / 矿石筛网 / 打印机 / SSAA 深度集成 / 待办
        com.owner.techdemo.pr6chem.Pr6Blocks.register();
        com.owner.techdemo.pr6chem.Pr6BlockEntities.register();
        com.owner.techdemo.pr6chem.Pr6Items.register();
        com.owner.techdemo.pr6chem.Pr6Events.register();

        // 1.3 正式版: 拉闸器 / 开关保护 / 大量交互
        com.owner.techdemo.relswitch.RelBlocks.register();
        com.owner.techdemo.relswitch.RelBlockEntities.register();
        com.owner.techdemo.relswitch.RelItems.register();
        com.owner.techdemo.relswitch.RelEvents.register();

        // 2.0 原型 1: 重载运输与动力机械
        com.owner.techdemo.p20proto.P20Blocks.register();
        com.owner.techdemo.p20proto.P20BlockEntities.register();
        com.owner.techdemo.p20proto.P20Items.register();
        com.owner.techdemo.p20proto.P20Events.register();

        // 2.0 原型 2: 实体化重载铁路 / 轨道图寻路 / 多方块结构引擎
        com.owner.techdemo.p20b.P20bBlocks.register();
        com.owner.techdemo.p20b.P20bBlockEntities.register();
        com.owner.techdemo.p20b.P20bItems.register();
        com.owner.techdemo.p20b.P20bEntities.register();
        com.owner.techdemo.p20b.P20bEvents.register();

        // 2.0 原型 3: 真实物理结构 / 结构力学有限元 / labPBR 光追材质
        com.owner.techdemo.p30struct.P30Blocks.register();
        com.owner.techdemo.p30struct.P30BlockEntities.register();
        com.owner.techdemo.p30struct.P30Items.register();
        com.owner.techdemo.p30struct.P30Events.register();

        // 2.0 原型 4: StarCore Comprehensive 场物理（重力/磁力/抗震/紧固/线缆）
        com.owner.techdemo.tf4field.Tf4Blocks.register();
        com.owner.techdemo.tf4field.Tf4BlockEntities.register();
        com.owner.techdemo.tf4field.Tf4Items.register();
        com.owner.techdemo.tf4field.Tf4Events.register();

        // 1.3 Prerelease 1: 游戏内教程（替代已移除的 Ponder）
        com.owner.techdemo.tutorial.SctTutorial.register();

        com.owner.techdemo.client.RegistrationProgress.mark("创造模式分类与本地化");
        // 创造模式标签页
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(TECH_CORE);
            entries.add(ENERGY_CHIP);
            entries.add(ModBlocks.ADVANCED_HOPPER);
            entries.add(ModBlocks.FAN);
            entries.add(ModBlocks.CONVEYOR);
            entries.add(ModBlocks.CARDBOARD);
            entries.add(ModBlocks.PC_CASE);
            entries.add(ModBlocks.WHEEL);
            entries.add(ModBlocks.SUPER_MOTOR);
            entries.add(ModBlocks.SHARED_CHEST);
            entries.add(ModBlocks.TELEPORTER);
            entries.add(ModBlocks.AXLE);
            // Demo 4: 存储与功能机器
            entries.add(ModBlocks.LARGE_CHEST);
            entries.add(ModBlocks.BATTERY_BASIC);
            entries.add(ModBlocks.BATTERY_ADVANCED);
            entries.add(ModBlocks.BATTERY_ULTIMATE);
            entries.add(ModBlocks.FLUID_TANK);
            entries.add(ModBlocks.AUTO_FURNACE);
            // Pre-Beta 1: 自动把所有本模组物品加入创造标签（142 个，永不再漏）
            net.minecraft.registry.Registries.ITEM.forEach(item -> {
                if (net.minecraft.registry.Registries.ITEM.getId(item).getNamespace().equals(MOD_ID)) {
                    entries.add(item);
                }
            });
        });

        com.owner.techdemo.client.RegistrationProgress.mark("命令总入口 /starcoremain");
        // 1.3 Alpha 4.1: 唯一命令总入口 /starcoremain（必须在所有模块命令注册之后安装）
        com.owner.techdemo.command.StarCoreMainCommands.install();

        System.out.println("[StarCore Comprehensive] Core online. (Fabric " + BuildInfo.MC_VERSION + ", " + BuildInfo.display() + " / " + BuildInfo.BRANCH + ")");
    }

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }
}
