import re, pathlib, collections

M = pathlib.Path(r"C:/Users/abcde/.gradle/caches/fabric-loom/1.20.1/net.fabricmc.yarn.1_20_1.1.20.1+build.10-v2/mappings.tiny")
lines = M.read_text(encoding="utf-8").splitlines()
assert lines[0].startswith("tiny\t2\t0"), lines[0]

classes_full = {}
classes_bare = {}
fields = collections.defaultdict(set)
methods = collections.defaultdict(set)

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

root = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/java/com/owner/techdemo")
targets = []
for pkg in ("alpha1c", "alpha1d", "alpha1e", "alpha1f"):
    targets += sorted((root / pkg / "entity").glob("*BlockEntity.java"))

def single(table, sym):
    vals = table.get(sym)
    if isinstance(vals, str):
        return vals
    if not vals or len(vals) != 1:
        raise RuntimeError(f"Cannot map {sym}: {vals}")
    return next(iter(vals))

patched = 0
token_re = re.compile(r"\b(?:class|field|method)_[0-9]+\b")
for p in targets:
    txt = p.read_text(encoding="utf-8")
    syms = set(token_re.findall(txt))
    if not syms:
        continue
    repl = {}
    for sym in syms:
        if sym.startswith("class_"):
            repl[sym] = single(classes_bare, sym)
        elif sym.startswith("field_"):
            repl[sym] = single(fields, sym)
        else:
            repl[sym] = single(methods, sym)
    # net.minecraft.class_XXXX -> net.minecraft.pkg.Class
    txt = re.sub(r"net\.minecraft\.(class_[0-9]+)",
                 lambda m: classes_full.get("net/minecraft/" + m.group(1), "net.minecraft." + repl[m.group(1)])
                 .replace("/", "."), txt)
    txt = token_re.sub(lambda m: repl[m.group(0)], txt)
    p.write_text(txt, encoding="utf-8")
    patched += 1
    print("patched", p.relative_to(root), len(syms), "symbols")
print("total patched:", patched)
