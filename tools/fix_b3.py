#!/usr/bin/env python3
"""Fix Beta3Blocks: add imports, replace MapColor.values()."""
import sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
for v in ("fabric-1.20.1",):
    p = root + "/" + v + "/src/main/java/com/owner/techdemo/beta3/Beta3Blocks.java"
    s = open(p, encoding="utf-8").read()
    if "import net.minecraft.registry.Registries;" not in s:
        s = s.replace("import net.minecraft.block.entity.BlockEntityTicker;",
                      "import net.minecraft.block.entity.BlockEntityTicker;\nimport net.minecraft.registry.Registries;\nimport net.minecraft.registry.Registry;")
    s = s.replace("MapColor.values()[i % MapColor.values().length]",
                  "new MapColor[]{MapColor.GRAY, MapColor.BLUE, MapColor.GOLD, MapColor.GREEN, MapColor.CYAN}[i % 5]")
    open(p, "w", encoding="utf-8").write(s)
    print(v, "fixed")
