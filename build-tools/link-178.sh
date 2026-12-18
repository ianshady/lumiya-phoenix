#!/bin/bash
# Build 9.65 (series 178): aapt2 link, stamped 231 / "9.65".
# merged-178 adds build965 values (+2 symbols), manifest
# unchanged, stable-ids-178 pins every 9.64 symbol ID
# (stable-ids-176 + 9.64 additions - removals). Symbols
# must differ from symbols-177 by exactly those 2.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-178.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-178.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 231 --version-name 9.65 \
  --stable-ids stable-ids-178.txt \
  --output-text-symbols symbols-178.txt \
  merged-178.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-177.txt"), (new, "symbols-178.txt")):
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
assert not missing and not changed and added == ["id/item_windlight", "string/nav_windlight"], added
print("symbols: 9.64 + nav_windlight/item_windlight: OK")
PYEOF
