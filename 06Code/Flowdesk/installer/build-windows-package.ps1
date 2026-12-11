$ErrorActionPreference = "Stop"

$ProjectDir = Split-Path -Parent $PSScriptRoot
$MvnCmd = "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd"
$JdkBin = "C:\Program Files\Apache NetBeans\jdk\bin"

Write-Host "==> 1. Limpiando, probando y generando JAR en NetBeans Maven..."
& $MvnCmd -f (Join-Path $ProjectDir "pom.xml") clean package
if ($LASTEXITCODE -ne 0) {
    throw "Falló mvn clean package con código $LASTEXITCODE"
}

$InputDir = Join-Path $ProjectDir "target\jpackage-input"
$OutDir = Join-Path $ProjectDir "target\installer"
Remove-Item -Recurse -Force $InputDir, $OutDir -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path (Join-Path $InputDir "lib"), (Join-Path $InputDir "config"), $OutDir | Out-Null

Copy-Item (Join-Path $ProjectDir "target\Flowdesk-1.0.0.jar") $InputDir
Copy-Item (Join-Path $ProjectDir "target\lib\*.jar") (Join-Path $InputDir "lib")
if (Test-Path (Join-Path $ProjectDir "config\mongodb.properties")) {
    Copy-Item (Join-Path $ProjectDir "config\mongodb.properties") (Join-Path $InputDir "config")
}

Write-Host "==> 2. Resolviendo módulos JDK con jdeps..."
$Deps = & (Join-Path $JdkBin "jdeps.exe") --multi-release 21 --ignore-missing-deps --print-module-deps --class-path (Join-Path $InputDir "lib\*") (Join-Path $InputDir "Flowdesk-1.0.0.jar")
$Modules = (@($Deps -split ',') + @("java.naming", "jdk.naming.dns", "jdk.crypto.ec", "java.prefs", "java.desktop", "java.sql", "java.management") | Where-Object { $_ -and $_ -notmatch "Error" } | Select-Object -Unique) -join ','

Write-Host "==> 3. Empaquetando app nativa FlowDesk.exe con jpackage..."
& (Join-Path $JdkBin "jpackage.exe") `
    --type app-image `
    --name FlowDesk `
    --app-version 1.0.0 `
    --vendor "Imprenta Tumbaco - RuntimeDynamic" `
    --description "Sistema de Gestión FlowDesk" `
    --input $InputDir `
    --main-jar Flowdesk-1.0.0.jar `
    --main-class com.runtimedynamic.flowdesk.view.FrmSplash `
    --icon (Join-Path $PSScriptRoot "flowdesk.ico") `
    --dest $OutDir `
    --add-modules $Modules `
    --java-options "-Dfile.encoding=UTF-8"

if ($LASTEXITCODE -ne 0) {
    throw "Falló jpackage --type app-image con código $LASTEXITCODE"
}

$IsccCandidates = @(
    (Join-Path $env:LOCALAPPDATA "Programs\Inno Setup 6\ISCC.exe"),
    (Join-Path $env:LOCALAPPDATA "Programs\Inno Setup 5\ISCC.exe"),
    "C:\Program Files (x86)\Inno Setup 6\ISCC.exe",
    "C:\Program Files\Inno Setup 6\ISCC.exe",
    "C:\Program Files (x86)\Inno Setup 5\ISCC.exe"
)
$Iscc = $IsccCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $Iscc) {
    $IsccCmd = Get-Command iscc -ErrorAction SilentlyContinue
    if ($IsccCmd) { $Iscc = $IsccCmd.Source }
}

if ($Iscc) {
    Write-Host "==> 4. Compilando instalador setup.exe con Inno Setup ($Iscc)..."
    & $Iscc (Join-Path $PSScriptRoot "FlowDesk.iss")
    if ($LASTEXITCODE -ne 0) {
        throw "Falló Inno Setup con código $LASTEXITCODE"
    }
    Write-Host "Instalador creado en: $OutDir\FlowDesk-1.0.0-setup.exe"
    exit 0
}

$HasWix = (Get-Command wix, candle, light -ErrorAction SilentlyContinue) -ne $null
if ($HasWix) {
    Write-Host "==> 4. Compilando instalador .exe con jpackage + WiX..."
    & (Join-Path $JdkBin "jpackage.exe") `
        --type exe `
        --name FlowDesk `
        --app-version 1.0.0 `
        --vendor "Imprenta Tumbaco - RuntimeDynamic" `
        --description "Sistema de Gestión FlowDesk" `
        --app-image (Join-Path $OutDir "FlowDesk") `
        --icon (Join-Path $PSScriptRoot "flowdesk.ico") `
        --dest $OutDir `
        --win-dir-chooser `
        --win-menu `
        --win-menu-group "FlowDesk" `
        --win-shortcut
    if ($LASTEXITCODE -ne 0) {
        throw "Falló jpackage --type exe con código $LASTEXITCODE"
    }
    exit 0
}

Write-Warning "No se encontró Inno Setup (ISCC.exe) ni WiX Toolset (wix.exe / candle.exe + light.exe) en el equipo para compilar setup.exe."
Write-Host "Se generó correctamente el JAR limpio, el standalone JAR y la aplicación nativa en: $OutDir\FlowDesk\FlowDesk.exe"
