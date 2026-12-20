package com.owner.techdemo.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import java.util.*;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * 1.2 Beta 1.1 build191a — 统一命令系统（Command update）。
 *
 * 提供 6 个可直接挂到现有 /starcore 节点的子命令 builder（help/list/search/stats/version/modules），
 * 由 Alpha1Events 在构建 /starcore 时 .then() 挂载——避免重复注册同名根节点导致启动崩溃。
 * 另注册独立短别名 /sc。
 */
public final class UnifiedCommands {

    public static void bootstrap() { CommandRegistry.bootstrap(); }

    /** /starcore help [类别] */
    public static LiteralArgumentBuilder<ServerCommandSource> helpNode() {
        return literal("help")
                .executes(c -> {
                    ServerCommandSource src = c.getSource();
                    src.sendMessage(Text.literal("§b=== StarCore Tech 命令帮助 ==="));
                    src.sendMessage(Text.literal("§7共 " + CommandRegistry.count() + " 条命令 / "
                            + CommandRegistry.categoryCount() + " 个类别"));
                    for (Map.Entry<String, List<CommandRegistry.Entry>> g : CommandRegistry.byCategory().entrySet()) {
                        StringBuilder sb = new StringBuilder("§e[" + g.getKey() + "] §f");
                        for (CommandRegistry.Entry e : g.getValue()) sb.append("/").append(e.name).append(" ");
                        src.sendMessage(Text.literal(sb.toString()));
                    }
                    src.sendMessage(Text.literal("§7用 /starcore help <类别> 查看详细用法"));
                    return 1;
                })
                .then(argument("category", StringArgumentType.word()).executes(c -> {
                    ServerCommandSource src = c.getSource();
                    String cat = StringArgumentType.getString(c, "category");
                    List<CommandRegistry.Entry> list = new ArrayList<>();
                    for (CommandRegistry.Entry e : CommandRegistry.all())
                        if (e.category.equalsIgnoreCase(cat)) list.add(e);
                    if (list.isEmpty()) { src.sendMessage(Text.literal("§c无此类别: " + cat)); return 1; }
                    src.sendMessage(Text.literal("§b=== 类别 [" + cat + "] · " + list.size() + " 条 ==="));
                    for (CommandRegistry.Entry e : list) {
                        src.sendMessage(Text.literal("§6/" + e.name + " §f- " + e.desc
                                + (e.alias.isEmpty() ? "" : " §7(别名 " + e.alias + ")")));
                        src.sendMessage(Text.literal("  §7用法: " + e.usage));
                    }
                    return 1;
                }));
    }

    /** /starcore list */
    public static LiteralArgumentBuilder<ServerCommandSource> listNode() {
        return literal("list").executes(c -> {
            ServerCommandSource src = c.getSource();
            src.sendMessage(Text.literal("§b=== 全部命令 (" + CommandRegistry.count() + ") ==="));
            for (CommandRegistry.Entry e : CommandRegistry.all())
                src.sendMessage(Text.literal("§e[" + e.category + "] §6/" + e.name + " §f- " + e.desc));
            return 1;
        });
    }

    /** /starcore search <词> */
    public static LiteralArgumentBuilder<ServerCommandSource> searchNode() {
        return literal("search").then(argument("keyword", StringArgumentType.string()).executes(c -> {
            ServerCommandSource src = c.getSource();
            String kw = StringArgumentType.getString(c, "keyword");
            List<CommandRegistry.Entry> found = CommandRegistry.search(kw);
            if (found.isEmpty()) { src.sendMessage(Text.literal("§c未找到匹配: " + kw)); return 1; }
            src.sendMessage(Text.literal("§b=== 搜索 '" + kw + "' · " + found.size() + " 条 ==="));
            for (CommandRegistry.Entry e : found)
                src.sendMessage(Text.literal("§6/" + e.name + " §f[" + e.category + "] " + e.desc
                        + " §7" + e.usage));
            return 1;
        }));
    }

    /** /starcore stats */
    public static LiteralArgumentBuilder<ServerCommandSource> statsNode() {
        return literal("stats").executes(c -> {
            ServerCommandSource src = c.getSource();
            src.sendMessage(Text.literal("§b=== 命令系统统计 ==="));
            src.sendMessage(Text.literal("§f命令总数: §a" + CommandRegistry.count()
                    + " | 类别数: §a" + CommandRegistry.categoryCount()));
            int withAlias = 0;
            for (CommandRegistry.Entry e : CommandRegistry.all()) if (!e.alias.isEmpty()) withAlias++;
            src.sendMessage(Text.literal("§f带别名: §a" + withAlias + " §7— 全部由 CommandRegistry 数据驱动"));
            return 1;
        });
    }

    /** /starcore version */
    public static LiteralArgumentBuilder<ServerCommandSource> versionNode() {
        return literal("version").executes(c -> {
            c.getSource().sendMessage(Text.literal("§b[StarCore Tech] §f" + com.owner.techdemo.BuildInfo.VERSION
                    + " §7| " + com.owner.techdemo.BuildInfo.PHASE + " | Minecraft " + com.owner.techdemo.BuildInfo.MC_VERSION + " Fabric"));
            return 1;
        });
    }

    /** /starcore modules */
    public static LiteralArgumentBuilder<ServerCommandSource> modulesNode() {
        return literal("modules").executes(c -> {
            ServerCommandSource src = c.getSource();
            src.sendMessage(Text.literal("§b=== 系统模块状态 ==="));
            for (Map.Entry<String, List<CommandRegistry.Entry>> g : CommandRegistry.byCategory().entrySet())
                src.sendMessage(Text.literal("§e" + g.getKey() + " §f- " + g.getValue().size() + " 条命令 §a[已加载]"));
            return 1;
        });
    }

    /** 注册短别名 /sc（独立根节点，不与 /starcore 冲突） */
    public static void registerAlias() {
        CommandRegistrationCallback.EVENT.register((dispatcher, ra, env) -> {
            dispatcher.register(literal("sc")
                    .then(literal("help").executes(c -> {
                        c.getSource().sendMessage(Text.literal("§b[StarCore] §f/sc help · /sc list · /sc version"
                                + " §7— 完整帮助用 /starcore help"));
                        return 1;
                    }))
                    .then(literal("list").executes(c -> {
                        c.getSource().sendMessage(Text.literal("§b命令总数: " + CommandRegistry.count()
                                + " §7— /starcore list 查看全部"));
                        return 1;
                    }))
                    .then(literal("version").executes(c -> {
                        c.getSource().sendMessage(Text.literal("§b" + com.owner.techdemo.BuildInfo.VERSION));
                        return 1;
                    }))
                    .executes(c -> {
                        c.getSource().sendMessage(Text.literal("§b[StarCore Tech] §f输入 /sc help 或 /starcore help"));
                        return 1;
                    })
            );
        });
    }

    private UnifiedCommands() {}
}
