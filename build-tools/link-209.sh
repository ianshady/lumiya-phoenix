#!/bin/bash
# Build 9.88 (series 209): aapt2 link, vc262 / vn9.88 (installs over 9.86 vc260).
# No resource changes: merged-209 reused, symbols must match 207 exactly.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-209.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 262 --version-name 9.88 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-209.txt \
  merged-209.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
diff symbols-208.txt symbols-209.txt && echo "symbols: 9.88 vs 9.86 identical: OK"
