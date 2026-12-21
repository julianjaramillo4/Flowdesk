param(
    [string]$Version = "1.0.0"
)

$ErrorActionPreference = "Stop"

$AppName = "FlowDesk"
$ArtifactId = "Flowdesk"
$AppPublisher = "Imprenta Tumbaco - RuntimeDynamic"
$AppDescription = "Sistema de Gestion FlowDesk"
$MainClass = "com.runtimedynamic.flowdesk.view.FrmSplash"
$UpgradeUuid = "8F2A6B1C-4D3E-4A9F-B8C1-2E4D6F8A1B3C"

$ProjectDir = Split-Path -Parent $PSScriptRoot
$TargetDir = Join-Path $ProjectDir "target"
$InputDir = Join-Path $TargetDir "jpackage-input"
$OutDir = Join-Path $TargetDir "installer"
$IconFile = Join-Path $PSScriptRoot "flowdesk.ico"
$JarFile = Join-Path $TargetDir "$ArtifactId-$Version.jar"

function Resolve-JdkBin {
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += (Join-Path $env:JAVA_HOME "bin") }

    $cmd = Get-Command jpackage.exe -ErrorAction SilentlyContinue
    if ($cmd) { $candidates += (Split-Path -Parent $cmd.Source) }

    $roots = @(
        "C:\Program Files\Eclipse Adoptium",
        "C:\Program Files\Java",
        "C:\Program Files\Microsoft",
        "C:\Program Files\Zulu",
        "C:\Program Files\Amazon Corretto",
        "C:\Program Files\Apache NetBeans\jdk",
        (Join-Path $env:USERPROFILE ".jdks")
    )
    foreach ($root in $roots) {
        if (-not (Test-Path $root)) { continue }
        if (Test-Path (Join-Path $root "bin\jpackage.exe")) {
            $candidates += (Join-Path $root "bin")
        } else {
            Get-ChildItem $root -Directory -ErrorAction SilentlyContinue | ForEach-Object {
                $candidates += (Join-Path $_.FullName "bin")
            }
        }
    }

    foreach ($bin in $candidates) {
        if ((Test-Path (Join-Path $bin "jpackage.exe")) -and
            (Test-Path (Join-Path $bin "javac.exe")) -and
            (Test-Path (Join-Path $bin "jar.exe"))) {
            return $bin
        }
    }
    throw "No se encontro un JDK 21+ con jpackage.exe, javac.exe y jar.exe. Instale Eclipse Temurin JDK 21 o configure JAVA_HOME."
}

function Resolve-Maven {
    $cmd = Get-Command mvn.cmd -ErrorAction SilentlyContinue
    if (-not $cmd) { $cmd = Get-Command mvn -ErrorAction SilentlyContinue }
    if ($cmd) { return $cmd.Source }

    $known = @(
        "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd",
        "C:\Program Files\Apache Maven\bin\mvn.cmd",
        "C:\apache-maven\bin\mvn.cmd"
    )
    foreach ($path in $known) {
        if (Test-Path $path) { return $path }
    }
    return $null
}

function Resolve-MavenJar {
    param([string]$Pattern)
    $m2 = Join-Path $env:USERPROFILE ".m2\repository"
    if (-not (Test-Path $m2)) { return $null }
    $found = Get-ChildItem $m2 -Recurse -Filter $Pattern -File -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) { return $found.FullName }
    return $null
}

function Resolve-Wix {
    $candidates = @()
    if ($env:WIX) { $candidates += $env:WIX }
    $candidates += (Join-Path $env:LOCALAPPDATA "FlowDeskTools\wix314")
    $candidates += @(
        "C:\Program Files (x86)\WiX Toolset v3.14\bin",
        "C:\Program Files\WiX Toolset v3.14\bin",
        "C:\Program Files (x86)\WiX Toolset v3.11\bin",
        "C:\Program Files\WiX Toolset v3.11\bin"
    )
    $cmdCandle = Get-Command candle.exe -ErrorAction SilentlyContinue
    if ($cmdCandle) { $candidates += (Split-Path -Parent $cmdCandle.Source) }

    foreach ($dir in $candidates) {
        if ($dir -and (Test-Path (Join-Path $dir "candle.exe")) -and (Test-Path (Join-Path $dir "light.exe"))) {
            return $dir
        }
    }

    Write-Host "==> WiX Toolset no encontrado. Descargando WiX 3.14 (solo la primera vez)..."
    $toolsDir = Join-Path $env:LOCALAPPDATA "FlowDeskTools"
    $wixDir = Join-Path $toolsDir "wix314"
    $zipPath = Join-Path $toolsDir "wix314-binaries.zip"
    New-Item -ItemType Directory -Force -Path $toolsDir | Out-Null
    try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 } catch { }
    if (-not (Test-Path $zipPath)) {
        Invoke-WebRequest -Uri "https://github.com/wixtoolset/wix3/releases/download/wix3141rtm/wix314-binaries.zip" -OutFile $zipPath -UseBasicParsing
    }
    if (-not (Test-Path (Join-Path $wixDir "candle.exe"))) {
        Expand-Archive -Path $zipPath -DestinationPath $wixDir -Force
    }
    if ((Test-Path (Join-Path $wixDir "candle.exe")) -and (Test-Path (Join-Path $wixDir "light.exe"))) {
        return $wixDir
    }
    throw "No se pudo preparar WiX Toolset 3.14 para generar el instalador .exe."
}

