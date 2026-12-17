#!/bin/bash
# Build 9.56 (series 169): aapt2 link, stamped 221 / "9.56".
# vc221 installs over clean 9.52 (vc217).
# merged-169 = merged-165 copy (no resource
# added/removed); stable-ids-169 =
# stable-ids-165; symbol set must be identical to 166.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-169.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-169.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 221 --version-name 9.56 \
  --stable-ids stable-ids-169.txt \
  --output-text-symbols symbols-169.txt \
  merged-169.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
cmp symbols-168.txt symbols-169.txt && echo "symbols identical to 168: OK"
