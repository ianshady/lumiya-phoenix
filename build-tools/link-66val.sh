#!/bin/bash
# Build 49 (series 59): aapt2 link of the merged-50 compiled
# resources + manifest-50, stamped 93 / "49" at link time (the
# manifest carries no version attrs). Validated 2026-12-06: this
# invocation at stamp 92/"48" reproduces build 48's base-58.apk
# bit-for-bit (1,824/1,824 entry CRCs).
cd $HOME/workspace/lumiya-build56-clean-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-66val.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 99 --version-name 55 \
  merged-50.zip
echo "aapt2 link exit:$?"
