#!/bin/bash
# Build 9.64 (series 177): aapt2 link, stamped 230 / "9.64".
# No resource changes: merged-177 = merged-176, manifest
# unchanged, stable-ids-177 pins every 9.63 symbol ID
# (stable-ids-176 + 9.63 additions - removals). Symbols
# must come out identical to symbols-176.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-177.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-177.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 230 --version-name 9.64 \
  --stable-ids stable-ids-177.txt \
  --output-text-symbols symbols-177.txt \
  merged-177.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-176.txt"), (new, "symbols-177.txt")):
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
assert not missing and not changed and not added
print("symbols: identical to 9.63: OK")
PYEOF
