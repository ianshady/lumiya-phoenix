# Build 9.81 (series 199): aapt2 link, stamped 251 / "9.81".
# Avatar physics settings: merged-195 (preferences_3d + physics977 values), symbols = 9.76 + 2 strength arrays.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-199.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 252 --version-name 9.81 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-199.txt \
  merged-195.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-195.txt"), (new, "symbols-199.txt")):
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
expected = []
assert not missing and not changed and added == expected, added
print("symbols: 9.81 series195 pinned, none added: OK")
PYEOF
