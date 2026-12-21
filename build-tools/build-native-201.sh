#!/bin/bash
# Build 9.82 ZeroFG phase 1 presenter native: arm64, API26, NDK r27c.
# Vulkan dlopen'd (fail-open), static STL, one self-contained .so.
set -e
NDK=$HOME/workspace/tools/android-sdk/ndk/27.2.12479018
CXX=$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android26-clang++
cd $HOME/workspace/lumiya-port-line
$CXX -std=c++17 -O2 -fPIC -shared -Wall -Wextra \
  -static-libstdc++ -o app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so \
  app/src/main/cpp/zerofg_presenter.cpp \
  -landroid -lEGL -lGLESv3 -ldl -llog
ls -l app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so
$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-readelf -d app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so | grep NEEDED
$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-nm -D app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so | grep -c ZeroFgPresenter
