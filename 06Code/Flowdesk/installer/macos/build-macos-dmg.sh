#!/bin/bash
# Ejecutar este script en macOS para generar un instalador .dmg nativo con JRE embebido (requiere JDK 21+ con jpackage).
set -euo pipefail

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
RES_DIR="$BASE_DIR/FlowDesk.app/Contents/Resources"
OUT_DIR="$BASE_DIR/dmg-output"

if ! command -v jpackage >/dev/null 2>&1; then
    echo "Error: jpackage no encontrado. Instala Temurin JDK 21+ en macOS para generar el .dmg nativo." >&2
    exit 1
fi

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

jpackage \
    --type dmg \
    --name "FlowDesk" \
    --app-version "1.0.0" \
    --vendor "Imprenta Tumbaco - RuntimeDynamic" \
    --description "Sistema de Gestión FlowDesk" \
    --input "$RES_DIR" \
    --main-jar "Flowdesk-1.0.0.jar" \
    --main-class "com.runtimedynamic.flowdesk.view.FrmSplash" \
    --icon "$RES_DIR/FlowDesk.icns" \
    --dest "$OUT_DIR" \
    --mac-package-identifier "com.runtimedynamic.flowdesk" \
    --mac-package-name "FlowDesk" \
    --add-modules "java.base,java.desktop,java.logging,java.management,java.naming,java.prefs,java.security.jgss,java.security.sasl,jdk.naming.dns,jdk.crypto.ec,java.sql" \
    --java-options "-Dfile.encoding=UTF-8" \
    --java-options "-Dapple.laf.useScreenMenuBar=true"

echo "Instalador DMG generado en: $OUT_DIR"
