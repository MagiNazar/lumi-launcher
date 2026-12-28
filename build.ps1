# Standalone Windows build using the stock Android SDK and a JDK.
param(
    [switch]$Release,
    [switch]$UnsignedReleaseCheck,
    [string]$ExpectedSignerSha256,
    [string]$Platform = "$env:ANDROID_HOME/platforms/android-35",
    [string]$Tools = "$env:ANDROID_HOME/build-tools/35.0.0"
)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
function RunTool { $program=$args[0]; $remaining=$args[1..($args.Length-1)]
    & $program @remaining
    if ($LASTEXITCODE -ne 0) { throw "$program failed with $LASTEXITCODE" }
}
if ($Release -and $UnsignedReleaseCheck) { throw 'Choose a signing run or a rehearsal.' }
if ($Release -and (($ExpectedSignerSha256 -replace '[:\s]','') -notmatch '^[a-fA-F0-9]{64}$')) {
    throw 'Pass -ExpectedSignerSha256 with the public certificate fingerprint recorded during key setup.'
}
$production = $Release -or $UnsignedReleaseCheck
$versionCode = if ($production) { 20 } else { 19 }
$versionName = if ($production) { '1.1.0' } else { '1.1.0-preview16' }
$ext = if ($IsWindows) { '.exe' } else { '' }
$jar = "$Platform/android.jar"
if (!(Test-Path $jar)) { throw 'Install SDK platform 35 and set ANDROID_HOME' }
$out = "build/run-$(Get-Date -Format yyyyMMddHHmmssfff)"
New-Item -ItemType Directory -Force "$out/classes","$out/dex" | Out-Null
$src = 'app/src/main'
$pkg = 'io.github.maginazar.lumi.preview'
if ($Release) {
    $releaseKey = Join-Path $HOME '.lumi-signing/launcher.p12'
    if (!(Test-Path -LiteralPath $releaseKey -PathType Leaf)) { throw 'Missing release key. Do not regenerate an existing key.' }
}
if ($production) {
    $pkg = 'io.github.maginazar.lumi'
}
[xml]$manifest = Get-Content "$src/AndroidManifest.xml" -Raw
$manifest.manifest.SetAttribute('package',$pkg)
$manifest.manifest.application.provider.SetAttribute('authorities','http://schemas.android.com/apk/res/android',"$pkg.updates") | Out-Null
if ($production) {
    $manifest.manifest.application.SetAttribute('label','http://schemas.android.com/apk/res/android','Lumi Launcher') | Out-Null
}
$manifest.Save("$PWD/$out/AndroidManifest.xml")
RunTool "$Tools/aapt2$ext" compile --dir "$src/res" -o "$out/res.zip"
RunTool "$Tools/aapt2$ext" link -I $jar --manifest "$out/AndroidManifest.xml" -A "$src/assets" --min-sdk-version 26 --target-sdk-version 35 --version-code $versionCode --version-name $versionName -o "$out/base.apk" "$out/res.zip"
$files = (Get-ChildItem -Recurse "$src/java" -Filter '*.java').FullName
RunTool javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$jar$([IO.Path]::PathSeparator)$Tools/core-lambda-stubs.jar" -d "$out/classes" @files
RunTool jar cf "$out/program.jar" -C "$out/classes" .
RunTool java -cp "$Tools/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib $jar --output "$out/dex" "$out/program.jar"
RunTool jar uf "$out/base.apk" -C "$out/dex" classes.dex
RunTool "$Tools/zipalign$ext" -f -p 4 "$out/base.apk" "$out/aligned.apk"
if ($UnsignedReleaseCheck) {
    & "$PSScriptRoot/Verify-Lumi.ps1" -UnsignedCheck -Apk "$out/aligned.apk" -Tools $Tools
    return
}
if ($Release) {
    $artifact = "$out/Lumi-$versionName-vc$versionCode.apk"
    RunTool java -jar "$Tools/lib/apksigner.jar" sign --ks $releaseKey --ks-key-alias lumi-launcher --out $artifact "$out/aligned.apk"
    & "$PSScriptRoot/Verify-Lumi.ps1" -Apk $artifact -ExpectedSignerSha256 $ExpectedSignerSha256 -Tools $Tools
    return
}
$key = 'build/local-debug.jks'
if (!(Test-Path $key)) {
    RunTool keytool -genkeypair -keystore $key -alias debug -keyalg RSA -keysize 3072 -validity 10000 -storepass android -keypass android -dname 'CN=Lumi Local Test'
}
RunTool java -jar "$Tools/lib/apksigner.jar" sign --ks $key --ks-pass pass:android --out build/Lumi.apk "$out/aligned.apk"
RunTool java -jar "$Tools/lib/apksigner.jar" verify --verbose build/Lumi.apk
RunTool "$Tools/zipalign$ext" -c 4 build/Lumi.apk
Get-FileHash build/Lumi.apk
