#!/usr/bin/env bash
# =============================================================================
# package-windows.sh  -  Build JavaNotepad Windows distribution from macOS
#
# Produces two artifacts in target/:
#   1. JavaNotepad-Setup-1.0.0.exe   -- NSIS installer  (build on Windows / CI)
#   2. JavaNotepad-1.0.0-windows-x64.zip  -- portable ZIP (no install needed)
#
# Requirements (macOS, install via Homebrew):
#   brew install maven makensis
#
# Note: NSIS (makensis) has a known crash on macOS when writing PE output.
#   The NSIS .nsi script is generated and ready; to compile the installer:
#     - Copy the project to a Windows machine and run: makensis build/installer.nsi
#     - Or use GitHub Actions with a windows-latest runner
#   The portable ZIP is always built on macOS without issues.
#
# Usage:
#   chmod +x package-windows.sh && ./package-windows.sh
# =============================================================================
set -euo pipefail

APP_NAME="JavaNotepad"
APP_VERSION="1.0.0"
JRE_ZIP="build/windows-jre.zip"
JRE_DIR="build/windows-jre-extracted"
JRE_ADOPTIUM_URL="https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jre/hotspot/normal/adoptium"

DIST_DIR="target/windows-dist"
ZIP_OUT="target/${APP_NAME}-${APP_VERSION}-windows-x64.zip"
NSI_SCRIPT="build/installer.nsi"

# -- 0. Preflight --------------------------------------------------------------
echo "Checking tools..."
for bin in mvn python3 zip; do
    command -v "$bin" &>/dev/null || { echo "  Missing: $bin"; exit 1; }
done
echo "  All tools found"

# -- 1. Build fat JAR + EXE via Maven -----------------------------------------
echo "Building fat JAR and Windows EXE..."
mvn clean package -DskipTests -q

JAR="target/${APP_NAME}-1.0-jar-with-dependencies.jar"
EXE="target/${APP_NAME}.exe"
[ -f "$JAR" ] || { echo "  JAR not found: $JAR"; exit 1; }
[ -f "$EXE" ] || { echo "  EXE not found: $EXE (check launch4j-maven-plugin)"; exit 1; }
echo "  $JAR"
echo "  $EXE"

# -- 2. Generate Windows .ico --------------------------------------------------
echo "Generating Windows .ico..."
BUILD_DIR="build"
ICONSET="${BUILD_DIR}/${APP_NAME}.iconset"
mkdir -p "$ICONSET"

# Compile and run IconGen for needed sizes
javac "${BUILD_DIR}/IconGen.java" -d "$BUILD_DIR" -nowarn 2>/dev/null || true
for SIZE in 16 32 48 64 128 256; do
    PNG="${ICONSET}/icon_${SIZE}x${SIZE}.png"
    if [ ! -f "$PNG" ]; then
        java -cp "$BUILD_DIR" IconGen "$SIZE" "$PNG"
    fi
done

ICO="${BUILD_DIR}/${APP_NAME}.ico"
python3 "${BUILD_DIR}/make_ico.py"
[ -f "$ICO" ] || { echo "  ICO not created"; exit 1; }
echo "  $ICO"

# -- 3. Download bundled Windows JRE (if not cached) --------------------------
echo "Checking Windows JRE..."
if [ ! -f "$JRE_ZIP" ]; then
    echo "  Downloading Windows JRE 21 x64 from Adoptium (~47 MB)..."
    curl -L --progress-bar \
         -H "accept: application/octet-stream" \
         -o "$JRE_ZIP" \
         "$JRE_ADOPTIUM_URL"
    echo "  Downloaded: $JRE_ZIP"
else
    echo "  Cached: $JRE_ZIP"
fi

# -- 4. Extract JRE ------------------------------------------------------------
echo "Extracting JRE..."
if [ ! -d "$JRE_DIR" ] || [ -z "$(ls -A "$JRE_DIR" 2>/dev/null)" ]; then
    mkdir -p "$JRE_DIR"
    unzip -q "$JRE_ZIP" -d "$JRE_DIR"