$JdkBin = Resolve-JdkBin
$Javac = Join-Path $JdkBin "javac.exe"
$JarTool = Join-Path $JdkBin "jar.exe"
$Jpackage = Join-Path $JdkBin "jpackage.exe"
$Jdeps = Join-Path $JdkBin "jdeps.exe"
Write-Host "==> JDK detectado: $JdkBin"

$Deps = @(
    "org\mongodb\mongodb-driver-sync\5.2.1\mongodb-driver-sync-5.2.1.jar",
    "org\mongodb\mongodb-driver-core\5.2.1\mongodb-driver-core-5.2.1.jar",
    "org\mongodb\bson\5.2.1\bson-5.2.1.jar",
    "org\mongodb\bson-record-codec\5.2.1\bson-record-codec-5.2.1.jar",
    "com\github\librepdf\openpdf\2.0.3\openpdf-2.0.3.jar",
    "org\slf4j\slf4j-api\2.0.16\slf4j-api-2.0.16.jar",
    "org\slf4j\slf4j-nop\2.0.16\slf4j-nop-2.0.16.jar"
)

$Mvn = Resolve-Maven
$BuiltWithMaven = $false
if ($Mvn) {
    Write-Host "==> 1. Compilando y empaquetando con Maven: $Mvn"
    & $Mvn -f (Join-Path $ProjectDir "pom.xml") clean package
    if ($LASTEXITCODE -eq 0 -and (Test-Path $JarFile) -and (Test-Path (Join-Path $TargetDir "lib"))) {
        $BuiltWithMaven = $true
    } else {
        Write-Warning "Maven no pudo completar el empaquetado; se intentara con javac + dependencias locales."
    }
}

if (-not $BuiltWithMaven) {
    Write-Host "==> 1. Compilando con javac y dependencias locales de Maven..."
    $depJars = @()
    foreach ($rel in $Deps) {
        $path = Join-Path (Join-Path $env:USERPROFILE ".m2\repository") $rel
        if (-not (Test-Path $path)) {
            $path = Resolve-MavenJar (Split-Path -Leaf $rel)
        }
        if (-not $path -or -not (Test-Path $path)) {
            throw "Falta la dependencia: $(Split-Path -Leaf $rel). Ejecute Maven una vez o descargue las dependencias del proyecto."
        }
        $depJars += $path
    }

    $buildClasses = Join-Path $TargetDir "build-classes"
    Remove-Item -Recurse -Force $buildClasses -ErrorAction SilentlyContinue
    New-Item -ItemType Directory -Force -Path $buildClasses | Out-Null

    $sources = Get-ChildItem (Join-Path $ProjectDir "src\main\java") -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    $cp = $depJars -join ";"
    & $Javac -encoding UTF-8 -cp $cp -d $buildClasses @sources
    if ($LASTEXITCODE -ne 0) { throw "Fallo la compilacion con javac (codigo $LASTEXITCODE)." }

    $resources = Join-Path $ProjectDir "src\main\resources"
    if (Test-Path $resources) {
        Copy-Item (Join-Path $resources "*") $buildClasses -Recurse -Force
    }

    $manifest = Join-Path $TargetDir "MANIFEST.MF"
    @(
        "Manifest-Version: 1.0",
        "Main-Class: $MainClass",
        "Implementation-Title: $AppName",
        "Implementation-Version: $Version",
        ""
    ) | Out-File -Encoding ascii $manifest

    Remove-Item -Force $JarFile -ErrorAction SilentlyContinue
    & $JarTool cfm $JarFile $manifest -C $buildClasses .
    if ($LASTEXITCODE -ne 0) { throw "Fallo la creacion del JAR (codigo $LASTEXITCODE)." }
}

$InputDir = Join-Path $TargetDir "jpackage-input"
Remove-Item -Recurse -Force $InputDir, $OutDir -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path (Join-Path $InputDir "lib"), (Join-Path $InputDir "config"), $OutDir | Out-Null

