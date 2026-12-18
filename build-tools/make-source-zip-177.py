#!/usr/bin/env python3
"""BUILD 9.64 trimmed source zip: 9.63 zip entry list
(refreshed from the tree) + series-177 scripts/test/
symbols/merged/testroot props. merged-176.zip
superseded by merged-177.zip (identical content, no
resource changes) and dropped. No new app sources.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.63-source.zip"))
drop = {"build-tools/merged-176.zip"}
names = [n for n in prev.namelist() if n not in drop]
add = [
    "build-tools/Build964SeamsTest.java",
    "build-tools/assemble-177.py",
    "build-tools/compile-177.sh",
    "build-tools/compile-tests-177.sh",
    "build-tools/d8-177.sh",
    "build-tools/gen-r-177.py",
    "build-tools/link-177.sh",
    "build-tools/make-classes-jar-177.py",
    "build-tools/make-merged-177.py",
    "build-tools/make-source-zip-177.py",
    "build-tools/manifest-177.xml",
    "build-tools/merged-177.zip",
    "build-tools/robo-cp-177.txt",
    "build-tools/run-tests-177.sh",
    "build-tools/stable-ids-177.txt",
    "build-tools/symbols-177.txt",
    "build-tools/testroot-177/com/android/tools/test_config.properties",
]
for a in add:
    if a not in names:
        names.append(a)
names.sort()
# Every entry must exist in the tree (catches stale
# 9.63-list entries for files deleted in 9.64).
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.64-source.zip")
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
