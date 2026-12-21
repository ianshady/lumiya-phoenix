#!/usr/bin/env python3
"""BUILD 9.85 trimmed source zip: 9.84 entry list refreshed
from tree + series-206 scripts/symbols + Build985SeamsTest.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.84-source.zip"))
names = list(prev.namelist())
add = [
    "build-tools/Build985SeamsTest.java",
    "build-tools/assemble-206.py",
    "build-tools/compile-206.sh",
    "build-tools/compile-tests-206.sh",
    "build-tools/d8-206.sh",
    "build-tools/link-206.sh",
    "build-tools/make-classes-jar-206.py",
    "build-tools/make-source-zip-206.py",
    "build-tools/run-tests-206.sh",
    "build-tools/robo-cp-206.txt",
    "build-tools/symbols-206.txt",
    "build-tools/testroot-206/com/android/tools/test_config.properties",
    "app/src/main/cpp/zerofg_presenter.cpp",
    "app/src/main/cpp/zerofg_presenter.h",
    "app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so",
    "app/src/main/java/com/lumiyaviewer/lumiya/zerofg/ZeroFgPresenter.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/render/ZeroFgFrameSink.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/ui/render/ZeroFgPresenterController.java",
    "build-tools/build-native-206.sh",
]
# BUILD 9.85 vendored ZeroFG v1.3.0 (Apache-2.0) tree
for root, dirs, files in os.walk(os.path.join(PROJ, "app/src/main/cpp/zerofg")):
    for f in files:
        add.append(os.path.relpath(os.path.join(root, f), PROJ))
for a in add:
    if a not in names:
        names.append(a)
names = sorted(set(names))
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.85-source.zip")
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
