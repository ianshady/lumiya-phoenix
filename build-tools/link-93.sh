#!/bin/bash
# Build 7.9 (series 93): aapt2 link of merged-93 compiled resources +
# manifest-50, stamped 145 / "7.9" at link time.
# merged-93.zip is merged-90.zip (the published 7.8 resource set) with
# exactly one entry delta: layout_world_view.xml.flat recompiled from
# the edited world_view.xml (the Talk button next to the chat button;
# the unmodified layout recompiled from a merged-res/ dir reproduces
# merged-90's entry byte-for-byte, md5 563960612af2ea8a3a287ccf4e3e0fa3).
# The link is pinned with --stable-ids (stable-ids-93.txt, emitted
# from a baseline link of merged-90.zip) so every existing symbol
# keeps its published value; the symbol check below therefore asserts
# ZERO missing/changed and exactly ONE addition: id/button_talk.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-93.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 145 --version-name 7.9 \
  --stable-ids stable-ids-93.txt \
  --output-text-symbols symbols-93.txt \
  merged-93.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
python3 - <<'PYEOF'
old = {}
new = {}
for dest, fn in ((old, "symbols-71.txt"), (new, "symbols-93.txt")):
    for line in open(fn):
        p = line.split()
        if len(p) >= 4 and p[0] in ("int", "int[]"):
            dest[p[1] + "/" + p[2]] = line.strip()
missing = [k for k in old if k not in new]
changed = [k for k in old if k in new and old[k] != new[k]]
added = sorted(k for k in new if k not in old)
print("symbols: old", len(old), "new", len(new))
print("missing:", missing)
print("changed:", changed)
print("added:", added)
assert not missing and not changed, "SYMBOL DRIFT"
assert added == ["id/button_talk"], "UNEXPECTED SYMBOL ADDITIONS"
print("symbols: all published values stable, sole addition id/button_talk: OK")
PYEOF
