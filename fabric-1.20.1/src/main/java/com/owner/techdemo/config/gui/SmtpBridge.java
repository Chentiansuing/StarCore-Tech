package com.owner.techdemo.config.gui;

import java.lang.reflect.Method;

/**
 * 1.2.1 prerelease 2 — SMTP API 反射桥接（可选前置，编译期零硬依赖）。
 *
 * <p>前置模组 SMTP Server API Addon 提供 {@code com.owner.smtpapi.SmtpApi}。
 * 本桥接用反射调用，因此即使玩家没装前置，StarCore Comprehensive 也能独立加载运行，
 * 只是发送功能降级为 mailto。</p>
 */
public final class SmtpBridge {

    private static final String API_CLASS = "com.owner.smtpapi.SmtpApi";
    private static boolean checked = false;
    private static boolean available = false;
    private static Method sendMethod = null;

    /** 前置模组是否可用。 */
    public static boolean isAvailable() {
        check();
        return available;
    }

    /**
     * 通过前置模组异步发送邮件。成功提交返回 true。
     * 不抛异常——任何失败都返回 false，由调用方降级 mailto。
     */
    public static boolean send(String to, String subject, String body) {
        check();
        if (!available) return false;
        try {
            sendMethod.invoke(null, to, subject, body);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void check() {
        if (checked) return;
        checked = true;
        try {
            Class<?> api = Class.forName(API_CLASS);
            // 三参数 send(String,String,String) —— 无回调版本
            sendMethod = api.getMethod("send", String.class, String.class, String.class);
            available = true;
        } catch (Throwable t) {
            available = false;
        }
    }

    private SmtpBridge() {}
}
