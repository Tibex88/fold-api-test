#!/bin/bash
set -eu
cd "$(dirname "$0")/.."
studio="/Applications/Android Studio.app/Contents"
export JAVA_HOME="${JAVA_HOME:-$studio/jbr/Contents/Home}"
export PATH="$JAVA_HOME/bin:$PATH"
sdk="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
bt="$sdk/build-tools/36.1.0"
jar="$sdk/platforms/android-36/android.jar"
k="$studio/plugins/Kotlin/kotlinc"
mkdir -p out
bash "$k/bin/kotlinc" Foldie.kt android/Main.kt -classpath "$jar" -d out/foldie.jar
"$bt/aapt2" link -I "$jar" --manifest android/AndroidManifest.xml -o out/base.apk
"$bt/d8" --min-api 30 --lib "$jar" --output out out/foldie.jar "$k/lib/kotlin-stdlib.jar"
(cd out && zip -q base.apk classes.dex)
"$bt/zipalign" -f 4 out/base.apk out/aligned.apk
"$bt/apksigner" sign --ks "$HOME/.android/debug.keystore" --ks-pass pass:android --out out/Foldie.apk out/aligned.apk
