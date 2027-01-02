package com.owner.techdemo.config.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 1.2.1 prerelease 2 — "联系作者"界面。
 *
 * <p>玩家输入的内容通过 mailto URI 交给系统默认邮件客户端，预填收件人与正文，
 * 玩家点发送即可送达作者邮箱。mod 不持有任何邮件凭据，安全。</p>
 *
 * <p>同时把内容追加到本地日志 config/starcoretech-contact-log.txt 兜底——
 * 即使玩家机器没配置邮件客户端，反馈也不会丢。</p>
 */
public class ContactScreen extends Screen {

    private static final String AUTHOR_EMAIL = "abcdefgabcdefg2026@yeah.net";
    private static final Path LOG_PATH = Paths.get("config", "starcoretech-contact-log.txt");

    private final Screen parent;
    private TextFieldWidget messageField;
    private Text status = Text.literal("");

    public ContactScreen(Screen parent) {
        super(Text.literal("§b联系作者"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = (height - 200) / 2;

        messageField = new TextFieldWidget(textRenderer, cx - 150, top + 48, 300, 86,
                Text.literal("在此输入你想对作者说的话…"));
        messageField.setMaxLength(2000);
        messageField.setFocused(true);
        addDrawableChild(messageField);

        addDrawableChild(ButtonWidget.builder(Text.literal("§a✉ 发送邮件"), b -> send())
                .dimensions(cx - 150, top + 142, 145, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§c返回"), b ->
                MinecraftClient.getInstance().setScreen(parent))
                .dimensions(cx + 5, top + 142, 145, 20).build());
    }

    private void send() {
        String body = messageField.getText().trim();
        if (body.isEmpty()) {
            status = Text.literal("§c请输入内容再发送");
            return;
        }

        // 1) 本地兜底日志：无论通道是否可用，反馈先落盘
        writeLocalLog(body);

        String subject = "StarCore Comprehensive 玩家反馈";

        // 2) 优先走前置模组的 SMTP API（真发邮件，异步，不阻塞游戏）
        if (SmtpBridge.isAvailable() && SmtpBridge.send(AUTHOR_EMAIL, subject, body)) {
            status = Text.literal("§a已提交发送（邮件服务），内容同时存入本地日志");
            return;
        }

        // 3) 前置缺失/失败 → 降级 mailto（打开系统邮件客户端，玩家确认发送）
        try {
            String encSubject = URLEncoder.encode(subject, StandardCharsets.UTF_8.name());
            String encodedBody = URLEncoder.encode(body, StandardCharsets.UTF_8.name());
            URI uri = URI.create("mailto:" + AUTHOR_EMAIL + "?subject=" + encSubject + "&body=" + encodedBody);
            Util.getOperatingSystem().open(uri);
            status = Text.literal("§e未装邮件前置，已打开发送窗口，请在邮件客户端确认发送");
        } catch (Exception e) {
            status = Text.literal("§c无法发送，内容已保存到本地日志");
        }
    }

    private void writeLocalLog(String body) {
        try {
            Files.createDirectories(LOG_PATH.getParent());
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            try (BufferedWriter w = Files.newBufferedWriter(LOG_PATH, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                w.write("[" + stamp + "] -> " + AUTHOR_EMAIL);
                w.newLine();
                w.write(body);
                w.newLine();
                w.write("----");
                w.newLine();
            }
        } catch (IOException ignored) {
            // 日志写入失败也不阻断邮件客户端打开
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        int cx = width / 2;
        int top = (height - 200) / 2;

        ctx.fill(cx - 170, top, cx + 170, top + 180, 0xFF0F1420);
        ctx.fill(cx - 169, top + 1, cx + 169, top + 179, 0xFF1A2233);
        ctx.drawBorder(cx - 170, top, 340, 180, 0xFF3A5A88);

        ctx.drawCenteredTextWithShadow(textRenderer, "§b=== 联系作者 ===", cx, top + 12, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "§7收件人: " + AUTHOR_EMAIL, cx, top + 27, 0xAAAAAA);
        String channel = SmtpBridge.isAvailable()
                ? "§a邮件服务已就绪（直接发送）"
                : "§e未装 SMTP 前置（将打开邮件客户端）";
        ctx.drawCenteredTextWithShadow(textRenderer, channel, cx, top + 37, 0xAAAAAA);

        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawCenteredTextWithShadow(textRenderer, status, cx, top + 166, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
