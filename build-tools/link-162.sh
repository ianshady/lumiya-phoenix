#!/bin/bash
# Build 9.50 (series 162): aapt2 link, stamped 214 / "9.50".
# Shader-only change: merged-162 = merged-161 byte copy,
# stable-ids-162 = stable-ids-161; symbol set must be
# identical to 161.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-162.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-162.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 214 --version-name 9.50 \
  --stable-ids stable-ids-162.txt \
  --output-text-symbols symbols-162.txt \
  merged-162.zip
ec=$?
echo "aapt2 link exit:$ec"
if [ $ec -ne 0 ]; then exit $ec; fi
cmp symbols-161.txt symbols-162.txt && echo "symbols identical to 161: OK"
