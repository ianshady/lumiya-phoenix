#!/bin/bash
# Build 9.63 (series 176): aapt2 link, stamped 229 / "9.63".
# stable-ids-176 pins every 9.62 symbol ID (generated from
# symbols-175). Expected symbol delta: removed = four
# expand-button ids + profile_read_more/less; added =
# search ids/strings/layout. No retained symbol may move.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-176.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-176.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 229 --version-name 9.63 \
  --stable-ids stable-ids-176.txt \
  --output-text-symbols symbols-176.txt \
  merged-176.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-175.txt"), (new, "symbols-176.txt")):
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
expected_missing = sorted([
    "id/about_expand_button", "id/notes_expand_button",
    "id/pick_expand_button", "id/charter_expand_button",
    "string/profile_read_more", "string/profile_read_less"])
assert missing == expected_missing, missing
assert not changed, changed
print("symbols: retained IDs pinned, removals as expected: OK")
PYEOF
