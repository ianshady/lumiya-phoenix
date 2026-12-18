#!/bin/bash
# Build 9.60 (series 173): aapt2 link, stamped 226 / "9.60".
# merged-173 = merged-172 + search fragment/item layout
# flats + load-more/event-info layouts + search958
# strings flat. With --stable-ids every 9.59
# symbol must keep its ID; additions only.
# stable-ids-173 = stable-ids-172 + pins for the seven
# id/friend_perm* ids (9.59 additions postdating the
# stable-ids file), which would otherwise drift when
# new ids are appended.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-173.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-173.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 226 --version-name 9.60 \
  --stable-ids stable-ids-173.txt \
  --output-text-symbols symbols-173.txt \
  merged-173.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-172.txt"), (new, "symbols-173.txt")):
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
allowed = ("profile_", "Profile", "layout/profile_pick_list_item")
bad = [k for k in added
       if not any(a in k for a in allowed)]
print("unexpected additions:", bad)
assert not bad
print("symbols: 172 set unchanged + 9.60 additions only: OK")
PYEOF
