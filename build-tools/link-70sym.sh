#!/bin/bash
# Baseline symbols for the series-71 additivity check: series-70's
# link (merged-50, build 61's resources) with --output-text-symbols.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-70sym.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 105 --version-name 61 \
  --output-text-symbols symbols-70.txt \
  merged-50.zip
echo "aapt2 link exit:$?"
