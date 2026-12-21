package com.owner.techdemo.computer.fs;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 1.3 build101b — StarCore OS 内核：命令行解释器 + 进程调度 + 算力约束。
 *
 * <p>跑在 {@link VirtualFs} 上。命令逐条执行，耗 CPU 周期；进程有状态
 * (RUNNING/BLOCKED/DONE)，每 tick 由 BE 调度推进。算力不足时进程变慢。</p>
 *
 * @since 1.3-prealpha1-build101b
 */
public final class VirtualOS {

    /** 进程：命令 + 剩余周期 + 状态 */
    public static final class Process {
        public final int pid;
        public final String command;
        public int remaining;
        public String state = "RUNNING";
        public String output = "";
        public Process(int pid, String command, int cycles) { this.pid = pid; this.command = command; this.remaining = cycles; }
    }

    private final VirtualFs fs;
    private final List<Process> processes = new ArrayList<>();
    private final List<String> history = new ArrayList<>();
    private int nextPid = 1;
    private String bootMessage = "StarCore OS v1.0 (build101b)";
    private long uptime = 0;
    private int cpuPower = 10; // 算力：每 tick 可执行的周期数

    public VirtualOS() { this(new VirtualFs()); }
    public VirtualOS(VirtualFs fs) { this.fs = fs; }

    public VirtualFs getFs() { return fs; }
    public List<Process> getProcesses() { return processes; }
    public List<String> getHistory() { return history; }
    public int getCpuPower() { return cpuPower; }
    public void setCpuPower(int p) { this.cpuPower = Math.max(1, p); }
    public long getUptime() { return uptime; }

    /** 执行命令：立即解析，返回输出；耗时命令创建进程异步执行。 */
    public String execute(String line) {
        if (line == null || line.trim().isEmpty()) return "";
        line = line.trim();
        history.add(line);
        if (history.size() > 50) history.remove(0);
        String[] parts = line.split("\\s+");
        String cmd = parts[0].toLowerCase(Locale.ROOT);
        switch (cmd) {
            case "help": return help();
            case "ls": return ls(parts.length > 1 ? parts[1] : ".");
            case "cd": {
                String ok = fs.cd(parts.length > 1 ? parts[1] : "/");
                return ok == null ? "cd: no such directory: " + parts[1] : "";
            }
            case "pwd": return fs.getCwd();
            case "cat": return parts.length > 1 ? cat(parts[1]) : "cat: missing file";
            case "mkdir": return parts.length > 1 ? (fs.mkdir(parts[1]) ? "" : "mkdir: failed: " + parts[1]) : "mkdir: missing name";
            case "rm": return parts.length > 1 ? (fs.delete(parts[1]) ? "" : "rm: failed: " + parts[1]) : "rm: missing path";
            case "echo": {
                // echo text > path 写文件；否则回显
                int gt = line.indexOf('>');
                if (gt > 0) {
                    String text = line.substring(5, gt).trim();
                    String path = line.substring(gt + 1).trim();
                    return fs.write(path, text) ? "" : "echo: write failed";
                }
                return line.substring(5).trim();
            }
            case "write": {
                // write <path> <content...>
                if (parts.length < 3) return "write: usage: write <path> <content>";
                String content = line.substring(parts[0].length() + parts[1].length() + 2).trim();
                return fs.write(parts[1], content) ? "" : "write: failed (capacity?)";
            }
            case "ps": return ps();
            case "free": return "Memory: " + fs.usedKb() + "KB / " + fs.getCapacityKb() + "KB | Files: " + fs.fileCount();
            case "neofetch": return neofetch();
            case "clear": return "\u00a7c[screen cleared]";
            case "sleep": {
                int cycles = parts.length > 1 ? parseInt(parts[1], 20) * 20 : 20;
                Process p = new Process(nextPid++, line, cycles);
                processes.add(p);
                return "sleep: process " + p.pid + " started (" + cycles + " cycles)";
            }
            default: return cmd + ": command not found (try help)";
        }
    }

