#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
# package-dmg.sh  –  Build JavaNotepad.dmg for macOS Intel (x86_64)
#
# Requirements (all available via Homebrew):
#   • Java / OpenJDK  (jpackage bundled since JDK 14)
#   • Maven           (brew install maven)
#   • macOS built-in: iconutil, sips, hdiutil
#
# Usage:
#   chmod +x package-dmg.sh && ./package-dmg.sh
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail

JAVA_HOME_BREW="/usr/local/opt/openjdk"
JAVA="${JAVA_HOME_BREW}/bin/java"
JAVAC="${JAVA_HOME_BREW}/bin/javac"
JPACKAGE="${JAVA_HOME_BREW}/bin/jpackage"
MVN="/usr/local/opt/maven/bin/mvn"

APP_NAME="JavaNotepad"
APP_VERSION="1.0.0"
MAIN_CLASS="com.javanotepad.Main"
BUNDLE_ID="com.javanotepad.app"
DIST_DIR="target/dist"

# ── 0. Preflight ──────────────────────────────────────────────────────────────
echo "▶  Checking tools…"
for bin in "$JAVA" "$JAVAC" "$JPACKAGE" "$MVN" iconutil sips; do
    command -v "$bin" &>/dev/null || { echo "✗  Missing: $bin"; exit 1; }
done
echo "   All tools found ✓"

# ── 1. Build fat JAR ──────────────────────────────────────────────────────────
echo "▶  Building fat JAR…"
"$MVN" clean package -DskipTests -q
JAR="target/${APP_NAME}-1.0-jar-with-dependencies.jar"
[ -f "$JAR" ] || { echo "✗  JAR not found: $JAR"; exit 1; }
echo "   $JAR ✓"

# ── 2. Generate .icns icon ────────────────────────────────────────────────────
echo "▶  Generating icon…"
BUILD_DIR="build"
ICONSET="${BUILD_DIR}/${APP_NAME}.iconset"
ICNS="${BUILD_DIR}/${APP_NAME}.icns"

mkdir -p "$BUILD_DIR" "$ICONSET"
"$JAVAC" "${BUILD_DIR}/IconGen.java" -d "$BUILD_DIR"

for SIZE in 16 32 64 128 256 512 1024; do
    "$JAVA" -cp "$BUILD_DIR" IconGen "$SIZE" "${ICONSET}/icon_${SIZE}x${SIZE}.png"
done
# HiDPI (@2x) variants
for SIZE in 16 32 128 256 512; do
    DOUBLE=$((SIZE * 2))
    cp "${ICONSET}/icon_${DOUBLE}x${DOUBLE}.png" "${ICONSET}/icon_${SIZE}x${SIZE}@2x.png"
done

iconutil -c icns "$ICONSET" -o "$ICNS"
echo "   $ICNS ✓"

# ── 3. Run jpackage ───────────────────────────────────────────────────────────
echo "▶  Running jpackage (this takes ~30 s)…"
rm -rf "$DIST_DIR" && mkdir -p "$DIST_DIR"

"$JPACKAGE" \
    --type          dmg \
    --name          "$APP_NAME" \
    --app-version   "$APP_VERSION" \
    --vendor        "$APP_NAME" \
    --description   "A feature-rich cross-platform text editor" \
    --copyright     "© 2026 $APP_NAME" \
    --input         target \
    --main-jar      "$(basename "$JAR")" \
    --main-class    "$MAIN_CLASS" \
    --icon          "$ICNS" \
    --dest          "$DIST_DIR" \
    --mac-package-name       "$APP_NAME" \
    --mac-package-identifier "$BUNDLE_ID" \
    --mac-app-category       "public.app-category.developer-tools" \
    --java-options  "-Xms64m" \
    --java-options  "-Xmx512m" \
    --java-options  "-Dapple.laf.useScreenMenuBar=true" \
    --java-options  "-Dapple.awt.application.name=${APP_NAME}" \
    --java-options  "-Dcom.apple.mrj.application.apple.menu.about.name=${APP_NAME}"

DMG="${DIST_DIR}/${APP_NAME}-${APP_VERSION}.dmg"
[ -f "$DMG" ] || { echo "✗  DMG not produced"; exit 1; }

SIZE_MB=$(du -sm "$DMG" | cut -f1)
echo ""
echo "╔══════════════════════════════════════════════════╗"
echo "║  ✅  DMG ready!                                   ║"
printf "║  📦  %-44s║\n" "$DMG"
printf "║  📏  %-44s║\n" "${SIZE_MB} MB"
echo "╚══════════════════════════════════════════════════╝"
echo ""
echo "  To install:  open \"$DMG\""
echo "  or drag JavaNotepad.app to /Applications"
