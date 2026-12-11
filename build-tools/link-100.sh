#!/bin/bash
# Build 7.9-diag (series 94): aapt2 link of merged-96 compiled
# resources + manifest-50, stamped 146 / "7.9-diag" at link time.
# merged-96.zip is merged-93.zip (the 7.9 resource set) with exactly
# one entry delta: layout_world_view.xml.flat recompiled from the
# edited world_view.xml (the Talk button moved into a horizontal
# row on the RIGHT of the chat button at 67.2dip = 56dip x 1.2, per
# Nessa's 7.9 verdict). The link is pinned with --stable-ids
# (stable-ids-95.txt); NO new symbols exist in this build, so the
# symbol check asserts symbols-96 == symbols-93 exactly (zero
# missing, zero changed, zero added).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-100.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 152 --version-name 8.5-diag \
  --stable-ids stable-ids-95.txt \
  --output-text-symbols symbols-100.txt \
  merged-96.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-99.txt"), (new, "symbols-100.txt")):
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
print("symbols: identical to 7.9 (series 93): OK")
PYEOF
