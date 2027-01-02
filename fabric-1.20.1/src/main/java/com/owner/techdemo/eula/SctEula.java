package com.owner.techdemo.eula;

import com.owner.techdemo.BuildInfo;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * 1.3-prerelease1 — StarCore Comprehensive 自有最终用户许可证（EULA）状态存储。
 *
 * <p>与 Minecraft 原版 eula.txt 完全独立，保存在
 * {@code config/starcoretech_eula.properties}。许可证修订号变更时会重新请求确认。
 */
public final class SctEula {

    /** 许可证修订号：EULA 文本或条款变更时递增，触发重新确认。 */
    public static final String REVISION = BuildInfo.VERSION + "-eula2";

    private static final Path CONFIG = Paths.get("config", "starcoretech_eula.properties");

    private static Properties load() {
        Properties p = new Properties();
        try {
            if (Files.exists(CONFIG)) {
                try (Reader r = Files.newBufferedReader(CONFIG, StandardCharsets.UTF_8)) {
                    p.load(r);
                }
            }
        } catch (Exception e) {
            System.err.println("[StarCore Comprehensive] EULA 状态读取失败: " + e.getMessage());
        }
        return p;
    }

    private static void store(Properties p) {
        try {
            Files.createDirectories(CONFIG.getParent());
            try (Writer w = Files.newBufferedWriter(CONFIG, StandardCharsets.UTF_8)) {
                p.store(w, "StarCore Comprehensive EULA & tutorial state");
            }
        } catch (Exception e) {
            System.err.println("[StarCore Comprehensive] EULA 状态保存失败: " + e.getMessage());
        }
    }

    /** 首次启动或许可证修订号变更时返回 true。 */
    public static boolean needsAcceptance() {
        Properties p = load();
        return !"true".equalsIgnoreCase(p.getProperty("eula.accepted", "false"))
                || !REVISION.equals(p.getProperty("eula.revision", ""));
    }

    public static void accept() {
        Properties p = load();
        p.setProperty("eula.accepted", "true");
        p.setProperty("eula.revision", REVISION);
        store(p);
    }

    /** 首次进入世界时自动展示游戏内教程一次。 */
    public static boolean shouldShowTutorial() {
        return !"true".equalsIgnoreCase(load().getProperty("tutorial.seen", "false"));
    }

    public static void markTutorialSeen() {
        Properties p = load();
        p.setProperty("tutorial.seen", "true");
        store(p);
    }

    /** 1.3-prerelease6: 注册加载动画是否展示过（仅首次或 EULA 修订后展示）。 */
    public static boolean loadingSeen() {
        return "true".equalsIgnoreCase(load().getProperty("loading.seen", "false"));
    }

    public static void markLoadingSeen() {
        Properties p = load();
        p.setProperty("loading.seen", "true");
        store(p);
    }

    private SctEula() {}
}
