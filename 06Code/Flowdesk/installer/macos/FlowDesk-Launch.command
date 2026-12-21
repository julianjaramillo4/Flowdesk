#!/bin/bash
set -euo pipefail

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
APP_BUNDLE="$BASE_DIR/FlowDesk.app"

if [[ -d "$APP_BUNDLE" ]]; then
    chmod +x "$APP_BUNDLE/Contents/MacOS/FlowDesk" 2>/dev/null || true
    xattr -cr "$APP_BUNDLE" 2>/dev/null || true
    open "$APP_BUNDLE"
else
    "$BASE_DIR/run-flowdesk.sh"
fi
