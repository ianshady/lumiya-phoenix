#!/usr/bin/env python3
"""BUILD 9.82 trimmed source zip: 9.81 entry list refreshed
from tree + series-201 scripts/symbols.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.81-source.zip"))
names = list(prev.namelist())
add = [
    "build-tools/Build982SeamsTest.java",
    "build-tools/assemble-201.py",
    "build-tools/compile-201.sh",
    "build-tools/compile-tests-201.sh",
    "build-tools/d8-201.sh",
    "build-tools/link-201.sh",
    "build-tools/make-classes-jar-201.py",
    "build-tools/make-source-zip-201.py",
    "build-tools/run-tests-201.sh",
    "build-tools/robo-cp-201.txt",
    "build-tools/symbols-201.txt",
    "build-tools/testroot-201/com/android/tools/test_config.properties",
    "build-tools/build-native-201.sh",
    "build-tools/merged-201.zip",
    "app/src/main/cpp/zerofg_presenter.cpp",
    "app/src/main/cpp/zerofg_presenter.h",
    "app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so",
    "app/src/main/java/com/lumiyaviewer/lumiya/zerofg/ZeroFgPresenter.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/render/ZeroFgFrameSink.java",
    "app/src/main/java/com/lumiyaviewer/lumiya/ui/render/ZeroFgPresenterController.java",
]
for a in add:
    if a not in names:
        names.append(a)
names = sorted(set(names))
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.82-source.zip")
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
