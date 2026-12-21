param(
    [string]$Version = "1.0.0"
)

$ErrorActionPreference = "Stop"

$AppName = "FlowDesk"
$ArtifactId = "Flowdesk"
$ProjectDir = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$TargetDir = Join-Path $ProjectDir "target"
$OutDir = Join-Path $TargetDir "installer-linux"
$StandaloneJar = Join-Path $TargetDir "$ArtifactId-$Version-standalone.jar"
$HeaderFile = Join-Path $PSScriptRoot "linux-installer-header.sh"
$OutInstaller = Join-Path $OutDir "$AppName-$Version-linux-installer.sh"
$OutDeb = Join-Path $OutDir "flowdesk_${Version}_all.deb"
$DeliverableDir = $PSScriptRoot

if (-not (Test-Path $StandaloneJar)) {
    throw "No se encontro $StandaloneJar. Ejecute 'mvn package' primero."
}

New-Item -ItemType Directory -Force -Path $OutDir | Out-Null

$pythonScript = @"
import base64
import hashlib
import io
import pathlib
import tarfile
import time

version = r'$Version'
project_dir = pathlib.Path(r'$ProjectDir')
jar_path = pathlib.Path(r'$StandaloneJar')
header_path = pathlib.Path(r'$HeaderFile')
out_sh = pathlib.Path(r'$OutInstaller')
out_deb = pathlib.Path(r'$OutDeb')

cfg = project_dir / 'config' / 'mongodb.properties'
icon = project_dir / 'src' / 'main' / 'resources' / 'images' / 'logo_imprenta.png'

# 1. Build universal self-extracting .sh installer
buf_sh = io.BytesIO()
with tarfile.open(fileobj=buf_sh, mode='w:gz') as tf:
    tf.add(jar_path, arcname=jar_path.name)
    if cfg.is_file():
        tf.add(cfg, arcname='config/mongodb.properties')
    if icon.is_file():
        tf.add(icon, arcname='flowdesk.png')

header_bytes = header_path.read_bytes().replace(b'\r\n', b'\n')
if not header_bytes.endswith(b'\n'):
    header_bytes += b'\n'

b64_bytes = base64.encodebytes(buf_sh.getvalue()).replace(b'\r\n', b'\n')
out_sh.write_bytes(header_bytes + b64_bytes)

# 2. Build Debian/Ubuntu .deb package (double-click installable)
def add_bytes_to_tar(tf, arcname, data, mode=0o644):
    ti = tarfile.TarInfo(name=arcname)
    ti.size = len(data)
    ti.mode = mode
    ti.uid = 0
    ti.gid = 0
    ti.uname = 'root'
    ti.gname = 'root'
    ti.mtime = int(time.time())
    tf.addfile(ti, io.BytesIO(data))

def add_dir_to_tar(tf, arcname, mode=0o755):
    ti = tarfile.TarInfo(name=arcname)
    ti.type = tarfile.DIRTYPE
    ti.mode = mode
    ti.uid = 0
    ti.gid = 0
    ti.uname = 'root'
    ti.gname = 'root'
    ti.mtime = int(time.time())
    tf.addfile(ti)

jar_bytes = jar_path.read_bytes()
cfg_bytes = cfg.read_bytes() if cfg.is_file() else b''
icon_bytes = icon.read_bytes() if icon.is_file() else b''

launcher_bytes = (
    '#!/usr/bin/env bash\n'
    'set -euo pipefail\n'
    'cd /opt/flowdesk\n'
    f'exec java -Dfile.encoding=UTF-8 -jar /opt/flowdesk/{jar_path.name} "$@"\n'
).encode('utf-8')

desktop_bytes = (
    '[Desktop Entry]\n'
    'Type=Application\n'
    'Version=1.0\n'
    'Name=FlowDesk\n'
    'Comment=Sistema de Gestion FlowDesk - Imprenta Tumbaco\n'
    'Exec=/usr/bin/flowdesk\n'
    'Icon=flowdesk\n'
    'Terminal=false\n'
    'Categories=Office;Finance;\n'
    'StartupWMClass=com-runtimedynamic-flowdesk-view-FrmSplash\n'
).encode('utf-8')

