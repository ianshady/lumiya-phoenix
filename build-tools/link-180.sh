# Build 9.67 (series 180): aapt2 link, stamped 233 / "9.67".
# merged-180 adds the Privacy page/strings; stable ids pin
# every 9.66 symbol, exactly 10 new symbols expected.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-180.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-180.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 233 --version-name 9.67 \
  --stable-ids stable-ids-180.txt \
  --output-text-symbols symbols-180.txt \
  merged-180.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}; new = {}
for dest, fn in ((old, "symbols-179.txt"), (new, "symbols-180.txt")):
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
expected = sorted(["string/prefs_category_privacy",
 "string/pref_privacy_alarm_enabled",
 "string/pref_privacy_alarm_enabled_summary",
 "string/pref_privacy_alarm_sound",
 "string/pref_privacy_alarm_sound_summary",
 "string/pref_privacy_alarm_add",
 "string/pref_privacy_alarm_add_summary",
 "string/pref_privacy_alarm_list",
 "string/pref_privacy_alarm_list_summary",
 "xml/preferences_privacy"])
assert not missing and not changed and added == expected, added
print("symbols: 9.66 pinned + Privacy additions: OK")
PYEOF
