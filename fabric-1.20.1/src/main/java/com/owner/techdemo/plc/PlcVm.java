package com.owner.techdemo.plc;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.3 build43a — PLC 可编程逻辑控制器虚拟机（真指令执行，非计数器）。
 *
 * <p>指令集（每行一条，# 开头为注释，标签 name:）：
 * <pre>
 *   LOAD r, v     ; 寄存器 r = 立即数 v
 *   MOV  r, s     ; r = 寄存器 s
 *   ADD  r, s     ; r += s
 *   SUB  r, s     ; r -= s
 *   MUL  r, s     ; r *= s
 *   AND  r, s     ; r &= s
 *   OR   r, s     ; r |= s
 *   XOR  r, s     ; r ^= s
 *   NOT  r        ; r = ~r
 *   CMP  a, b     ; 比较 a,b 置标志 Z(等)/G(大于)
 *   JMP  label    ; 无条件跳转
 *   JZ   label    ; Z=1 跳转
 *   JNZ  label    ; Z=0 跳转
 *   JG   label    ; G=1 跳转
 *   IN   r, port  ; r = 红石输入端口(0-5)
 *   OUT  port, r  ; 红石输出端口(0-5) = r
 *   HALT          ; 暂停
 * </pre>
 * 16 个寄存器 R0-R15，红石端口 0-15。程序以文本存 NBT，逐条解析执行。</p>
 *
 * @since 1.3-prealpha1-build43a
 */
public final class PlcVm {

    public static final int REG_COUNT = 16;
    public static final int PORT_COUNT = 6;

    /** 编译后的指令：op + 最多 2 参数。 */
    public static final class Insn {
        public final String op;
        public final int a, b;
        public final String label;
        Insn(String op, int a, int b, String label) { this.op = op; this.a = a; this.b = b; this.label = label; }
    }

    private final int[] regs = new int[REG_COUNT];
    private int[] inPorts = new int[PORT_COUNT];
    private int[] outPorts = new int[PORT_COUNT];
    private List<Insn> program = new ArrayList<>();
    private java.util.Map<String, Integer> labels = new java.util.HashMap<>();
    private int pc = 0;
    private boolean z = false, g = false, halted = false;
    private long cycles = 0;

    /** 编译程序文本（忽略空行/注释，解析标签）。 */
    public void compile(String source) {
        program = new ArrayList<>();
        labels = new java.util.HashMap<>();
        if (source == null) return;
        String[] lines = source.split("\\r?\\n");
        // 第一遍：收集标签
        int logical = 0;
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (line.endsWith(":")) { labels.put(line.substring(0, line.length() - 1).trim(), logical); continue; }
            logical++;
        }
        // 第二遍：解析指令
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#") || line.endsWith(":")) continue;
            String[] parts = line.split("\\s+");
            String op = parts[0].toUpperCase();
            int a = 0, b = 0; String label = null;
            switch (op) {
                case "JMP": case "JZ": case "JNZ": case "JG":
                    label = parts.length > 1 ? parts[1] : null; break;
                case "HALT": case "NOP":
                    break;
                case "NOT":
                    a = reg(parts.length > 1 ? parts[1] : "R0"); break;
                default:
                    a = parts.length > 1 ? parseOperand(parts[1]) : 0;
                    b = parts.length > 2 ? parseOperand(parts[2]) : 0;
            }
            program.add(new Insn(op, a, b, label));
        }
        pc = 0; halted = false;
    }

    private static int reg(String s) {
        if (s == null || s.isEmpty()) return 0;
        String t = s.startsWith("R") || s.startsWith("r") ? s.substring(1) : s;
        try { return Math.max(0, Math.min(REG_COUNT - 1, Integer.parseInt(t))); }
        catch (Exception e) { return 0; }
    }

    private static int parseOperand(String s) {
        if (s == null) return 0;
        String t = s.trim();
        if (t.startsWith("R") || t.startsWith("r")) return reg(t);
        try { return Integer.parseInt(t); } catch (Exception e) { return 0; }
    }

    /** 执行 step 条指令，返回执行条数。 */
    public int step(int step) {
        int executed = 0;
        for (int i = 0; i < step && !halted && pc < program.size(); i++) {
            Insn in = program.get(pc);
            execute(in);
            pc++;
            executed++;
            cycles++;
        }
        if (pc >= program.size()) pc = 0; // 循环执行
        return executed;
    }

    private void execute(Insn in) {
        int a = in.a, b = in.b;
        switch (in.op) {
            case "LOAD": regs[regIdx(a)] = b; break;
            case "MOV":  regs[regIdx(a)] = regs[regIdx(b)]; break;
            case "ADD":  regs[regIdx(a)] += regs[regIdx(b)]; break;
            case "SUB":  regs[regIdx(a)] -= regs[regIdx(b)]; break;
            case "MUL":  regs[regIdx(a)] *= regs[regIdx(b)]; break;
            case "AND":  regs[regIdx(a)] &= regs[regIdx(b)]; break;
            case "OR":   regs[regIdx(a)] |= regs[regIdx(b)]; break;
            case "XOR":  regs[regIdx(a)] ^= regs[regIdx(b)]; break;
            case "NOT":  regs[regIdx(a)] = ~regs[regIdx(a)]; break;
            case "CMP":  z = regs[regIdx(a)] == regs[regIdx(b)]; g = regs[regIdx(a)] > regs[regIdx(b)]; break;
            case "JMP":  jump(in.label); break;
            case "JZ":   if (z) jump(in.label); break;
            case "JNZ":  if (!z) jump(in.label); break;
            case "JG":   if (g) jump(in.label); break;
            case "IN":   regs[regIdx(a)] = inPorts[portIdx(b)]; break;
            case "OUT":  outPorts[portIdx(a)] = Math.max(0, Math.min(15, regs[regIdx(b)])); break;
            case "HALT": halted = true; break;
            default: break; // NOP / 未知指令
        }
    }

    private void jump(String label) {
        Integer target = labels.get(label);
        if (target != null) pc = target - 1; // step() 里 pc++ 抵消
    }

    private static int regIdx(int v) { return Math.max(0, Math.min(REG_COUNT - 1, v)); }
    private static int portIdx(int v) { return Math.max(0, Math.min(PORT_COUNT - 1, v)); }

    public void setInput(int port, int value) { inPorts[portIdx(port)] = Math.max(0, Math.min(15, value)); }
    public int getOutput(int port) { return outPorts[portIdx(port)]; }
    public int getReg(int i) { return regs[regIdx(i)]; }
    public int getPc() { return pc; }
    public long getCycles() { return cycles; }
    public boolean isHalted() { return halted; }
    public int programSize() { return program.size(); }
    public void reset() { java.util.Arrays.fill(regs, 0); java.util.Arrays.fill(outPorts, 0); pc = 0; cycles = 0; halted = false; }

    private PlcVm() {}
    public static PlcVm create() { return new PlcVm(); }
}
