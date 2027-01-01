import zipfile, pathlib, subprocess, shutil, re, collections, sys

BASE = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44")
JAR = BASE / "website/downloads/starcore-tech-fabric-1.20.1-1.3-alpha6.jar"
SRC = BASE / "fabric-1.20.1/src/main/java"
DIST = BASE / ".gradle-dist"
CFR = DIST / "cfr-0.152.jar"
JDK = DIST / "jdk-17.0.2/bin/java.exe"
INJAR = DIST / "cfr_in_all.jar"
OUT = DIST / "cfr_out_all"
MAP = pathlib.Path(r"C:/Users/abcde/.gradle/caches/fabric-loom/1.20.1/net.fabricmc.yarn.1_20_1.1.20.1+build.10-v2/mappings.tiny")

if OUT.exists():
    shutil.rmtree(OUT)
OUT.mkdir(parents=True)

with zipfile.ZipFile(JAR) as z:
    classes = [n for n in z.namelist() if n.startswith("com/owner/techdemo/") and n.endswith(".class")]
    missing = sorted({c for c in classes if "$" not in c and not (SRC / (c[:-6] + ".java")).exists()})
    prev = DIST / "missing_classes.txt"
    if prev.exists():
        missing = sorted(set(missing) | {c for c in prev.read_text(encoding="utf-8").splitlines() if c})
    with zipfile.ZipFile(INJAR, "w", zipfile.ZIP_DEFLATED) as out:
        for c in classes:
            out.writestr(c, z.read(c))
print("extracted classes:", len(classes), "missing top-level:", len(missing), flush=True)

cmd = [str(JDK), "-jar", str(CFR), str(INJAR), "--outputdir", str(OUT), "--silent", "true"]
res = subprocess.run(cmd, capture_output=True, text=True)
print("cfr rc:", res.returncode, flush=True)
if res.returncode != 0:
    print(res.stderr[-3000:])
    sys.exit(1)

restored = []
for c in missing:
    gen = OUT / (c[:-6] + ".java")
    if gen.exists():
        dst = SRC / (c[:-6] + ".java")
        dst.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(gen, dst)
        restored.append(dst)
print("restored java:", len(restored), flush=True)

# --- remap intermediary -> named ---
lines = MAP.read_text(encoding="utf-8").splitlines()
classes_full, classes_bare = {}, {}
fields, methods = collections.defaultdict(set), collections.defaultdict(set)
for line in lines[1:]:
    indent = len(line) - len(line.lstrip("\t"))
    parts = line.lstrip("\t").split("\t")
    if indent == 0 and parts[0] == "c":
        _, off, inter, named = parts[:4]
        classes_full[inter] = named
        classes_bare[inter.split("/")[-1]] = named.split("/")[-1]
    elif indent == 1 and parts[0] == "f":
        _, desc, off, inter, named = parts[:5]
        fields[inter].add(named)
    elif indent == 1 and parts[0] == "m":
        _, desc, off, inter, named = parts[:5]
        methods[inter].add(named)

def single(table, sym):
    vals = table.get(sym)
    if isinstance(vals, str):
        return vals
    if not vals:
        raise RuntimeError(f"Cannot map {sym}: {vals}")
    if len(vals) == 1:
        return next(iter(vals))
    real = [v for v in vals if not re.match(r"^(?:field|method)_[0-9]+$", v)]
    if len(real) == 1:
        return real[0]
    if real:
        return collections.Counter(real).most_common(1)[0][0]
    raise RuntimeError(f"Cannot map {sym}: {vals}")

nested_re = re.compile(r"net\.minecraft\.(class_[0-9]+(?:\$class_[0-9]+)*)")
bare_cls_re = re.compile(r"\b(class_[0-9]+(?:\.class_[0-9]+)*)\b")
token_re = re.compile(r"\b(?:field|method)_[0-9]+\b")

def map_class_chain(chain, sep):
    key = "net/minecraft/" + chain.replace(".", "$")
    if key in classes_full:
        return classes_full[key].replace("/", ".").replace("$", ".")
    parts = chain.replace("$", ".").split(".")
    return ".".join(single(classes_bare, x) for x in parts)

patched = 0
for p in restored:
    txt = p.read_text(encoding="utf-8")
    if not re.search(r"\b(?:class|field|method)_[0-9]+\b", txt):
        continue
    def repl_nested(m):
        key = "net/minecraft/" + m.group(1)
        if key in classes_full:
            return classes_full[key].replace("/", ".").replace("$", ".")
        return "net.minecraft." + map_class_chain(m.group(1), "$")
    txt = nested_re.sub(repl_nested, txt)
    txt = bare_cls_re.sub(lambda m: map_class_chain(m.group(1), "."), txt)
    repl = {}
    for sym in set(token_re.findall(txt)):
        repl[sym] = single(fields if sym.startswith("field_") else methods, sym)
    txt = token_re.sub(lambda m: repl[m.group(0)], txt)
    p.write_text(txt, encoding="utf-8")
    patched += 1
print("remapped:", patched, "of", len(restored), flush=True)
