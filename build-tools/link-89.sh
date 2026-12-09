#!/bin/bash
# Build 63 (series 79): aapt2 link of merged-79 compiled resources +
# manifest-50, stamped 122 / "64" at link time (the manifest carries
# no version attrs). merged-84.zip is byte-identical to merged-71.zip:
# build 63 changes no resources, so the symbol table must be
# IDENTICAL to series-71's (purely additive with zero additions --
# asserted below).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-89.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 138 --version-name 7.5-diag2 \
  --output-text-symbols symbols-89.txt \
  merged-84.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-71.txt"), (new, "symbols-89.txt")):
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] in ("int", "int[]"):
            dest[p[1] + "/" + p[2]] = line.strip()
missing = [k for k in old if k not in new]
changed = [k for k in old if k in new and old[k] != new[k]]
added = [k for k in new if k not in old]
print("symbols: old", len(old), "new", len(new))
print("missing:", missing)
print("changed:", changed)
print("added:", sorted(added))
assert not missing and not changed and not added, "SYMBOL DRIFT"
print("symbols identical to series-71 (no resource change): OK")
PYEOF
