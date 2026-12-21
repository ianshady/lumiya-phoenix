#!/bin/bash
# Build 9.89 (series 210): aapt2 link, vc263 / vn9.89 (installs over 9.86 vc260).
# No resource changes: merged-209 reused, symbols must match 207 exactly.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-210.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 263 --version-name 9.89 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-210.txt \
  merged-209.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
diff symbols-209.txt symbols-210.txt && echo "symbols: 9.89 vs 9.86 identical: OK"
