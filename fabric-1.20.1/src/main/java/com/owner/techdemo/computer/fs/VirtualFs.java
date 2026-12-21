package com.owner.techdemo.computer.fs;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 1.3 build101b — 虚拟文件系统：真目录树 + 文件读写 + 容量约束 + NBT 持久化。
 *
 * <p>路径以 / 分隔，根目录 "/"。文件有内容(String)和大小，目录可嵌套。
 * 全部存 NBT，重启后文件系统保留。</p>
 *
 * @since 1.3-prealpha1-build101b
 */
public final class VirtualFs {

    /** 文件节点：目录或文件。 */
    public static final class Node {
        public boolean dir;
        public String content = "";
        public final Map<String, Node> children = new LinkedHashMap<>();
        public long createdAt = System.currentTimeMillis();

        public static Node directory() { Node n = new Node(); n.dir = true; return n; }
        public static Node file(String content) { Node n = new Node(); n.dir = false; n.content = content == null ? "" : content; return n; }
        public int size() { return dir ? children.size() : content.length(); }
    }

    private final Node root;
    private int capacityKb = 64;
    private String cwd = "/";

    public VirtualFs() {
        root = Node.directory();
        // 初始文件系统
        mkdir("/bin");
        mkdir("/home");
        mkdir("/etc");
        write("/etc/motd", "StarCore OS v1.0 - build101b");
        write("/home/readme.txt", "Welcome! Try: ls, cat /etc/motd, echo hello > /home/a.txt");
    }

    private static String[] split(String path) {
        if (path == null || path.isEmpty() || path.equals("/")) return new String[0];
        String p = path.startsWith("/") ? path.substring(1) : path;
        return p.split("/");
    }

    private static String normalize(String path) {
        if (path == null || path.isEmpty()) return "/";
        if (!path.startsWith("/")) path = "/" + path;
        String[] parts = split(path);
        List<String> out = new ArrayList<>();
        for (String s : parts) {
            if (s.isEmpty() || s.equals(".")) continue;
            if (s.equals("..")) { if (!out.isEmpty()) out.remove(out.size() - 1); }
            else out.add(s);
        }
        return "/" + String.join("/", out);
    }

    /** 解析路径（相对 cwd）。 */
    public String resolve(String path) {
        if (path == null || path.isEmpty()) return cwd;
        if (path.startsWith("/")) return normalize(path);
        return normalize(cwd + "/" + path);
    }

    private Node node(String full) {
        Node cur = root;
        for (String seg : split(full)) {
            if (cur == null || cur.dir == false) return null;
            cur = cur.children.get(seg);
        }
        return cur;
    }

    private Node parent(String full, String[] leaf) {
        String[] parts = split(full);
        if (parts.length == 0) return null;
        leaf[0] = parts[parts.length - 1];
        Node cur = root;
        for (int i = 0; i < parts.length - 1; i++) {
            cur = cur.children.get(parts[i]);
            if (cur == null || !cur.dir) return null;
        }
        return cur;
    }

    public boolean exists(String path) { return node(resolve(path)) != null; }
    public boolean isDir(String path) { Node n = node(resolve(path)); return n != null && n.dir; }

    public boolean mkdir(String path) {
        String full = resolve(path);
        String[] leaf = new String[1];
        Node p = parent(full, leaf);
        if (p == null || p.children.containsKey(leaf[0])) return false;
        p.children.put(leaf[0], Node.directory());
        return true;
    }

    public boolean write(String path, String content) {
        String full = resolve(path);
        String[] leaf = new String[1];
        Node p = parent(full, leaf);
        if (p == null) return false;
        Node existing = p.children.get(leaf[0]);
        if (existing != null && existing.dir) return false;
        if (existing == null) {
            if (usedKb() + (content == null ? 0 : content.length()) / 1024 > capacityKb) return false;
            p.children.put(leaf[0], Node.file(content));
        } else {
            existing.content = content == null ? "" : content;
        }
        return true;
    }

    public String read(String path) {
        Node n = node(resolve(path));
        return (n != null && !n.dir) ? n.content : null;
    }

    public boolean delete(String path) {
        String full = resolve(path);
        if (full.equals("/")) return false;
        String[] leaf = new String[1];
        Node p = parent(full, leaf);
        return p != null && p.children.remove(leaf[0]) != null;
    }

    public List<String> list(String path) {
        Node n = node(resolve(path));
        List<String> out = new ArrayList<>();
        if (n != null && n.dir) {
            for (Map.Entry<String, Node> e : n.children.entrySet())
                out.add(e.getValue().dir ? e.getKey() + "/" : e.getKey());
        }
        return out;
    }

    public String cd(String path) {
        String full = resolve(path);
        if (isDir(full)) { cwd = full; return cwd; }
        return null;
    }
    public String getCwd() { return cwd; }

    public int usedKb() {
        int[] total = {0};
        count(root, total);
        return total[0] / 1024;
    }
    private void count(Node n, int[] t) {
        for (Node c : n.children.values()) {
            if (c.dir) count(c, t);
            else t[0] += c.content.length();
        }
    }
    public int getCapacityKb() { return capacityKb; }
    public void setCapacityKb(int kb) { this.capacityKb = Math.max(1, kb); }

    /** 统计文件数 */
    public int fileCount() { int[] c = {0}; files(root, c); return c[0]; }
    private void files(Node n, int[] c) { for (Node x : n.children.values()) { if (x.dir) files(x, c); else c[0]++; } }

    // ——————————————————— NBT ———————————————————
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("capacity", capacityKb);
        nbt.putString("cwd", cwd);
        nbt.put("tree", writeNode(root));
        return nbt;
    }

    private NbtCompound writeNode(Node n) {
        NbtCompound c = new NbtCompound();
        c.putBoolean("dir", n.dir);
        if (!n.dir) c.putString("content", n.content);
        NbtList kids = new NbtList();
        for (Map.Entry<String, Node> e : n.children.entrySet()) {
            NbtCompound k = writeNode(e.getValue());
            k.putString("name", e.getKey());
            kids.add(k);
        }
        c.put("children", kids);
        return c;
    }

    public static VirtualFs fromNbt(NbtCompound nbt) {
        VirtualFs fs = new VirtualFs();
        if (nbt == null || !nbt.contains("tree")) return fs;
        fs.capacityKb = nbt.getInt("capacity");
        fs.cwd = nbt.getString("cwd");
        fs.root.children.clear();
        readNode(nbt.getCompound("tree"), fs.root);
        return fs;
    }

    private static void readNode(NbtCompound c, Node node) {
        node.dir = c.getBoolean("dir");
        if (!node.dir) node.content = c.getString("content");
        NbtList kids = c.getList("children", 10);
        for (int i = 0; i < kids.size(); i++) {
            NbtCompound k = kids.getCompound(i);
            Node child = k.getBoolean("dir") ? Node.directory() : Node.file(k.getString("content"));
            node.children.put(k.getString("name"), child);
            if (child.dir) readNode(k, child);
        }
    }

    /** 从 NBT 加载（实例方法，供 VirtualOS.fromNbt 复用同一个 fs 对象）。 */
    public void load(NbtCompound nbt) {
        if (nbt == null || !nbt.contains("tree")) return;
        capacityKb = nbt.getInt("capacity");
        cwd = nbt.getString("cwd");
        root.children.clear();
        readNode(nbt.getCompound("tree"), root);
    }

    /** 清空文件系统（保留根目录）。 */
    public void clear() { root.children.clear(); cwd = "/"; }
}
