param(
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

$MacInstallerDir = $PSScriptRoot
$ProjectDir = Split-Path -Parent (Split-Path -Parent $MacInstallerDir)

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
    throw "No se encontró Maven (mvn.cmd). Instala Maven o Apache NetBeans."
}

$CleanJar = Join-Path $ProjectDir "target\Flowdesk-1.0.0.jar"
$StandaloneJar = Join-Path $ProjectDir "target\Flowdesk-1.0.0-standalone.jar"
$LibDir = Join-Path $ProjectDir "target\lib"

if (-not $SkipBuild -or -not (Test-Path $CleanJar) -or -not (Test-Path $StandaloneJar) -or -not (Test-Path $LibDir)) {
    $MvnCmd = Resolve-Maven
    Write-Host "==> Generando JARs de FlowDesk con Maven: $MvnCmd"
    & $MvnCmd -f (Join-Path $ProjectDir "pom.xml") package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        throw "Falló mvn package con código $LASTEXITCODE"
    }
}

function Write-Utf8LfFile {
    param(
        [string]$SourcePath,
        [string]$DestPath
    )
    $content = [System.IO.File]::ReadAllText($SourcePath, [System.Text.Encoding]::UTF8)
    $lf = $content -replace "`r`n", "`n"
    $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllText($DestPath, $lf, $utf8NoBom)
}

function Write-AppleIcns {
    param(
        [string]$PngPath,
        [string]$IcnsPath
    )
    Add-Type -AssemblyName System.Drawing
    $src = [System.Drawing.Image]::FromFile($PngPath)
    $chunks = @(
        @{ Type = "ic08"; Size = 256 },
        @{ Type = "ic09"; Size = 512 }
    )
    $encodedChunks = @()
    $totalSize = 8
    foreach ($chunk in $chunks) {
        $s = $chunk.Size
        $bmp = New-Object System.Drawing.Bitmap($s, $s)
        $g = [System.Drawing.Graphics]::FromImage($bmp)
        $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
        $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
        $g.DrawImage($src, 0, 0, $s, $s)
        $g.Dispose()
        $ms = New-Object System.IO.MemoryStream
        $bmp.Save($ms, [System.Drawing.Imaging.ImageFormat]::Png)
        $pngBytes = $ms.ToArray()
        $ms.Dispose()
        $bmp.Dispose()
        $chunkLen = 8 + $pngBytes.Length
        $totalSize += $chunkLen
        $encodedChunks += @{ Type = $chunk.Type; Len = $chunkLen; Data = $pngBytes }
    }
    $src.Dispose()

    $fs = [System.IO.File]::Create($IcnsPath)
    $writeBE = {
        param([uint32]$val)
        $bytes = [BitConverter]::GetBytes($val)
        [Array]::Reverse($bytes)
        $fs.Write($bytes, 0, 4)
    }
    $fs.Write([System.Text.Encoding]::ASCII.GetBytes("icns"), 0, 4)
    & $writeBE ([uint32]$totalSize)
    foreach ($c in $encodedChunks) {
        $fs.Write([System.Text.Encoding]::ASCII.GetBytes($c.Type), 0, 4)
        & $writeBE ([uint32]$c.Len)
        $fs.Write($c.Data, 0, $c.Data.Length)
    }
    $fs.Dispose()
}

$IcnsFile = Join-Path $MacInstallerDir "FlowDesk.icns"
$LogoPng = Join-Path $ProjectDir "src\main\resources\images\logo_imprenta.png"
Write-Host "==> 1. Generando icono macOS FlowDesk.icns..."
Write-AppleIcns -PngPath $LogoPng -IcnsPath $IcnsFile

$DistRoot = Join-Path $ProjectDir "target\macos-dist"
$AppDir = Join-Path $DistRoot "FlowDesk.app"
$ContentsDir = Join-Path $AppDir "Contents"
$MacOsDir = Join-Path $ContentsDir "MacOS"
$ResDir = Join-Path $ContentsDir "Resources"
$ResLibDir = Join-Path $ResDir "lib"
$ResConfigDir = Join-Path $ResDir "config"
$StandaloneDir = Join-Path $DistRoot "FlowDesk-Standalone"
$StandaloneConfigDir = Join-Path $StandaloneDir "config"

Remove-Item -Recurse -Force $DistRoot -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $MacOsDir, $ResLibDir, $ResConfigDir, $StandaloneConfigDir | Out-Null

Write-Host "==> 2. Estructurando bundle FlowDesk.app..."
Write-Utf8LfFile -SourcePath (Join-Path $MacInstallerDir "Info.plist") -DestPath (Join-Path $ContentsDir "Info.plist")
[System.IO.File]::WriteAllText((Join-Path $ContentsDir "PkgInfo"), "APPL????", (New-Object System.Text.UTF8Encoding($false)))
Write-Utf8LfFile -SourcePath (Join-Path $MacInstallerDir "FlowDesk-launcher.sh") -DestPath (Join-Path $MacOsDir "FlowDesk")

Copy-Item $IcnsFile (Join-Path $ResDir "FlowDesk.icns")
Copy-Item $LogoPng (Join-Path $ResDir "logo_imprenta.png")
Copy-Item $CleanJar (Join-Path $ResDir "Flowdesk-1.0.0.jar")
Copy-Item (Join-Path $LibDir "*.jar") $ResLibDir
Copy-Item (Join-Path $ProjectDir "config\*") $ResConfigDir

Write-Host "==> 3. Copiando paquete standalone y lanzadores de distribución..."
Copy-Item $StandaloneJar (Join-Path $StandaloneDir "Flowdesk-1.0.0-standalone.jar")
Copy-Item (Join-Path $ProjectDir "config\*") $StandaloneConfigDir

Write-Utf8LfFile -SourcePath (Join-Path $MacInstallerDir "FlowDesk-Launch.command") -DestPath (Join-Path $DistRoot "FlowDesk-Launch.command")
Write-Utf8LfFile -SourcePath (Join-Path $MacInstallerDir "run-flowdesk.sh") -DestPath (Join-Path $DistRoot "run-flowdesk.sh")
Write-Utf8LfFile -SourcePath (Join-Path $MacInstallerDir "build-macos-dmg.sh") -DestPath (Join-Path $DistRoot "build-macos-dmg.sh")
Write-Utf8LfFile -SourcePath (Join-Path $MacInstallerDir "README_MACOS.txt") -DestPath (Join-Path $DistRoot "README_MACOS.txt")

$GitBash = "C:\Program Files\Git\bin\bash.exe"
$TarArchive = Join-Path $DistRoot "FlowDesk-1.0.0-macos.tar.gz"
if (Test-Path $GitBash) {
    Write-Host "==> 4. Empaquetando archivo comprimido con permisos POSIX (tar.gz)..."
    Push-Location $DistRoot
    try {
        & $GitBash -c "chmod +x FlowDesk.app/Contents/MacOS/FlowDesk FlowDesk-Launch.command run-flowdesk.sh build-macos-dmg.sh && tar -czf FlowDesk-1.0.0-macos.tar.gz FlowDesk.app FlowDesk-Standalone FlowDesk-Launch.command run-flowdesk.sh build-macos-dmg.sh README_MACOS.txt"
        if ($LASTEXITCODE -ne 0) {
            throw "Falló la creación de FlowDesk-1.0.0-macos.tar.gz con código $LASTEXITCODE"
        }
    } finally {
        Pop-Location
    }
}

Write-Host "Distribución macOS generada en: $DistRoot"
