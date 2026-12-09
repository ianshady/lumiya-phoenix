#!/bin/bash
# Build 49 (series 59): D8 over the series-61 classes jar plus the
# dependency jars as program input, standalone r8.jar, --min-api 26,
# no --lib. Validated 2026-12-06: this exact invocation over
# classes-58.jar reproduces build 48's shipped dex bit-for-bit
# (classes.dex f30dde5f..., classes2.dex 38298222...).
cd $HOME/workspace/lumiya-build56-clean-line/build-tools
JDK=$HOME/workspace/tools/jdk-17.0.21.1+2/bin
W=$HOME/workspace/lumiya-rebuild-work
rm -rf dex-66val; mkdir -p dex-66val
$JDK/java -cp $W/r8.jar com.android.tools.r8.D8 --min-api 26 --output dex-66val classes-66-unmodified.jar $W/jars/*.jar
echo "d8 exit:$?"
md5sum dex-66val/classes.dex dex-66val/classes2.dex