fi
JRE_INNER=$(ls "$JRE_DIR" | head -1)
echo "  $JRE_DIR/$JRE_INNER"

# -- 5. Assemble portable distribution ----------------------------------------
echo "Assembling portable Windows distribution..."
rm -rf "$DIST_DIR"
mkdir -p "$DIST_DIR/${APP_NAME}"

cp "$EXE"  "$DIST_DIR/${APP_NAME}/"
cp "$JAR"  "$DIST_DIR/${APP_NAME}/"
cp -r "${JRE_DIR}/${JRE_INNER}/" "$DIST_DIR/${APP_NAME}/jre"

# Launcher batch file
cat > "$DIST_DIR/${APP_NAME}/${APP_NAME}.bat" << 'BATEOF'
@echo off
setlocal
set "APP_DIR=%~dp0"
set "JRE_DIR=%APP_DIR%jre"
if exist "%JRE_DIR%\bin\java.exe" (
    set "JAVA_HOME=%JRE_DIR%"
    set "PATH=%JRE_DIR%\bin;%PATH%"
)
start "" "%APP_DIR%JavaNotepad.exe"
endlocal
BATEOF

cat > "$DIST_DIR/${APP_NAME}/README.txt" << READMEEOF
${APP_NAME} ${APP_VERSION} - Windows Portable Edition
============================================

Double-click JavaNotepad.exe to launch the editor.

A bundled Java 21 runtime is included -- no separate Java installation needed.
Windows 10/11 64-bit required.

To uninstall: delete this folder. Nothing is written to the registry.
READMEEOF

# -- 6. Create ZIP -------------------------------------------------------------
echo "Creating portable ZIP..."
rm -f "$ZIP_OUT"
(cd "$DIST_DIR" && zip -r --quiet "../../$ZIP_OUT" "${APP_NAME}/")
ZIP_SIZE=$(du -sm "$ZIP_OUT" | cut -f1)
echo "  $ZIP_OUT  (${ZIP_SIZE} MB)"

# -- 7. Try NSIS installer (best-effort) --------------------------------------
echo ""
echo "Attempting NSIS installer build..."
if command -v makensis &>/dev/null; then
    PROJECT_ROOT="$(pwd)"
    if makensis "-DPROJECT_ROOT=${PROJECT_ROOT}" "$NSI_SCRIPT" 2>&1; then
        SETUP_EXE="target/${APP_NAME}-Setup-${APP_VERSION}.exe"
        if [ -f "$SETUP_EXE" ]; then
            SETUP_SIZE=$(du -sm "$SETUP_EXE" | cut -f1)
            echo "  Installer: $SETUP_EXE  (${SETUP_SIZE} MB)"
        fi
    else
        echo "  NOTE: makensis failed (known macOS crash in NSIS 3.11)."
        echo "  To build the installer on Windows:"
        echo "    1. Install NSIS 3.x from https://nsis.sourceforge.net/"
        echo "    2. Copy this project to a Windows machine"
        echo "    3. Run: makensis build\\installer.nsi"
        echo ""
        echo "  Or use GitHub Actions (windows-latest runner) to build automatically."
    fi
else
    echo "  makensis not found -- skipping installer (brew install makensis)"
fi

# -- Summary -------------------------------------------------------------------
echo ""
echo "+--------------------------------------------------+"
echo "|  Windows build complete!                         |"
echo "+--------------------------------------------------+"
printf "|  EXE:     %-38s|\n" "$EXE"
printf "|  ZIP:     %-38s|\n" "$ZIP_OUT"
printf "|  NSI:     %-38s|\n" "$NSI_SCRIPT"
echo "+--------------------------------------------------+"
echo ""
echo "  Portable: Extract $ZIP_OUT on Windows, run JavaNotepad.exe"
echo "  Installer: Run makensis build/installer.nsi on Windows to get"
echo "             target/JavaNotepad-Setup-${APP_VERSION}.exe"
