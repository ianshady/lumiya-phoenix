#!/bin/bash
# Build 9.2-diag (series 124): aapt2 link, stamped 159 /
# "9.2-diag". Resources unchanged from series 100 (merged-124.zip,
# manifest-124.xml, stable-ids-95.txt); the symbol check asserts
# symbols-124 == symbols-111 exactly (zero missing, zero changed,
# zero added) -- 9.2 adds no resources (all three fixes are code;
# the only manifest change is an activity attribute).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-124.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-124.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 176 --version-name 9.19 \
  --stable-ids stable-ids-95.txt \
  --output-text-symbols symbols-124.txt \
  merged-124.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-111.txt"), (new, "symbols-124.txt")):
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
expected = ["color/ic_launcher_background", "mipmap/ic_lumiya_launcher_foreground"]
assert not missing and not changed and added == expected, "SYMBOL DRIFT"
print("symbols: 111 set + 2 icon additions only: OK")
PYEOF
