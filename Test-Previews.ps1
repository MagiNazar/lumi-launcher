#requires -Version 7.0
# Build both test packages without reading any production key.
param([switch]$VerifyExisting)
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
function Get-PreviewFingerprint([string]$Store,[string]$KeyAlias,[string]$Destination) {
    # Hash the public DER certificate directly, independent of the system language.
    Invoke-PreviewCheck keytool -exportcert -keystore $Store -storepass android -alias $KeyAlias -file $Destination | Out-Host
    return (Get-FileHash -LiteralPath $Destination -Algorithm SHA256).Hash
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
    $launcher = Join-Path $PSScriptRoot 'build/Lumi.apk'
    $existing = @()
    if ($VerifyExisting) {
        Write-Host 'Rechecking existing APKs without rebuilding or changing keys'
        if (!(Test-Path -LiteralPath $launcher -PathType Leaf)) { throw 'Missing build/Lumi.apk. Run without -VerifyExisting to build both apps.' }
    } else {
        Write-Host 'Building My Lumi Preview 3'
        $existing = @(Get-ChildItem -Path companion/build -Recurse -Filter '*.apk' -File -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName })
        & ./companion/build-preview.ps1
    }
    $fresh = @(Get-ChildItem -Path companion/build -Recurse -Filter 'My-Lumi-0.1-preview3.apk' -File |
        Where-Object { $_.FullName -notin $existing } | Sort-Object LastWriteTimeUtc -Descending)
    if (!$fresh.Count -or (!$VerifyExisting -and $fresh.Count -ne 1)) { throw 'Could not identify My Lumi Preview 3. Run without -VerifyExisting to rebuild.' }
    $companion = $fresh[0].FullName
    Write-Host "Checking $companion"
    $companionHash = Get-PreviewFingerprint 'companion/build/companion-debug.jks' 'companion-debug' "$work/companion.der"
    $signatures = Invoke-PreviewCheck java -jar "$tools/lib/apksigner.jar" verify --verbose --print-certs $companion
    $signers = @($signatures | Where-Object { $_ -match '^Signer #\d+ certificate SHA-256 digest:' })
    if ($signers.Count -ne 1 -or $signers[0] -ne "Signer #1 certificate SHA-256 digest: $companionHash") { throw 'Unexpected My Lumi test signer.' }
    Invoke-PreviewCheck "$tools/zipalign.exe" -c 4 $companion
    $meta = Invoke-PreviewCheck "$tools/aapt2.exe" dump badging $companion
    if (!$meta[0].StartsWith("package: name='io.github.maginazar.companion' versionCode='3' versionName='0.1.0-preview3' ")) { throw 'Unexpected My Lumi version.' }
    $allowed = @('INTERNET','ACCESS_NETWORK_STATE','POST_NOTIFICATIONS','REQUEST_INSTALL_PACKAGES','RECEIVE_BOOT_COMPLETED') | ForEach-Object { "uses-permission: name='android.permission.$_'" }
    if (Compare-Object $allowed @($meta -match '^uses-permission') -CaseSensitive) { throw 'Unexpected My Lumi permissions.' }
    if (!$VerifyExisting) {
        Write-Host 'Building Lumi Launcher 1.1 Preview 16'
        & ./build.ps1
    }
    $expected = Get-PreviewFingerprint 'build/local-debug.jks' 'debug' "$work/launcher.der"
    & ./Verify-Lumi.ps1 -Preview -Apk $launcher -ExpectedSignerSha256 $expected
    $folder = Join-Path $work 'Previews'
    New-Item -ItemType Directory -Path $folder | Out-Null
    Copy-Item -LiteralPath $companion -Destination $folder
    Copy-Item -LiteralPath $launcher -Destination "$folder/Lumi-1.1.0-preview16.apk"
    Get-ChildItem -Path $folder -Filter '*.apk' | Get-FileHash -Algorithm SHA256 | Format-List
    Write-Host "Both preview packages passed. Files are in $folder"
    if (!$env:CI) { Invoke-Item -LiteralPath $folder }
} finally { Pop-Location }
