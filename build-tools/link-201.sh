# Build 9.82 (series 201): aapt2 link, vc254 / vn9.82 (installs over 9.81-diag vc253).
# merged-201 = merged-195 with preferences_3d_perf recompiled (ZeroFG toggle, literal strings, no new symbols).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-201.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 254 --version-name 9.82 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-201.txt \
  merged-201.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-199.txt"), (new, "symbols-201.txt")):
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
print("symbols: 9.82 vs 9.81 pinned, none added: OK")
PYEOF
