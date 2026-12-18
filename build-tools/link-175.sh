#!/bin/bash
# Build 9.62 (series 175): aapt2 link, stamped 228 / "9.62".
# merged-175 = merged-174 with the four hero layout flats
# replaced; no new resources, so with --stable-ids every
# 9.61 symbol must keep its ID and none may be added.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-175.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-175.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 228 --version-name 9.62 \
  --stable-ids stable-ids-175.txt \
  --output-text-symbols symbols-175.txt \
  merged-175.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-174.txt"), (new, "symbols-175.txt")):
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] in ("int", "int[]"):
            dest[p[1] + "/" + p[2]] = line.strip()
missing = [k for k in old if k not in new]
changed = [k for k in old if k in new and old[k] != new[k]]
added = sorted(k for k in new if k not in old)
print("symbols: old", len(old), "new", len(new))
print("missing:", missing); print("changed:", changed)
print("added:", added)
assert not missing and not changed and not added, "SYMBOL DRIFT"
print("symbols: identical to 9.61: OK")
PYEOF
