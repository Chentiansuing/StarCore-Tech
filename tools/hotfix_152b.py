#!/usr/bin/env python3
"""Alpha2 build152b hotfix: clamp runaway counters + confinement to valid ranges.

152a had real logic bugs discovered by code review:
  - Antimatter confinement could exceed 100 (100 - mass/10 + mag*5, no upper cap)
  - Many accumulator ints (output/flux/collisions/radiation/...) grew unbounded
    and would silently overflow to negatives after long play.
This script patches them with Math.min caps and bumps the version to 152b.
Safe to re-run (skips already-patched lines).
"""
import os, sys

root = sys.argv[1] if len(sys.argv) > 1 else "."
ENT = f"{root}/fabric-1.20.1/src/main/java/com/owner/techdemo/alpha2d/entity"

CAP = "1_000_000_000"  # cap for display counters; well under Integer.MAX_VALUE

FIXES = {
    "AntimatterContainmentBlockEntity.java": [
        ("be.mass += 1; be.confinement = Math.max(0, 100 - be.mass/10 + mag*5);",
         f"be.mass = Math.min({CAP}, be.mass + 1); be.confinement = Math.max(0, Math.min(100, 100 - be.mass/10 + mag*5));"),
    ],
    "FusionGeneratorBlockEntity.java": [
        ("be.output += be.efficiency * 10; be.fuel -= 1; be.online = true;",
         f"be.output = Math.min({CAP}, be.output + be.efficiency * 10); be.fuel = Math.max(0, be.fuel - 1); be.online = true;"),
    ],
    "NeutronBeamBlockEntity.java": [
        ("be.intensity = Math.min(100, be.intensity + 2); be.flux += be.intensity * 10;",
         f"be.intensity = Math.min(100, be.intensity + 2); be.flux = Math.min({CAP}, be.flux + be.intensity * 10);"),
        ("be.target += be.intensity / 20; be.firing",
         f"be.target = Math.min({CAP}, be.target + be.intensity / 20); be.firing"),
    ],
    "ParticleAcceleratorBlockEntity.java": [
        ("be.particles += cav; be.active",
         f"be.particles = Math.min({CAP}, be.particles + cav); be.active"),
    ],
    "ParticleColliderBlockEntity.java": [
        ("be.collisions += be.luminosity / 10; be.events += be.luminosity / 50;",
         f"be.collisions = Math.min({CAP}, be.collisions + be.luminosity / 10); be.events = Math.min({CAP}, be.events + be.luminosity / 50);"),
    ],
    "ParticleDetectorBlockEntity.java": [
        ("be.signals++; be.counts += be.efficiency / 10;",
         f"be.signals = Math.min({CAP}, be.signals + 1); be.counts = Math.min({CAP}, be.counts + be.efficiency / 10);"),
    ],
    "PlasmaContainmentBlockEntity.java": [
        ("be.temperature += field * 1000; be.density = field * 20;",
         f"be.temperature = Math.min({CAP}, be.temperature + field * 1000); be.density = field * 20;"),
    ],
    "SynchrotronBlockEntity.java": [
        ("be.beam += 10; be.energy = be.beam / 2; be.radiation = be.beam * 3;",
         f"be.beam = Math.min({CAP}, be.beam + 10); be.energy = be.beam / 2; be.radiation = Math.min({CAP}, be.beam * 3);"),
    ],
    "TokamakReactorBlockEntity.java": [
        ("be.plasma = mag * 12; be.temperature = 150000000 + mag * 5000000;",
         "be.plasma = mag * 12; be.temperature = (int) Math.min(1_000_000_000L, 150000000L + (long) mag * 5000000L);"),
    ],
}

for fname, pairs in FIXES.items():
    p = os.path.join(ENT, fname)
    s = open(p, encoding="utf-8").read()
    orig = s
    for old, new in pairs:
        if old in s:
            s = s.replace(old, new)
            print(f"  fixed {fname}: {old[:45]}...")
        elif new in s:
            print(f"  skip  {fname}: already patched")
        else:
            print(f"  WARN  {fname}: pattern not found: {old[:55]}")
    if s != orig:
        open(p, "w", encoding="utf-8", newline="\n").write(s)

# bump versions 152a -> 152b in the files that carry the build tag
VERSION_FILES = [
    "fabric-1.20.1/gradle.properties",
    "fabric-1.20.1/src/main/java/com/owner/techdemo/TechDemo.java",
    "README.md",
    "wiki/Home.md",
]
for rel in VERSION_FILES:
    p = os.path.join(root, rel)
    if not os.path.exists(p):
        continue
    s = open(p, encoding="utf-8").read()
    n = s.replace("build152a", "build152b").replace("build 152a", "build 152b")
    if n != s:
        open(p, "w", encoding="utf-8", newline="\n").write(n)
        print("  version bump:", rel)

print("hotfix 152b done.")
