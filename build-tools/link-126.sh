#!/bin/bash
# Build 9.21 (series 126): aapt2 link, stamped 178 / "9.21".
# Resources unchanged from 9.19 (merged-124.zip,
# manifest-124.xml, stable-ids-95.txt); the symbol check asserts
# symbols-126 == symbols-111 plus exactly the two 9.19 icon
# additions -- 9.21 adds no resources.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-126.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-124.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 178 --version-name 9.21 \
  --stable-ids stable-ids-95.txt \
  --output-text-symbols symbols-126.txt \
  merged-124.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-111.txt"), (new, "symbols-126.txt")):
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
