package com.owner.techdemo.ponder;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.Text;

/**
 * 思索（Ponder）成书生成器 —— 对标机械动力 Create 的 Ponder 引导系统。
 * 把每个方块的教程以"成书"形式生成，玩家右击即可翻页阅读（天然支持 GUI 翻页）。
 */
public final class PonderBook {

    /** 生成一本关于某主题的思索书 */
    public static ItemStack create(String title, String author, String[] pages) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        NbtCompound nbt = book.getOrCreateNbt();
        nbt.putString("title", title);
        nbt.putString("author", author);
        NbtList list = new NbtList();
        if (pages == null || pages.length == 0) pages = new String[]{"§7暂无内容"};
        for (String page : pages) {
            // 每页 JSON 文本组件，支持 § 颜色码
            String json = "{\"text\":" + quote(page) + "}";
            list.add(NbtString.of(json));
        }
        nbt.put("pages", list);
        return book;
    }

    private static String quote(String s) {
        if (s == null) s = "§7（此页暂无内容）"; // 防御：绝不因 null 页崩溃游戏
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                default -> sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    private PonderBook() {}
}
