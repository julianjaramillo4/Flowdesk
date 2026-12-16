#!/bin/bash
set -euo pipefail

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_LAUNCHER="$BASE_DIR/FlowDesk.app/Contents/MacOS/FlowDesk"
STANDALONE_JAR="$BASE_DIR/FlowDesk-Standalone/Flowdesk-1.0.0-standalone.jar"

if [[ -f "$APP_LAUNCHER" ]]; then
    chmod +x "$APP_LAUNCHER" 2>/dev/null || true
    exec "$APP_LAUNCHER"
elif [[ -f "$STANDALONE_JAR" ]]; then
    cd "$BASE_DIR/FlowDesk-Standalone"
    exec java -Dfile.encoding=UTF-8 -Xdock:name=FlowDesk -jar "$STANDALONE_JAR"
else
    echo "No se encontró FlowDesk.app ni Flowdesk-1.0.0-standalone.jar en $BASE_DIR" >&2
    exit 1
fi
