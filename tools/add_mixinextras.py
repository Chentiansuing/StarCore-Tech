#!/usr/bin/env python3
"""Add MixinExtras dependency to both build.gradle files."""
import sys
root = sys.argv[1] if len(sys.argv) > 1 else "."
for v in ("fabric-1.20.1",):
    p = root + "/" + v + "/build.gradle"
    s = open(p, encoding="utf-8").read()
    target = '    modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"\n}'
    addition = ('    modImplementation "net.fabricmc.fabric-api:fabric-api:${project.fabric_version}"\n\n'
                '    // Beta 3: MixinExtras (Fabric Loader 0.15+ ships the same version)\n'
                '    implementation(annotationProcessor("io.github.llamalad7:mixinextras-fabric:0.3.5"))\n}')
    assert target in s, "target not found in " + p
    s = s.replace(target, addition)
    open(p, "w", encoding="utf-8").write(s)
    print(v, "build.gradle updated")
