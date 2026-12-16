#!/usr/bin/env python3
"""Bytecode audit: detect static-init circular dependency hazards.

Checks every *Blocks class (including inner classes) CONSTRUCTOR (<init>) for
getstatic references to *BlockEntities. Such references fire during
Blocks.<clinit> (static fields do `new Block()`), which can trigger
BlockEntities.<clinit> before Blocks finishes -> null fields -> crash.

References inside methods like getBlockEntityType()/createBlockEntity() are
SAFE (called at runtime, after both classes initialized) and are excluded.

Usage: python tools/audit_static_init.py .
"""
import subprocess, os, glob, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
java_home = os.environ.get("JAVA_HOME")
if not java_home:
    print("JAVA_HOME not set"); sys.exit(2)
javap = java_home + "/bin/javap"

def audit(version):
    cp = f"{root}/{version}/build/classes/java/main"
    files = glob.glob(cp + "/com/owner/techdemo/**/*Blocks*.class", recursive=True)
    problems = []
    scanned = 0
    for f in sorted(files):
        rel = os.path.relpath(f, cp).replace(os.sep, ".")[:-6]
        out = subprocess.run([javap, "-c", "-p", "-cp", cp, rel],
                             capture_output=True, text=True).stdout
        # 按方法分段：每段以 "  <sig>;" 开头，直到下一个方法或文件尾
        lines = out.split("\n")
        current_method = None
        in_init = False
        for line in lines:
            stripped = line.strip()
            # 方法签名行（2 空格缩进 + 非空 + 以 ); 结尾 或 static {};）
            if line.startswith("  ") and not line.startswith("    ") and (
                stripped.endswith(");") or stripped == "static {};"
            ):
                current_method = stripped
                in_init = ("<init>" in stripped) or stripped == "static {};"
                scanned += 1
            if in_init and "getstatic" in stripped and "BlockEntities" in stripped:
                problems.append((rel, current_method[:70], stripped.split("//")[-1].strip()[:80]))
    return problems, scanned

ok = True
for version in ("fabric-1.20.1",):
    problems, scanned = audit(version)
    print(f"\n=== {version}: scanned {scanned} methods/constructors ===")
    if problems:
        ok = False
        print(f"  DANGEROUS constructor/clinit BE references: {len(problems)}")
        for p in problems: print("   ", p)
    else:
        print("  PASS: no BlockEntities getstatic in any Blocks constructor/clinit")
sys.exit(0 if ok else 1)
