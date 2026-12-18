#!/usr/bin/env python3
"""BUILD 9.67 trimmed source zip: 9.66 zip entry list
(refreshed from the tree) + series-180 scripts/tests/
symbols/merged/testroot props, Privacy sources, and
all 64 bundled Windlight preset assets. merged-179.zip
superseded by merged-180.zip and dropped.
Build intermediates excluded; 0 .jks."""
import os, zipfile
PROJ = os.path.expanduser("~/workspace/lumiya-port-line")
prev = zipfile.ZipFile(os.path.expanduser(
    "~/workspace/lumiya-build9.66-source.zip"))
drop = {"build-tools/merged-179.zip"}
names = [n for n in prev.namelist() if n not in drop]
add = ['build-tools/Build967WindlightTest.java', 'build-tools/Build967PrivacyTest.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/settings/PrivacyAlarm.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/settings/SettingsPage.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/settings/SettingsFragment.java', 'app/src/main/java/com/lumiyaviewer/lumiya/ui/common/WindlightDialog.java', 'app/src/main/java/com/lumiyaviewer/lumiya/LumiyaApp.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/modules/SLMinimap.java', 'app/src/main/java/com/lumiyaviewer/lumiya/slproto/modules/search/SLSearch.java', 'app/src/main/res/xml/preferences_privacy.xml', 'app/src/main/res/values/strings.xml', 'build-tools/merged-res-180/values/build967_values.xml', 'build-tools/assemble-180.py', 'build-tools/compile-180.sh', 'build-tools/compile-tests-180.sh', 'build-tools/d8-180.sh', 'build-tools/gen-r-180.py', 'build-tools/link-180.sh', 'build-tools/make-classes-jar-180.py', 'build-tools/make-merged-180.py', 'build-tools/make-source-zip-180.py', 'build-tools/run-tests-180.sh', 'build-tools/manifest-180.xml', 'build-tools/merged-180.zip', 'build-tools/robo-cp-180.txt', 'build-tools/stable-ids-180.txt', 'build-tools/symbols-180.txt', 'build-tools/testroot-180/com/android/tools/test_config.properties', 'app/src/main/assets/windlight/presets/alchemy-foggy-morning.xml', 'app/src/main/assets/windlight/presets/ambient-grey.xml', 'app/src/main/assets/windlight/presets/analu-caliah-whiter.xml', 'app/src/main/assets/windlight/presets/analu-caliah.xml', 'app/src/main/assets/windlight/presets/analu-default1.xml', 'app/src/main/assets/windlight/presets/analu-neutral.xml', 'app/src/main/assets/windlight/presets/analu-outdoor-city-weirdlights.xml', 'app/src/main/assets/windlight/presets/analu-outdoor-city.xml', 'app/src/main/assets/windlight/presets/analu-outdoor-night.xml', 'app/src/main/assets/windlight/presets/analu-shadows.xml', 'app/src/main/assets/windlight/presets/analu-studio-gillian.xml', 'app/src/main/assets/windlight/presets/analu-studio1.xml', 'app/src/main/assets/windlight/presets/analu-studio2.xml', 'app/src/main/assets/windlight/presets/analu-studio3.xml', 'app/src/main/assets/windlight/presets/analu-studio5.xml', 'app/src/main/assets/windlight/presets/anime-12pm.xml', 'app/src/main/assets/windlight/presets/annan-adored-optimal-skin.xml', 'app/src/main/assets/windlight/presets/avataropt.xml', 'app/src/main/assets/windlight/presets/blue-midday.xml', 'app/src/main/assets/windlight/presets/calwl.xml', 'app/src/main/assets/windlight/presets/cb-rouge-1.xml', 'app/src/main/assets/windlight/presets/coastal-afternoon.xml', 'app/src/main/assets/windlight/presets/coastal-sunset.xml', 'app/src/main/assets/windlight/presets/desert-sunset.xml', 'app/src/main/assets/windlight/presets/euphoria-monochrome.xml', 'app/src/main/assets/windlight/presets/euphoria-natural-high.xml', 'app/src/main/assets/windlight/presets/euphoria-plum-sunset.xml', 'app/src/main/assets/windlight/presets/euphoria-sunset1.xml', 'app/src/main/assets/windlight/presets/euphoria-sunset2.xml', 'app/src/main/assets/windlight/presets/fine-day.xml', 'app/src/main/assets/windlight/presets/fluffy-big-clouds.xml', 'app/src/main/assets/windlight/presets/foggy.xml', 'app/src/main/assets/windlight/presets/jeans-gothic-moon-01.xml', 'app/src/main/assets/windlight/presets/magic-hour.xml', 'app/src/main/assets/windlight/presets/midday-2.xml', 'app/src/main/assets/windlight/presets/midnight.xml', 'app/src/main/assets/windlight/presets/nacons-natural-noon.xml', 'app/src/main/assets/windlight/presets/nacons-natural-sunset-a.xml', 'app/src/main/assets/windlight/presets/nams-optimal-skin-prim.xml', 'app/src/main/assets/windlight/presets/nams-optimal-skin1.xml', 'app/src/main/assets/windlight/presets/nams-optimal-skin2.xml', 'app/src/main/assets/windlight/presets/nb-aftermath-0000.xml', 'app/src/main/assets/windlight/presets/night.xml', 'app/src/main/assets/windlight/presets/purple.xml', 'app/src/main/assets/windlight/presets/raymonds-day.xml', 'app/src/main/assets/windlight/presets/silent-hill.xml', 'app/src/main/assets/windlight/presets/ss-atmospheric-1200-cloudy.xml', 'app/src/main/assets/windlight/presets/ss-midday.xml', 'app/src/main/assets/windlight/presets/strawberrysingh-closeups.xml', 'app/src/main/assets/windlight/presets/strawberrysingh-headshots.xml', 'app/src/main/assets/windlight/presets/studio-light.xml', 'app/src/main/assets/windlight/presets/sunrise.xml', 'app/src/main/assets/windlight/presets/sunset-pink-paulina.xml', 'app/src/main/assets/windlight/presets/sunset.xml', 'app/src/main/assets/windlight/presets/synthwave.xml', 'app/src/main/assets/windlight/presets/tor-foggy-golden-glow.xml', 'app/src/main/assets/windlight/presets/tor-midday-cheery-cyan.xml', 'app/src/main/assets/windlight/presets/tor-midday-maldives.xml', 'app/src/main/assets/windlight/presets/tor-my-noon.xml', 'app/src/main/assets/windlight/presets/tor-night-brighter.xml', 'app/src/main/assets/windlight/presets/tor-night-moony.xml', 'app/src/main/assets/windlight/presets/tor-night-nocturne.xml', 'app/src/main/assets/windlight/presets/tor-sunrise-fine-scottish-day.xml', 'app/src/main/assets/windlight/presets/tor-sunset-bangko1.xml']
for a in add:
    if a not in names:
        names.append(a)
names.sort()
missing = [n for n in names
           if not os.path.exists(os.path.join(PROJ, n))]
print("missing entries:", missing)
assert not missing
out = os.path.expanduser("~/workspace/lumiya-build9.67-source.zip")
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
