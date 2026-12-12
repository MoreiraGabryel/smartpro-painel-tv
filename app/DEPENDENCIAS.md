# Dependências e como construir

O build **não usa Gradle**: `aapt2`, `javac`, `d8`, `zipalign` e `apksigner` do Android SDK (build-tools 36.0.0, `platforms/android-36`) e **Java 17**. Foi executado só num Linux; não foi testado em outro sistema nem por outra pessoa.

## Arquivos de que o `build.sh` precisa (pasta `$DEPS`)
```
$DEPS/aar-extraido/    # conteúdo descompactado do AAR do GeckoView (AndroidManifest.xml, classes.jar, res/, assets/, jni/armeabi-v7a/*.so)
$DEPS/androidx/        # os .jar e .aar abaixo
```
- `org.mozilla.geckoview:geckoview-armeabi-v7a:162.0.20261204170453` (Mozilla Maven). Use a variante **armeabi-v7a**: a caixa é 32 bits. SHA-256 do AAR usado: `b680fe2eefd805754f736a82651ac580fc871560a1c0fbdad8a8b958d07d45f2`.
- androidx: annotation 1.11.0, annotation-experimental 1.6.0, collection 1.7.0, collection-jvm 1.7.0, core 1.19.1, core-common 2.2.0, core-runtime 2.2.0, core-viewtree 1.0.0, interpolator 1.0.0, lifecycle-common-jvm 2.11.0, lifecycle-process 2.11.0, lifecycle-runtime-android 2.11.0, tracing 1.2.0.
- Kotlin: kotlin-stdlib 2.2.10 e kotlinx-coroutines-core-jvm 1.10.2.
- `app/libs/snakeyaml-2.0.jar` (Apache-2.0): obtenha em Maven Central e ponha em `app/libs/`. É exigido pelo GeckoView quando se passa um arquivo de prefs; sem ele o app falha com `NoClassDefFoundError`.

Confira sempre as somas de verificação publicadas pelo repositório de origem. Neste projeto os jars Kotlin e o SnakeYAML vieram de um cache Gradle local (sha1 conferido), não de download direto.

## Chave de assinatura
```
keytool -genkeypair -keystore ~/.android/tvpainel-debug.keystore -alias androiddebugkey \
  -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Debug"
```
Chave de debug: serve para instalar por `adb`, não para publicar em loja.

## Build
```
DEPS=/caminho/deps ANDROID_SDK=$HOME/Android/Sdk ./build.sh
adb -s <ip>:5555 install -r painel-time.apk
```
Parâmetros no código (`GeckoMain.java`): endereço do painel (`127.0.0.1:3100`), `LONG_PRESS_MS = 600` (tempo do OK para travar o arrasto) e a pref `layers.acceleration.disabled=true`, que deu o ganho de fluidez.
Os extras de teste (`url`, `yaml`, `fw`, `fh`, …) existem só para medição.
