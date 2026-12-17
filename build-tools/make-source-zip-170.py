#!/usr/bin/env python3
"""BUILD 9.57 trimmed source zip: 9.56 zip entry list
(refreshed from the tree) + series-170 scripts/test/
symbols/merged/testroot props. Build intermediates
(classes, dex, apks, logs, gen-*, flats) excluded;
0 .jks asserted."""
import os, zipfile
PROJ=os.path.expanduser("~/workspace/lumiya-port-line")
prev=zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.56-source.zip"))
names=[n for n in prev.namelist()
       if n != "build-tools/merged-169.zip"]  # superseded
       # by merged-170.zip, as in prior series zips
add=[
 "build-tools/Build957SeamsTest.java",
 "build-tools/assemble-170.py",
 "build-tools/compile-170.sh",
 "build-tools/compile-tests-170.sh",
 "build-tools/d8-170.sh",
 "build-tools/gen-r-170.py",
 "build-tools/link-170.sh",
 "build-tools/make-classes-jar-170.py",
 "build-tools/make-merged-170.py",
 "build-tools/make-source-zip-170.py",
 "build-tools/manifest-170.xml",
 "build-tools/merged-170.zip",
 "build-tools/merged-res-170/values/friend957_values.xml",
 "build-tools/robo-cp-170.txt",
 "build-tools/robo-cp-170shape.txt",
 "build-tools/run-tests-170.sh",
 "build-tools/run-tests-170shape.sh",
 "build-tools/stable-ids-170.txt",
 "build-tools/symbols-170.txt",
 "build-tools/testroot-170/com/android/tools/test_config.properties",
 "build-tools/testroot-170shape/com/android/tools/test_config.properties",
]
for a in add:
    if a not in names:
        names.append(a)
names.sort()
out=os.path.expanduser("~/workspace/lumiya-build9.57-source.zip")
with zipfile.ZipFile(out,"w",zipfile.ZIP_DEFLATED) as z:
    for n in names:
        assert not n.endswith(".jks"), n
        z.write(os.path.join(PROJ,n),n)
z=zipfile.ZipFile(out)
bad=z.testzip()
print("entries",len(z.namelist()),"testzip",bad,
      "jks",[n for n in z.namelist() if n.endswith(".jks")],
      "size",os.path.getsize(out))
assert bad is None