installed_bytes = len(jar_bytes) + len(cfg_bytes) + len(icon_bytes) + len(launcher_bytes) + len(desktop_bytes)
installed_kb = max(1, (installed_bytes + 1023) // 1024)

data_buf = io.BytesIO()
with tarfile.open(fileobj=data_buf, mode='w:gz') as tf:
    for d in [
        './', './opt/', './opt/flowdesk/', './opt/flowdesk/config/',
        './usr/', './usr/bin/', './usr/share/', './usr/share/applications/',
        './usr/share/icons/', './usr/share/icons/hicolor/',
        './usr/share/icons/hicolor/256x256/', './usr/share/icons/hicolor/256x256/apps/'
    ]:
        add_dir_to_tar(tf, d)
    add_bytes_to_tar(tf, f'./opt/flowdesk/{jar_path.name}', jar_bytes, 0o644)
    if cfg_bytes:
        add_bytes_to_tar(tf, './opt/flowdesk/config/mongodb.properties', cfg_bytes, 0o644)
    if icon_bytes:
        add_bytes_to_tar(tf, './opt/flowdesk/flowdesk.png', icon_bytes, 0o644)
        add_bytes_to_tar(tf, './usr/share/icons/hicolor/256x256/apps/flowdesk.png', icon_bytes, 0o644)
    add_bytes_to_tar(tf, './usr/bin/flowdesk', launcher_bytes, 0o755)
    add_bytes_to_tar(tf, './usr/share/applications/flowdesk.desktop', desktop_bytes, 0o644)

md5_lines = [
    f'{hashlib.md5(jar_bytes).hexdigest()}  opt/flowdesk/{jar_path.name}',
    f'{hashlib.md5(launcher_bytes).hexdigest()}  usr/bin/flowdesk',
    f'{hashlib.md5(desktop_bytes).hexdigest()}  usr/share/applications/flowdesk.desktop',
]
if cfg_bytes:
    md5_lines.append(f'{hashlib.md5(cfg_bytes).hexdigest()}  opt/flowdesk/config/mongodb.properties')
if icon_bytes:
    md5_lines.append(f'{hashlib.md5(icon_bytes).hexdigest()}  opt/flowdesk/flowdesk.png')
    md5_lines.append(f'{hashlib.md5(icon_bytes).hexdigest()}  usr/share/icons/hicolor/256x256/apps/flowdesk.png')
md5sums_bytes = ('\n'.join(md5_lines) + '\n').encode('utf-8')

control_bytes = (
    'Package: flowdesk\n'
    f'Version: {version}\n'
    'Section: office\n'
    'Priority: optional\n'
    'Architecture: all\n'
    f'Installed-Size: {installed_kb}\n'
    'Depends: openjdk-21-jre | java21-runtime | default-jre\n'
    'Maintainer: Runtime Dynamics <soporte@runtimedynamic.com>\n'
    'Description: Sistema de Gestion FlowDesk - Imprenta Tumbaco\n'
    ' Aplicacion de escritorio Java Swing para gestion de ordenes de trabajo,\n'
    ' clientes, catalogo, cotizaciones, caja y reportes PDF/CSV.\n'
).encode('utf-8')

postinst_bytes = (
    '#!/bin/sh\n'
    'set -e\n'
    'if command -v update-desktop-database >/dev/null 2>&1; then\n'
    '  update-desktop-database /usr/share/applications >/dev/null 2>&1 || true\n'
    'fi\n'
    'if command -v gtk-update-icon-cache >/dev/null 2>&1; then\n'
    '  gtk-update-icon-cache -f -t /usr/share/icons/hicolor >/dev/null 2>&1 || true\n'
    'fi\n'
).encode('utf-8')

ctrl_buf = io.BytesIO()
with tarfile.open(fileobj=ctrl_buf, mode='w:gz') as tf:
    add_bytes_to_tar(tf, './control', control_bytes, 0o644)
    add_bytes_to_tar(tf, './md5sums', md5sums_bytes, 0o644)
    add_bytes_to_tar(tf, './postinst', postinst_bytes, 0o755)

def ar_member(name, payload):
    mtime = int(time.time())
    header = (f'{name:<16}{mtime:<12}0     0     100644  {len(payload):<10}' + chr(96) + '\n').encode('ascii')
    assert len(header) == 60
    pad = b'\n' if (len(payload) % 2 == 1) else b''
    return header + payload + pad

deb_bytes = (
    b'!<arch>\n'
    + ar_member('debian-binary', b'2.0\n')
    + ar_member('control.tar.gz', ctrl_buf.getvalue())
    + ar_member('data.tar.gz', data_buf.getvalue())
)
out_deb.write_bytes(deb_bytes)
"@

python -c $pythonScript
if ($LASTEXITCODE -ne 0) {
    throw "Fallo la generacion de los instaladores Linux con Python."
}

Copy-Item $OutInstaller (Join-Path $DeliverableDir "$AppName-$Version-linux-installer.sh") -Force
Copy-Item $OutDeb (Join-Path $DeliverableDir "flowdesk_${Version}_all.deb") -Force

Write-Host "Instaladores Linux generados:"
Write-Host "  SH : $(Join-Path $DeliverableDir "$AppName-$Version-linux-installer.sh")"
Write-Host "  DEB: $(Join-Path $DeliverableDir "flowdesk_${Version}_all.deb")"
