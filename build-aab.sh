#!/usr/bin/env bash
# Google Play için .aab (Android App Bundle) üretir. Play, yeni uygulamalarda APK değil AAB ister.
# Gerekenler:
#   ANDROID_JAR  : Android 16 (API 36) android.jar yolu
#   BUILD_TOOLS  : build-tools 36 klasörü (aapt2, d8 içinde olmalı)
#   BUNDLETOOL   : bundletool ve bağımlılıklarının java sınıf yolu (örn. "klasör/*")
#   KEYSTORE, KS_PASS, KS_ALIAS : yükleme anahtarı (keystore) bilgileri
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?ANDROID_JAR gerekli}"
: "${BUILD_TOOLS:?BUILD_TOOLS gerekli}"
: "${BUNDLETOOL:?BUNDLETOOL gerekli}"
: "${KEYSTORE:?KEYSTORE gerekli}"
: "${KS_PASS:?KS_PASS gerekli}"
: "${KS_ALIAS:?KS_ALIAS gerekli}"
OUT=build-aab
APP=app/src/main
VERSION_CODE="${VERSION_CODE:-1}"
VERSION_NAME="${VERSION_NAME:-1.0}"
rm -rf "$OUT" && mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/res" "$OUT/base"

echo "1/6 Kaynaklar (aapt2 compile)"
"$BUILD_TOOLS/aapt2" compile --dir "$APP/res" -o "$OUT/res"

echo "2/6 Kaynakları bağla (aapt2 link, proto biçimi)"
"$BUILD_TOOLS/aapt2" link --proto-format -o "$OUT/base.zip" -I "$ANDROID_JAR" \
  --manifest "$APP/AndroidManifest.xml" --java "$OUT/gen" \
  --min-sdk-version 24 --target-sdk-version 36 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  --auto-add-overlay "$OUT"/res/*.flat

echo "3/6 Java derleme"
find "$APP/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -nowarn -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
  -bootclasspath "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"

echo "4/6 Dex (d8)"
find "$OUT/classes" -name '*.class' > "$OUT/classlist.txt"
java -cp "$BUILD_TOOLS/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 24 \
  --lib "$ANDROID_JAR" --output "$OUT" @"$OUT/classlist.txt"

echo "5/6 Temel modül ve bundle (bundletool)"
(cd "$OUT/base" && unzip -q ../base.zip)
mkdir -p "$OUT/base/manifest" "$OUT/base/dex"
mv "$OUT/base/AndroidManifest.xml" "$OUT/base/manifest/AndroidManifest.xml"
cp "$OUT/classes.dex" "$OUT/base/dex/classes.dex"
(cd "$OUT/base" && zip -q -r -X ../base-module.zip .)
java -cp "$BUNDLETOOL" com.android.tools.build.bundletool.BundleToolMain build-bundle --modules="$OUT/base-module.zip" --output="$OUT/KolayNamazVakti.aab"

echo "6/6 İmzalama (jarsigner)"
jarsigner -keystore "$KEYSTORE" -storepass "$KS_PASS" -keypass "$KS_PASS" \
  -sigalg SHA256withRSA -digestalg SHA-256 "$OUT/KolayNamazVakti.aab" "$KS_ALIAS" >/dev/null
jarsigner -verify "$OUT/KolayNamazVakti.aab" | head -2
echo "Hazır: $OUT/KolayNamazVakti.aab"
