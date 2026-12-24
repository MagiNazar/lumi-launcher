# Standalone Windows build using the stock Android SDK and a JDK.
param(
    [string]$Platform = "$env:ANDROID_HOME/platforms/android-35",
    [string]$Tools = "$env:ANDROID_HOME/build-tools/35.0.0"
)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
function RunTool { $program=$args[0]; $remaining=$args[1..($args.Length-1)]
    & $program @remaining
    if ($LASTEXITCODE -ne 0) { throw "$program failed with $LASTEXITCODE" }
}
$jar = "$Platform/android.jar"
if (!(Test-Path $jar)) { throw 'Install SDK platform 35 and set ANDROID_HOME' }
$out = "build/run-$(Get-Date -Format yyyyMMddHHmmssfff)"
New-Item -ItemType Directory -Force "$out/classes","$out/dex" | Out-Null
$src = 'app/src/main'
$pkg = 'io.github.maginazar.lumi'
[xml]$manifest = Get-Content "$src/AndroidManifest.xml" -Raw
$manifest.manifest.SetAttribute('package',$pkg)
$manifest.Save("$PWD/$out/AndroidManifest.xml")
RunTool "$Tools/aapt2.exe" compile --dir "$src/res" -o "$out/res.zip"
RunTool "$Tools/aapt2.exe" link -I $jar --manifest "$out/AndroidManifest.xml" -A "$src/assets" --min-sdk-version 26 --target-sdk-version 35 --version-code 3 --version-name 0.1.2 -o "$out/base.apk" "$out/res.zip"
$files = (Get-ChildItem -Recurse "$src/java" -Filter '*.java').FullName
RunTool javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$jar;$Tools/core-lambda-stubs.jar" -d "$out/classes" @files
RunTool jar cf "$out/program.jar" -C "$out/classes" .
RunTool java -cp "$Tools/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib $jar --output "$out/dex" "$out/program.jar"
RunTool jar uf "$out/base.apk" -C "$out/dex" classes.dex
RunTool "$Tools/zipalign.exe" -f -p 4 "$out/base.apk" "$out/aligned.apk"
$key = 'build/local-debug.jks'
if (!(Test-Path $key)) {
    RunTool keytool -genkeypair -keystore $key -alias debug -keyalg RSA -keysize 3072 -validity 10000 -storepass android -keypass android -dname 'CN=Lumi Local Test'
}
RunTool java -jar "$Tools/lib/apksigner.jar" sign --ks $key --ks-pass pass:android --out build/Lumi.apk "$out/aligned.apk"
RunTool java -jar "$Tools/lib/apksigner.jar" verify --verbose build/Lumi.apk
RunTool "$Tools/zipalign.exe" -c 4 build/Lumi.apk
Get-FileHash build/Lumi.apk
