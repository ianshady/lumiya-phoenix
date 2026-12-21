#!/bin/bash
# Build 9.85 ZeroFG phase 2: presenter + vendored ZeroFG v1.3.0 engine
# (Apache-2.0, app/src/main/cpp/zerofg/NOTICE). arm64, API26, NDK r27c.
# Vulkan dlopen'd (fail-open), static STL, one self-contained .so.
# Prebuilt SPIR-V shaders (shaders/prebuilt/rc3 on include path).
set -e
NDK=$HOME/workspace/tools/android-sdk/ndk/27.2.12479018
CXX=$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android26-clang++
cd $HOME/workspace/lumiya-port-line
$CXX -std=c++20 -O2 -fPIC -shared -Wall -Wextra \
  -Iapp/src/main/cpp/zerofg/include \
  -Iapp/src/main/cpp/zerofg/shaders/prebuilt/rc3 -Iapp/src/main/cpp/zerofg/src \
  -static-libstdc++ -o app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so \
  app/src/main/cpp/zerofg_presenter.cpp \
  app/src/main/cpp/zerofg/src/zerofg.cc \
  app/src/main/cpp/zerofg/src/df/df_context.cc \
  app/src/main/cpp/zerofg/src/rc7/rc7_context.cc \
  app/src/main/cpp/zerofg/src/hud/hud_layer.cc \
  -landroid -lEGL -lGLESv3 -ldl -llog
ls -l app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so
$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-readelf -d app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so | grep NEEDED
$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-nm -D app/src/main/jniLibs/arm64-v8a/libzerofgpresenter.so | grep -c ZeroFgPresenter
