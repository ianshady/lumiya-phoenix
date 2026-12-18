#!/usr/bin/env python3
"""BUILD 9.66 trimmed source zip: 9.65 zip entry list
(refreshed from the tree) + series-179 scripts/test/
symbols/merged/testroot props. merged-178.zip
superseded by merged-179.zip (world_view spacer +
build965 values) and dropped.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.65-source.zip"))
drop = {"build-tools/merged-178.zip"}
names = [n for n in prev.namelist() if n not in drop]
add = [
    "build-tools/Build966EnvironmentTest.java",
    "build-tools/Build965SeamsTest.java",
    "build-tools/Build965EnvironmentTest.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/slproto/windlight/EnvironmentManager.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/ui/common/WindlightDialog.java",
    "build-tools/assemble-179.py",
    "build-tools/compile-179.sh",
    "build-tools/compile-tests-179.sh",
    "build-tools/d8-179.sh",
    "build-tools/gen-r-179.py",
    "build-tools/link-179.sh",
    "build-tools/make-classes-jar-179.py",
    "build-tools/make-merged-179.py",
    "build-tools/make-source-zip-179.py",
    "build-tools/manifest-179.xml",
    "build-tools/merged-179.zip",
    "build-tools/robo-cp-179.txt",
    "build-tools/run-tests-179.sh",
    "build-tools/stable-ids-179.txt",
    "build-tools/symbols-179.txt",
    "build-tools/testroot-179/com/android/tools/test_config.properties",
    "app/src/main/assets/windlight/presets/analu-caliah-whiter.xml",
    "app/src/main/assets/windlight/presets/analu-caliah.xml",
    "app/src/main/assets/windlight/presets/analu-neutral.xml",
    "app/src/main/assets/windlight/presets/analu-outdoor-city.xml",
    "app/src/main/assets/windlight/presets/analu-outdoor-night.xml",
    "app/src/main/assets/windlight/presets/analu-shadows.xml",
    "app/src/main/assets/windlight/presets/analu-studio-gillian.xml",
    "app/src/main/assets/windlight/presets/analu-studio1.xml",
    "app/src/main/assets/windlight/presets/euphoria-plum-sunset.xml",
    "app/src/main/assets/windlight/presets/euphoria-sunset1.xml",
    "app/src/main/assets/windlight/presets/nams-optimal-skin-prim.xml",
    "app/src/main/assets/windlight/presets/nams-optimal-skin1.xml",
    "app/src/main/assets/windlight/presets/nams-optimal-skin2.xml",
    "app/src/main/assets/windlight/presets/ss-midday.xml",
    "app/src/main/assets/windlight/presets/strawberrysingh-headshots.xml",
    "app/src/main/assets/windlight/presets/tor-my-noon.xml",
]
for a in add:
    if a not in names:
        names.append(a)
names.sort()
# Every entry must exist in the tree (catches stale
# 9.65-list entries for files deleted in 9.66).
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.66-source.zip")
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
