; ==============================================================================
; JavaNotepad -- Windows Installer Script
; Requires NSIS 3.x with MUI2
; Build:  makensis build/installer.nsi      (run from project root)
; Output: target\JavaNotepad-Setup-1.0.0.exe
; ==============================================================================

Unicode True

; -- Metadata ------------------------------------------------------------------
!define APP_NAME        "JavaNotepad"
!define APP_VERSION     "1.0.0"
!define APP_PUBLISHER   "JavaNotepad"
!define APP_URL         "https://github.com/javanotepad"
!define APP_EXE         "JavaNotepad.exe"
!define APP_REGKEY      "Software\${APP_NAME}"
!define APP_UNINSTKEY   "Software\Microsoft\Windows\CurrentVersion\Uninstall\${APP_NAME}"

; Source paths (absolute -- set by package-windows.sh via /D defines)
; These defaults work when makensis is run from the project root:
!ifndef PROJECT_ROOT
    !define PROJECT_ROOT "/Users/ddan/JavaNotepad"
!endif
!define SRC_EXE         "${PROJECT_ROOT}/target/JavaNotepad.exe"
!define SRC_JAR         "${PROJECT_ROOT}/target/javanotepad-1.0-jar-with-dependencies.jar"
!define SRC_JRE         "${PROJECT_ROOT}/build/windows-jre-extracted/jdk-21.0.10+7-jre"
!define SRC_ICO         "${PROJECT_ROOT}/build/JavaNotepad.ico"
!define OUT_DIR         "${PROJECT_ROOT}/target"

; -- MUI2 Setup ----------------------------------------------------------------
!include "MUI2.nsh"
!include "LogicLib.nsh"

!define MUI_ABORTWARNING
!define MUI_ICON              "${SRC_ICO}"
!define MUI_UNICON            "${SRC_ICO}"

; Welcome page text
!define MUI_WELCOMEPAGE_TITLE       "Welcome to ${APP_NAME} ${APP_VERSION} Setup"
!define MUI_WELCOMEPAGE_TEXT        "This wizard will guide you through the installation of ${APP_NAME}, a feature-rich cross-platform text editor inspired by Notepad++.$\r$\n$\r$\nA bundled Java runtime is included -- no separate Java installation required.$\r$\n$\r$\nClick Next to continue."

; Finish page
!define MUI_FINISHPAGE_RUN          "$INSTDIR\${APP_EXE}"
!define MUI_FINISHPAGE_RUN_TEXT     "Launch ${APP_NAME} now"
!define MUI_FINISHPAGE_LINK         "Visit ${APP_NAME} on GitHub"
!define MUI_FINISHPAGE_LINK_LOCATION "${APP_URL}"

; -- Pages ---------------------------------------------------------------------
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_COMPONENTS
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH

!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES

!insertmacro MUI_LANGUAGE "English"

; -- Installer Attributes ------------------------------------------------------
Name              "${APP_NAME} ${APP_VERSION}"
OutFile           "${OUT_DIR}\JavaNotepad-Setup-${APP_VERSION}.exe"
InstallDir        "$PROGRAMFILES64\${APP_NAME}"
InstallDirRegKey  HKLM "${APP_REGKEY}" "InstallDir"
RequestExecutionLevel admin
SetCompressor     zlib

; -- Sections ------------------------------------------------------------------

Section "Core Application" SecCore
    SectionIn RO

    SetOutPath "$INSTDIR"
    File "${SRC_EXE}"
    File "${SRC_JAR}"

    ; Bundled JRE
    SetOutPath "$INSTDIR\jre"
    File /r "${SRC_JRE}\*.*"

    ; Registry: install location
    WriteRegStr   HKLM "${APP_REGKEY}" "InstallDir"  "$INSTDIR"
    WriteRegStr   HKLM "${APP_REGKEY}" "Version"     "${APP_VERSION}"

    ; Add/Remove Programs
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "DisplayName"          "${APP_NAME}"
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "DisplayVersion"       "${APP_VERSION}"
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "Publisher"            "${APP_PUBLISHER}"
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "URLInfoAbout"         "${APP_URL}"
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "InstallLocation"      "$INSTDIR"
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "UninstallString"      '"$INSTDIR\Uninstall.exe"'
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "QuietUninstallString" '"$INSTDIR\Uninstall.exe" /S'
    WriteRegStr   HKLM "${APP_UNINSTKEY}" "DisplayIcon"          '"$INSTDIR\${APP_EXE}"'
    WriteRegDWORD HKLM "${APP_UNINSTKEY}" "NoModify"             1
    WriteRegDWORD HKLM "${APP_UNINSTKEY}" "NoRepair"             1
    WriteRegDWORD HKLM "${APP_UNINSTKEY}" "EstimatedSize"        200000

    WriteUninstaller "$INSTDIR\Uninstall.exe"

SectionEnd

Section "Start Menu Shortcuts" SecStartMenu
    CreateDirectory "$SMPROGRAMS\${APP_NAME}"
    CreateShortcut  "$SMPROGRAMS\${APP_NAME}\${APP_NAME}.lnk" \
                    "$INSTDIR\${APP_EXE}" "" "$INSTDIR\${APP_EXE}" 0
    CreateShortcut  "$SMPROGRAMS\${APP_NAME}\Uninstall ${APP_NAME}.lnk" \
                    "$INSTDIR\Uninstall.exe"
SectionEnd

Section "Desktop Shortcut" SecDesktop
    CreateShortcut  "$DESKTOP\${APP_NAME}.lnk" \
                    "$INSTDIR\${APP_EXE}" "" "$INSTDIR\${APP_EXE}" 0
SectionEnd

; -- Component Descriptions ----------------------------------------------------
LangString DESC_SecCore      ${LANG_ENGLISH} "JavaNotepad application files and bundled Java runtime (required)."
LangString DESC_SecStartMenu ${LANG_ENGLISH} "Add shortcuts to the Windows Start Menu."
LangString DESC_SecDesktop   ${LANG_ENGLISH} "Add a shortcut on the Desktop."

!insertmacro MUI_FUNCTION_DESCRIPTION_BEGIN
    !insertmacro MUI_DESCRIPTION_TEXT ${SecCore}      $(DESC_SecCore)
    !insertmacro MUI_DESCRIPTION_TEXT ${SecStartMenu} $(DESC_SecStartMenu)
    !insertmacro MUI_DESCRIPTION_TEXT ${SecDesktop}   $(DESC_SecDesktop)
!insertmacro MUI_FUNCTION_DESCRIPTION_END

; -- Uninstaller ---------------------------------------------------------------
Section "Uninstall"

    Delete "$INSTDIR\${APP_EXE}"
    Delete "$INSTDIR\javanotepad-1.0-jar-with-dependencies.jar"
    Delete "$INSTDIR\Uninstall.exe"
    RMDir /r "$INSTDIR\jre"
    RMDir "$INSTDIR"

    Delete "$SMPROGRAMS\${APP_NAME}\${APP_NAME}.lnk"
    Delete "$SMPROGRAMS\${APP_NAME}\Uninstall ${APP_NAME}.lnk"
    RMDir  "$SMPROGRAMS\${APP_NAME}"
    Delete "$DESKTOP\${APP_NAME}.lnk"

    DeleteRegKey HKLM "${APP_UNINSTKEY}"
    DeleteRegKey HKLM "${APP_REGKEY}"

SectionEnd
