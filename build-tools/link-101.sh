#!/bin/bash
# Build 8.6-diag (series 101): aapt2 link, stamped 153 /
# "8.6-diag". Resources unchanged from series 100 (merged-96.zip,
# manifest-50.xml, stable-ids-95.txt); the symbol check asserts
# symbols-101 == symbols-100 exactly (zero missing, zero changed,
# zero added) -- 8.6 touches no resources.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-101.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 153 --version-name 8.6-diag \
  --stable-ids stable-ids-95.txt \
  --output-text-symbols symbols-101.txt \
  merged-96.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-100.txt"), (new, "symbols-101.txt")):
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
expected = []
assert not missing and not changed and added == expected, "SYMBOL DRIFT"
print("symbols: identical to 8.5-diag (series 100): OK")
PYEOF
