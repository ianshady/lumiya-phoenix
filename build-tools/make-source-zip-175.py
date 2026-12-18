#!/usr/bin/env python3
"""BUILD 9.62 trimmed source zip: 9.61 zip entry list
(refreshed from the tree) + series-175 scripts/test/
symbols/merged/testroot props. Build intermediates
(classes, dex, apks, logs, gen-*, flats) excluded;
0 .jks asserted."""
import os, zipfile
PROJ=os.path.expanduser("~/workspace/lumiya-port-line")
prev=zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.61-source.zip"))
names=[n for n in prev.namelist()
       if n != "build-tools/merged-174.zip"]  # superseded
       # by merged-175.zip, as in prior series zips
add=[
 "build-tools/Build962SeamsTest.java",
 "build-tools/Build960SeamsTest.java",
 "build-tools/Build959SeamsTest.java",
 "build-tools/Build958SeamsTest.java",
 "build-tools/assemble-175.py",
 "build-tools/compile-175.sh",
 "build-tools/compile-tests-175.sh",
 "build-tools/d8-175.sh",
 "build-tools/gen-r-175.py",
 "build-tools/link-175.sh",
 "build-tools/make-classes-jar-175.py",
 "build-tools/make-merged-175.py",
 "build-tools/make-source-zip-175.py",
 "build-tools/manifest-175.xml",
 "build-tools/merged-175.zip",
 "build-tools/merged-res-174/values/search958_values.xml",
 "build-tools/merged-res-174/values/profile960_values.xml",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/common/ProfileImageViewer.java",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/common/ProfileTextExpander.java",
 "app/src/main/res/layout/profile_pick_list_item.xml",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/search/SearchCategoryState.java",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/search/EventInfoFragment.java",
 "app/src/main/res/layout/search_load_more_item.xml",
 "app/src/main/res/layout/event_info.xml",
 "build-tools/robo-cp-175.txt",
 "build-tools/robo-cp-175shape.txt",
 "build-tools/run-tests-175.sh",
 "build-tools/run-tests-175shape.sh",
 "build-tools/stable-ids-175.txt",
 "build-tools/symbols-175.txt",
 "build-tools/testroot-175/com/android/tools/test_config.properties",
 "build-tools/testroot-175shape/com/android/tools/test_config.properties",
]
for a in add:
    if a not in names:
        names.append(a)
names.sort()
out=os.path.expanduser("~/workspace/lumiya-build9.62-source.zip")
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
