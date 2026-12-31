#!/bin/sh
# Builds Spider WebView's core. Usage: build.sh phone | host
#   phone: app/src/main/jniLibs/arm64-v8a/libspiderwebview.so (Blood) and libspiderbridge.so (its Java side, C)
#   host:  the same two for this computer, in build/host, for the app's unit tests
# Needs Blood 0.0.28 or newer; for the phone also the Android NDK in ANDROID_NDK_HOME.
set -eu
cd "$(dirname "$0")"
export PATH="$HOME/.blood/bin:$PATH" BLOOD_CPU=generic
case "${1:-phone}" in
phone)
    out=../app/src/main/jniLibs/arm64-v8a
    bin="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin"
    cc="$bin/clang --target=aarch64-linux-android26"
    strip="$bin/llvm-strip"
    target="--target android-arm64"
    java= ;;
host)
    out=../build/host
    cc=clang strip=strip target=
    java="-I$JAVA_HOME/include -I$JAVA_HOME/include/linux" ;;
esac
mkdir -p "$out"
blood build spiderwebview --emit cdylib $target -o "$out/libspiderwebview.so"
$cc -shared -fPIC -Os -fvisibility=hidden -Wall -Wno-unused-parameter $java bridge/jni.c -L"$out" -lspiderwebview \
    -Wl,-z,max-page-size=16384 -Wl,-rpath,'$ORIGIN' -Wl,-soname,libspiderbridge.so -o "$out/libspiderbridge.so"
$strip "$out/libspiderwebview.so" "$out/libspiderbridge.so"
ls -l "$out" | grep spider
