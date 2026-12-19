#!/bin/bash
# Build 9.76 (series 193): D8 over classes-193.jar plus the
# dependency jars as program input, standalone r8.jar, --min-api 26,
# no --lib. Same invocation as d8-66.sh (which reproduces build 56's
# shipped dex bit-for-bit from the build-56 tree).
cd $HOME/workspace/lumiya-port-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
W=$HOME/workspace/lumiya-rebuild-work
rm -rf dex-193; mkdir -p dex-193
$JDK/java -cp $W/r8.jar com.android.tools.r8.D8 --min-api 26 --output dex-193 classes-193.jar $W/jars/*.jar
echo "d8 exit:$?"
md5sum dex-193/classes.dex dex-193/classes2.dex
