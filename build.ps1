$ErrorActionPreference = 'Stop'
$Root = $PSScriptRoot
$Sdk = 'C:\AndroidSDK'
$BuildTools = Join-Path $Sdk 'build-tools\35.0.0'
$AndroidJar = Join-Path $Sdk 'platforms\android-35\android.jar'
$JavaHome = 'C:\Java\jdk-21.0.10'
$Work = Join-Path $Root 'build'
New-Item -ItemType Directory -Force -Path "$Work\classes", "$Work\dex", "$Work\apksig" | Out-Null

# Extract just the open-source apksig library, not the desktop CLI and bundled providers.
Push-Location "$Work\apksig"
try { & "$JavaHome\bin\jar.exe" xf "$BuildTools\lib\apksigner.jar" com/android/apksig; if ($LASTEXITCODE) { throw 'Extract apksig failed' } }
finally { Pop-Location }
& "$JavaHome\bin\jar.exe" cf "$Work\apksig.jar" -C "$Work\apksig" com/android/apksig
if ($LASTEXITCODE) { throw 'Create apksig jar failed' }
$Sources = @("$Root\src\id\lia\packageganti\MainActivity.java", "$Root\src\id\lia\packageganti\ManifestEditor.java", "$Root\src\id\lia\packageganti\ApkProvider.java", "$Root\src\id\lia\packageganti\AppListActivity.java", "$Root\src\id\lia\packageganti\Ui.java", "$Root\src\id\lia\packageganti\HistoryActivity.java", "$Root\src\id\lia\packageganti\HistoryStore.java")
& "$JavaHome\bin\javac.exe" --release 8 -encoding UTF-8 -cp "$AndroidJar;$Work\apksig.jar" -d "$Work\classes" $Sources
if ($LASTEXITCODE) { throw 'javac failed' }
& "$JavaHome\bin\jar.exe" cf "$Work\app.jar" -C "$Work\classes" .
if ($LASTEXITCODE) { throw 'Create app jar failed' }
& "$BuildTools\d8.bat" --min-api 26 --lib $AndroidJar --output "$Work\dex" "$Work\app.jar" "$Work\apksig.jar"
if ($LASTEXITCODE) { throw 'd8 failed' }
& "$BuildTools\aapt2.exe" compile --dir "$Root\res" -o "$Work\resources.zip"
if ($LASTEXITCODE) { throw 'aapt2 compile failed' }
& "$BuildTools\aapt2.exe" link --manifest "$Root\AndroidManifest.xml" -I $AndroidJar -o "$Work\unsigned.apk" "$Work\resources.zip"
if ($LASTEXITCODE) { throw 'aapt2 failed' }
Push-Location "$Work\dex"
try { & "$JavaHome\bin\jar.exe" uf "$Work\unsigned.apk" classes.dex; if ($LASTEXITCODE) { throw 'Add dex failed' } }
finally { Pop-Location }
$Store = "$Root\local-signing.keystore"
if (!(Test-Path -LiteralPath $Store)) {
    & "$JavaHome\bin\keytool.exe" -genkeypair -keystore $Store -storepass packageganti -keypass packageganti -alias packageganti -keyalg RSA -keysize 2048 -validity 3650 -dname 'CN=Pakly, OU=Local, O=Local, C=ID'
    if ($LASTEXITCODE) { throw 'keytool failed' }
}
& "$BuildTools\apksigner.bat" sign --ks $Store --ks-key-alias packageganti --ks-pass pass:packageganti --key-pass pass:packageganti --out "$Root\Pakly.apk" "$Work\unsigned.apk"
if ($LASTEXITCODE) { throw 'Signing app failed' }
& "$BuildTools\apksigner.bat" verify --verbose "$Root\Pakly.apk"
if ($LASTEXITCODE) { throw 'Verify app failed' }
Write-Host "Built $Root\Pakly.apk"
