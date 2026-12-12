#!/usr/bin/env python3
# Gera o AndroidManifest.xml do APK final a partir do manifesto do AAR do GeckoView (services e permissoes do Gecko).
# Uso: python3 -I make_manifest.py <AndroidManifest.xml do AAR> <saida.xml>
import sys

src, out = sys.argv[1], sys.argv[2]
t = open(src, encoding="utf-8").read()


def sub1(old, new):
    global t
    n = t.count(old)
    if n != 1:
        raise SystemExit(f"trecho esperado 1 vez, achei {n}: {old[:60]!r}")
    t = t.replace(old, new)


sub1('package="org.mozilla.geckoview"',
     'package="br.local.tvpainel" android:versionCode="1" android:versionName="1.0"')
sub1('<uses-sdk android:minSdkVersion="26" />',
     '<uses-sdk android:minSdkVersion="29" android:targetSdkVersion="29" />')
sub1('<uses-feature\n        android:name="android.hardware.location"',
     '<uses-feature android:name="android.software.leanback" android:required="false" />\n'
     '    <uses-feature android:name="android.hardware.touchscreen" android:required="false" />\n'
     '    <uses-feature\n        android:name="android.hardware.location"')
sub1('<application\n', '<application\n        android:label="Painel Time"\n'
     '        android:banner="@drawable/banner"\n'
     '        android:usesCleartextTraffic="true"\n'
     '        android:allowBackup="false"\n')
activity = (
    '<activity android:name="br.local.tvpainel.GeckoMain" android:exported="true"'
    ' android:screenOrientation="landscape"'
    ' android:theme="@android:style/Theme.Black.NoTitleBar.Fullscreen"'
    ' android:configChanges="orientation|screenSize|keyboardHidden">'
    '<intent-filter><action android:name="android.intent.action.MAIN"/>'
    '<category android:name="android.intent.category.LAUNCHER"/></intent-filter>'
    '<intent-filter><action android:name="android.intent.action.MAIN"/>'
    '<category android:name="android.intent.category.LEANBACK_LAUNCHER"/></intent-filter>'
    '</activity>\n    </application>')
sub1('</application>', activity)
open(out, "w", encoding="utf-8").write(t)
print("manifesto gerado:", out)
