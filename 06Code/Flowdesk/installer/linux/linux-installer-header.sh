#!/usr/bin/env bash
set -euo pipefail

APP_NAME="FlowDesk"
APP_VERSION="1.0.0"
JAR_NAME="Flowdesk-1.0.0-standalone.jar"

MODE="user"
ACTION="install"

for arg in "$@"; do
  case "$arg" in
    --system) MODE="system" ;;
    --user) MODE="user" ;;
    --uninstall) ACTION="uninstall" ;;
    -h|--help)
      echo "Uso: $0 [--user | --system] [--uninstall]"
      echo "  --user       Instala para el usuario actual en ~/.local/share/flowdesk (por defecto)"
      echo "  --system     Instala para todos los usuarios en /opt/flowdesk (requiere sudo)"
      echo "  --uninstall  Desinstala FlowDesk del sistema"
      exit 0
      ;;
    *)
      echo "Opción desconocida: $arg (use --help para ver opciones)" >&2
      exit 1
      ;;
  esac
done

if [ "$MODE" = "system" ]; then
  if [ "$(id -u)" -ne 0 ]; then
    echo "Error: --system requiere permisos de administrador (ejecute con sudo)." >&2
    exit 1
  fi
  INSTALL_DIR="/opt/flowdesk"
  BIN_DIR="/usr/local/bin"
  APPS_DIR="/usr/share/applications"
else
  INSTALL_DIR="${XDG_DATA_HOME:-$HOME/.local/share}/flowdesk"
  BIN_DIR="$HOME/.local/bin"
  APPS_DIR="${XDG_DATA_HOME:-$HOME/.local/share}/applications"
fi

LAUNCHER_PATH="$BIN_DIR/flowdesk"
DESKTOP_PATH="$APPS_DIR/flowdesk.desktop"

if [ "$ACTION" = "uninstall" ]; then
  echo "==> Desinstalando $APP_NAME ($MODE)..."
  rm -rf "$INSTALL_DIR"
  rm -f "$LAUNCHER_PATH" "$DESKTOP_PATH"
  if command -v update-desktop-database >/dev/null 2>&1; then
    update-desktop-database "$APPS_DIR" >/dev/null 2>&1 || true
  fi
  echo "$APP_NAME se ha desinstalado correctamente."
  exit 0
fi

JAVA_BIN=""
if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  JAVA_BIN="$JAVA_HOME/bin/java"
elif command -v java >/dev/null 2>&1; then
  JAVA_BIN="$(command -v java)"
fi

if [ -z "$JAVA_BIN" ]; then
  echo "Error: No se encontró Java en el sistema. $APP_NAME requiere Java 21 o superior." >&2
  echo "  Ubuntu/Debian: sudo apt update && sudo apt install -y openjdk-21-jre" >&2
  echo "  Fedora/RHEL:   sudo dnf install -y java-21-openjdk" >&2
  echo "  Arch Linux:    sudo pacman -S jre21-openjdk" >&2
  exit 1
fi

JAVA_VER_RAW="$("$JAVA_BIN" -version 2>&1 | head -n 1)"
JAVA_MAJOR="$(echo "$JAVA_VER_RAW" | sed -E 's/.*"([0-9]+).*/\1/')"
if ! [[ "$JAVA_MAJOR" =~ ^[0-9]+$ ]] || [ "$JAVA_MAJOR" -lt 21 ]; then
  echo "Error: Se detectó Java ($JAVA_VER_RAW), pero $APP_NAME requiere Java 21 o superior." >&2
  exit 1
fi

for cmd in awk base64 tar; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "Error: Falta la utilidad '$cmd' requerida para extraer el instalador." >&2
    exit 1
  fi
done

echo "==> Instalando $APP_NAME $APP_VERSION en $INSTALL_DIR..."
mkdir -p "$INSTALL_DIR" "$BIN_DIR" "$APPS_DIR"

awk '/^__ARCHIVE_BELOW__$/{found=1;next} found{print}' "$0" | base64 -d | tar -xz -C "$INSTALL_DIR"

if [ ! -f "$INSTALL_DIR/$JAR_NAME" ]; then
  echo "Error: No se pudo extraer $JAR_NAME en $INSTALL_DIR." >&2
  exit 1
fi

cat > "$LAUNCHER_PATH" <<EOF
#!/usr/bin/env bash
set -euo pipefail
cd "$INSTALL_DIR"
exec "$JAVA_BIN" -Dfile.encoding=UTF-8 -jar "$INSTALL_DIR/$JAR_NAME" "\$@"
EOF
chmod +x "$LAUNCHER_PATH"

cat > "$DESKTOP_PATH" <<EOF
[Desktop Entry]
Type=Application
Version=1.0
Name=$APP_NAME
Comment=Sistema de Gestión FlowDesk - Imprenta Tumbaco
Exec=$LAUNCHER_PATH
Icon=$INSTALL_DIR/flowdesk.png
Terminal=false
Categories=Office;Finance;
StartupWMClass=com-runtimedynamic-flowdesk-view-FrmSplash
EOF
chmod 644 "$DESKTOP_PATH"

if command -v update-desktop-database >/dev/null 2>&1; then
  update-desktop-database "$APPS_DIR" >/dev/null 2>&1 || true
fi

echo ""
echo "$APP_NAME $APP_VERSION instalado correctamente."
echo "  Ejecutable: $LAUNCHER_PATH"
echo "  Acceso menú: $DESKTOP_PATH"
if [ "$MODE" = "user" ] && [[ ":$PATH:" != *":$BIN_DIR:"* ]]; then
  echo ""
  echo "Nota: Agregue $BIN_DIR a su PATH para ejecutar 'flowdesk' desde cualquier terminal:"
  echo "  export PATH=\"\$HOME/.local/bin:\$PATH\""
fi
exit 0
__ARCHIVE_BELOW__
