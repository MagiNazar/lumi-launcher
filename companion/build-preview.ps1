# Run from PowerShell 7. This app never uses the Launcher signing identity.
$ErrorActionPreference = 'Stop'
function Invoke-CompanionTool {
    $program=$args[0]
    $parameters=$args[1..($args.Length-1)]
    & $program @parameters
    if ($LASTEXITCODE -ne 0) { throw "$program exited with $LASTEXITCODE" }
}
Push-Location $PSScriptRoot
try {
    $tools = "$env:ANDROID_HOME/build-tools/35.0.0"
    $platform = "$env:ANDROID_HOME/platforms/android-35/android.jar"
    if (!(Test-Path -LiteralPath $platform)) { throw 'Check ANDROID_HOME and SDK 35.' }
    $out = "$PSScriptRoot/build/$([guid]::NewGuid())"
    New-Item -ItemType Directory -Path "$out/classes","$out/generated","$out/dex","$out/assets","$out/res/drawable-nodpi" | Out-Null
    Copy-Item ../app/src/main/res/drawable-nodpi/lumi.png "$out/res/drawable-nodpi/lumi.png"
    Copy-Item ../app/src/main/assets/lumi.png,../app/src/main/assets/chill.png,../app/src/main/assets/vertical.png,../app/src/main/assets/diagonal.png,../app/src/main/assets/Lumi-Awooo.mp3 -Destination "$out/assets"
    Copy-Item ../LICENSE "$out/assets/LICENSE.txt"
    Invoke-CompanionTool "$tools/aapt2.exe" compile --dir "$out/res" -o "$out/res.zip"
    Invoke-CompanionTool "$tools/aapt2.exe" link --manifest android/AndroidManifest.xml -I $platform -A "$out/assets" --java "$out/generated" --min-sdk-version 26 --target-sdk-version 35 --version-code 3 --version-name 0.1.0-preview3 -o "$out/base.apk" "$out/res.zip"
    $files = (Get-ChildItem -Path src,android,../app/src/main/java/io/github/maginazar/updates,"$out/generated" -Recurse -Filter '*.java').FullName
    $files += @("../app/src/main/java/io/github/maginazar/lumi/Motion.java","../app/src/main/java/io/github/maginazar/lumi/Wolf.java")
    Invoke-CompanionTool javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$platform;$tools/core-lambda-stubs.jar" -d "$out/classes" @files
    Invoke-CompanionTool jar cf "$out/program.jar" -C "$out/classes" .
    Invoke-CompanionTool java -cp "$tools/lib/d8.jar" com.android.tools.r8.D8 --min-api 26 --lib $platform --output "$out/dex" "$out/program.jar"
    Invoke-CompanionTool jar uf "$out/base.apk" -C "$out/dex" classes.dex
    Invoke-CompanionTool "$tools/zipalign.exe" -p 4 "$out/base.apk" "$out/aligned.apk"
    $key = "$PSScriptRoot/build/companion-debug.jks"
    if (!(Test-Path -LiteralPath $key)) {
        Invoke-CompanionTool keytool -genkeypair -keystore $key -alias companion-debug -keyalg RSA -keysize 3072 -validity 10000 -storepass android -keypass android -dname 'CN=Companion Local Preview'
    }
    $apk = "$out/My-Lumi-0.1-preview3.apk"
    Invoke-CompanionTool java -jar "$tools/lib/apksigner.jar" sign --ks $key --ks-pass pass:android --out $apk "$out/aligned.apk"
    Invoke-CompanionTool java -jar "$tools/lib/apksigner.jar" verify --verbose $apk
    Invoke-CompanionTool "$tools/zipalign.exe" -c 4 $apk
    $meta = Invoke-CompanionTool "$tools/aapt2.exe" dump badging $apk
    $allowed = @('INTERNET','ACCESS_NETWORK_STATE','POST_NOTIFICATIONS','REQUEST_INSTALL_PACKAGES','RECEIVE_BOOT_COMPLETED') | ForEach-Object { "uses-permission: name='android.permission.$_'" }
    $actual = @($meta -match '^uses-permission')
    if ($meta[0] -notlike "package: name='io.github.maginazar.companion' *" -or (Compare-Object $allowed $actual -CaseSensitive)) {
        throw 'Unexpected identity or permissions. Review the package.'
    }
    Get-FileHash -Algorithm SHA256 -LiteralPath $apk
    Write-Output "File $apk"
} finally { Pop-Location }
