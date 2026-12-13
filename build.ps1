#requires -Version 7.4
$ErrorActionPreference="Stop"
$PSNativeCommandUseErrorActionPreference=$true
New-Item -ItemType Directory -Force "$PSScriptRoot/build" | Out-Null
Push-Location "$PSScriptRoot/build"
try {
$sdk=Split-Path (Split-Path (Get-Command adb).Source)
$bt="$sdk\build-tools\36.0.0"
$lib="$sdk\platforms\android-36\android.jar"
New-Item -ItemType Directory -Force classes | Out-Null
& "$bt\aapt2.exe" compile --dir ../src/res -o res.zip
& "$bt\aapt2.exe" link -I $lib --manifest ../src/AndroidManifest.xml -o base.apk res.zip
javac --release 8 -encoding UTF-8 -classpath $lib -d classes ../src/Reader.java
jar cf code.jar -C classes .
& "$bt\d8.bat" --min-api 30 --lib $lib --output . code.jar
& "$bt\aapt.exe" add base.apk classes.dex
& "$bt\zipalign.exe" -f 4 base.apk aligned.apk
if(!(Test-Path reader.p12)){
 $env:READERPASS=[guid]::NewGuid().ToString()
 $env:READERPASS | Set-Content pass.txt
 keytool -genkeypair -alias reader -keystore reader.p12 -storepass:env READERPASS -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Com-X Local Build"
}
& "$bt\apksigner.bat" sign --v4-signing-enabled false --ks reader.p12 --ks-pass file:pass.txt --out Com-X-local.apk aligned.apk
& "$bt\apksigner.bat" verify --verbose Com-X-local.apk
& "$bt\aapt.exe" dump badging Com-X-local.apk | Select-Object -First 10
} finally { Pop-Location }
