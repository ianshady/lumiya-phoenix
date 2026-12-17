#!/bin/bash
# Build 9.58 (series 171): aapt2 link, stamped 223 / "9.58".
# merged-171 = merged-170 + search fragment/item layout
# flats + load-more/event-info layouts + search958
# strings flat. With --stable-ids every 9.57
# symbol must keep its ID; additions only.
# stable-ids-171 = stable-ids-170 + pins for the seven
# id/friend_perm* ids (9.57 additions postdating the
# stable-ids file), which would otherwise drift when
# new ids are appended.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-171.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-171.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 223 --version-name 9.58 \
  --stable-ids stable-ids-171.txt \
  --output-text-symbols symbols-171.txt \
  merged-171.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-170.txt"), (new, "symbols-171.txt")):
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
print("symbols: 170 set unchanged + 9.58 additions only: OK")
PYEOF
