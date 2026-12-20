#!/usr/bin/env python3
"""BUILD 9.79 trimmed source zip: 9.78 entry list refreshed
from tree + series-197 scripts/symbols.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.78-source.zip"))
names = list(prev.namelist())
add = [
    "build-tools/Build979SeamsTest.java",
    "build-tools/assemble-197.py",
    "build-tools/compile-197.sh",
    "build-tools/compile-tests-197.sh",
    "build-tools/d8-197.sh",
    "build-tools/link-197.sh",
    "build-tools/make-classes-jar-197.py",
    "build-tools/make-source-zip-197.py",
    "build-tools/run-tests-197.sh",
    "build-tools/robo-cp-197.txt",
    "build-tools/symbols-197.txt",
    "build-tools/testroot-197/com/android/tools/test_config.properties",
]
for a in add:
    if a not in names:
        names.append(a)
names = sorted(set(names))
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.79-source.zip")
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
    for n in names:
        assert not n.endswith(".jks"), n
        z.write(os.path.join(PROJ, n), n)
z = zipfile.ZipFile(out)
bad = z.testzip()
print("entries", len(z.namelist()), "testzip", bad,
      "jks", [n for n in z.namelist() if n.endswith(".jks")],
      "size", os.path.getsize(out))
assert bad is None