    /** 每 tick 调度进程：消耗 cpuPower 个周期，推进剩余周期。 */
    public void tick() {
        uptime++;
        for (Process p : processes) {
            if (!"RUNNING".equals(p.state)) continue;
            p.remaining -= cpuPower;
            if (p.remaining <= 0) {
                p.remaining = 0;
                p.state = "DONE";
                p.output = "process " + p.pid + " finished";
            }
        }
        // 清理已完成任务（保留最近 5 条）
        while (processes.size() > 5) {
            int doneIdx = -1;
            for (int i = 0; i < processes.size(); i++) if ("DONE".equals(processes.get(i).state)) { doneIdx = i; break; }
            if (doneIdx < 0) break;
            processes.remove(doneIdx);
        }
    }

    private String help() {
        return "StarCore OS commands:\n" +
                "  help | ls [path] | cd <path> | pwd | cat <file>\n" +
                "  echo <text> > <path> | write <path> <content>\n" +
                "  mkdir <dir> | rm <path> | ps | free | neofetch | sleep <sec> | clear";
    }

    private String ls(String path) {
        List<String> names = fs.list(path);
        if (names.isEmpty() && !fs.isDir(path)) return "ls: no such directory: " + path;
        return String.join("  ", names);
    }

    private String cat(String path) {
        String c = fs.read(path);
        if (c == null) return "cat: no such file: " + path;
        return c;
    }

    private String ps() {
        if (processes.isEmpty()) return "no running processes";
        StringBuilder sb = new StringBuilder("PID  STATE    REMAIN  COMMAND\n");
        for (Process p : processes) sb.append(p.pid).append("  ").append(p.state).append("  ").append(p.remaining).append("  ").append(p.command).append("\n");
        return sb.toString().trim();
    }

    private String neofetch() {
        return "       .----.        \n" +
                "      /      \\       " + bootMessage + "\n" +
                "     |  () ()  |      Uptime: " + uptime + " ticks\n" +
                "     |   \\__/   |      CPU: " + cpuPower + " cycles/tick\n" +
                "      \\______/        FS: " + fs.usedKb() + "/" + fs.getCapacityKb() + "KB\n" +
                "       '----'         Nodes: " + fs.fileCount() + " files";
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    // ——————————————————— NBT ———————————————————
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.put("fs", fs.toNbt());
        nbt.putInt("cpuPower", cpuPower);
        nbt.putLong("uptime", uptime);
        nbt.putInt("nextPid", nextPid);
        NbtList hist = new NbtList();
        for (String h : history) hist.add(NbtString.of(h));
        nbt.put("history", hist);
        NbtList procs = new NbtList();
        for (Process p : processes) {
            NbtCompound c = new NbtCompound();
            c.putInt("pid", p.pid); c.putString("command", p.command);
            c.putInt("remaining", p.remaining); c.putString("state", p.state);
            procs.add(c);
        }
        nbt.put("processes", procs);
        return nbt;
    }

    public static VirtualOS fromNbt(NbtCompound nbt) {
        VirtualOS os = new VirtualOS();
        if (nbt == null) return os;
        os.fs.clear(); os.fs.load(nbt.getCompound("fs"));
        os.cpuPower = nbt.getInt("cpuPower");
        os.uptime = nbt.getLong("uptime");
        os.nextPid = nbt.getInt("nextPid");
        NbtList hist = nbt.getList("history", 8);
        for (int i = 0; i < hist.size(); i++) os.history.add(hist.getString(i));
        NbtList procs = nbt.getList("processes", 10);
        for (int i = 0; i < procs.size(); i++) {
            NbtCompound c = procs.getCompound(i);
            Process p = new Process(c.getInt("pid"), c.getString("command"), c.getInt("remaining"));
            p.state = c.getString("state");
            os.processes.add(p);
        }
        return os;
    }

    private VirtualFs fs() { return fs; }
}
