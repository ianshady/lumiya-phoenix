# Build 9.86 (series 207): aapt2 link, vc260 / vn9.86 (installs over 9.85 vc259).
# merged-207 = merged-206 + 9-z multiplier arrays + perf xml recompiled.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-207.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 260 --version-name 9.86 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-207.txt \
  merged-207.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-206.txt"), (new, "symbols-207.txt")):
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
expected = ['array/zzzzzzzzz_pref_gl_zerofg_multiplier', 'array/zzzzzzzzz_pref_gl_zerofg_multiplier_values']
assert not missing and not changed and added == expected, added
print("symbols: 9.86 vs 9.85 pinned, only multiplier arrays added: OK")
PYEOF
