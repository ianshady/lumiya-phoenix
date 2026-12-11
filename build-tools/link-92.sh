#!/bin/bash
# Build 7.7 (series 92): aapt2 link of merged-92 compiled resources +
# manifest-50, stamped 141 / "7.7" at link time (the manifest carries
# no version attrs). merged-92.zip is a byte copy of merged-90.zip:
# build 7.7 changes no resources (the invBind re-anchor is Java
# only), so the symbol table must be IDENTICAL to series-71's
# (asserted below).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-92.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 141 --version-name 7.7 \
  --output-text-symbols symbols-92.txt \
  merged-92.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-71.txt"), (new, "symbols-92.txt")):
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
