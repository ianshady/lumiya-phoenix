#!/usr/bin/env python3
"""BUILD 9.58 trimmed source zip: 9.57 zip entry list
(refreshed from the tree) + series-171 scripts/test/
symbols/merged/testroot props. Build intermediates
(classes, dex, apks, logs, gen-*, flats) excluded;
0 .jks asserted."""
import os, zipfile
PROJ=os.path.expanduser("~/workspace/lumiya-port-line")
prev=zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.57-source.zip"))
names=[n for n in prev.namelist()
       if n != "build-tools/merged-170.zip"]  # superseded
       # by merged-171.zip, as in prior series zips
add=[
 "build-tools/Build958SeamsTest.java",
 "build-tools/assemble-171.py",
 "build-tools/compile-171.sh",
 "build-tools/compile-tests-171.sh",
 "build-tools/d8-171.sh",
 "build-tools/gen-r-171.py",
 "build-tools/link-171.sh",
 "build-tools/make-classes-jar-171.py",
 "build-tools/make-merged-171.py",
 "build-tools/make-source-zip-171.py",
 "build-tools/manifest-171.xml",
 "build-tools/merged-171.zip",
 "build-tools/merged-res-171/values/search958_values.xml",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/search/SearchCategoryState.java",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/search/EventInfoFragment.java",
 "app/src/main/res/layout/search_load_more_item.xml",
 "app/src/main/res/layout/event_info.xml",
 "build-tools/robo-cp-171.txt",
 "build-tools/robo-cp-171shape.txt",
 "build-tools/run-tests-171.sh",
 "build-tools/run-tests-171shape.sh",
 "build-tools/stable-ids-171.txt",
 "build-tools/symbols-171.txt",
 "build-tools/testroot-171/com/android/tools/test_config.properties",
 "build-tools/testroot-171shape/com/android/tools/test_config.properties",
]
for a in add:
    if a not in names:
        names.append(a)
names.sort()
out=os.path.expanduser("~/workspace/lumiya-build9.58-source.zip")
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
