package com.owner.techdemo.ponder;

import net.minecraft.item.ItemStack;

/** Ponder 索引书 - 手持"思索"物品打开，列出全部教程分类 */
public final class PonderIndex {

    public static ItemStack create() {
        String[] pages = {
                "§b§lStarCore Tech 思索手册\n\n§7对标机械动力 Create 的 Ponder 系统\n\n§0§n手持模组物品§0 或 §n准星指向模组方块§0，长按 §nU 键§0打开 3D 场景演示！\n\n§a真实方块搭建 · 分步演示 · 拖动旋转视角\n\n§eA/D 切换步骤 · Esc 关闭 · 共 478+ 条教程",
                "§b§l目录 / Index\n\n§6① 机械动力源§0\n水车 · 风车 · 蒸汽机 · 供电器\n\n§6② 机械传动§0\n齿轮 · 传动轴 · 钢缆 · 连接器\n\n§6③ 机械器具§0\n粉碎轮 · 挖掘器 · 高级熔炉",
                "§b§l目录（续）\n\n§6④ 流体系统§0\n油桶 · 管道 · 流体储罐\n\n§6⑤ 物品运输§0\n传送带 · 漏斗 · 吸附漏斗 · 车斗\n\n§6⑥ 红石逻辑§0\n高速红石粉 · 中继器 · 拉绳",
                "§b§l目录（完）\n\n§6⑦ 电力系统§0\n一级/二级电池 · 充电头\n\n§6⑧ 物品存储§0\n大箱子 · 超大型共享箱\n\n§b⑨ 太空纪元 ⑩ 核电 ⑪ 公司帝国\n⑫ 智慧农业 ⑬ 红石逻辑 ⑭ 综合道具\n\n§n提示§0: 手持模组物品或看向方块长按 §nU§0 查看 3D 教程。"
        };
        return PonderBook.create("思索手册 · Ponder Index", "StarCore Tech", pages);
    }

    private PonderIndex() {}
}
