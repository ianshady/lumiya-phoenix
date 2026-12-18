#!/usr/bin/env python3
"""BUILD 9.65 trimmed source zip: 9.63 zip entry list
(refreshed from the tree) + series-178 scripts/test/
symbols/merged/testroot props. merged-176.zip
superseded by merged-178.zip (world_view spacer +
build965 values) and dropped.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.63-source.zip"))
drop = {"build-tools/merged-176.zip"}
names = [n for n in prev.namelist() if n not in drop]
add = [
    "build-tools/Build964SeamsTest.java",
    "build-tools/Build965SeamsTest.java",
    "build-tools/Build965EnvironmentTest.java",
    "build-tools/merged-res-178/values/build965_values.xml",
    "app/src/main/java/com/lumiyaviewer/lumiya/slproto/windlight/EnvironmentManager.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/ui/common/WindlightDialog.java",
    "build-tools/assemble-178.py",
    "build-tools/compile-178.sh",
    "build-tools/compile-tests-178.sh",
    "build-tools/d8-178.sh",
    "build-tools/gen-r-178.py",
    "build-tools/link-178.sh",
    "build-tools/make-classes-jar-178.py",
    "build-tools/make-merged-178.py",
    "build-tools/make-source-zip-178.py",
    "build-tools/manifest-178.xml",
    "build-tools/merged-178.zip",
    "build-tools/robo-cp-178.txt",
    "build-tools/run-tests-178.sh",
    "build-tools/stable-ids-178.txt",
    "build-tools/symbols-178.txt",
    "build-tools/testroot-178/com/android/tools/test_config.properties",
]
for a in add:
    if a not in names:
        names.append(a)
names.sort()
# Every entry must exist in the tree (catches stale
# 9.63-list entries for files deleted in 9.65).
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.65-source.zip")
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
