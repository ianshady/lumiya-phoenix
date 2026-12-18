# Build 9.68 (series 181): aapt2 link, stamped 234 / "9.68".
# No resource change: merged-181 = merged-180; symbols
# must be identical to 9.67.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-181.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-181.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 234 --version-name 9.68 \
  --stable-ids stable-ids-181.txt \
  --output-text-symbols symbols-181.txt \
  merged-181.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-180.txt"), (new, "symbols-181.txt")):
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
assert not missing and not changed and not added, added
print("symbols: identical to 9.67: OK")
PYEOF
