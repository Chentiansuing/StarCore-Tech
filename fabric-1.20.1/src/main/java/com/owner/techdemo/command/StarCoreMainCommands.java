package com.owner.techdemo.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;

import static net.minecraft.server.command.CommandManager.literal;

/**
 * 1.3 Alpha 4.1 — StarCore Comprehensive 唯一命令总入口 {@code /starcoremain}。
 *
 * <p>所有模块（含后续新增功能）通过 {@link #add(LiteralArgumentBuilder)} 挂接自己的命令子树，
 * 不再各自注册独立根命令。同名根/子节点会递归合并，避免 Brigadier 重复子节点异常。
 * 统一入口由 {@link #install()} 在 TechDemo 初始化末尾注册，保证所有模块回调先执行完毕。
 */
public final class StarCoreMainCommands {

    private static final LinkedHashMap<String, LiteralCommandNode<ServerCommandSource>> NODES = new LinkedHashMap<>();
    private static int groupCount = 0;

    /** 模块挂接命令子树（同名字节点递归合并）。 */
    public static void add(LiteralArgumentBuilder<ServerCommandSource> builder) {
        LiteralCommandNode<ServerCommandSource> built = builder.build();
        LiteralCommandNode<ServerCommandSource> existing = NODES.get(built.getLiteral());
        if (existing == null) NODES.put(built.getLiteral(), built);
        else merge(existing, built);
    }

    private static void merge(CommandNode<ServerCommandSource> target, CommandNode<ServerCommandSource> src) {
        if (target == src) return;
        for (CommandNode<ServerCommandSource> child : src.getChildren()) {
            CommandNode<ServerCommandSource> existing = target.getChild(child.getName());
            if (existing == null) target.addChild(child);
            else if (existing != child) merge(existing, child);
        }
    }

    /** 在 TechDemo.onInitialize 末尾调用：构建 /starcoremain 根节点并挂接全部已收集命令。 */
    public static void install() {
        groupCount = NODES.size();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            LiteralCommandNode<ServerCommandSource> main = literal("starcoremain")
                    .requires(src -> true)
                    .executes(ctx -> {
                        ctx.getSource().sendMessage(Text.literal("§b=== StarCore Comprehensive 命令总入口 /starcoremain ==="));
                        ctx.getSource().sendMessage(Text.literal("§f版本 §a" + com.owner.techdemo.BuildInfo.display()));
                        ctx.getSource().sendMessage(Text.literal("§7已挂载 §f" + groupCount
                                + " 个命令组 §7| 输入 §f/starcoremain help §7查看完整目录"));
                        return 1;
                    })
                    .build();
            main.addChild(UnifiedCommands.helpNode().build());
            main.addChild(UnifiedCommands.listNode().build());
            main.addChild(UnifiedCommands.searchNode().build());
            main.addChild(UnifiedCommands.statsNode().build());
            main.addChild(UnifiedCommands.versionNode().build());
            main.addChild(UnifiedCommands.modulesNode().build());
            main.addChild(literal("about").executes(ctx -> {
                ctx.getSource().sendMessage(Text.literal("§b=== StarCore Comprehensive · WCCE — We Create and Cover Everything ==="));
                ctx.getSource().sendMessage(Text.literal("§f版本 §a" + com.owner.techdemo.BuildInfo.display()));
                ctx.getSource().sendMessage(Text.literal("§f纯科技 · 零魔法 / 零奇幻 / 零玄学 · 全部机制与数值基于真实工程原理与 SI 单位"));
                ctx.getSource().sendMessage(Text.literal("§f前置 §eSSAA 1.1-beta2（Jar-In-Jar 内嵌，缺失即崩溃）| 许可 Apache-2.0 / EULA 2"));
                ctx.getSource().sendMessage(Text.literal("§f快捷键 §7O 配置 · H 教程 · Y 元素周期表 · T 待办清单 · B 关于模组页"));
                ctx.getSource().sendMessage(Text.literal("§f联系作者 §7abcdefgabcdefg2026@yeah.net"));
                return 1;
            }).build());
            for (LiteralCommandNode<ServerCommandSource> node : NODES.values()) {
                if (main.getChild(node.getName()) == null) main.addChild(node);
                else merge(main.getChild(node.getName()), node);
            }
            CommandNode<ServerCommandSource> existing = dispatcher.getRoot().getChild("starcoremain");
            if (existing == null) dispatcher.getRoot().addChild(main);
            else merge(existing, main);
        });
    }

    private StarCoreMainCommands() {}
}
