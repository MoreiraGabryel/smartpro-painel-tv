#!/usr/bin/env bash
# Build do APK FINAL "Painel Time" (br.local.tvpainel), sem Gradle, mesma cadeia do build-gecko.sh do protótipo:
# aapt2 compile/link -> javac -> d8 -> zip (dex + libs) -> zipalign -> apksigner.
# Entradas: $DEPS (GeckoView 162 armeabi-v7a extraido + androidx/kotlin), ver DEPENDENCIAS.md.
# Saida: <este diretorio>/painel-time.apk (assinado com ~/.android/tvpainel-debug.keystore).
# Uso: DEPS=/caminho/deps ./build.sh   (depois: adb -s <ip>:5555 install -r painel-time.apk)
set -euo pipefail
D="$(cd "$(dirname "$0")" && pwd)"
DEPS="${DEPS:?defina DEPS=pasta com aar-extraido/ e androidx/ (ver app/DEPENDENCIAS.md)}"
SDK="${ANDROID_SDK:-$HOME/Android/Sdk}"
BT="$SDK/build-tools/36.0.0"
JAR="$SDK/platforms/android-36/android.jar"
V="$DEPS/aar-extraido"
AX="$DEPS/androidx"
KS="${KS:-$HOME/.android/tvpainel-debug.keystore}"
B="$D/build"
rm -rf "$B"; mkdir -p "$B/classes" "$B/dex" "$B/stage/lib/armeabi-v7a" "$B/rgen/gen" "$B/rgen/classes" "$B/deps" "$B/res-tmp"

[ -f "$D/res/drawable-xhdpi/banner.png" ] || python3 -I "$D/tools/make_banner.py" "$D/res/drawable-xhdpi/banner.png"
python3 -I "$D/tools/make_manifest.py" "$V/AndroidManifest.xml" "$B/AndroidManifest.xml"
grep -q 'LEANBACK_LAUNCHER' "$B/AndroidManifest.xml"
grep -q 'usesCleartextTraffic="true"' "$B/AndroidManifest.xml"

"$BT/aapt2" compile --dir "$D/res" -o "$B/res-app.zip"
"$BT/aapt2" compile --dir "$V/res" -o "$B/res-gv.zip"
"$BT/aapt2" link -o "$B/base.apk" --manifest "$B/AndroidManifest.xml" -I "$JAR" -A "$V/assets" \
  "$B/res-app.zip" "$B/res-gv.zip" --min-sdk-version 29 --target-sdk-version 29 --version-code 1 --version-name 1.0

javac -source 8 -target 8 -Xlint:-options -classpath "$JAR:$V/classes.jar" -d "$B/classes" \
  $(find "$D/src" -name '*.java')

# Dependencias androidx/kotlin do mesmo POM (só as que o GeckoView carrega): AAR -> classes.jar; jars como estão.
for a in "$AX"/*.aar; do unzip -p "$a" classes.jar > "$B/deps/$(basename "$a" .aar).jar"; done
cp "$AX"/*.jar "$B/deps/"
# Classes R de cada AAR androidx (o Gradle gera; aqui o aapt2 gera o R.java com o pacote de cada manifesto).
for a in "$AX"/*.aar; do n=$(basename "$a" .aar); W="$B/res-tmp/$n"; mkdir -p "$W/x"; unzip -q "$a" -d "$W/x"
  if [ -d "$W/x/res" ]; then
    "$BT/aapt2" compile --dir "$W/x/res" -o "$W/res.zip"
    "$BT/aapt2" link -o "$W/o.apk" --manifest "$W/x/AndroidManifest.xml" -I "$JAR" --java "$B/rgen/gen" "$W/res.zip" --min-sdk-version 26 --target-sdk-version 29
  fi
done
javac -source 8 -target 8 -Xlint:-options -d "$B/rgen/classes" $(find "$B/rgen/gen" -name R.java)

# libs/snakeyaml-2.0.jar (Apache-2.0, copiado do Gradle local): exigido pelo DebugConfig do GeckoView quando
# o runtime recebe configFilePath (prefs do Gecko). Sem ele, GeckoRuntime.create falha com NoClassDefFoundError.
"$BT/d8" --min-api 26 --lib "$JAR" --output "$B/dex" $(find "$B/classes" "$B/rgen/classes" -name '*.class') \
  "$V/classes.jar" $(find "$B/deps" -name '*.jar' ! -size 0) $(find "$D/libs" -name '*.jar')
cp "$B"/dex/*.dex "$B/stage/"
cp "$V"/jni/armeabi-v7a/*.so "$B/stage/lib/armeabi-v7a/"
cp "$B/base.apk" "$B/app-unsigned.apk"
(cd "$B/stage" && zip -q -r "$B/app-unsigned.apk" ./*.dex lib)
"$BT/zipalign" -f -p 4 "$B/app-unsigned.apk" "$B/app-aligned.apk"
"$BT/apksigner" sign --ks "$KS" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android \
  --min-sdk-version 29 --out "$D/painel-time.apk" "$B/app-aligned.apk"
"$BT/apksigner" verify --verbose --min-sdk-version 29 "$D/painel-time.apk"
"$BT/aapt2" dump badging "$D/painel-time.apk" | grep -E '^package|application-label:|leanback|launchable-activity'
echo "APK: $D/painel-time.apk"; ls -l "$D/painel-time.apk"
