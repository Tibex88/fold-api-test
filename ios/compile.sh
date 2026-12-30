#!/bin/bash
set -eu
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}"
KONAN="${KONAN_HOME:-$HOME/.konan/kotlin-native-prebuilt-macos-aarch64-2.4.20}"
mkdir -p out/Foldie.app
"$KONAN/bin/kotlinc-native" Foldie.kt -target ios_simulator_arm64 -produce framework -Xstatic-framework -o out/Face
cp ios/Info.plist out/Foldie.app/
xcrun --sdk iphonesimulator clang -target arm64-apple-ios27.1-simulator -fobjc-arc -Fout -framework Face -framework UIKit -framework Foundation -framework CoreGraphics -lc++ -o out/Foldie.app/Foldie ios/main.m
codesign --force -s - out/Foldie.app
