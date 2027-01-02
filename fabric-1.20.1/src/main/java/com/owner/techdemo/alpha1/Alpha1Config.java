package com.owner.techdemo.alpha1;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;

/** Alpha 1 配置文件 - config/starcoretech.properties */
public final class Alpha1Config {

    public static float globalPowerMultiplier = 1.0F;
    public static boolean enableUpdateNotification = true;
    public static int npcWorkInterval = 100;
    public static int vacuumRange = 3;
    public static String defaultLanguage = "zh_cn";
    /** 高级 -> 跳转项目地址：默认关闭，开启后 GitHub 传送门/卡片/命令才输出可点击链接 */
    public static boolean advancedJumpProjectUrl = false;

    private static final Path CONFIG_PATH = Paths.get("config", "starcoretech.properties");

    public static void load() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Properties p = new Properties();
            if (Files.exists(CONFIG_PATH)) {
                try (Reader r = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) { p.load(r); }
            }
            globalPowerMultiplier = Float.parseFloat(p.getProperty("power.multiplier", "1.0"));
            enableUpdateNotification = Boolean.parseBoolean(p.getProperty("update.notification", "true"));
            npcWorkInterval = Integer.parseInt(p.getProperty("npc.work.interval", "100"));
            vacuumRange = Integer.parseInt(p.getProperty("vacuum.range", "3"));
            defaultLanguage = p.getProperty("language", "zh_cn");
            advancedJumpProjectUrl = Boolean.parseBoolean(p.getProperty("advanced.jump.project.url", "false"));
            save(); // 写回，确保文件存在且含默认值
        } catch (Exception e) {
            System.err.println("[StarCore] Config load failed: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Properties p = new Properties();
            p.setProperty("power.multiplier", String.valueOf(globalPowerMultiplier));
            p.setProperty("update.notification", String.valueOf(enableUpdateNotification));
            p.setProperty("npc.work.interval", String.valueOf(npcWorkInterval));
            p.setProperty("vacuum.range", String.valueOf(vacuumRange));
            p.setProperty("language", defaultLanguage);
            p.setProperty("advanced.jump.project.url", String.valueOf(advancedJumpProjectUrl));
            try (Writer w = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                p.store(w, "StarCore Comprehensive config");
            }
        } catch (Exception e) {
            System.err.println("[StarCore] Config save failed: " + e.getMessage());
        }
    }

    private Alpha1Config() {}
}
