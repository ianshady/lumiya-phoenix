#!/usr/bin/env python3
"""BUILD 9.84 trimmed source zip: 9.83 entry list refreshed
from tree + series-205 scripts/symbols + Build984SeamsTest.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.83-source.zip"))
names = list(prev.namelist())
add = [
    "build-tools/Build984SeamsTest.java",
    "build-tools/assemble-205.py",
    "build-tools/compile-205.sh",
    "build-tools/compile-tests-205.sh",
    "build-tools/d8-205.sh",
    "build-tools/link-205.sh",
    "build-tools/make-classes-jar-205.py",
    "build-tools/make-source-zip-205.py",
    "build-tools/run-tests-205.sh",
    "build-tools/robo-cp-205.txt",
    "build-tools/symbols-205.txt",
    "build-tools/testroot-205/com/android/tools/test_config.properties",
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
out = os.path.expanduser("~/workspace/lumiya-build9.84-source.zip")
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
