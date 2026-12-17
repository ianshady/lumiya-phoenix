#!/usr/bin/env python3
"""BUILD 9.58: gen-171 = gen-170 + the 9.58 search symbols from
symbols-171.txt (stable-ids link proved no 9.57 symbol moved,
so only additions are inserted, into both app R classes)."""
import os, re, shutil

BT = os.path.dirname(os.path.abspath(__file__))
shutil.rmtree(BT + "/gen-171", ignore_errors=True)
shutil.copytree(BT + "/gen-170", BT + "/gen-171")

def load(fn):
    d = {}
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] == "int":
            d[(p[1], p[2])] = int(p[3], 16)
    return d

old = load(BT + "/symbols-170.txt")
new = load(BT + "/symbols-171.txt")
added = {k: v for k, v in new.items() if k not in old}
assert all(old[k] == new[k] for k in old)
print("added symbols:", len(added))

for rel in ["com/lumiyaviewer/lumiya/R.java",
            "com/lumiyaviewer/lumiya/phoenix/R.java"]:
    path = BT + "/gen-171/" + rel
    lines = open(path).read().splitlines()
    out = []
    by_type = {}
    for (typ, name), val in sorted(added.items()):
        by_type.setdefault(typ, []).append((name, val))
    i = 0
    inserted = 0
    while i < len(lines):
        line = lines[i]
        m = re.match(r"  public static final class (\w+) \{", line)
        if m:
            current = m.group(1)
            out.append(line)
            i += 1
            block = []
            while i < len(lines) and lines[i] != "  }":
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
    print(rel, "inserted", inserted)
