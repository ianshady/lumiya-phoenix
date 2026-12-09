#!/bin/bash
# Series 70 pipeline-identity validation: same link as link-70.sh
# but stamped 104 / "60" (build 60's stamp) so the produced APK can
# be CRC-compared against the shipped build 60.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-70val.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 104 --version-name 60 \
  merged-50.zip
echo "aapt2 link exit:$?"
