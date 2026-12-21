#!/bin/bash
# Build 9.87 (series 208): aapt2 link, vc261 / vn9.87 (installs over 9.86 vc260).
# No resource changes: merged-207 reused, symbols must match 207 exactly.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-208.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-195.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 261 --version-name 9.87 \
  --stable-ids stable-ids-195.txt \
  --output-text-symbols symbols-208.txt \
  merged-207.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
diff symbols-207.txt symbols-208.txt && echo "symbols: 9.87 vs 9.86 identical: OK"
