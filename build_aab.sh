#!/usr/bin/env bash
# Google Play'e yüklenecek AAB (Android App Bundle) dosyasını üretir: dist/NamazVakitleri-<sürüm>.aab
# Gerekenler: aapt2, javac, dalvik-exchange, jarsigner, gradle (bundletool'u indirmek için).
# ANDROID_JAR: build.sh ile aynı Android çerçeve jar'ı. İmza: keystore/imza.jks (yükleme anahtarı).
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?ANDROID_JAR değişkenine android.jar yolunu verin}"
APP=app/src/main
OUT=build/aab
VERSION=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' "$APP/AndroidManifest.xml" | head -1)
NAME=NamazVakitleri-$VERSION
KS="${KEYSTORE:-keystore/imza.jks}"
[ -f "$KS" ] || { echo "İmza anahtarı yok: $KS"; exit 1; }
rm -rf "$OUT" && mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/base/manifest" "$OUT/base/dex"

echo "1/6 Kaynaklar (aapt2, Play biçimi)"
aapt2 compile --dir "$APP/res" -o "$OUT/res.zip"
aapt2 link --proto-format -o "$OUT/base.apk" -I "$ANDROID_JAR" \
  --manifest "$APP/AndroidManifest.xml" -A "$APP/assets" --java "$OUT/gen" --auto-add-overlay \
  --min-sdk-version 24 --target-sdk-version 36 "$OUT/res.zip"

echo "2/6 Java derleme"
find "$APP/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -nowarn -encoding UTF-8 --release 8 -Xlint:-options -cp "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"

echo "3/6 Dex"
dalvik-exchange --dex --min-sdk-version=24 --output="$OUT/base/dex/classes.dex" "$OUT/classes"

echo "4/6 Modül"
(cd "$OUT/base" && unzip -q ../base.apk && mv AndroidManifest.xml manifest/ && zip -qr ../base.zip .)

echo "5/6 Paket (bundletool)"
CP=$(cd tools/aab && gradle -q bundletoolClasspath --console=plain >/dev/null && cat build/bundletool.classpath)
BT="java -cp $CP com.android.tools.build.bundletool.BundleToolMain"
$BT build-bundle --modules="$OUT/base.zip" --output="$OUT/$NAME.aab"
$BT validate --bundle="$OUT/$NAME.aab" >/dev/null

echo "6/6 İmza (yükleme anahtarı)"
jarsigner -keystore "$KS" -storepass "${KS_PASS:-kolaynamaz}" -sigalg SHA256withRSA -digestalg SHA-256 \
  "$OUT/$NAME.aab" "${KS_ALIAS:-kolay}" >/dev/null
jarsigner -verify "$OUT/$NAME.aab" >/dev/null
mkdir -p dist && rm -f dist/NamazVakitleri*.aab dist/KolayNamazVakti*.aab && cp "$OUT/$NAME.aab" dist/
echo "Hazır: dist/$NAME.aab"
