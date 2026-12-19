# Build 9.69 (series 182): aapt2 link, stamped 234 / "9.69".
# No resource change: merged-182 = merged-180; symbols
# must be identical to 9.67.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-182.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-182.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 235 --version-name 9.69 \
  --stable-ids stable-ids-182.txt \
  --output-text-symbols symbols-182.txt \
  merged-182.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-181.txt"), (new, "symbols-182.txt")):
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
expected = sorted(["id/pick_thumbnail", "id/pick_description_card_view"])
assert not missing and not changed and added == expected, added
print("symbols: 9.68 pinned + 2 pick ids: OK")
PYEOF
