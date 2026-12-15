#!/bin/bash
# Build 9.40 (series 152): aapt2 link, stamped 204 / "9.40".
# Resources unchanged: merged-152.zip = merged-151.zip with inventory_menu flat
# recompiled (original sort item removed); other resources verbatim.
# Symbol check: symbols-152 == symbols-111 + 2 icon additions
# + exactly the 2 frame-cap arrays; nothing missing/changed.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-152.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-124.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 204 --version-name 9.40 \
  --stable-ids stable-ids-95.txt \
  --output-text-symbols symbols-152.txt \
  merged-152.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-111.txt"), (new, "symbols-152.txt")):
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
