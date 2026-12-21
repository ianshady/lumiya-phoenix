# Build 9.85 (series 206): aapt2 link, vc259 / vn9.85 (installs over 9.84 vc258).
# merged-206 = merged-201 with preferences_3d_perf recompiled (generation toggle, literal strings, no new symbols).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-206.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 259 --version-name 9.85 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-206.txt \
  merged-206.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-205.txt"), (new, "symbols-206.txt")):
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
print("symbols: 9.85 vs 9.84 pinned, none added: OK")
PYEOF
