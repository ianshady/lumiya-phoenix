#!/bin/bash
# Build 7.6 (series 90): aapt2 link of merged-90 compiled resources +
# manifest-50, stamped 139 / "7.6" at link time (the manifest carries
# no version attrs). merged-90.zip is merged-84.zip with exactly one
# entry delta: xml_preferences_3d_perf.xml.flat recompiled from the
# F2-flipped preferences XML (gl_materials defaultValue true->false).
# A defaultValue change names no new symbol, so the symbol table
# must be IDENTICAL to series-71's (asserted below).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-90.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 139 --version-name 7.6 \
  --output-text-symbols symbols-90.txt \
  merged-90.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-71.txt"), (new, "symbols-90.txt")):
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
print("symbols identical to series-71 (default-only resource change): OK")
PYEOF
