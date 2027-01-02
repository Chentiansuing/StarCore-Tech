package com.owner.techdemo.pr6chem;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 1.3 Prerelease 6 — 游戏内待办清单（本地持久化 + SSAA 到期邮件提醒）。
 * 存储于 config/starcoretech_todo.txt，每行：id\tdone\tdueEpochSec\t内容
 */
public final class Pr6Todo {

    public static final class Task {
        public final int id;
        public boolean done;
        public final long dueEpochSec;
        public final String text;
        Task(int id, boolean done, long due, String text) {
            this.id = id; this.done = done; this.dueEpochSec = due; this.text = text;
        }
        public String line() {
            return id + "\t" + (done ? "1" : "0") + "\t" + dueEpochSec + "\t" + text.replace('\t', ' ').replace('\n', ' ');
        }
    }

    private static final Path FILE = Paths.get("config", "starcoretech_todo.txt");

    public static List<Task> load() {
        List<Task> out = new ArrayList<>();
        try {
            if (!Files.exists(FILE)) return out;
            try (BufferedReader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
                String line;
                while ((line = r.readLine()) != null) {
                    String[] p = line.split("\t", 4);
                    if (p.length < 4) continue;
                    try {
                        out.add(new Task(Integer.parseInt(p[0]), "1".equals(p[1]),
                                Long.parseLong(p[2]), p[3]));
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            System.err.println("[StarCore Comprehensive] 待办读取失败: " + e.getMessage());
        }
        return out;
    }

    private static void save(List<Task> tasks) {
        try {
            Files.createDirectories(FILE.getParent());
            try (BufferedWriter w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                for (Task t : tasks) w.write(t.line() + "\n");
            }
        } catch (Exception e) {
            System.err.println("[StarCore Comprehensive] 待办保存失败: " + e.getMessage());
        }
    }

    public static int add(String text, long dueEpochSec) {
        List<Task> tasks = load();
        int id = 1;
        for (Task t : tasks) id = Math.max(id, t.id + 1);
        tasks.add(new Task(id, false, dueEpochSec, text.trim()));
        save(tasks);
        return id;
    }

    public static boolean done(int id, boolean value) {
        List<Task> tasks = load();
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id == id) {
                Task t = tasks.get(i);
                tasks.set(i, new Task(t.id, value, t.dueEpochSec, t.text));
                save(tasks);
                return true;
            }
        }
        return false;
    }

    public static boolean remove(int id) {
        List<Task> tasks = load();
        boolean ok = tasks.removeIf(t -> t.id == id);
        if (ok) save(tasks);
        return ok;
    }

    /** 到期且未完成的任务（due > 0 且 due <= now），并可附带提前窗口。 */
    public static List<Task> dueTasks(long nowEpochSec, long windowSec) {
        List<Task> out = new ArrayList<>();
        for (Task t : load()) {
            if (!t.done && t.dueEpochSec > 0 && t.dueEpochSec <= nowEpochSec + windowSec) out.add(t);
        }
        return out;
    }

    /** 生成待办清单 CSV 报表（用于 SSAA 邮件附件）。 */
    public static String csv() {
        StringBuilder sb = new StringBuilder("id,done,due_epoch,text\n");
        for (Task t : load()) {
            sb.append(t.id).append(',').append(t.done ? "DONE" : "OPEN").append(',')
                    .append(t.dueEpochSec).append(",\"").append(t.text.replace("\"", "'")).append("\"\n");
        }
        return sb.toString();
    }

    public static String[] summaryLines() {
        List<Task> tasks = load();
        int open = 0, due = 0;
        long now = System.currentTimeMillis() / 1000L;
        for (Task t : tasks) {
            if (!t.done) {
                open++;
                if (t.dueEpochSec > 0 && t.dueEpochSec <= now + 3600) due++;
            }
        }
        String[] out = new String[Math.min(tasks.size(), 12) + 1];
        out[0] = String.format(Locale.ROOT, "待办清单：共 %d 项 | 未完成 %d | 1 小时内到期 %d", tasks.size(), open, due);
        for (int i = 0; i < Math.min(tasks.size(), 12); i++) {
            Task t = tasks.get(i);
            out[i + 1] = (t.done ? "§a[✓] " : "§e[ ] ") + "#" + t.id + " " + t.text
                    + (t.dueEpochSec > 0 ? " §7(截止 " + new java.util.Date(t.dueEpochSec * 1000L) + ")" : "");
        }
        return out;
    }

    private Pr6Todo() {}
}
