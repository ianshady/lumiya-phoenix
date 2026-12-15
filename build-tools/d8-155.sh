#!/bin/bash
# Build 9.43 (series 155): D8 over classes-155.jar plus the
# dependency jars as program input, standalone r8.jar, --min-api 26,
# no --lib. Same invocation as d8-66.sh (which reproduces build 56's
# shipped dex bit-for-bit from the build-56 tree).
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
W=$HOME/workspace/lumiya-rebuild-work
rm -rf dex-155; mkdir -p dex-155
$JDK/java -cp $W/r8.jar com.android.tools.r8.D8 --min-api 26 --output dex-155 classes-155.jar $W/jars/*.jar
echo "d8 exit:$?"
md5sum dex-155/classes.dex dex-155/classes2.dex
