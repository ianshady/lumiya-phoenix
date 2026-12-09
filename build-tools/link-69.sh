#!/bin/bash
# Build 60 (series 69): aapt2 link of the merged-50 compiled
# resources + manifest-50, stamped 104 / "60" at link time (the
# manifest carries no version attrs).
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-69.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 104 --version-name 60 \
  merged-50.zip
echo "aapt2 link exit:$?"
