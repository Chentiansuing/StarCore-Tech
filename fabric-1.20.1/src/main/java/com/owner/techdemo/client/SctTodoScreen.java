package com.owner.techdemo.client;

import com.owner.techdemo.pr6chem.Pr6Ssaa;
import com.owner.techdemo.pr6chem.Pr6Todo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

/**
 * 1.3 Prerelease 6 — 游戏内待办清单界面（按 T 打开）。
 * 支持新增、勾选、删除与通过 SSAA 发送待办提醒邮件，数据保存到 config/starcoretech_todo.txt。
 */
public class SctTodoScreen extends Screen {

    private static final int PANEL_W = 480, PANEL_H = 290;
    private TextFieldWidget input;
    private int selected = -1;
    private int scroll = 0;
    private String hint = "";

    public SctTodoScreen() {
        super(Text.literal("StarCore Comprehensive · 待办清单"));
    }

    @Override
    protected void init() {
        int px = (width - PANEL_W) / 2, py = (height - PANEL_H) / 2;
        input = new TextFieldWidget(textRenderer, px + 20, py + 34, PANEL_W - 40, 20, Text.literal(""));
        input.setMaxLength(80);
        addDrawableChild(input);
        setInitialFocus(input);

        addDrawableChild(ButtonWidget.builder(Text.literal("§a添加待办"), b -> {
            String s = input.getText().trim();
            if (!s.isEmpty()) {
                Pr6Todo.add(s, 0);
                input.setText("");
                hint = "§a已添加待办";
            }
        }).dimensions(px + 20, py + 60, 92, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§e勾选/取消"), b -> {
            List<Pr6Todo.Task> tasks = Pr6Todo.load();
            if (selected >= 0 && selected < tasks.size()) {
                Pr6Todo.Task t = tasks.get(selected);
                Pr6Todo.done(t.id, !t.done);
                hint = "§a已更新 #" + t.id;
            } else hint = "§7请先点击一条待办";
        }).dimensions(px + 120, py + 60, 92, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§c删除"), b -> {
            List<Pr6Todo.Task> tasks = Pr6Todo.load();
            if (selected >= 0 && selected < tasks.size()) {
                Pr6Todo.remove(tasks.get(selected).id);
                selected = -1;
                hint = "§a已删除";
            } else hint = "§7请先点击一条待办";
        }).dimensions(px + 220, py + 60, 72, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§b邮件提醒"), b -> {
            var due = Pr6Todo.dueTasks(System.currentTimeMillis() / 1000L, 86400L);
            if (due.isEmpty()) {
                due = Pr6Todo.load().stream().filter(t -> !t.done).toList();
            }
            if (due.isEmpty()) hint = "§7没有待办可提醒";
            else {
                Pr6Ssaa.sendTodoReminder(due, null);
                hint = "§a已通过 SSAA 投递 " + due.size() + " 项待办提醒";
            }
        }).dimensions(px + 300, py + 60, 92, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§7关闭"), b -> this.close())
                .dimensions(px + PANEL_W - 80, py + 60, 60, 20).build());
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int px = (width - PANEL_W) / 2, py = (height - PANEL_H) / 2;
        if (mx >= px + 20 && mx <= px + PANEL_W - 20 && my >= py + 90 && my <= py + PANEL_H - 20) {
            int row = (int) ((my - py - 90) / 16) + scroll;
            selected = row;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll = Math.max(0, Math.min(Math.max(0, Pr6Todo.load().size() - 9), scroll - (int) amount));
        return true;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int px = (width - PANEL_W) / 2, py = (height - PANEL_H) / 2;
        context.fill(px, py, px + PANEL_W, py + PANEL_H, 0xE8182028);
        context.fill(px, py, px + PANEL_W, py + 2, 0xFF4EC9A0);
        context.drawCenteredTextWithShadow(textRenderer,
                "§b待办清单 §f| 本地持久化 + SSAA 邮件提醒", width / 2, py + 12, 0xFFFFFF);

        List<Pr6Todo.Task> tasks = Pr6Todo.load();
        int maxRow = 9;
        for (int i = scroll; i < Math.min(tasks.size(), scroll + maxRow); i++) {
            Pr6Todo.Task t = tasks.get(i);
            int y = py + 92 + (i - scroll) * 16;
            if (i == selected) context.fill(px + 18, y - 2, px + PANEL_W - 18, y + 13, 0x5535C48E);
            context.drawTextWithShadow(textRenderer,
                    (t.done ? "§a[✓] " : "§e[ ] ") + "§7#" + t.id + " §f" + t.text,
                    px + 24, y, 0xFFFFFF);
        }
        if (tasks.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "§7暂无待办，输入内容后点击「添加待办」",
                    width / 2, py + 120, 0x9AA8B8);
        }
        context.drawCenteredTextWithShadow(textRenderer, hint, width / 2, py + PANEL_H - 18, 0xA8E8C8);
    }
}
