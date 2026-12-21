FlowDesk 1.0.0 - Distribución para macOS
=========================================

Contenido de esta carpeta:
- FlowDesk.app/          : Paquete de aplicación estándar de macOS (Contents/Info.plist, PkgInfo, MacOS/FlowDesk, Resources/Flowdesk-1.0.0.jar, lib/, config/mongodb.properties, FlowDesk.icns).
- FlowDesk-Standalone/   : Carpeta alternativa con Flowdesk-1.0.0-standalone.jar (JAR autocontenido) y config/mongodb.properties.
- FlowDesk-Launch.command: Lanzador de doble clic en Finder para abrir FlowDesk.app.
- run-flowdesk.sh        : Lanzador desde Terminal (bash).
- build-macos-dmg.sh     : Script para generar el instalador nativo FlowDesk-1.0.0.dmg usando jpackage en un Mac.

Requisitos para ejecutar FlowDesk.app en macOS:
- macOS 11 (Big Sur) o superior (Intel o Apple Silicon).
- Java 21 o superior instalado (por ejemplo Eclipse Temurin JDK 21+ desde https://adoptium.net).

Primera ejecución en macOS (si se transfiere desde Windows):
1. Abre Terminal en esta carpeta y ejecuta una sola vez:
   chmod +x FlowDesk.app/Contents/MacOS/FlowDesk FlowDesk-Launch.command run-flowdesk.sh build-macos-dmg.sh
   xattr -cr FlowDesk.app
2. Haz doble clic en FlowDesk.app (o en FlowDesk-Launch.command), o ejecuta ./run-flowdesk.sh.

Generar instalador .dmg con Java embebido (opcional, desde macOS):
   ./build-macos-dmg.sh
