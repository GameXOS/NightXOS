#!/bin/bash
set -eu
cd "$(dirname "$0")"
bt=${BT:-$ANDROID_HOME/build-tools/36.0.0}
jar=${JAR:-$ANDROID_HOME/platforms/android-35/android.jar}
mkdir -p out/classes
java com.sun.tools.javac.Main -source 11 -target 11 -cp "$jar" -d out/classes Desktop.java Setup.java
"$bt/d8" --min-api 29 --lib "$jar" --output out out/classes/org/nightxos/aurora/*.class
"$bt/aapt2" compile --dir res -o out/res.zip
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml out/res.zip -o out/base.apk
(cd out && zip -q -0 base.apk classes.dex)
"$bt/zipalign" -f 4 out/base.apk out/aligned.apk
if [ ! -f out/debug.jks ]; then
 keytool -genkeypair -keystore out/debug.jks -storepass android -keypass android -alias debug -keyalg RSA -dname CN=NightTest -validity 3650
fi
"$bt/apksigner" sign --ks out/debug.jks --ks-pass pass:android --out out/Desktop.apk out/aligned.apk
"$bt/apksigner" verify out/Desktop.apk
"$bt/aapt2" compile --dir wizard/res -o out/wizard-res.zip
"$bt/aapt2" link -I "$jar" --manifest wizard/AndroidManifest.xml --no-resource-deduping --no-resource-removal out/wizard-res.zip -o out/overlay.apk
"$bt/apksigner" sign --ks out/debug.jks --ks-pass pass:android --out out/NightSetup.apk out/overlay.apk
"$bt/apksigner" verify out/NightSetup.apk
