#!/usr/bin/env python3
"""BUILD 9.69 trimmed source zip: 9.68 zip entry list
(refreshed from the tree) + series-182 scripts/test/
symbols/merged/testroot props and the 9.69 sources.
merged-181.zip superseded by merged-182.zip and
dropped. Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.68-source.zip"))
drop = {"build-tools/merged-181.zip"}
names = [n for n in prev.namelist() if n not in drop]
add = ['build-tools/Build969SeamsTest.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/common/ProfileCards.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/windlight/EnvironmentManager.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/windlight/WindlightPreset.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/https/LLSDXMLRequest.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/common/ImageAssetView.java', 'app/src/main/java/com/lumiyaviewer/lumiya/render/WorldViewRenderer.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/users/ParcelData.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/modules/SLMinimap.java', 'app/src/main/java/com/lumiyaviewer/lumiya/render/shaders/SkyProgram.java', 'app/src/main/java/com/lumiyaviewer/lumiya/render/WindlightSky.java', 'app/src/main/java/com/lumiyaviewer/lumiya/render/BasicSky.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/common/WindlightDialog.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/profiles/UserPicksProfileTab.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/profiles/UserMainProfileTab.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/profiles/UserFirstLifeProfileTab.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/profiles/UserPickFragment.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/profiles/GroupMainProfileTab.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/chat/profiles/ParcelPropertiesFragment.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/search/ClassifiedInfoFragment.java', 'app/src/main/res/layout/profile_pick_list_item.xml', 'app/src/main/res/layout/user_pick.xml', 'app/src/main/assets/shaders/sky.fsh', 'app/src/main/assets/shaders/sky_no_clouds.fsh', 'app/src/main/java/com/lumiyaviewer/lumiya/databinding/UserPickBinding.java', 'build-tools/assemble-182.py', 'build-tools/compile-182.sh', 'build-tools/compile-tests-182.sh', 'build-tools/d8-182.sh', 'build-tools/gen-r-182.py', 'build-tools/link-182.sh', 'build-tools/make-classes-jar-182.py', 'build-tools/make-merged-182.py', 'build-tools/make-source-zip-182.py', 'build-tools/run-tests-182.sh', 'build-tools/manifest-182.xml', 'build-tools/merged-182.zip', 'build-tools/robo-cp-182.txt', 'build-tools/stable-ids-182.txt', 'build-tools/symbols-182.txt', 'build-tools/testroot-182/com/android/tools/test_config.properties']
for a in add:
    if a not in names:
        names.append(a)
names.sort()
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.69-source.zip")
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
