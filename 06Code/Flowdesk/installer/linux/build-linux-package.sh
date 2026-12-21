#!/usr/bin/env bash
set -euo pipefail

APP_NAME="FlowDesk"
ARTIFACT_ID="Flowdesk"
VERSION="${1:-1.0.0}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
REPO_ROOT="$(cd "$PROJECT_DIR/../.." && pwd)"
TARGET_DIR="$PROJECT_DIR/target"
OUT_DIR="$TARGET_DIR/installer-linux"
STAGE_DIR="$TARGET_DIR/linux-stage"
HEADER_FILE="$SCRIPT_DIR/linux-installer-header.sh"
STANDALONE_JAR="$TARGET_DIR/$ARTIFACT_ID-$VERSION-standalone.jar"

echo "==> 1. Compilando y empaquetando con Maven..."
mvn -f "$PROJECT_DIR/pom.xml" clean package -DskipTests

if [ ! -f "$STANDALONE_JAR" ]; then
  echo "Error: No se generó $STANDALONE_JAR" >&2
  exit 1
fi

rm -rf "$STAGE_DIR" "$OUT_DIR"
mkdir -p "$STAGE_DIR/config" "$OUT_DIR"

cp "$STANDALONE_JAR" "$STAGE_DIR/"
if [ -f "$PROJECT_DIR/config/mongodb.properties" ]; then
  cp "$PROJECT_DIR/config/mongodb.properties" "$STAGE_DIR/config/"
fi
if [ -f "$PROJECT_DIR/src/main/resources/images/logo_imprenta.png" ]; then
  cp "$PROJECT_DIR/src/main/resources/images/logo_imprenta.png" "$STAGE_DIR/flowdesk.png"
fi

echo "==> 2. Generando instalador autoextraíble para Linux (.sh)..."
INSTALLER_SH="$OUT_DIR/$APP_NAME-$VERSION-linux-installer.sh"
TAR_GZ="$OUT_DIR/$APP_NAME-$VERSION-linux.tar.gz"

tar -czf "$TAR_GZ" -C "$STAGE_DIR" .
cp "$HEADER_FILE" "$INSTALLER_SH"
base64 "$TAR_GZ" >> "$INSTALLER_SH"
chmod +x "$INSTALLER_SH"

DELIVERABLE_DIR="$SCRIPT_DIR"
cp "$INSTALLER_SH" "$DELIVERABLE_DIR/$APP_NAME-$VERSION-linux-installer.sh"
chmod +x "$DELIVERABLE_DIR/$APP_NAME-$VERSION-linux-installer.sh"
echo "Instalador copiado a: $DELIVERABLE_DIR/$APP_NAME-$VERSION-linux-installer.sh"

if command -v jpackage >/dev/null 2>&1; then
  if command -v dpkg-deb >/dev/null 2>&1; then
    echo "==> 3. Generando paquete nativo .deb con jpackage..."
    jpackage \
      --type deb \
      --name "$APP_NAME" \
      --app-version "$VERSION" \
      --vendor "Imprenta Tumbaco - RuntimeDynamic" \
      --description "Sistema de Gestion FlowDesk" \
      --input "$STAGE_DIR" \
      --main-jar "$ARTIFACT_ID-$VERSION-standalone.jar" \
      --main-class "com.runtimedynamic.flowdesk.view.FrmSplash" \
      --icon "$STAGE_DIR/flowdesk.png" \
      --dest "$OUT_DIR" \
      --linux-shortcut \
      --linux-menu-group "Office" || true
  fi
fi

echo ""
echo "Instalador Linux listo:"
echo "  SH: $INSTALLER_SH"
