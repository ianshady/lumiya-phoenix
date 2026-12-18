#!/bin/bash
# Build 9.61 (series 174): aapt2 link, stamped 227 / "9.61".
# merged-174 = merged-173 + search fragment/item layout
# flats + load-more/event-info layouts + search958
# strings flat. With --stable-ids every 9.60
# symbol must keep its ID; additions only.
# stable-ids-174 = stable-ids-173 + pins for the seven
# id/friend_perm* ids (9.60 additions postdating the
# stable-ids file), which would otherwise drift when
# new ids are appended.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-174.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-174.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 227 --version-name 9.61 \
  --stable-ids stable-ids-174.txt \
  --output-text-symbols symbols-174.txt \
  merged-174.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-173.txt"), (new, "symbols-174.txt")):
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
allowed = ("profile_", "Profile", "expand_button")
bad = [k for k in added
       if not any(a in k for a in allowed)]
print("unexpected additions:", bad)
assert not bad
print("symbols: 172 set unchanged + 9.61 additions only: OK")
PYEOF
