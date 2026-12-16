#!/bin/bash
# Build 9.47 (series 159): aapt2 link, stamped 211 / "9.47".
# No resource changes in 9.47: merged-159.zip is merged-158.zip
# carried over byte-identical.
# Resources: merged-159.zip = merged-157 with only
# xml_preferences_3d.xml.flat and
# xml_preferences_3d_perf.xml.flat recompiled (9.47
# settings tidy + FPS toggle; literal titles/keys,
# no new resource IDs).
# Symbol check: symbols-152 == symbols-111 + 2 icon additions
# + exactly the 2 frame-cap arrays; nothing missing/changed.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-159.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-124.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 211 --version-name 9.47 \
  --stable-ids stable-ids-95.txt \
  --output-text-symbols symbols-159.txt \
  merged-159.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-111.txt"), (new, "symbols-159.txt")):
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] in ("int", "int[]"):
            dest[p[1] + "/" + p[2]] = line.strip()
missing = [k for k in old if k not in new]
changed = [k for k in old if k in new and old[k] != new[k]]
added = sorted(k for k in new if k not in old)
print("symbols: old", len(old), "new", len(new))
print("missing:", missing)
print("changed:", changed)
print("added:", added)
expected = ["array/zzzz_pref_gl_frame_cap", "array/zzzz_pref_gl_frame_cap_values",
            "color/ic_launcher_background", "mipmap/ic_lumiya_launcher_foreground"]
assert not missing and not changed and added == expected, "SYMBOL DRIFT"
print("symbols: 111 set + 2 icon + 2 frame-cap arrays only: OK")
PYEOF
