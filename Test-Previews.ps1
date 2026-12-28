#requires -Version 7.0
# Build both test packages without reading any production key.
$ErrorActionPreference = 'Stop'
if (!$IsWindows) { throw 'Use PowerShell 7 on Windows with Android SDK 35.' }
if (!$env:ANDROID_HOME) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android/Sdk' }
$tools = Join-Path $env:ANDROID_HOME 'build-tools/35.0.0'
foreach ($item in @("$env:ANDROID_HOME/platforms/android-35/android.jar","$tools/aapt2.exe","$tools/zipalign.exe","$tools/lib/apksigner.jar","$tools/lib/d8.jar","$tools/core-lambda-stubs.jar")) {
    if (!(Test-Path -LiteralPath $item -PathType Leaf)) { throw "Missing Android SDK file $item" }
}
foreach ($program in 'java','javac','jar','keytool') { Get-Command $program -CommandType Application -ErrorAction Stop | Out-Null }
function Invoke-PreviewCheck {
    $program=$args[0]
    $parameters=$args[1..($args.Length-1)]
    & $program @parameters
    if ($LASTEXITCODE -ne 0) { throw "$program failed with exit code $LASTEXITCODE" }
}
Push-Location $PSScriptRoot
try {
    $work = Join-Path $PSScriptRoot ('build/check-' + [guid]::NewGuid())
    New-Item -ItemType Directory -Path $work | Out-Null
    $sources = @(Get-ChildItem -Path 'tests','companion/src','companion/tests' -Recurse -Filter '*.java' -File | ForEach-Object { $_.FullName })
    $sources += @('app/src/main/java/io/github/maginazar/lumi/Motion.java','app/src/main/java/io/github/maginazar/updates/Policy.java')
    Invoke-PreviewCheck javac -encoding UTF-8 -d $work @sources
    foreach ($class in 'BondTest','StoreTest','WelcomeTest','PortraitTest','io.github.maginazar.lumi.TouchPathTest','io.github.maginazar.updates.UpdatePolicyTest') {
        Invoke-PreviewCheck java -ea -cp $work $class
    }
    Write-Host 'Building My Lumi Preview 3'
    $existing = @(Get-ChildItem -Path companion/build -Recurse -Filter '*.apk' -File -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName })
    & ./companion/build-preview.ps1
    $fresh = @(Get-ChildItem -Path companion/build -Recurse -Filter 'My-Lumi-0.1-preview3.apk' -File | Where-Object { $_.FullName -notin $existing })
    if ($fresh.Count -ne 1) { throw 'Expected one new My Lumi Preview 3 APK.' }
    $companion = $fresh[0].FullName
    $meta = Invoke-PreviewCheck "$tools/aapt2.exe" dump badging $companion
    if (!$meta[0].StartsWith("package: name='io.github.maginazar.companion' versionCode='3' versionName='0.1.0-preview3' ")) { throw 'Unexpected My Lumi version.' }
    Write-Host 'Building Lumi Launcher 1.1 Preview 16'
    & ./build.ps1
    $launcher = Join-Path $PSScriptRoot 'build/Lumi.apk'
    $cert = Invoke-PreviewCheck keytool -J-Duser.language=en -J-Duser.country=US -list -v -keystore build/local-debug.jks -storepass android -alias debug
    $fingerprint = @($cert | Select-String -Pattern 'SHA256:\s*([0-9A-Fa-f:]{95})')
    if ($fingerprint.Count -ne 1) { throw 'Could not identify the Launcher test certificate.' }
    $expected = $fingerprint[0].Matches[0].Groups[1].Value
    & ./Verify-Lumi.ps1 -Preview -Apk $launcher -ExpectedSignerSha256 $expected
    $folder = Join-Path $work 'Previews'
    New-Item -ItemType Directory -Path $folder | Out-Null
    Copy-Item -LiteralPath $companion -Destination $folder
    Copy-Item -LiteralPath $launcher -Destination "$folder/Lumi-1.1.0-preview16.apk"
    Get-ChildItem -Path $folder -Filter '*.apk' | Get-FileHash -Algorithm SHA256 | Format-List
    Write-Host "Both preview packages passed. Files are in $folder"
    if (!$env:CI) { Invoke-Item -LiteralPath $folder }
} finally { Pop-Location }
