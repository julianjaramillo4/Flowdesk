#!/bin/bash
set -euo pipefail

APP_MACOS_DIR="$(cd "$(dirname "$0")" && pwd)"
CONTENTS_DIR="$(cd "$APP_MACOS_DIR/.." && pwd)"
RES_DIR="$CONTENTS_DIR/Resources"

find_java() {
    if [[ -x "/usr/libexec/java_home" ]]; then
        for ver in 27 26 25 24 23 22 21 "21+"; do
            local jh
            jh="$(/usr/libexec/java_home -v "$ver" 2>/dev/null || true)"
            if [[ -n "$jh" && -x "$jh/bin/java" ]]; then
                echo "$jh/bin/java"
                return 0
            fi
        done
    fi
    if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
        echo "$JAVA_HOME/bin/java"
        return 0
    fi
    for candidate in \
        "/opt/homebrew/opt/openjdk@21/bin/java" \
        "/opt/homebrew/opt/openjdk/bin/java" \
        "/usr/local/opt/openjdk@21/bin/java" \
        "/usr/local/opt/openjdk/bin/java"; do
        if [[ -x "$candidate" ]]; then
            echo "$candidate"
            return 0
        fi
    done
    if command -v java >/dev/null 2>&1; then
        command -v java
        return 0
    fi
    return 1
}

JAVA_BIN="$(find_java || true)"
if [[ -z "$JAVA_BIN" ]]; then
    if command -v osascript >/dev/null 2>&1; then
        osascript -e 'display alert "Java 21 requerido" message "No se encontró Java 21 o superior en este Mac para ejecutar FlowDesk. Instala Temurin JDK 21+ (https://adoptium.net) e inténtalo de nuevo." as critical' >/dev/null 2>&1 || true
    fi
    echo "Error: Se requiere Java 21 o superior para ejecutar FlowDesk." >&2
    exit 1
fi

cd "$RES_DIR"
exec "$JAVA_BIN" \
    -Dfile.encoding=UTF-8 \
    -Dapple.laf.useScreenMenuBar=true \
    -Dapple.awt.application.name=FlowDesk \
    -Xdock:name=FlowDesk \
    -Xdock:icon="$RES_DIR/logo_imprenta.png" \
    -jar "$RES_DIR/Flowdesk-1.0.0.jar"
