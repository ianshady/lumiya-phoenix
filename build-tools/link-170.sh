#!/bin/bash
# Build 9.57 (series 170): aapt2 link, stamped 222 / "9.57".
# merged-170 = merged-169 + permissions card layout flat
# + friend957 strings flat. With --stable-ids every 9.56
# symbol must keep its ID; additions only.
# stable-ids-170 = stable-ids-169 + pins for
# id/button_talk and the three id/media_* ids, which
# postdated the stable-ids file and would otherwise
# drift when new ids are appended.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-170.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-170.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 222 --version-name 9.57 \
  --stable-ids stable-ids-170.txt \
  --output-text-symbols symbols-170.txt \
  merged-170.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-169.txt"), (new, "symbols-170.txt")):
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] in ("int", "int[]"):
            dest[p[1] + "/" + p[2]] = line.strip()
missing = [k for k in old if k not in new]
changed = [k for k in old if k in new and old[k] != new[k]]
added = sorted(k for k in new if k not in old)
print("symbols: old", len(old), "new", len(new))
print("missing:", missing); print("changed:", changed)
print("added:", len(added))
for k in added: print("  +", k)
assert not missing and not changed, "SYMBOL DRIFT"
bad = [k for k in added if "friend_perm" not in k]
print("non-friend-perm additions:", bad)
assert not bad
print("symbols: 169 set unchanged + 9.57 additions only: OK")
PYEOF
