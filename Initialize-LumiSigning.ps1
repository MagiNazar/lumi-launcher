# Run once from a trusted local PowerShell terminal, outside chat.
$ErrorActionPreference = 'Stop'
$dir = Join-Path $HOME '.lumi-signing'
$key = Join-Path $dir 'launcher.p12'
if (Test-Path -LiteralPath $key) { throw 'Key already exists. Refusing to overwrite it.' }
New-Item -ItemType Directory -Force $dir | Out-Null
& keytool -genkeypair -keystore $key -storetype PKCS12 -alias lumi-launcher -keyalg RSA -keysize 3072 -validity 15000 -dname 'CN=MagiNazar Lumi Launcher'
if ($LASTEXITCODE -ne 0) { throw 'Key generation failed.' }
& keytool -list -v -keystore $key -alias lumi-launcher
if ($LASTEXITCODE -ne 0) { throw 'Check the existing keystore before proceeding.' }
Write-Host "Back up $key securely and keep its password separately. Never commit this file."
