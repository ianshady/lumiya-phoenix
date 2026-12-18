#!/usr/bin/env python3
"""BUILD 9.68 trimmed source zip: 9.67 zip entry list
(refreshed from the tree) + series-181 scripts/test/
symbols/merged/testroot props and the Privacy picker
sources. merged-180.zip superseded by merged-181.zip
and dropped. Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.67-source.zip"))
drop = {"build-tools/merged-180.zip"}
names = [n for n in prev.namelist() if n not in drop]
add = ['build-tools/Build968PrivacyFriendsTest.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/settings/PrivacyAlarm.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/settings/SettingsFragment.java', 'build-tools/assemble-181.py', 'build-tools/compile-181.sh', 'build-tools/compile-tests-181.sh', 'build-tools/d8-181.sh', 'build-tools/gen-r-181.py', 'build-tools/link-181.sh', 'build-tools/make-classes-jar-181.py', 'build-tools/make-merged-181.py', 'build-tools/make-source-zip-181.py', 'build-tools/run-tests-181.sh', 'build-tools/manifest-181.xml', 'build-tools/merged-181.zip', 'build-tools/robo-cp-181.txt', 'build-tools/stable-ids-181.txt', 'build-tools/symbols-181.txt', 'build-tools/testroot-181/com/android/tools/test_config.properties']
for a in add:
    if a not in names:
        names.append(a)
names.sort()
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.68-source.zip")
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
