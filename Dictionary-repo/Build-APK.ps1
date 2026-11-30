$ErrorActionPreference = "Stop"
Write-Host "Dictionary Android APK derleniyor..." -ForegroundColor Cyan

if (Get-Command gradle -ErrorAction SilentlyContinue) {
    gradle assembleDebug --no-daemon
} elseif (Test-Path "$env:LOCALAPPDATA\Android\Sdk") {
    $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
    Write-Host "ANDROID_HOME bulundu: $env:ANDROID_HOME" -ForegroundColor Green
    gradle assembleDebug --no-daemon
} else {
    Write-Host "Yerel Gradle bulunamadi. Android Studio ile klasoru acip Build > Build APK(s) kullanabilirsiniz." -ForegroundColor Yellow
    exit 1
}

$apkPath = "app\build\outputs\apk\debug\app-debug.apk"
if (Test-Path $apkPath) {
    Copy-Item $apkPath "Dictionary.apk" -Force
    Write-Host "HAZIR! Kurulum dosyasi olusturuldu: Dictionary.apk" -ForegroundColor Green
}
