#!/bin/bash
# Series 69 pipeline-identity validation: same link as link-69.sh
# but stamped 100 / "56" (build 56's stamp) so the produced base APK
# can be CRC-compared against build 56's base-66.apk.
cd $HOME/workspace/lumiya-port-line/build-tools
SDK=$HOME/workspace/tools/android-sdk
$SDK/build-tools/34.0.0/aapt2 link -o base-69val.apk \
  -I $SDK/platforms/android-34/android.jar \
  --manifest manifest-50.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 100 --version-name 56 \
  merged-50.zip
echo "aapt2 link exit:$?"