Copy-Item $JarFile $InputDir
if ($BuiltWithMaven) {
    Copy-Item (Join-Path $TargetDir "lib\*.jar") (Join-Path $InputDir "lib")
} else {
    foreach ($path in $depJars) {
        Copy-Item $path (Join-Path $InputDir "lib")
    }
}
$configFile = Join-Path $ProjectDir "config\mongodb.properties"
if (Test-Path $configFile) {
    Copy-Item $configFile (Join-Path $InputDir "config")
} else {
    Write-Warning "No existe config\mongodb.properties; la aplicacion pedira configurar la conexion MongoDB en el primer inicio."
}

Write-Host "==> 2. Resolviendo modulos JDK con jdeps..."
$jdepsOut = & $Jdeps --multi-release 21 --ignore-missing-deps --print-module-deps --class-path (Join-Path $InputDir "lib\*") (Join-Path $InputDir "$ArtifactId-$Version.jar") 2>$null
$modules = (@($jdepsOut -split ',') + @(
    "java.base", "java.desktop", "java.logging", "java.management", "java.naming",
    "java.prefs", "java.security.jgss", "java.security.sasl", "java.sql",
    "jdk.naming.dns", "jdk.crypto.ec"
) | ForEach-Object { $_.Trim() } | Where-Object { $_ -and $_ -notmatch "Error" } | Select-Object -Unique) -join ','

Write-Host "==> 3. Generando aplicacion nativa con jpackage..."
& $Jpackage `
    --type app-image `
    --name $AppName `
    --app-version $Version `
    --vendor $AppPublisher `
    --description $AppDescription `
    --input $InputDir `
    --main-jar "$ArtifactId-$Version.jar" `
    --main-class $MainClass `
    --icon $IconFile `
    --dest $OutDir `
    --add-modules $modules `
    --java-options "-Dfile.encoding=UTF-8"
if ($LASTEXITCODE -ne 0) { throw "Fallo jpackage --type app-image (codigo $LASTEXITCODE)." }

Write-Host "==> 4. Generando instalador ejecutable (doble clic) con WiX..."
$WixDir = Resolve-Wix
$env:WIX = $WixDir
$env:PATH = "$WixDir;$env:PATH"

& $Jpackage `
    --type exe `
    --name $AppName `
    --app-version $Version `
    --vendor $AppPublisher `
    --description $AppDescription `
    --app-image (Join-Path $OutDir $AppName) `
    --icon $IconFile `
    --dest $OutDir `
    --win-dir-chooser `
    --win-menu `
    --win-menu-group $AppName `
    --win-shortcut `
    --win-per-user-install `
    --win-upgrade-uuid $UpgradeUuid
if ($LASTEXITCODE -ne 0) { throw "Fallo jpackage --type exe (codigo $LASTEXITCODE)." }

$builtExe = Join-Path $OutDir "$AppName-$Version.exe"
$setupExe = Join-Path $OutDir "$AppName-$Version-setup.exe"
if (-not (Test-Path $builtExe)) {
    throw "jpackage no genero el instalador esperado: $builtExe"
}
Copy-Item $builtExe $setupExe -Force

Write-Host "==> 5. Generando instalador MSI (doble clic, compatible con Smart App Control)..."
& $Jpackage `
    --type msi `
    --name $AppName `
    --app-version $Version `
    --vendor $AppPublisher `
    --description $AppDescription `
    --app-image (Join-Path $OutDir $AppName) `
    --icon $IconFile `
    --dest $OutDir `
    --win-menu `
    --win-menu-group $AppName `
    --win-shortcut `
    --win-per-user-install `
    --win-upgrade-uuid $UpgradeUuid
if ($LASTEXITCODE -ne 0) { throw "Fallo jpackage --type msi (codigo $LASTEXITCODE)." }

$msiFile = Join-Path $OutDir "$AppName-$Version.msi"
if (-not (Test-Path $msiFile)) {
    throw "jpackage no genero el instalador esperado: $msiFile"
}

$deliverableDir = Join-Path (Split-Path -Parent (Split-Path -Parent $ProjectDir)) "07Other"
if (Test-Path $deliverableDir) {
    Copy-Item $setupExe (Join-Path $deliverableDir "$AppName-$Version-setup.exe") -Force
    Copy-Item $msiFile (Join-Path $deliverableDir "$AppName-$Version.msi") -Force
    Write-Host "Instaladores copiados tambien a: $deliverableDir"
}

Write-Host ""
Write-Host "Instaladores listos (doble clic para instalar):"
Write-Host "  EXE: $setupExe"
Write-Host "  MSI: $msiFile"
