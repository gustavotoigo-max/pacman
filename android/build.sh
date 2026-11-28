#!/usr/bin/env bash
# Builds dist/gulpy.apk without Gradle.
# Needs (Ubuntu): sudo apt-get install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 openjdk-21-jdk
set -euo pipefail
cd "$(dirname "$0")"
ROOT=..
PLATFORM=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
OUT=build
rm -rf "$OUT" && mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/assets" "$ROOT/dist"

# web game -> assets
cp "$ROOT/index.html" "$ROOT/icon.svg" "$OUT/assets/"

# resources -> R.java + resource package
aapt package -f -m -J "$OUT/gen" -M AndroidManifest.xml -S res -I "$PLATFORM" \
  -A "$OUT/assets" -F "$OUT/unsigned.apk"

# java -> dex
javac -nowarn -source 8 -target 8 -bootclasspath "$PLATFORM" -classpath "$PLATFORM" \
  -d "$OUT/classes" "$OUT/gen/com/gulpy/game/R.java" src/com/gulpy/game/*.java 2>&1 | grep -v "warning: \[options\]" || true
dalvik-exchange --dex --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && aapt add unsigned.apk classes.dex >/dev/null)

# align + sign (debug key kept in the repo so new builds install over old ones)
zipalign -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
KS=gulpy-debug.keystore
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -storepass gulpy123 -keypass gulpy123 -alias gulpy \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Gulpy" >/dev/null 2>&1
fi
apksigner sign --ks "$KS" --ks-pass pass:gulpy123 --key-pass pass:gulpy123 --ks-key-alias gulpy \
  --out "$ROOT/dist/gulpy.apk" "$OUT/aligned.apk"
apksigner verify --print-certs "$ROOT/dist/gulpy.apk" | head -1
ls -l "$ROOT/dist/gulpy.apk"
