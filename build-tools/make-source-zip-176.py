#!/usr/bin/env python3
"""BUILD 9.63 trimmed source zip: 9.62 zip entry list
(refreshed from the tree) + series-176 scripts/test/
symbols/merged/testroot props + new 9.63 sources.
ProfileTextExpander.java and merged-175.zip superseded
and dropped. Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ=os.path.expanduser("~/workspace/lumiya-port-line")
prev=zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.62-source.zip"))
drop={"build-tools/merged-175.zip",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/common/ProfileTextExpander.java"}
names=[n for n in prev.namelist() if n not in drop]
add=[
 "build-tools/Build963SeamsTest.java",
 "build-tools/assemble-176.py",
 "build-tools/compile-176.sh",
 "build-tools/compile-tests-176.sh",
 "build-tools/d8-176.sh",
 "build-tools/gen-r-176.py",
 "build-tools/link-176.sh",
 "build-tools/make-classes-jar-176.py",
 "build-tools/make-merged-176.py",
 "build-tools/make-source-zip-176.py",
 "build-tools/manifest-176.xml",
 "build-tools/merged-176.zip",
 "build-tools/merged-res-176/values/build963_values.xml",
 "build-tools/merged-res-176/values/profile960_values.xml",
 "build-tools/robo-cp-176.txt",
 "build-tools/run-tests-176.sh",
 "build-tools/stable-ids-176.txt",
 "build-tools/symbols-176.txt",
 "build-tools/testroot-176/com/android/tools/test_config.properties",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/common/ProfileTextScrollBox.java",
 "app/src/main/java/com/lumiyaviewer/lumiya/slproto/modules/AgentProfileOverlay.java",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/search/ClassifiedInfoFragment.java",
 "app/src/main/java/com/lumiyaviewer/lumiya/ui/search/SearchHistoryStore.java",
 "app/src/main/res/layout/classified_info_fragment.xml",
]
for a in add:
    if a not in names:
        names.append(a)
names.sort()
# Every entry must exist in the tree (catches stale
# 9.62-list entries for files deleted in 9.63).
missing=[n for n in names
         if not os.path.exists(os.path.join(PROJ,n))]
print("missing entries:",missing)
assert not missing
out=os.path.expanduser("~/workspace/lumiya-build9.63-source.zip")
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
