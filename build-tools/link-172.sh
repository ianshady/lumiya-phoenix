#!/bin/bash
# Build 9.59 (series 172): aapt2 link, stamped 225 / "9.59".
# merged-172 = merged-171 + search fragment/item layout
# flats + load-more/event-info layouts + search958
# strings flat. With --stable-ids every 9.58
# symbol must keep its ID; additions only.
# stable-ids-172 = stable-ids-171 + pins for the seven
# id/friend_perm* ids (9.58 additions postdating the
# stable-ids file), which would otherwise drift when
# new ids are appended.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-172.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-172.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 225 --version-name 9.59 \
  --stable-ids stable-ids-172.txt \
  --output-text-symbols symbols-172.txt \
  merged-172.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-171.txt"), (new, "symbols-172.txt")):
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
allowed = ("search_", "radio_events", "radio_maturity_", "radiogroup_maturity",
    "result_", "event_", "layout/event_info",
    "layout/search_load_more_item", "string/searching")
bad = [k for k in added
       if not any(a in k for a in allowed)]
print("unexpected additions:", bad)
assert not bad
print("symbols: 170 set unchanged + 9.59 additions only: OK")
PYEOF
