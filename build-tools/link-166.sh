#!/bin/bash
# Build 9.53 (series 166): aapt2 link, stamped 218 / "9.53".
# vc218 installs over clean 9.52 (vc217).
# merged-166 = merged-165 copy (no resource
# added/removed); stable-ids-166 =
# stable-ids-165; symbol set must be identical to 165.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-166.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-166.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 218 --version-name 9.53 \
  --stable-ids stable-ids-166.txt \
  --output-text-symbols symbols-166.txt \
  merged-166.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
cmp symbols-165.txt symbols-166.txt && echo "symbols identical to 165: OK"
