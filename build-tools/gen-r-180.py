#!/usr/bin/env python3
"""BUILD 9.67: gen-180 = gen-179 + symbols-180 additions
- symbols-179 removals (Privacy page + strings).
Retained IDs are pinned by stable-ids-180 at link."""
import os, re, shutil

BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-180", ignore_errors=True)
shutil.copytree(BT + "/gen-179", BT + "/gen-180")

def load(fn):
    d = {}
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] == "int":
            d[(p[1], p[2])] = int(p[3], 16)
    return d

old = load(BT + "/symbols-179.txt")
new = load(BT + "/symbols-180.txt")
added = {k: v for k, v in new.items() if k not in old}
removed = {k for k in old if k not in new}
assert all(old[k] == new[k] for k in old if k in new)
print("added symbols:", len(added), "removed:", sorted(removed))

for rel in ["com/lumiyaviewer/lumiya/R.java",
            "com/lumiyaviewer/lumiya/phoenix/R.java"]:
    path = BT + "/gen-180/" + rel
    lines = open(path).read().splitlines()
    out = []
    by_type = {}
    for (typ, name), val in sorted(added.items()):
        by_type.setdefault(typ, []).append((name, val))
    i = 0
    inserted = 0
    dropped = 0
    while i < len(lines):
        line = lines[i]
        m = re.match(r"  public static final class (\w+) \{", line)
        if m:
            current = m.group(1)
            out.append(line)
            i += 1
            block = []
            while i < len(lines) and lines[i] != "  }":
                fm = re.match(
                    r"    public static final int (\w+) =",
                    lines[i])
                if fm and (current, fm.group(1)) in removed:
                    dropped += 1
                else:
                    block.append(lines[i])
                i += 1
            for name, val in by_type.pop(current, []):
                block.append(
                    "    public static final int %s = %d;"
                    % (name, val))
                inserted += 1
            out.extend(block)
            if i < len(lines):
                out.append(lines[i])
                i += 1
            continue
        out.append(line)
        i += 1
    assert not by_type, by_type.keys()
    assert inserted == len(added), (inserted, len(added))
    open(path, "w").write("\n".join(out) + "\n")
    print(rel, "inserted", inserted, "dropped", dropped)
