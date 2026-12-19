#!/usr/bin/env python3
"""BUILD 9.70 trimmed source zip: 9.69 zip entry list
(refreshed from the tree) + series-185 scripts/test/
symbols/merged/testroot props and the 9.70 sources.
merged-182.zip superseded by merged-185.zip and
dropped. Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.69-source.zip"))
drop = {"build-tools/merged-182.zip"}
names = [n for n in prev.namelist() if n not in drop]
add = ['build-tools/Build970SeamsTest.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/mesh/MeshData.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/mesh/MeshJointTranslations.java', 'app/src/main/java/com/lumiyaviewer/lumiya/render/avatar/AvatarSkeleton.java', 'build-tools/assemble-185.py', 'build-tools/compile-185.sh', 'build-tools/compile-tests-185.sh', 'build-tools/d8-185.sh', 'build-tools/gen-r-185.py', 'build-tools/link-185.sh', 'build-tools/make-classes-jar-185.py', 'build-tools/make-merged-185.py', 'build-tools/make-source-zip-185.py', 'build-tools/run-tests-185.sh', 'build-tools/manifest-185.xml', 'build-tools/merged-185.zip', 'build-tools/robo-cp-185.txt', 'build-tools/stable-ids-185.txt', 'build-tools/symbols-185.txt', 'build-tools/testroot-185/com/android/tools/test_config.properties']
for a in add:
    if a not in names:
        names.append(a)
names.sort()
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.70-source.zip")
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
