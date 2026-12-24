#!/bin/bash
# Build with a local Android SDK (platform 34 + build-tools 34) and JDK 17.
# Set ANDROID_HOME and JAVA_HOME first. Produces build/aligned.apk (unsigned),
# or build/keepawake.apk when KEYSTORE_PATH and KS_PASS are set in the env.
set -e
cd "$(dirname "$0")"
: "${ANDROID_HOME:?set ANDROID_HOME to your Android SDK directory}"
BT="$ANDROID_HOME/build-tools/34.0.0"
AJ="$ANDROID_HOME/platforms/android-34/android.jar"
rm -rf build && mkdir -p build/classes build/dex
"$BT/aapt2" link -o build/base.apk -I "$AJ" --manifest app/AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 34
javac -encoding UTF-8 -source 8 -target 8 -cp "$AJ" -d build/classes app/src/com/cyj/keepawake/*.java
"$BT/d8" --lib "$AJ" --min-api 26 --output build/dex build/classes/com/cyj/keepawake/*.class
cp build/base.apk build/unsigned.apk
(cd build && zip -q unsigned.apk -j dex/classes.dex)
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ -n "$KEYSTORE_PATH" ]; then
  "$BT/apksigner" sign --ks "$KEYSTORE_PATH" --ks-pass env:KS_PASS --out build/keepawake.apk build/aligned.apk
  "$BT/apksigner" verify build/keepawake.apk
  echo "signed: build/keepawake.apk"
else
  echo "unsigned: build/aligned.apk (set KEYSTORE_PATH and KS_PASS to sign)"
fi
