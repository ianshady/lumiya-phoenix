import os, zipfile, sys

BT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(BT, "classes")
OUT = os.path.join(BT, "classes-124-repro.jar")

entries = []
for root, dirs, files in os.walk(SRC):
    for d in dirs:
        rel = os.path.relpath(os.path.join(root, d), SRC).replace(os.sep, "/") + "/"
        entries.append((rel, None))
    for f in files:
        rel = os.path.relpath(os.path.join(root, f), SRC).replace(os.sep, "/")
        entries.append((rel, os.path.join(root, f)))
entries.sort(key=lambda e: e[0])

with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("META-INF/", "")
    z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n\r\n")
    for rel, full in entries:
        if full is None:
            z.writestr(rel, "")
        else:
            z.write(full, rel)
print("wrote", OUT, "entries:", len(entries) + 2)
