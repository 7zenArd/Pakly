$ErrorActionPreference='Stop'
$Root=$PSScriptRoot
$Sdk='C:\AndroidSDK'
$Bt="$Sdk\build-tools\35.0.0"
$Android="$Sdk\platforms\android-35\android.jar"
$Java='C:\Java\jdk-21.0.10\bin'
$Out="$Root\build"
New-Item -ItemType Directory -Force "$Out\classes", "$Out\dex" | Out-Null
& "$Java\javac.exe" --release 8 -cp $Android -d "$Out\classes" "$Root\ContohActivity.java"
if($LASTEXITCODE){throw 'javac failed'}
& "$Java\jar.exe" cf "$Out\app.jar" -C "$Out\classes" .
& "$Bt\d8.bat" --min-api 26 --lib $Android --output "$Out\dex" "$Out\app.jar"
if($LASTEXITCODE){throw 'd8 failed'}
& "$Bt\aapt2.exe" link --manifest "$Root\AndroidManifest.xml" -I $Android -o "$Out\unsigned.apk"
Push-Location "$Out\dex"
try { & "$Java\jar.exe" uf "$Out\unsigned.apk" classes.dex } finally { Pop-Location }
$Clang='C:\AndroidSDK\ndk\28.2.13676358\toolchains\llvm\prebuilt\windows-x86_64\bin\clang.exe'
& $Clang --target=aarch64-linux-android26 -shared -fPIC '-Wl,-z,max-page-size=16384' "$Root\contoh.c" -o "$Out\libcontoh.so"
if($LASTEXITCODE){throw 'clang failed'}
python -c "import zipfile,sys; z=zipfile.ZipFile(sys.argv[1],'a'); z.write(sys.argv[2],'lib/arm64-v8a/libcontoh.so',compress_type=zipfile.ZIP_STORED); z.write(sys.argv[2],'lib/arm64-v8a/libkedua.so',compress_type=zipfile.ZIP_STORED); z.close()" "$Out\unsigned.apk" "$Out\libcontoh.so"
& "$Bt\zipalign.exe" -P 16 -f 4 "$Out\unsigned.apk" "$Out\aligned.apk"
if($LASTEXITCODE){throw 'zipalign failed'}
& "$Bt\apksigner.bat" sign --ks "$Root\..\local-signing.keystore" --ks-key-alias packageganti --ks-pass pass:packageganti --key-pass pass:packageganti --out "$Out\contoh.apk" "$Out\aligned.apk"
if($LASTEXITCODE){throw 'sign failed'}
Write-Host "Fixture: $Out\contoh.apk"
