#!/bin/bash
# Build 9.66 (series 179): aapt2 link, stamped 231 / "9.66".
# merged-179 adds build965 values (+2 symbols), manifest
# unchanged, stable-ids-179 pins every 9.64 symbol ID
# (stable-ids-176 + 9.64 additions - removals). Symbols
# must differ from symbols-177 by exactly those 2.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-179.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-179.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 232 --version-name 9.66 \
  --stable-ids stable-ids-179.txt \
  --output-text-symbols symbols-179.txt \
  merged-179.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-178.txt"), (new, "symbols-179.txt")):
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] in ("int", "int[]"):
            dest[p[1] + "/" + p[2]] = line.strip()
missing = sorted(k for k in old if k not in new)
changed = [k for k in old if k in new and old[k] != new[k]]
added = sorted(k for k in new if k not in old)
print("symbols: old", len(old), "new", len(new))
print("missing:", missing); print("changed:", changed)
print("added:", added)
assert not missing and not changed and added == [], added
print("symbols: identical to 9.65: OK")
PYEOF
