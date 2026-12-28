# Requires PowerShell 7, Android SDK Build Tools 35 and JDK 17+.
[CmdletBinding(DefaultParameterSetName='Signed')]
param(
    [Parameter(Mandatory)][string]$Apk,
    [Parameter(Mandatory,ParameterSetName='Signed')][string]$ExpectedSignerSha256,
    [Parameter(ParameterSetName='Signed')][switch]$Preview,
    [Parameter(Mandatory,ParameterSetName='Unsigned')][switch]$UnsignedCheck,
    [string]$Tools = "$env:ANDROID_HOME/build-tools/35.0.0"
)
$ErrorActionPreference = 'Stop'
$Apk = (Resolve-Path -LiteralPath $Apk).Path
$Tools = (Resolve-Path -LiteralPath $Tools).Path
$ext = if ($IsWindows) { '.exe' } else { '' }
function Invoke-LumiTool {
    $program=$args[0]; $parameters=$args[1..($args.Length-1)]
    $output = & $program @parameters
    if ($LASTEXITCODE -ne 0) { throw "$program failed with exit code $LASTEXITCODE" }
    return $output
}
Invoke-LumiTool "$Tools/zipalign$ext" -c 4 $Apk
if (!$UnsignedCheck) {
    $expected = ($ExpectedSignerSha256 -replace '[:\s]','').ToLowerInvariant()
    if ($expected -notmatch '^[a-f0-9]{64}$') { throw 'Expected a SHA-256 certificate fingerprint.' }
    $signature = Invoke-LumiTool java -jar "$Tools/lib/apksigner.jar" verify --verbose --print-certs $Apk
    $signers = @($signature | Where-Object { $_ -match '^Signer #\d+ certificate SHA-256 digest:' })
    if ($signers.Count -ne 1 -or $signers[0] -ne "Signer #1 certificate SHA-256 digest: $expected") {
        throw 'Unexpected signer. Compare the fingerprint with the independent signing record.'
    }
    if (!$Preview -and $expected -in @(
        '62a15472ae569a8aafaebead4294dda05c243733f3f602f3ee3a206cfc762e30',
        '91d0bb40b7f39b48be34ddb86489a068b6dbd7f9974212a38884d4e0867e0fc6'
    )) { throw 'Known test certificate cannot sign production.' }
    Write-Output $signers[0]
} else {
    Write-Warning 'Packaging rehearsal only. Signature and signer identity are unchecked.'
}
$info = Invoke-LumiTool "$Tools/aapt2$ext" dump badging $Apk
$identity = if ($Preview) { "package: name='io.github.maginazar.lumi.preview' versionCode='19' versionName='1.1.0-preview16'" }
            else { "package: name='io.github.maginazar.lumi' versionCode='20' versionName='1.1.0'" }
$label = if ($Preview) { 'Lumi Preview' } else { 'Lumi Launcher' }
if (!$info[0].StartsWith("$identity ") -or $info -cnotcontains "application-label:'$label'" -or
    !($info -cmatch "^(minSdkVersion|sdkVersion):'26'$") -or $info -notcontains "targetSdkVersion:'35'" -or
    ($info -match '^application-debuggable')) { throw 'Unexpected package, version, label, SDK or debug flag.' }
$allowed = @('SYSTEM_ALERT_WINDOW','FOREGROUND_SERVICE','FOREGROUND_SERVICE_SPECIAL_USE','INTERNET','ACCESS_NETWORK_STATE','POST_NOTIFICATIONS','REQUEST_INSTALL_PACKAGES','RECEIVE_BOOT_COMPLETED') |
    ForEach-Object { "uses-permission: name='android.permission.$_'" }
$actual = @($info | Where-Object { $_ -match '^uses-permission' })
if (Compare-Object $allowed $actual -CaseSensitive) { throw 'Permission list changed.' }
$manifest = Invoke-LumiTool "$Tools/aapt2$ext" dump xmltree $Apk --file AndroidManifest.xml
$components = @($manifest -match 'E: (activity|activity-alias|service|receiver|provider) ')
$exports = @($manifest -match ':exported\(')
if ($components.Count -ne 5 -or @($components -match 'E: activity ').Count -ne 2 -or
    @($components -match 'E: service ').Count -ne 2 -or @($components -match 'E: provider ').Count -ne 1 -or
    $exports.Count -ne 5 -or $exports[0] -notmatch '=true$' -or @($exports -match '=false$').Count -ne 4 -or
    !($manifest -match ':allowBackup\(.*=false$') -or !($manifest -match ':usesCleartextTraffic\(.*=false$')) {
    throw 'Review component exposure and manifest protections.'
}
Push-Location $PSScriptRoot
try {
    $archive = [IO.Compression.ZipFile]::OpenRead($Apk)
    try {
        $files = @($archive.Entries | ForEach-Object { $_.FullName })
        $payload = @($files | Where-Object { $_ -cnotmatch '^META-INF/(MANIFEST[.]MF|[A-Za-z0-9_-]+[.](SF|RSA|EC|DSA))$' })
        $required = @('AndroidManifest.xml','resources.arsc','classes.dex','res/drawable-nodpi-v4/lumi.png',
            'assets/LICENSE.txt','assets/Lumi-Awooo.mp3','assets/chill.png','assets/lumi.png','assets/vertical.png','assets/diagonal.png')
        if (Compare-Object $required $payload -CaseSensitive) { throw 'Unexpected APK payload. Review the file list.' }
        foreach ($name in ($required -like 'assets/*')) {
            $inputStream = $archive.GetEntry($name).Open()
            try { $digest = (Get-FileHash -InputStream $inputStream -Algorithm SHA256).Hash }
            finally { $inputStream.Dispose() }
            if ($digest -ne (Get-FileHash -LiteralPath "app/src/main/$name" -Algorithm SHA256).Hash) {
                throw "Changed asset $name"
            }
        }
    } finally { $archive.Dispose() }
    $work = Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
    New-Item -ItemType Directory $work | Out-Null
    Invoke-LumiTool javac -encoding UTF-8 -d $work app/src/main/java/io/github/maginazar/lumi/Motion.java tests/Check.java
    Invoke-LumiTool java -ea -cp $work io.github.maginazar.lumi.Check $Apk
} finally {
    Pop-Location
    if ($work -and (Test-Path -LiteralPath $work)) { Remove-Item -LiteralPath $work -Recurse -Force }
}
Write-Output $identity
Write-Output "APK SHA-256 $((Get-FileHash -Algorithm SHA256 -LiteralPath $Apk).Hash)"
Write-Output "File $Apk"
