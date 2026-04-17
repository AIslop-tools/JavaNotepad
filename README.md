<div align="center">

# JavaNotepad

**A feature-rich, cross-platform text editor inspired by Notepad++**

Built with Java Swing · FlatLaf · RSyntaxTextArea

[![Release](https://img.shields.io/github/v/release/AIslop-tools/JavaNotepad?style=flat-square&color=blue)](https://github.com/AIslop-tools/JavaNotepad/releases/latest)
[![License](https://img.shields.io/badge/license-MIT-green?style=flat-square)](LICENSE)
[![Java](https://img.shields.io/badge/Java-11%2B-orange?style=flat-square&logo=openjdk)](https://adoptium.net)
[![Platform](https://img.shields.io/badge/platform-Windows%20%7C%20macOS%20%7C%20Linux-lightgrey?style=flat-square)](#installation)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Screenshots](#screenshots)
- [Installation](#installation)
  - [macOS](#macos-intel)
  - [Windows](#windows)
  - [Linux](#linux)
- [Build from Source](#build-from-source)
- [Project Structure](#project-structure)
- [Dependencies](#dependencies)
- [Keyboard Shortcuts](#keyboard-shortcuts)
- [Toolbar Reference](#toolbar-reference)
- [Timestamp & Timezone Feature](#timestamp--timezone-feature)
- [Syntax Highlighting](#syntax-highlighting)
- [Theming](#theming)
- [Building Installers](#building-installers)
- [Architecture](#architecture)
- [Contributing](#contributing)

---

## Overview

JavaNotepad is a full-featured desktop text editor designed to match the functionality of Notepad++ while running natively on Windows, macOS, and Linux. It features syntax highlighting for 50+ programming languages, multi-tab editing, find & replace with regex, bookmarks, macros, a 33-button toolbar, and a unique timestamped-line feature with support for ~600 global timezones.

The UI is built with **FlatLaf** for a modern, professional look that matches the native OS theme and supports full dark/light mode toggling.

---

## Features

### Editor Core
- **Multi-tab editing** — open unlimited files in tabs; close with the × button or middle-click
- **Syntax highlighting** for 50+ languages via RSyntaxTextArea
- **Code folding** — collapse/expand functions, classes, and blocks
- **Line numbers** — gutter with click-to-bookmark support
- **Word wrap** — toggle per-session; preserved across tabs
- **Auto-indentation** — smart indent matching the current line's depth
- **Bracket matching** — highlights paired `()`, `[]`, `{}`
- **Column (rectangular) selection** — hold Alt while dragging
- **Unlimited undo/redo** — full history per tab

### Find & Replace
- **Find** with match case, whole word, wrap around
- **Replace** single occurrence or replace all
- **Regular expression** search (full Java regex engine)
- **Incremental search** — results highlight as you type
- Keyboard shortcut: `Ctrl+F` / `Ctrl+H`

### File Operations
- New, Open, Save, Save As, Save All, Close, Close All
- **Recent files** list (last 10 files, persisted across sessions)
- **Reload from disk** — re-read file if changed externally
- **Auto-detect encoding** on open; save with explicit UTF-8 / encoding choice
- Drag-and-drop file opening

### Bookmarks
- Toggle bookmark on any line (`F2`)
- Navigate **Next Bookmark** / **Previous Bookmark**
- Visual bookmark icon in the gutter (gold star)
- Clear all bookmarks

### Macros
- **Record** a macro (keystroke + text sequence)
- **Play back** the recorded macro instantly
- Repeat macro N times

### Timestamp Feature *(unique)*
- Insert a timestamped line at the cursor with one click or keypress
- **~600 global timezones** available — full IANA tz database
- Timezone picker with:
  - Live search / filter by city, region, or UTC offset
  - Color-coded regions (Americas, Europe, Asia, Africa, Pacific…)
  - Live preview clock updating every second
  - Active timezone highlighted in green
- Format: `[YYYY-MM-DD HH:mm:ss TZ]`
- Accessible from toolbar, Edit menu, and Preferences

### View & Theming
- **Dark / Light mode** toggle — switches FlatLaf theme + RSyntaxTextArea token colors simultaneously
- Full **zoom** in/out (Ctrl+`+` / Ctrl+`-`)
- Show/hide toolbar, status bar, line numbers
- **Fold All / Unfold All** code blocks

### Tools
- **Word Count** — lines, words, characters (total and selected)
- **Go To Line** — jump to any line number instantly
- **Duplicate Line** — copies current line below
- **Delete Line** — removes current line
- **Move Line Up / Down** — reorder lines with shortcuts
- **Line Comment / Uncomment** — language-aware (`//`, `#`, `--`, etc.)
- **UPPERCASE / lowercase** conversion
- **Trim Trailing Whitespace** — clean up entire document
- **Select All**

### Status Bar
- **Line : Column** indicator
- **Selection** character count
- **Total character** count
- **Encoding** (UTF-8, etc.)
- **Line ending** style (CRLF / LF / CR)
- **Insert / Overwrite** mode indicator (INS / OVR)

---

## Screenshots

> *The editor running with the dark theme, showing syntax highlighting and the 33-button toolbar.*

*(Screenshots coming soon — run the app and explore!)*

---

## Installation

### macOS (Intel)

1. Download **`JavaNotepad-1.0.0.dmg`** from the [Releases page](https://github.com/AIslop-tools/JavaNotepad/releases/latest)
2. Open the DMG and drag **JavaNotepad.app** to your `/Applications` folder
3. Right-click → Open on first launch (to bypass Gatekeeper for unsigned apps)

> **Requirements:** macOS 10.13 High Sierra or later · Intel x86_64  
> A Java runtime is **bundled** — no separate Java installation needed.

---

### Windows

#### Option A — Portable ZIP *(recommended, no install required)*
1. Download **`JavaNotepad-1.0.0-windows-x64.zip`** from the [Releases page](https://github.com/AIslop-tools/JavaNotepad/releases/latest)
2. Extract the ZIP to any folder (e.g. `C:\Tools\JavaNotepad\`)
3. Double-click **`JavaNotepad.exe`**

> Java 21 JRE is **bundled inside the ZIP** — no separate Java installation needed.

#### Option B — EXE only
1. Download **`JavaNotepad.exe`** from the [Releases page](https://github.com/AIslop-tools/JavaNotepad/releases/latest)
2. Place it anywhere and double-click

> **Requirements:** Java 11 or newer must be installed separately ([Adoptium](https://adoptium.net))

#### Option C — Full Installer (build on Windows)
```
makensis build\installer.nsi
```
Produces `target\JavaNotepad-Setup-1.0.0.exe` with:
- Start Menu shortcut
- Desktop shortcut
- Add/Remove Programs entry
- Bundled JRE
- Uninstaller

> Requires [NSIS 3.x](https://nsis.sourceforge.net/) on Windows.

---

### Linux

No pre-built binary is provided for Linux. Build from source (see below) — the fat JAR runs on any Linux distribution with Java 11+.

```bash
git clone https://github.com/AIslop-tools/JavaNotepad
cd JavaNotepad
mvn package -DskipTests
java -jar target/javanotepad-1.0-jar-with-dependencies.jar
```

> **Requirements:** Java 11+ · Maven 3.6+

---

## Build from Source

### Prerequisites

| Tool | Version | Install |
|---|---|---|
| Java JDK | 11 or newer | [Adoptium](https://adoptium.net) / `brew install openjdk` |
| Apache Maven | 3.6+ | [maven.apache.org](https://maven.apache.org) / `brew install maven` |

### Steps

```bash
# Clone the repository
git clone https://github.com/AIslop-tools/JavaNotepad
cd JavaNotepad

# Build fat JAR (includes all dependencies)
mvn clean package -DskipTests

# Run immediately
java -jar target/javanotepad-1.0-jar-with-dependencies.jar
```

On **macOS**, the convenience scripts handle everything:

```bash
# Build macOS DMG installer
chmod +x package-dmg.sh && ./package-dmg.sh

# Build Windows EXE + portable ZIP
chmod +x package-windows.sh && ./package-windows.sh
```

---

## Project Structure

```
JavaNotepad/
├── src/
│   └── main/java/com/javanotepad/
│       ├── Main.java               # Entry point, FlatLaf setup, macOS props
│       ├── MainFrame.java          # Main window: menus, 33-button toolbar, actions
│       ├── EditorTab.java          # Single editor tab (RSyntaxTextArea + config)
│       ├── EditorTabbedPane.java   # Tab container with custom close buttons
│       ├── FindReplaceDialog.java  # Find & Replace dialog (regex, match case, etc.)
│       ├── GoToLineDialog.java     # Jump-to-line dialog
│       ├── StatusBar.java          # Bottom status bar (line/col, encoding, mode)
│       ├── BookmarkManager.java    # Gutter bookmarks (add, remove, navigate)
│       ├── MacroManager.java       # Keystroke recording and playback
│       ├── TimestampManager.java   # Timestamp insertion + full timezone picker UI
│       ├── RecentFilesManager.java # Recent files list (persistent)
│       ├── ThemeManager.java       # Dark/light theme switching
│       └── Icons.java              # Java2D icon factory (20x20 vector icons)
├── build/
│   ├── IconGen.java                # Generates app icon PNGs at any size (Java2D)
│   ├── make_ico.py                 # Assembles multi-resolution .ico for Windows
│   ├── installer.nsi               # NSIS installer script (MUI2, bundled JRE)
│   ├── JavaNotepad.ico             # Windows icon (6 resolutions: 16–256px)
│   ├── JavaNotepad.icns            # macOS icon (7 sizes + @2x HiDPI variants)
│   └── JavaNotepad.iconset/        # Source PNG files for icon generation
├── pom.xml                         # Maven build: dependencies + launch4j + assembly
├── package-dmg.sh                  # One-command macOS DMG builder
├── package-windows.sh              # One-command Windows ZIP/EXE builder
├── run.sh                          # Quick launch (Unix)
└── run.bat                         # Quick launch (Windows)
```

---

## Dependencies

| Library | Version | Purpose |
|---|---|---|
| [RSyntaxTextArea](https://github.com/bobbylight/RSyntaxTextArea) | 3.3.3 | Syntax highlighting, code folding, line numbers |
| [AutoComplete](https://github.com/bobbylight/AutoComplete) | 3.3.1 | Code auto-completion framework |
| [FlatLaf](https://www.formdev.com/flatlaf/) | 3.4.1 | Modern flat UI Look & Feel |
| [FlatLaf IntelliJ Themes](https://www.formdev.com/flatlaf/) | 3.4.1 | Extra theme variants |

Build plugins:

| Plugin | Version | Purpose |
|---|---|---|
| maven-compiler-plugin | 3.11.0 | Java 11 compilation |
| maven-assembly-plugin | 3.6.0 | Fat JAR with all dependencies |
| launch4j-maven-plugin | 2.3.3 | Windows EXE wrapper (no separate Java required UI) |

---

## Keyboard Shortcuts

### File
| Shortcut | Action |
|---|---|
| `Ctrl+N` | New file |
| `Ctrl+O` | Open file |
| `Ctrl+S` | Save |
| `Ctrl+Shift+S` | Save As |
| `Ctrl+W` | Close tab |

### Edit
| Shortcut | Action |
|---|---|
| `Ctrl+Z` | Undo |
| `Ctrl+Y` | Redo |
| `Ctrl+X` | Cut |
| `Ctrl+C` | Copy |
| `Ctrl+V` | Paste |
| `Ctrl+A` | Select All |
| `Ctrl+D` | Duplicate line |
| `Ctrl+Shift+K` | Delete line |
| `Alt+Up` | Move line up |
| `Alt+Down` | Move line down |
| `Ctrl+/` | Toggle line comment |

### Search
| Shortcut | Action |
|---|---|
| `Ctrl+F` | Find |
| `Ctrl+H` | Find & Replace |
| `F3` | Find next |
| `Shift+F3` | Find previous |
| `Ctrl+G` | Go to line |

### View
| Shortcut | Action |
|---|---|
| `Ctrl++` | Zoom in |
| `Ctrl+-` | Zoom out |
| `Ctrl+0` | Reset zoom |

### Bookmarks
| Shortcut | Action |
|---|---|
| `F2` | Toggle bookmark |
| `Ctrl+F2` | Next bookmark |
| `Ctrl+Shift+F2` | Previous bookmark |

---

## Toolbar Reference

The toolbar has 33 buttons organized in 8 groups:

| Group | Buttons |
|---|---|
| **File** | New, Open, Save, Save All |
| **Edit** | Cut, Copy, Paste |
| **History** | Undo, Redo |
| **Search** | Find/Replace |
| **Lines** | Duplicate Line, Delete Line, Move Up, Move Down |
| **Code** | Line Comment, Fold All, Unfold All, UPPER, lower, Trim Whitespace |
| **View** | Zoom In, Zoom Out, Word Wrap, Go To Line, Word Count, Reload, Bookmark, Print |
| **Special** | Insert Timestamp, Dark Mode toggle |

---

## Timestamp & Timezone Feature

JavaNotepad includes a unique feature for log-style writing: inserting a timestamped line at the cursor position.

### Usage
- Click the **clock icon** in the toolbar, or
- Go to **Edit → Insert Timestamp**, or
- Use the keyboard shortcut

Each click inserts a line like:
```
[2026-04-17 14:32:05 America/New_York]
```

### Changing the Timezone
Go to **Settings → Configure Timestamp Timezone…** or **Edit → Preferences → Timezone: Change…**

The timezone picker features:
- **~600 IANA timezones** (full `java.time.ZoneId` database)
- **Live search** — filter by city name, region, or UTC offset (e.g. `+05:30`)
- **Color-coded regions:**
  - 🔵 Americas — blue
  - 🟣 Europe — purple
  - 🔴 Asia — red/coral
  - 🟢 Australia/Pacific — green
  - 🟡 Africa — amber
  - ⚪ Other — grey
- **Live preview** — shows the current time in the selected zone, updated every second
- **Active timezone** highlighted in green and bold
- Double-click or press Enter to apply; Escape to cancel

---

## Syntax Highlighting

JavaNotepad supports 50+ languages out of the box:

| Category | Languages |
|---|---|
| **Web** | HTML, CSS, JavaScript, TypeScript, PHP, JSP, XML, JSON, YAML |
| **Systems** | C, C++, Objective-C, Assembly |
| **JVM** | Java, Kotlin, Scala, Groovy, Clojure |
| **Scripting** | Python, Ruby, Perl, Lua, Tcl, Shell/Bash |
| **Data** | SQL, PL/SQL |
| **Functional** | Haskell, Lisp, Scheme |
| **Config** | Properties, INI, TOML, Makefile, Dockerfile |
| **Markup** | Markdown, LaTeX, BBCode |
| **Other** | Go, Swift, Dart, MXML, ActionScript, Fortran, COBOL, and more |

Language is auto-detected from the file extension when opening a file.

---

## Theming

### Dark / Light Mode
Click the **moon/sun icon** in the toolbar or go to **View → Toggle Dark Mode**.

- **Light mode:** FlatLightLaf — clean white/grey professional UI
- **Dark mode:** FlatDarkLaf — true dark background (#1e1e1e style) with matching RSyntaxTextArea token colors

The theme switch is instant and applies to all open tabs simultaneously.

### Look & Feel
JavaNotepad uses [FlatLaf](https://www.formdev.com/flatlaf/) with these UI tweaks:
- Tab height: 34px
- Button arc: 6px (slightly rounded)
- Scrollbar width: 10px
- Component focus painted: false (cleaner look)
- Native macOS screen menu bar when running on macOS

---

## Building Installers

### macOS DMG (Intel)

```bash
./package-dmg.sh
# Output: target/dist/JavaNotepad-1.0.0.dmg (~50 MB)
```

Requires: `brew install maven openjdk` + macOS built-in `iconutil`, `sips`, `hdiutil`, `jpackage`

What it does:
1. Builds the fat JAR via Maven
2. Generates `.icns` icon at 7 sizes + HiDPI @2x variants using `IconGen.java` + `iconutil`
3. Runs `jpackage --type dmg` to bundle app + JRE into a standard drag-to-install DMG

---

### Windows EXE + Portable ZIP

```bash
./package-windows.sh
# Output:
#   target/JavaNotepad.exe                       (2.7 MB, EXE wrapper)
#   target/JavaNotepad-1.0.0-windows-x64.zip    (52 MB, portable with JRE)
```

What it does:
1. Builds the fat JAR via Maven
2. Generates multi-resolution `JavaNotepad.ico` (16/32/48/64/128/256 px) via `make_ico.py`
3. Maven `launch4j-maven-plugin` wraps the JAR into a native Windows PE `.exe`
4. Downloads Java 21 JRE for Windows x64 from [Adoptium](https://adoptium.net) (~47 MB, cached)
5. Bundles EXE + JAR + JRE into the portable ZIP

---

### Windows NSIS Installer (on Windows)

```
makensis build\installer.nsi
# Output: target\JavaNotepad-Setup-1.0.0.exe
```

The installer (`build/installer.nsi`) uses **NSIS MUI2** and provides:
- Welcome / Directory / Components / Progress / Finish pages
- Optional Start Menu and Desktop shortcuts
- Bundled JRE (no Java installation required)
- Add/Remove Programs registration
- Silent install support (`/S` flag)
- Full uninstaller

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        MainFrame.java                        │
│   JFrame (1280×800) · JMenuBar (11 menus) · JToolBar (33)  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              EditorTabbedPane.java                    │   │
│  │   JTabbedPane with custom TabComponent (close btn)   │   │
│  │                                                       │   │
│  │   ┌────────────────────────────────────────────────┐ │   │
│  │   │                EditorTab.java                   │ │   │
│  │   │   RTextScrollPane                               │ │   │
│  │   │     └─ RSyntaxTextArea  ←── SyntaxConstants    │ │   │
│  │   │          ├─ FoldManager (code folding)          │ │   │
│  │   │          └─ Gutter (line numbers, bookmarks)    │ │   │
│  │   └────────────────────────────────────────────────┘ │   │
│  └──────────────────────────────────────────────────────┘   │
│                                                              │
│  ┌──────────────┐  ┌─────────────┐  ┌───────────────────┐  │
│  │  StatusBar   │  │  BookmarkMgr│  │  TimestampManager │  │
│  │  (bottom bar)│  │  (F2 / nav) │  │  (ZoneId picker)  │  │
│  └──────────────┘  └─────────────┘  └───────────────────┘  │
│                                                              │
│  ┌────────────────────┐  ┌────────────────┐                 │
│  │  FindReplaceDialog │  │  MacroManager  │                 │
│  │  (regex, replace)  │  │  (rec/playback)│                 │
│  └────────────────────┘  └────────────────┘                 │
└─────────────────────────────────────────────────────────────┘
         │ FlatLaf (Look & Feel)   │ Icons.java (Java2D icons)
         └─────────────────────────┘
```

Key design decisions:
- **No external icon libraries** — all 30+ toolbar icons are drawn at runtime with Java2D (`Graphics2D`), scaling perfectly at any DPI
- **No external JSON/config libraries** — recent files and preferences use `java.util.prefs.Preferences`
- **Single fat JAR** — all dependencies shaded into one file for easy distribution
- **Cross-platform builds from macOS** — DMG via `jpackage`, Windows EXE via `launch4j-maven-plugin` (no Windows VM needed)

---

## Contributing

Pull requests are welcome! Some areas that could use improvement:

- [ ] **macOS Apple Silicon (arm64) DMG** — requires a native arm64 JDK for jpackage
- [ ] **Linux AppImage / .deb / .rpm** packaging
- [ ] **Windows NSIS installer via GitHub Actions** (windows-latest runner)
- [ ] **File encoding selector** in the status bar (click to change)
- [ ] **Session restore** — reopen last tabs on startup
- [ ] **Plugin system** — extensible language/tool support
- [ ] **Split editor** — side-by-side tab view
- [ ] **Git integration** — show diff gutter indicators

### Development Setup

```bash
git clone https://github.com/AIslop-tools/JavaNotepad
cd JavaNotepad
mvn compile
mvn exec:java -Dexec.mainClass=com.javanotepad.Main
```

---

## License

MIT License — see [LICENSE](LICENSE) for details.

---

<div align="center">

Built with ☕ Java · Powered by [RSyntaxTextArea](https://github.com/bobbylight/RSyntaxTextArea) & [FlatLaf](https://www.formdev.com/flatlaf/)

</div>
