#!/bin/bash
# Notepad-- manual build: aapt2 -> javac -> d8 -> zipalign -> apksigner
set -e
ROOT=~/workspace/coconpad
TC=~/workspace/poweramp-car-skin/toolchain
export JAVA_HOME=$TC/jdk
export PATH=$JAVA_HOME/bin:$PATH
export JAVA_TOOL_OPTIONS="-Xmx512m"
BT=$TC/android-sdk/build-tools/36.0.0
AJAR=$TC/android-sdk/platforms/android-36/android.jar
OUT=${1:-out/coconpad-v1.apk}
cd $ROOT
rm -rf build && mkdir -p build/compiled build/classes build/dex build/gen out
$BT/aapt2 compile --dir res -o build/compiled/res.zip
$BT/aapt2 link -o build/unsigned.apk -I $AJAR --manifest AndroidManifest.xml -A assets build/compiled/res.zip --java build/gen
find src build/gen -name "*.java" > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -classpath $AJAR -d build/classes @build/sources.txt
$BT/d8 --lib $AJAR --output build/dex $(find build/classes -name "*.class")
cd build/dex && zip -q ../unsigned.apk classes.dex && cd $ROOT
$BT/zipalign -f 4 build/unsigned.apk build/aligned.apk
$BT/apksigner sign --ks $TC/debug.keystore --ks-pass pass:android --out $OUT build/aligned.apk
$BT/apksigner verify --print-certs $OUT | head -3
$BT/aapt2 dump badging $OUT | head -5
ls -la $OUT
echo BUILD_OK
