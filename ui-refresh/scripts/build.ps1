[CmdletBinding()]
param(
    [string]$BaseApk = $env:BASE_APK,
    [string]$VersionName = $env:VERSION_NAME,
    [int]$VersionCode = $(if ($env:VERSION_CODE) { [int]$env:VERSION_CODE } else { 0 }),
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$Python = $env:PYTHON,
    [string]$AndroidHome = $env:ANDROID_HOME,
    [string]$Tools = $env:FATFISH_TOOLS,
    [string]$JadxJar = $env:JADX_JAR,
    [string]$R8Jar = $env:R8_JAR,
    [string]$SigningDir = $env:SIGNING_DIR,
    [string]$SignerJar = $env:UBER_APK_SIGNER_JAR,
    [string]$BuildDir = $env:FATFISH_BUILD_DIR
)

$ErrorActionPreference = 'Stop'
$taskRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$work = (Resolve-Path (Join-Path $taskRoot '..')).Path
$workspace = (Resolve-Path (Join-Path $work '..\..')).Path
$patch = Join-Path $work 'patch'
if (-not $JavaHome) { $JavaHome = Join-Path $workspace 'grok\c-runner-toolchain\jdk-17.0.21.1+2' }
if (-not $Python) { $Python = Join-Path $env:USERPROFILE '.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe' }
if (-not $AndroidHome) { $AndroidHome = Join-Path $workspace 'grok\android-sdk' }
if (-not $Tools) { $Tools = Join-Path $workspace 'grok\tools' }
if (-not $JadxJar) { $JadxJar = Join-Path $Tools 'jadx\lib\jadx-1.5.7-all.jar' }
if (-not $R8Jar) { $R8Jar = Join-Path $AndroidHome 'cmdline-tools\latest\lib\r8.jar' }
if (-not $SigningDir) { $SigningDir = Join-Path (Split-Path -Parent $work) 'signing' }
if (-not $SignerJar) { $SignerJar = Join-Path $Tools 'uber-apk-signer.jar' }
if (-not $BuildDir) { $BuildDir = Join-Path $taskRoot 'build' }
$BuildDir = [IO.Path]::GetFullPath($BuildDir)
$jdk = Join-Path $JavaHome 'bin'
$platform = Join-Path $AndroidHome 'platforms\android-34\android.jar'
$xlsReader = Join-Path $patch 'third-party\jexcelapi\jxl-2.6.12.jar'
$release = Get-Content -LiteralPath (Join-Path $work 'release.json') -Raw | ConvertFrom-Json
if (-not $VersionName) { $VersionName = $release.versionName }
if ($VersionCode -eq 0) { $VersionCode = [int]$release.versionCode }
if ($VersionCode -lt 1 -or $VersionCode -gt 2100000000) { throw 'Invalid versionCode' }

foreach ($required in @($Python, "$jdk\java.exe", "$jdk\javac.exe", "$jdk\jar.exe", $platform, $R8Jar, $JadxJar, $SignerJar, $xlsReader)) {
    if (-not (Test-Path -LiteralPath $required -PathType Leaf)) { throw "Required build input not found: $required" }
}
if (-not $BaseApk) {
    $resolvedBase = & $Python -c 'import sys,json;sys.path.insert(0,sys.argv[1]);from build_config import source_apk;print(json.dumps(str(source_apk())))' $PSScriptRoot
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    $BaseApk = $resolvedBase | ConvertFrom-Json
}
if (-not (Test-Path -LiteralPath $BaseApk -PathType Leaf)) { throw "BASE_APK not found: $BaseApk" }
$env:FATFISH_BUILD_DIR = $BuildDir
$env:UBER_APK_SIGNER_JAR = $SignerJar
$env:BASE_APK = (Resolve-Path -LiteralPath $BaseApk).Path
New-Item -ItemType Directory -Force -Path $BuildDir | Out-Null
foreach ($directory in @('stubs', 'classes', 'dex', 'smali')) {
    $path = Join-Path $BuildDir $directory
    if (Test-Path -LiteralPath $path) { Remove-Item -LiteralPath $path -Recurse -Force }
    New-Item -ItemType Directory -Force -Path $path | Out-Null
}

$stubs = @(Get-ChildItem -LiteralPath "$patch\stubs" -Filter '*.java' -Recurse | Sort-Object FullName | ForEach-Object FullName)
& "$jdk\javac.exe" -encoding UTF-8 --release 8 -cp $platform -d "$BuildDir\stubs" $stubs
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
$sources = @(Get-ChildItem -LiteralPath "$patch\src" -Filter '*.java' -Recurse | Sort-Object FullName | ForEach-Object FullName)
& "$jdk\javac.exe" -encoding UTF-8 --release 8 -cp "$platform;$BuildDir\stubs;$xlsReader" -d "$BuildDir\classes" $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& "$jdk\jar.exe" --create --file "$BuildDir\patch.jar" --date=2000-01-01T00:00:00Z -C "$BuildDir\classes" .
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& "$jdk\java.exe" -cp $R8Jar com.android.tools.r8.D8 --lib $platform --classpath "$BuildDir\stubs" --classpath $xlsReader --min-api 26 --output "$BuildDir\dex" "$BuildDir\patch.jar"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
$patchDex = @(Get-ChildItem -LiteralPath "$BuildDir\dex" -Filter '*.dex')
if ($patchDex.Count -ne 1 -or $patchDex[0].Name -ne 'classes.dex') { throw 'Patch compilation must produce exactly dex/classes.dex' }
& $Python "$PSScriptRoot\baseline.py"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& "$jdk\java.exe" -cp $JadxJar com.android.tools.smali.baksmali.Main disassemble "$BuildDir\classes3.dex" -o "$BuildDir\smali"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
$smaliPatches = Join-Path $taskRoot 'smali-patches'
foreach ($file in Get-ChildItem -LiteralPath $smaliPatches -Filter '*.smali' -Recurse) {
    $relative = $file.FullName.Substring($smaliPatches.Length).TrimStart('\', '/')
    $destination = Join-Path "$BuildDir\smali" $relative
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $destination) | Out-Null
    Copy-Item -LiteralPath $file.FullName -Destination $destination -Force
}
& "$jdk\java.exe" -cp $JadxJar com.android.tools.smali.smali.Main assemble "$BuildDir\smali" -o "$BuildDir\classes3-new.dex"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& $Python "$PSScriptRoot\assemble.py" --version-name $VersionName --version-code $VersionCode
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& "$BuildDir\win-zipalign_33_0_2.exe" -f -p 4 "$BuildDir\unsigned.apk" "$BuildDir\aligned.apk"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& "$jdk\java.exe" --class-path $SignerJar "$work\security-audit\scripts\ReleaseSign.java" $SigningDir "$BuildDir\aligned.apk" "$BuildDir\release.apk"
exit $LASTEXITCODE
