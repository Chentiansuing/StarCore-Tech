import zipfile, pathlib, collections
jar = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/website/downloads/starcore-tech-fabric-1.20.1-1.3-alpha6.jar")
src = pathlib.Path(r"F:/learn-zhongyao-computer/2026-12-12-17-30-44/fabric-1.20.1/src/main/java")
with zipfile.ZipFile(jar) as z:
    classes = [n for n in z.namelist() if n.startswith("com/owner/techdemo/") and n.endswith(".class") and "$" not in n]
missing = []
for c in sorted(classes):
    j = src / c[:-6].replace("/", pathlib.Path(__file__).name)  # placeholder
