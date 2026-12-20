#!/usr/bin/env python3
"""BUILD 9.77 trimmed source zip: 9.76 entry list refreshed
from tree + series-195 scripts/test/symbols + physics source
+ merged-195/gen-195 resource entries.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.76-source.zip"))
names = list(prev.namelist())
add = [
    "app/src/main/java/com/lumiyaviewer/lumiya/slproto/avatar/AvatarPhysics.java",
    "build-tools/Build977SeamsTest.java",
    "build-tools/Build977GlowSeamsTest.java",
    "build-tools/Build977AlphaSeamsTest.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/render/GlowPass.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/render/shaders/GlowProgram.java",
    "app/src/main/assets/shaders/glow.vsh",
    "app/src/main/assets/shaders/glow.fsh",
    "build-tools/assemble-195.py",
    "build-tools/compile-195.sh",
    "build-tools/compile-tests-195.sh",
    "build-tools/d8-195.sh",
    "build-tools/link-195.sh",
    "build-tools/make-classes-jar-195.py",
    "build-tools/make-source-zip-195.py",
    "build-tools/run-tests-195.sh",
    "build-tools/manifest-195.xml",
    "build-tools/merged-195.zip",
    "build-tools/gen-195/com/lumiyaviewer/lumiya/R.java",
    "build-tools/gen-195/com/lumiyaviewer/lumiya/phoenix/R.java",
    "build-tools/robo-cp-195.txt",
    "build-tools/stable-ids-195.txt",
    "build-tools/symbols-195.txt",
    "build-tools/testroot-195/com/android/tools/test_config.properties",
]
for a in add:
    if a not in names:
        names.append(a)
names = sorted(set(names))
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.77-source.zip")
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
