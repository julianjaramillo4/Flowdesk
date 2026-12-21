# FlowDesk · Instaladores

Esta carpeta contiene los instaladores y scripts de empaquetado de **FlowDesk** organizados por sistema operativo:

## 1. Windows (`windows/`)
- `windows/FlowDesk-1.0.0-setup.exe` — Instalador ejecutable para Windows (doble clic para instalar).
- `windows/build-windows-package.ps1` — Script PowerShell para compilar y regenerar el instalador de Windows.
- `windows/FlowDesk.iss` — Script de Inno Setup para generar un asistente clásico de instalación (`setup.exe`).
- `windows/flowdesk.ico` — Ícono de la aplicación en Windows.

## 2. Linux (`linux/`)
- `linux/flowdesk_1.0.0_all.deb` — Paquete instalable con **doble clic** para Ubuntu / Debian / Linux Mint (instala en `/opt/flowdesk`, registra el lanzador `/usr/bin/flowdesk` y el acceso en el menú de aplicaciones).
- `linux/FlowDesk-1.0.0-linux-installer.sh` — Instalador universal autoextraíble para cualquier distribución Linux (requiere Java 21+):
  ```bash
  chmod +x FlowDesk-1.0.0-linux-installer.sh
  ./FlowDesk-1.0.0-linux-installer.sh
  ```
  Opciones: `--user` (por defecto, instala en `~/.local/share/flowdesk`), `--system` (instala en `/opt/flowdesk` con `sudo`), `--uninstall`.
- `linux/build-linux-package.sh` — Script para compilar el instalador `.sh` (y `.deb` con `jpackage`) directamente en Linux.
- `linux/build-linux-installer.ps1` — Script para regenerar `flowdesk_1.0.0_all.deb` y `FlowDesk-1.0.0-linux-installer.sh` desde Windows.

## 3. macOS (`macos/`)
- Scripts y recursos (`Info.plist`, `FlowDesk.icns`, `build-macos-dmg.sh`, `build-macos-package.ps1`) para generar el paquete `.app` y `.dmg` en macOS.
