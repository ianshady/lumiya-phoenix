#!/bin/bash
# Build 9.90 (series 211): aapt2 link, vc263 / vn9.90 (installs over 9.86 vc260).
# No resource changes: merged-209 reused, symbols must match 207 exactly.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-211.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 264 --version-name 9.90 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-211.txt \
  merged-209.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
diff symbols-210.txt symbols-211.txt && echo "symbols: 9.90 vs 9.86 identical: OK"
