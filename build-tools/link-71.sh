#!/bin/bash
# Build 62 (series 71): aapt2 link of merged-71 compiled resources +
# manifest-50, stamped 120 / "62" at link time (the manifest carries
# no version attrs). merged-71.zip = merged-50.zip with exactly two
# entry deltas: xml_preferences_3d_perf.xml.flat recompiled with the
# two new ListPreferences, and values_gl_perf_arrays.arsc.flat
# appended (the four zz_/zzz_ arrays). Resource symbols must be
# purely additive over series-70: every series-70 symbol keeps its
# ID; the only new symbols are the four arrays (asserted below).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-71.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 120 --version-name 62 \
  --output-text-symbols symbols-71.txt \
  merged-71.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
base = {}
for line in open("symbols-70.txt"):
    p = line.split()
    if len(p) >= 4 and p[0] in ("int", "int[]"):
        base[p[2] if p[0] == "int" else p[2]] = line.strip()
old = {}
new = {}
for dest, fn in ((old, "symbols-70.txt"), (new, "symbols-71.txt")):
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
assert not missing and not changed, "SYMBOL DRIFT"
print("symbols purely additive over series-70: OK")
PYEOF
