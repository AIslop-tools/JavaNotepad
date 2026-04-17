package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterException;
import java.io.*;
import java.nio.charset.*;
import java.security.MessageDigest;
import java.util.List;

public class MainFrame extends JFrame {

    private final EditorTabbedPane tabbedPane;
    private final StatusBar statusBar;
    private final RecentFilesManager recentFilesManager;
    private final ThemeManager themeManager;
    private final BookmarkManager bookmarkManager;
    private final MacroManager macroManager;
    private FindReplaceDialog findReplaceDialog;
    private JMenu recentMenu;
    private JMenu windowMenu;

    // Toolbar stateful toggle buttons (state must sync on tab-switch)
    private JToggleButton wordWrapBtn;
    private JToggleButton darkModeBtn;
    private boolean isDarkMode = false;

    private static final int MENU_MASK = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

    public MainFrame() {
        super("JavaNotepad");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        setIconImage(buildAppIcon());

        recentFilesManager = new RecentFilesManager();
        themeManager = new ThemeManager();
        bookmarkManager = new BookmarkManager();
        macroManager = new MacroManager();

        tabbedPane = new EditorTabbedPane(this);
        statusBar = new StatusBar();

        setJMenuBar(buildMenuBar());
        add(buildToolBar(), BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        // Open initial tab
        tabbedPane.newTab();

        // Tab change listener -> update status bar
        tabbedPane.addChangeListener(e -> onTabChanged());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });

        updateTitle();
    }

    // ---- Tab change ----
    private void onTabChanged() {
        EditorTab tab = tabbedPane.getActiveTab();
        if (tab != null) {
            statusBar.attachToEditor(tab.getEditor());
            statusBar.updateFromEditor(tab.getEditor());
            statusBar.setEncoding(tab.getCharset().displayName());
            statusBar.setLineEnding(tab.getLineEnding());
            // Sync Word Wrap toggle to current tab's state
            if (wordWrapBtn != null) {
                wordWrapBtn.setSelected(tab.getEditor().getLineWrap());
            }
        } else {
            statusBar.reset();
        }
        updateTitle();
        rebuildWindowMenu();
    }

    public void updateTitle() {
        EditorTab tab = tabbedPane.getActiveTab();
        if (tab == null || tab.getFile() == null) {
            setTitle("JavaNotepad");
        } else {
            String mod = tab.isModified() ? "* " : "";
            setTitle(mod + tab.getFile().getName() + " - JavaNotepad");
        }
    }

    public RecentFilesManager getRecentFilesManager() {
        return recentFilesManager;
    }

    // ---- Menu Bar ----
    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(buildFileMenu());
        menuBar.add(buildEditMenu());
        menuBar.add(buildSearchMenu());
        menuBar.add(buildViewMenu());
        menuBar.add(buildEncodingMenu());
        menuBar.add(buildLanguageMenu());
        menuBar.add(buildSettingsMenu());
        menuBar.add(buildToolsMenu());
        menuBar.add(buildMacroMenu());
        menuBar.add(buildWindowMenu());
        menuBar.add(buildHelpMenu());
        return menuBar;
    }

    // ---- File Menu ----
    private JMenu buildFileMenu() {
        JMenu menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        menu.add(menuItem("New", KeyEvent.VK_N, MENU_MASK, e -> tabbedPane.newTab()));
        menu.add(menuItem("Open...", KeyEvent.VK_O, MENU_MASK, e -> openFile()));

        recentMenu = new JMenu("Open Recent");
        menu.add(recentMenu);
        rebuildRecentMenu();

        menu.add(menuItem("Save", KeyEvent.VK_S, MENU_MASK, e -> saveCurrentTab()));
        menu.add(menuItem("Save As...", KeyEvent.VK_S, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> saveCurrentTabAs()));
        menu.add(menuItem("Save All", 0, 0, e -> tabbedPane.saveAll()));
        menu.add(menuItem("Rename", 0, 0, e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx >= 0) tabbedPane.renameTab(idx);
        }));
        menu.addSeparator();
        menu.add(menuItem("Close", KeyEvent.VK_W, MENU_MASK, e -> closeCurrentTab()));
        menu.add(menuItem("Close All", 0, 0, e -> tabbedPane.closeAllTabs()));
        menu.add(menuItem("Close All But Active", 0, 0, e -> tabbedPane.closeAllButActive()));
        menu.add(menuItem("Reload From Disk", 0, 0, e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx >= 0) tabbedPane.reloadFromDisk(idx);
        }));
        menu.addSeparator();
        menu.add(menuItem("Print...", KeyEvent.VK_P, MENU_MASK, e -> printCurrentTab()));
        menu.addSeparator();
        menu.add(menuItem("Exit", 0, 0, e -> onExit()));

        return menu;
    }

    // ---- Edit Menu ----
    private JMenu buildEditMenu() {
        JMenu menu = new JMenu("Edit");
        menu.setMnemonic(KeyEvent.VK_E);

        menu.add(menuItem("Undo", KeyEvent.VK_Z, MENU_MASK, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null && ed.canUndo()) ed.undoLastAction();
        }));
        menu.add(menuItem("Redo", KeyEvent.VK_Y, MENU_MASK, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null && ed.canRedo()) ed.redoLastAction();
        }));
        menu.addSeparator();

        menu.add(menuItem("Cut", KeyEvent.VK_X, MENU_MASK, e -> {
            RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.cut();
        }));
        menu.add(menuItem("Copy", KeyEvent.VK_C, MENU_MASK, e -> {
            RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.copy();
        }));
        menu.add(menuItem("Paste", KeyEvent.VK_V, MENU_MASK, e -> {
            RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.paste();
        }));
        menu.add(menuItem("Select All", KeyEvent.VK_A, MENU_MASK, e -> {
            RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.selectAll();
        }));
        menu.addSeparator();

        menu.add(menuItem("Copy Line", KeyEvent.VK_C, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> copyLine()));
        menu.add(menuItem("Delete Line", KeyEvent.VK_L, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> deleteLine()));
        menu.add(menuItem("Duplicate Line", KeyEvent.VK_D, MENU_MASK, e -> duplicateLine()));
        menu.add(menuItem("Move Line Up", KeyEvent.VK_UP, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> moveLineUp()));
        menu.add(menuItem("Move Line Down", KeyEvent.VK_DOWN, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> moveLineDown()));
        menu.addSeparator();

        menu.add(menuItem("To Uppercase", KeyEvent.VK_U, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> changeCase(true)));
        menu.add(menuItem("To Lowercase", KeyEvent.VK_U, MENU_MASK, e -> changeCase(false)));
        menu.add(menuItem("Trim Trailing Whitespace", 0, 0, e -> trimTrailingWhitespace()));
        menu.addSeparator();

        menu.add(menuItem("Toggle Line Comment", KeyEvent.VK_SLASH, MENU_MASK, e -> toggleLineComment()));
        menu.add(menuItem("Toggle Block Comment", KeyEvent.VK_SLASH, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> toggleBlockComment()));
        menu.addSeparator();

        menu.add(menuItem("Insert Timestamp", KeyEvent.VK_F5, 0, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null) TimestampManager.insertTimestamp(ed);
        }));
        menu.add(menuItem("Insert Timestamped Line", KeyEvent.VK_F5, InputEvent.SHIFT_DOWN_MASK, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null) TimestampManager.insertTimestampedLine(ed);
        }));

        return menu;
    }

    // ---- Search Menu ----
    private JMenu buildSearchMenu() {
        JMenu menu = new JMenu("Search");
        menu.setMnemonic(KeyEvent.VK_S);

        menu.add(menuItem("Find...", KeyEvent.VK_F, MENU_MASK, e -> showFindDialog()));
        menu.add(menuItem("Find Next", KeyEvent.VK_F3, 0, e -> {
            if (findReplaceDialog != null) findReplaceDialog.findNext();
        }));
        menu.add(menuItem("Find Previous", KeyEvent.VK_F3, InputEvent.SHIFT_DOWN_MASK, e -> {
            if (findReplaceDialog != null) findReplaceDialog.findPrev();
        }));
        menu.add(menuItem("Replace...", KeyEvent.VK_H, MENU_MASK, e -> showReplaceDialog()));
        menu.add(menuItem("Find in Files...", KeyEvent.VK_F, MENU_MASK | InputEvent.SHIFT_DOWN_MASK, e -> showFindInFilesDialog()));
        menu.add(menuItem("Go to Line...", KeyEvent.VK_G, MENU_MASK, e -> showGoToLineDialog()));
        menu.addSeparator();

        menu.add(menuItem("Toggle Bookmark", KeyEvent.VK_F2, MENU_MASK, e -> {
            bookmarkManager.toggleBookmark(tabbedPane.getActiveTab());
        }));
        menu.add(menuItem("Next Bookmark", KeyEvent.VK_F2, 0, e -> {
            bookmarkManager.goToNextBookmark(tabbedPane.getActiveTab());
        }));
        menu.add(menuItem("Previous Bookmark", KeyEvent.VK_F2, InputEvent.SHIFT_DOWN_MASK, e -> {
            bookmarkManager.goToPreviousBookmark(tabbedPane.getActiveTab());
        }));
        menu.add(menuItem("Clear All Bookmarks", 0, 0, e -> {
            bookmarkManager.clearAllBookmarks(tabbedPane.getActiveTab());
        }));
        menu.addSeparator();

        menu.add(menuItem("Select All Between Matching Braces", 0, 0, e -> selectBetweenBraces()));

        return menu;
    }

    // ---- View Menu ----
    private JMenu buildViewMenu() {
        JMenu menu = new JMenu("View");
        menu.setMnemonic(KeyEvent.VK_V);

        JCheckBoxMenuItem wordWrapItem = new JCheckBoxMenuItem("Word Wrap");
        wordWrapItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, InputEvent.ALT_DOWN_MASK));
        wordWrapItem.addActionListener(e -> {
            EditorTab tab = tabbedPane.getActiveTab();
            if (tab != null) tab.setWordWrap(wordWrapItem.isSelected());
        });
        menu.add(wordWrapItem);

        JCheckBoxMenuItem lineNumbersItem = new JCheckBoxMenuItem("Show Line Numbers", true);
        lineNumbersItem.addActionListener(e -> {
            EditorTab tab = tabbedPane.getActiveTab();
            if (tab != null) tab.getScrollPane().setLineNumbersEnabled(lineNumbersItem.isSelected());
        });
        menu.add(lineNumbersItem);

        JCheckBoxMenuItem whitespaceItem = new JCheckBoxMenuItem("Show Whitespace");
        whitespaceItem.addActionListener(e -> {
            EditorTab tab = tabbedPane.getActiveTab();
            if (tab != null) tab.setShowWhitespace(whitespaceItem.isSelected());
        });
        menu.add(whitespaceItem);

        JCheckBoxMenuItem indentGuidesItem = new JCheckBoxMenuItem("Show Indent Guides");
        indentGuidesItem.addActionListener(e -> {
            EditorTab tab = tabbedPane.getActiveTab();
            if (tab != null) tab.setShowIndentGuides(indentGuidesItem.isSelected());
        });
        menu.add(indentGuidesItem);
        menu.addSeparator();

        menu.add(menuItem("Zoom In", KeyEvent.VK_EQUALS, MENU_MASK, e -> {
            EditorTab tab = tabbedPane.getActiveTab();
            if (tab != null) tab.zoomIn();
        }));
        menu.add(menuItem("Zoom Out", KeyEvent.VK_MINUS, MENU_MASK, e -> {
            EditorTab tab = tabbedPane.getActiveTab();
            if (tab != null) tab.zoomOut();
        }));
        menu.add(menuItem("Reset Zoom", KeyEvent.VK_0, MENU_MASK, e -> {
            EditorTab tab = tabbedPane.getActiveTab();
            if (tab != null) tab.resetZoom();
        }));
        menu.addSeparator();

        menu.add(menuItem("Fold All", 0, 0, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null && ed.isCodeFoldingEnabled()) {
                org.fife.ui.rsyntaxtextarea.folding.FoldManager fm = ed.getFoldManager();
                for (int i = 0; i < fm.getFoldCount(); i++) fm.getFold(i).setCollapsed(true);
                ed.repaint();
            }
        }));
        menu.add(menuItem("Unfold All", 0, 0, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null && ed.isCodeFoldingEnabled()) {
                org.fife.ui.rsyntaxtextarea.folding.FoldManager fm = ed.getFoldManager();
                for (int i = 0; i < fm.getFoldCount(); i++) fm.getFold(i).setCollapsed(false);
                ed.repaint();
            }
        }));
        menu.addSeparator();

        JMenu themeMenu = new JMenu("Theme");
        for (ThemeManager.EditorTheme t : ThemeManager.EditorTheme.values()) {
            JMenuItem item = new JMenuItem(t.getDisplayName());
            item.addActionListener(e -> {
                themeManager.setCurrentTheme(t);
                for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                    EditorTab tab = tabbedPane.getEditorTabAt(i);
                    if (tab != null) themeManager.applyTheme(tab.getEditor(), t);
                }
            });
            themeMenu.add(item);
        }
        menu.add(themeMenu);

        return menu;
    }

    // ---- Encoding Menu ----
    private JMenu buildEncodingMenu() {
        JMenu menu = new JMenu("Encoding");

        Charset[] charsets = {
            StandardCharsets.UTF_8,
            StandardCharsets.UTF_16LE,
            StandardCharsets.UTF_16BE,
            Charset.forName("windows-1252"),
            StandardCharsets.ISO_8859_1
        };
        String[] names = { "UTF-8", "UTF-8 with BOM", "UTF-16 LE", "UTF-16 BE", "Windows-1252 (ANSI)", "ISO-8859-1" };
        boolean[] boms = { false, true, false, false, false, false };
        Charset[] charsetsFull = {
            StandardCharsets.UTF_8,
            StandardCharsets.UTF_8,
            StandardCharsets.UTF_16LE,
            StandardCharsets.UTF_16BE,
            Charset.forName("windows-1252"),
            StandardCharsets.ISO_8859_1
        };

        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            final Charset cs = charsetsFull[i];
            final boolean bom = boms[i];
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(names[i]);
            if (i == 0) item.setSelected(true);
            item.addActionListener(e -> {
                EditorTab tab = tabbedPane.getActiveTab();
                if (tab != null) {
                    tab.setCharset(cs);
                    tab.setHasBOM(bom);
                    statusBar.setEncoding(cs.displayName() + (bom ? " BOM" : ""));
                }
            });
            group.add(item);
            menu.add(item);
        }

        menu.addSeparator();
        JMenu convertMenu = new JMenu("Convert and Save");
        for (int i = 0; i < names.length; i++) {
            final Charset cs = charsetsFull[i];
            final boolean bom = boms[i];
            final String n = names[i];
            JMenuItem item = new JMenuItem("Save as " + n);
            item.addActionListener(e -> {
                EditorTab tab = tabbedPane.getActiveTab();
                if (tab == null || tab.getFile() == null) {
                    JOptionPane.showMessageDialog(this, "Save the file first.", "Convert", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    tab.setCharset(cs);
                    tab.setHasBOM(bom);
                    tab.saveToFile(tab.getFile(), cs, bom);
                    statusBar.setEncoding(cs.displayName() + (bom ? " BOM" : ""));
                    JOptionPane.showMessageDialog(this, "File re-saved as " + n, "Convert", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Convert Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            convertMenu.add(item);
        }
        menu.add(convertMenu);

        return menu;
    }

    // ---- Language Menu ----
    private JMenu buildLanguageMenu() {
        JMenu menu = new JMenu("Language");

        Object[][] langs = {
            {"Normal Text",         SyntaxConstants.SYNTAX_STYLE_NONE},
            {"ActionScript",        SyntaxConstants.SYNTAX_STYLE_ACTIONSCRIPT},
            {"Assembler",           SyntaxConstants.SYNTAX_STYLE_ASSEMBLER_X86},
            {"AutoIt",              SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC},
            {"Bash/Shell",          SyntaxConstants.SYNTAX_STYLE_UNIX_SHELL},
            {"Batch",               SyntaxConstants.SYNTAX_STYLE_WINDOWS_BATCH},
            {"C",                   SyntaxConstants.SYNTAX_STYLE_C},
            {"C++",                 SyntaxConstants.SYNTAX_STYLE_CPLUSPLUS},
            {"C#",                  SyntaxConstants.SYNTAX_STYLE_CSHARP},
            {"CSS",                 SyntaxConstants.SYNTAX_STYLE_CSS},
            {"Clojure",             SyntaxConstants.SYNTAX_STYLE_CLOJURE},
            {"D",                   SyntaxConstants.SYNTAX_STYLE_D},
            {"Dockerfile",          SyntaxConstants.SYNTAX_STYLE_DOCKERFILE},
            {"Erlang",              SyntaxConstants.SYNTAX_STYLE_NONE},
            {"Fortran",             SyntaxConstants.SYNTAX_STYLE_FORTRAN},
            {"Go",                  SyntaxConstants.SYNTAX_STYLE_GO},
            {"Groovy",              SyntaxConstants.SYNTAX_STYLE_GROOVY},
            {"HTML",                SyntaxConstants.SYNTAX_STYLE_HTML},
            {"Hosts",               SyntaxConstants.SYNTAX_STYLE_HOSTS},
            {"INI",                 SyntaxConstants.SYNTAX_STYLE_INI},
            {"Java",                SyntaxConstants.SYNTAX_STYLE_JAVA},
            {"JavaScript",          SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT},
            {"JSON",                SyntaxConstants.SYNTAX_STYLE_JSON},
            {"JSP",                 SyntaxConstants.SYNTAX_STYLE_JSP},
            {"Kotlin",              SyntaxConstants.SYNTAX_STYLE_KOTLIN},
            {"Latex",               SyntaxConstants.SYNTAX_STYLE_LATEX},
            {"Lisp",                SyntaxConstants.SYNTAX_STYLE_LISP},
            {"Lua",                 SyntaxConstants.SYNTAX_STYLE_LUA},
            {"Makefile",            SyntaxConstants.SYNTAX_STYLE_MAKEFILE},
            {"Markdown",            SyntaxConstants.SYNTAX_STYLE_MARKDOWN},
            {"MXML",                SyntaxConstants.SYNTAX_STYLE_MXML},
            {"NSIS",                SyntaxConstants.SYNTAX_STYLE_NSIS},
            {"Objective-C",         SyntaxConstants.SYNTAX_STYLE_C},
            {"Pascal",              SyntaxConstants.SYNTAX_STYLE_DELPHI},
            {"Perl",                SyntaxConstants.SYNTAX_STYLE_PERL},
            {"PHP",                 SyntaxConstants.SYNTAX_STYLE_PHP},
            {"PowerShell",          SyntaxConstants.SYNTAX_STYLE_UNIX_SHELL},
            {"Properties",          SyntaxConstants.SYNTAX_STYLE_PROPERTIES_FILE},
            {"Python",              SyntaxConstants.SYNTAX_STYLE_PYTHON},
            {"R",                   SyntaxConstants.SYNTAX_STYLE_NONE},
            {"Ruby",                SyntaxConstants.SYNTAX_STYLE_RUBY},
            {"Rust",                SyntaxConstants.SYNTAX_STYLE_NONE},
            {"Scala",               SyntaxConstants.SYNTAX_STYLE_SCALA},
            {"SQL",                 SyntaxConstants.SYNTAX_STYLE_SQL},
            {"Swift",               SyntaxConstants.SYNTAX_STYLE_JAVA},
            {"TCL",                 SyntaxConstants.SYNTAX_STYLE_TCL},
            {"TypeScript",          SyntaxConstants.SYNTAX_STYLE_TYPESCRIPT},
            {"VBScript",            SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC},
            {"Visual Basic",        SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC},
            {"Windows Registry",    SyntaxConstants.SYNTAX_STYLE_NONE},
            {"XML",                 SyntaxConstants.SYNTAX_STYLE_XML},
            {"YAML",                SyntaxConstants.SYNTAX_STYLE_YAML},
        };

        ButtonGroup group = new ButtonGroup();
        for (Object[] lang : langs) {
            String name = (String) lang[0];
            String style = (String) lang[1];
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(name);
            item.addActionListener(e -> {
                EditorTab tab = tabbedPane.getActiveTab();
                if (tab != null) tab.setSyntaxStyle(style);
            });
            group.add(item);
            menu.add(item);
        }

        return menu;
    }

    // ---- Settings Menu ----
    private JMenu buildSettingsMenu() {
        JMenu menu = new JMenu("Settings");

        menu.add(menuItem("Preferences...", 0, 0, e -> showPreferences()));
        menu.add(menuItem("Shortcut Mapper...", 0, 0, e -> showShortcutMapper()));
        menu.addSeparator();
        menu.add(menuItem("Configure Timestamp Format...", 0, 0, e ->
                TimestampManager.showFormatDialog(this)));
        menu.add(menuItem("Configure Timestamp Timezone...", 0, 0, e ->
                TimestampManager.showTimezoneDialog(this)));

        return menu;
    }

    // ---- Tools Menu ----
    private JMenu buildToolsMenu() {
        JMenu menu = new JMenu("Tools");

        menu.add(menuItem("MD5 of Current File", 0, 0, e -> computeHash("MD5")));
        menu.add(menuItem("SHA-256 of Current File", 0, 0, e -> computeHash("SHA-256")));
        menu.addSeparator();
        menu.add(menuItem("Word Count", 0, 0, e -> showWordCount()));

        return menu;
    }

    // ---- Macro Menu ----
    private JMenu buildMacroMenu() {
        JMenu menu = new JMenu("Macro");

        menu.add(menuItem("Start Recording", 0, 0, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null) macroManager.startRecording(ed);
        }));
        menu.add(menuItem("Stop Recording", 0, 0, e -> macroManager.stopRecording()));
        menu.add(menuItem("Play Back", 0, 0, e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null) macroManager.playBack(ed);
        }));
        menu.addSeparator();
        menu.add(menuItem("Trim Trailing Whitespace and Save", 0, 0, e -> {
            trimTrailingWhitespace();
            saveCurrentTab();
        }));

        return menu;
    }

    // ---- Window Menu ----
    private JMenu buildWindowMenu() {
        windowMenu = new JMenu("Window");
        windowMenu.add(menuItem("New Window", 0, 0, e -> {
            MainFrame newFrame = new MainFrame();
            newFrame.setVisible(true);
        }));
        windowMenu.addSeparator();
        rebuildWindowMenu();
        return windowMenu;
    }

    public void rebuildWindowMenu() {
        if (windowMenu == null) return;
        // Remove items after the separator (index >= 2)
        while (windowMenu.getItemCount() > 2) {
            windowMenu.remove(2);
        }
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            final int idx = i;
            EditorTab tab = tabbedPane.getEditorTabAt(i);
            String name = tab != null ? tab.getDisplayName() : "Untitled";
            JMenuItem item = new JMenuItem((i + 1) + ": " + name);
            item.addActionListener(e -> tabbedPane.setSelectedIndex(idx));
            windowMenu.add(item);
        }
    }

    // ---- Help Menu ----
    private JMenu buildHelpMenu() {
        JMenu menu = new JMenu("Help");
        menu.add(menuItem("About JavaNotepad...", 0, 0, e -> showAbout()));
        return menu;
    }

    // ── App icon ──────────────────────────────────────────────────────────
    private Image buildAppIcon() {
        int sz = 64;
        BufferedImage img = new BufferedImage(sz, sz, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Rounded blue background
        GradientPaint gp = new GradientPaint(0, 0, new Color(30, 130, 210), sz, sz, new Color(15, 80, 160));
        g.setPaint(gp);
        g.fillRoundRect(0, 0, sz, sz, 16, 16);
        // White "N"
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 44));
        FontMetrics fm = g.getFontMetrics();
        int tx = (sz - fm.stringWidth("N")) / 2;
        int ty = (sz - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString("N", tx, ty);
        g.dispose();
        return img;
    }

    // ── Toolbar ───────────────────────────────────────────────────────────
    private JToolBar buildToolBar() {
        JToolBar tb = new JToolBar();
        tb.setFloatable(false);
        tb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Separator.foreground")),
            BorderFactory.createEmptyBorder(3, 4, 3, 4)
        ));

        // ── Group 1: File ─────────────────────────────────────────────────
        tb.add(iconBtn("New File  (Ctrl+N)",    Icons.newFile(),    e -> tabbedPane.newTab()));
        tb.add(iconBtn("Open File  (Ctrl+O)",   Icons.openFolder(), e -> openFile()));
        tb.add(iconBtn("Save  (Ctrl+S)",        Icons.save(),       e -> saveCurrentTab()));
        tb.add(iconBtn("Save All",              Icons.saveAll(),    e -> tabbedPane.saveAll()));
        tb.add(iconBtn("Reload from Disk",      Icons.reload(),     e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx >= 0) tabbedPane.reloadFromDisk(idx);
        }));
        tb.add(iconBtn("Print  (Ctrl+P)",       Icons.print(),      e -> printCurrentTab()));
        tb.addSeparator();

        // ── Group 2: Clipboard & History ─────────────────────────────────
        tb.add(iconBtn("Cut  (Ctrl+X)",         Icons.cut(),        e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.cut(); }));
        tb.add(iconBtn("Copy  (Ctrl+C)",        Icons.copy(),       e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.copy(); }));
        tb.add(iconBtn("Paste  (Ctrl+V)",       Icons.paste(),      e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.paste(); }));
        tb.add(iconBtn("Select All  (Ctrl+A)",  Icons.selectAll(),  e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null) ed.selectAll(); }));
        tb.addSeparator();
        tb.add(iconBtn("Undo  (Ctrl+Z)",        Icons.undo(),       e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null && ed.canUndo()) ed.undoLastAction(); }));
        tb.add(iconBtn("Redo  (Ctrl+Y)",        Icons.redo(),       e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null && ed.canRedo()) ed.redoLastAction(); }));
        tb.addSeparator();

        // ── Group 3: Line operations ──────────────────────────────────────
        tb.add(iconBtn("Duplicate Line  (Ctrl+D)",            Icons.duplicateLine(), e -> duplicateLine()));
        tb.add(iconBtn("Delete Line  (Ctrl+Shift+L)",         Icons.deleteLine(),    e -> deleteLine()));
        tb.add(iconBtn("Move Line Up  (Ctrl+Shift+↑)",        Icons.moveUp(),        e -> moveLineUp()));
        tb.add(iconBtn("Move Line Down  (Ctrl+Shift+↓)",      Icons.moveDown(),      e -> moveLineDown()));
        tb.addSeparator();

        // ── Group 4: Format ───────────────────────────────────────────────
        tb.add(iconBtn("Toggle Line Comment  (Ctrl+/)",       Icons.lineComment(),     e -> toggleLineComment()));
        tb.add(iconBtn("To UPPERCASE  (Ctrl+Shift+U)",        Icons.uppercase(),       e -> changeCase(true)));
        tb.add(iconBtn("To lowercase  (Ctrl+U)",              Icons.lowercase(),       e -> changeCase(false)));
        tb.add(iconBtn("Trim Trailing Whitespace",            Icons.trimWhitespace(),  e -> trimTrailingWhitespace()));
        tb.addSeparator();

        // ── Group 5: Search & Navigate ────────────────────────────────────
        tb.add(iconBtn("Find / Replace  (Ctrl+F)",  Icons.find(),       e -> showFindDialog()));
        tb.add(iconBtn("Go to Line  (Ctrl+G)",      Icons.goToLine(),   e -> showGoToLineDialog()));
        tb.add(iconBtn("Toggle Bookmark  (Ctrl+F2)",Icons.bookmark(),   e -> {
            EditorTab t = tabbedPane.getActiveTab();
            if (t != null) bookmarkManager.toggleBookmark(t);
        }));
        tb.add(iconBtn("Previous Bookmark  (Shift+F2)", Icons.moveUp(),   e -> {
            EditorTab t = tabbedPane.getActiveTab();
            if (t != null) bookmarkManager.goToPreviousBookmark(t);
        }));
        tb.add(iconBtn("Next Bookmark  (F2)",            Icons.moveDown(), e -> {
            EditorTab t = tabbedPane.getActiveTab();
            if (t != null) bookmarkManager.goToNextBookmark(t);
        }));
        tb.addSeparator();

        // ── Group 6: Insert ───────────────────────────────────────────────
        tb.add(iconBtn("Insert Timestamp at Cursor  (F5)",      Icons.timestamp(),     e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null) TimestampManager.insertTimestamp(ed); }));
        tb.add(iconBtn("Insert New Timestamped Line  (Shift+F5)", Icons.timestampLine(), e -> { RSyntaxTextArea ed = getActiveEditor(); if (ed != null) TimestampManager.insertTimestampedLine(ed); }));
        tb.addSeparator();

        // ── Group 7: View ─────────────────────────────────────────────────
        wordWrapBtn = toggleBtn("Word Wrap  (Alt+W)", Icons.wordWrap(), e -> {
            EditorTab t = tabbedPane.getActiveTab();
            if (t != null) t.setWordWrap(wordWrapBtn.isSelected());
        });
        tb.add(wordWrapBtn);

        tb.add(iconBtn("Fold All",     Icons.foldAll(), e -> {
            RSyntaxTextArea ed = getActiveEditor();
            if (ed != null && ed.isCodeFoldingEnabled()) {
                org.fife.ui.rsyntaxtextarea.folding.FoldManager fm = ed.getFoldManager();
                for (int i = 0; i < fm.getFoldCount(); i++) fm.getFold(i).setCollapsed(true);
                ed.repaint();
            }
        }));
        tb.add(iconBtn("Zoom In  (Ctrl+=)",  Icons.zoomIn(),  e -> { EditorTab t = tabbedPane.getActiveTab(); if (t != null) t.zoomIn(); }));
        tb.add(iconBtn("Zoom Out  (Ctrl+-)", Icons.zoomOut(), e -> { EditorTab t = tabbedPane.getActiveTab(); if (t != null) t.zoomOut(); }));
        tb.addSeparator();

        // ── Group 8: Tools ────────────────────────────────────────────────
        tb.add(iconBtn("Word Count", Icons.wordCount(), e -> showWordCount()));

        darkModeBtn = toggleBtn("Toggle Dark Mode", Icons.darkMode(), e -> toggleDarkMode());
        tb.add(darkModeBtn);

        return tb;
    }

    /** Icon-only action button styled by FlatLaf's toolBarButton property. */
    private JButton iconBtn(String tooltip, Icon icon, ActionListener action) {
        JButton btn = new JButton(icon);
        btn.setToolTipText(tooltip);
        btn.setFocusPainted(false);
        btn.putClientProperty("JButton.buttonType", "toolBarButton");
        btn.addActionListener(action);
        return btn;
    }

    /** Stateful toggle button (stays pressed) for the toolbar. */
    private JToggleButton toggleBtn(String tooltip, Icon icon, ActionListener action) {
        JToggleButton btn = new JToggleButton(icon);
        btn.setToolTipText(tooltip);
        btn.setFocusPainted(false);
        btn.putClientProperty("JButton.buttonType", "toolBarButton");
        btn.addActionListener(action);
        return btn;
    }

    /** Switch between FlatLightLaf and FlatDarkLaf at runtime. */
    private void toggleDarkMode() {
        isDarkMode = !isDarkMode;
        try {
            if (isDarkMode) {
                com.formdev.flatlaf.FlatDarkLaf.setup();
            } else {
                com.formdev.flatlaf.FlatLightLaf.setup();
            }
            SwingUtilities.updateComponentTreeUI(this);
            // Re-apply matching RSyntaxTextArea theme to every open tab
            ThemeManager.EditorTheme editorTheme = isDarkMode
                    ? ThemeManager.EditorTheme.MONOKAI_DARK
                    : ThemeManager.EditorTheme.DEFAULT_LIGHT;
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                EditorTab tab = tabbedPane.getEditorTabAt(i);
                if (tab != null) themeManager.applyTheme(tab.getEditor(), editorTheme);
            }
            // Keep toolbar border in sync after LAF change
            buildToolBar(); // rebuild is complex; just repaint
            repaint();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ---- Helper: menu item creation ----
    private JMenuItem menuItem(String text, int keyCode, int modifiers, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        if (keyCode != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(keyCode, modifiers));
        }
        item.addActionListener(action);
        return item;
    }

    // ---- File operations ----
    private void openFile() {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            for (File f : fc.getSelectedFiles()) {
                tabbedPane.openFile(f);
                recentFilesManager.addFile(f);
            }
            rebuildRecentMenu();
        }
    }

    private void saveCurrentTab() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx >= 0) tabbedPane.saveTab(idx);
    }

    private void saveCurrentTabAs() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx >= 0) tabbedPane.saveTabAs(idx);
    }

    private void closeCurrentTab() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx >= 0) tabbedPane.closeTab(idx);
    }

    private void printCurrentTab() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        try {
            ed.print();
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Print error: " + e.getMessage(),
                    "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void rebuildRecentMenu() {
        if (recentMenu == null) return;
        recentMenu.removeAll();
        List<String> files = recentFilesManager.getRecentFiles();
        if (files.isEmpty()) {
            JMenuItem empty = new JMenuItem("(no recent files)");
            empty.setEnabled(false);
            recentMenu.add(empty);
        } else {
            for (String path : files) {
                JMenuItem item = new JMenuItem(path);
                item.addActionListener(e -> {
                    File f = new File(path);
                    if (f.exists()) {
                        tabbedPane.openFile(f);
                        recentFilesManager.addFile(f);
                        rebuildRecentMenu();
                    } else {
                        JOptionPane.showMessageDialog(this, "File not found: " + path,
                                "Recent Files", JOptionPane.WARNING_MESSAGE);
                    }
                });
                recentMenu.add(item);
            }
            recentMenu.addSeparator();
            JMenuItem clearItem = new JMenuItem("Clear Recent Files");
            clearItem.addActionListener(e -> {
                recentFilesManager.clear();
                rebuildRecentMenu();
            });
            recentMenu.add(clearItem);
        }
    }

    // ---- Edit operations ----
    private RSyntaxTextArea getActiveEditor() {
        EditorTab tab = tabbedPane.getActiveTab();
        return tab != null ? tab.getEditor() : null;
    }

    private void copyLine() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        try {
            int line = ed.getLineOfOffset(ed.getCaretPosition());
            int start = ed.getLineStartOffset(line);
            int end = ed.getLineEndOffset(line);
            String lineText = ed.getText(start, end - start);
            StringSelection sel = new StringSelection(lineText);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
        } catch (BadLocationException | IllegalStateException e) {
            e.printStackTrace();
        }
    }

    private void deleteLine() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        try {
            int caretPos = ed.getCaretPosition();
            int line = ed.getLineOfOffset(caretPos);
            int start = ed.getLineStartOffset(line);
            int end = ed.getLineEndOffset(line);
            // Include newline if not last line
            if (end < ed.getDocument().getLength()) {
                end++; // include the \n
            }
            ed.getDocument().remove(start, end - start);
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void duplicateLine() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        try {
            int caretPos = ed.getCaretPosition();
            int line = ed.getLineOfOffset(caretPos);
            int start = ed.getLineStartOffset(line);
            int end = ed.getLineEndOffset(line);
            String lineText = ed.getText(start, end - start);
            ed.getDocument().insertString(end, "\n" + lineText, null);
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void moveLineUp() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        try {
            int caretPos = ed.getCaretPosition();
            int line = ed.getLineOfOffset(caretPos);
            if (line == 0) return;
            int colOffset = caretPos - ed.getLineStartOffset(line);

            int curStart = ed.getLineStartOffset(line);
            int curEnd = ed.getLineEndOffset(line);
            String curText = ed.getText(curStart, curEnd - curStart);

            int prevStart = ed.getLineStartOffset(line - 1);
            int prevEnd = ed.getLineEndOffset(line - 1);
            String prevText = ed.getText(prevStart, prevEnd - prevStart);

            ed.getDocument().remove(prevStart, curEnd - prevStart);
            ed.getDocument().insertString(prevStart, curText + "\n" + prevText, null);
            ed.setCaretPosition(ed.getLineStartOffset(line - 1) + Math.min(colOffset, ed.getLineEndOffset(line - 1) - ed.getLineStartOffset(line - 1)));
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void moveLineDown() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        try {
            int caretPos = ed.getCaretPosition();
            int line = ed.getLineOfOffset(caretPos);
            if (line >= ed.getLineCount() - 1) return;
            int colOffset = caretPos - ed.getLineStartOffset(line);

            int curStart = ed.getLineStartOffset(line);
            int curEnd = ed.getLineEndOffset(line);
            String curText = ed.getText(curStart, curEnd - curStart);

            int nextStart = ed.getLineStartOffset(line + 1);
            int nextEnd = ed.getLineEndOffset(line + 1);
            String nextText = ed.getText(nextStart, nextEnd - nextStart);

            ed.getDocument().remove(curStart, nextEnd - curStart);
            ed.getDocument().insertString(curStart, nextText + "\n" + curText, null);
            ed.setCaretPosition(ed.getLineStartOffset(line + 1) + Math.min(colOffset, ed.getLineEndOffset(line + 1) - ed.getLineStartOffset(line + 1)));
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void changeCase(boolean toUpper) {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        String sel = ed.getSelectedText();
        if (sel != null && !sel.isEmpty()) {
            ed.replaceSelection(toUpper ? sel.toUpperCase() : sel.toLowerCase());
        }
    }

    private void trimTrailingWhitespace() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        String text = ed.getText();
        String[] lines = text.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            sb.append(lines[i].replaceAll("\\s+$", ""));
            if (i < lines.length - 1) sb.append("\n");
        }
        ed.setText(sb.toString());
    }

    private void toggleLineComment() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        String style = ed.getSyntaxEditingStyle();
        String prefix = getLineCommentPrefix(style);
        if (prefix == null) prefix = "//";

        try {
            int start = ed.getSelectionStart();
            int end = ed.getSelectionEnd();
            int startLine = ed.getLineOfOffset(start);
            int endLine = ed.getLineOfOffset(end > start ? end - 1 : end);

            // Check if all lines start with comment
            boolean allCommented = true;
            for (int i = startLine; i <= endLine; i++) {
                int ls = ed.getLineStartOffset(i);
                int le = ed.getLineEndOffset(i);
                String lineText = ed.getText(ls, le - ls).stripLeading();
                if (!lineText.startsWith(prefix)) {
                    allCommented = false;
                    break;
                }
            }

            StringBuilder sb = new StringBuilder();
            for (int i = startLine; i <= endLine; i++) {
                int ls = ed.getLineStartOffset(i);
                int le = ed.getLineEndOffset(i);
                String lineText = ed.getText(ls, le - ls);
                if (allCommented) {
                    // Remove comment
                    int pIdx = lineText.indexOf(prefix);
                    if (pIdx >= 0) lineText = lineText.substring(0, pIdx) + lineText.substring(pIdx + prefix.length());
                } else {
                    lineText = prefix + lineText;
                }
                sb.append(lineText);
                if (i < endLine) sb.append("\n"); // Add separator between lines
            }

            int blockStart = ed.getLineStartOffset(startLine);
            int blockEnd = ed.getLineEndOffset(endLine);
            ed.getDocument().remove(blockStart, blockEnd - blockStart);
            ed.getDocument().insertString(blockStart, sb.toString(), null);
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void toggleBlockComment() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        String selected = ed.getSelectedText();
        if (selected == null || selected.isEmpty()) return;

        String style = ed.getSyntaxEditingStyle();
        String[] blockComment = getBlockCommentDelimiters(style);
        String open = blockComment[0];
        String close = blockComment[1];

        if (selected.startsWith(open) && selected.endsWith(close)) {
            ed.replaceSelection(selected.substring(open.length(), selected.length() - close.length()));
        } else {
            ed.replaceSelection(open + selected + close);
        }
    }

    private String getLineCommentPrefix(String style) {
        if (style == null) return "//";
        switch (style) {
            case SyntaxConstants.SYNTAX_STYLE_PYTHON:
            case SyntaxConstants.SYNTAX_STYLE_RUBY:
            case SyntaxConstants.SYNTAX_STYLE_UNIX_SHELL:
            case SyntaxConstants.SYNTAX_STYLE_PERL:
            case SyntaxConstants.SYNTAX_STYLE_YAML:
            case SyntaxConstants.SYNTAX_STYLE_MAKEFILE:
            case SyntaxConstants.SYNTAX_STYLE_PROPERTIES_FILE:
            case SyntaxConstants.SYNTAX_STYLE_INI:
            case SyntaxConstants.SYNTAX_STYLE_DOCKERFILE:
                return "#";
            case SyntaxConstants.SYNTAX_STYLE_SQL:
                return "--";
            case SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC:
                return "'";
            case SyntaxConstants.SYNTAX_STYLE_LATEX:
                return "%";
            case SyntaxConstants.SYNTAX_STYLE_WINDOWS_BATCH:
                return "REM ";
            case SyntaxConstants.SYNTAX_STYLE_ASSEMBLER_X86:
                return ";";
            default:
                return "//";
        }
    }

    private String[] getBlockCommentDelimiters(String style) {
        if (style == null) return new String[]{"/* ", " */"};
        switch (style) {
            case SyntaxConstants.SYNTAX_STYLE_HTML:
            case SyntaxConstants.SYNTAX_STYLE_XML:
                return new String[]{"<!-- ", " -->"};
            case SyntaxConstants.SYNTAX_STYLE_PYTHON:
                return new String[]{"\"\"\" ", " \"\"\""};
            case SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC:
                return new String[]{"' ", ""};
            default:
                return new String[]{"/* ", " */"};
        }
    }

    // ---- Search operations ----
    private void showFindDialog() {
        if (findReplaceDialog == null) {
            findReplaceDialog = new FindReplaceDialog(this, tabbedPane);
        }
        findReplaceDialog.showFindTab();
    }

    private void showReplaceDialog() {
        if (findReplaceDialog == null) {
            findReplaceDialog = new FindReplaceDialog(this, tabbedPane);
        }
        findReplaceDialog.showReplaceTab();
    }

    private void showFindInFilesDialog() {
        if (findReplaceDialog == null) {
            findReplaceDialog = new FindReplaceDialog(this, tabbedPane);
        }
        findReplaceDialog.setVisible(true);
        // Switch to Find in Files tab (index 2)
        // (This requires a method on FindReplaceDialog or we just open it)
    }

    private void showGoToLineDialog() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        GoToLineDialog dlg = new GoToLineDialog(this, ed);
        dlg.setVisible(true);
    }

    private void selectBetweenBraces() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        try {
            int caretPos = ed.getCaretPosition();
            String text = ed.getText();
            char[] braceOpen = {'(', '[', '{'};
            char[] braceClose = {')', ']', '}'};

            // Search backward for opening brace
            int openIdx = -1;
            int closeIdx = -1;
            char matchClose = ')';

            for (int i = caretPos - 1; i >= 0; i--) {
                char c = text.charAt(i);
                for (int b = 0; b < braceOpen.length; b++) {
                    if (c == braceOpen[b]) {
                        openIdx = i;
                        matchClose = braceClose[b];
                        break;
                    }
                }
                if (openIdx >= 0) break;
            }

            if (openIdx < 0) return;

            // Search forward for matching close brace
            int depth = 1;
            char matchOpen = text.charAt(openIdx);
            for (int i = openIdx + 1; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == matchOpen) depth++;
                else if (c == matchClose) {
                    depth--;
                    if (depth == 0) {
                        closeIdx = i;
                        break;
                    }
                }
            }

            if (closeIdx > openIdx) {
                ed.setSelectionStart(openIdx + 1);
                ed.setSelectionEnd(closeIdx);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---- Settings ----
    private void showPreferences() {
        JDialog dlg = new JDialog(this, "Preferences", true);
        dlg.setLayout(new BorderLayout(8, 8));
        dlg.setSize(400, 300);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Tab size
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Tab Size:"), gbc);
        JSpinner tabSizeSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 16, 1));
        gbc.gridx = 1;
        panel.add(tabSizeSpinner, gbc);

        // Font size
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Font Size:"), gbc);
        EditorTab activeTab = tabbedPane.getActiveTab();
        int currentSize = activeTab != null ? activeTab.getFontSize() : 13;
        JSpinner fontSizeSpinner = new JSpinner(new SpinnerNumberModel(currentSize, 6, 72, 1));
        gbc.gridx = 1;
        panel.add(fontSizeSpinner, gbc);

        // Timestamp format
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Timestamp Format:"), gbc);
        JTextField tsFormatField = new JTextField(TimestampManager.getTimestampFormat(), 15);
        gbc.gridx = 1;
        panel.add(tsFormatField, gbc);

        // Timestamp timezone (read-only display + change button)
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Timestamp Timezone:"), gbc);

        JPanel tzRow = new JPanel(new BorderLayout(6, 0));
        JLabel tzLabel = new JLabel(TimestampManager.getTimezone().getId()
                + "  (" + TimestampManager.ZoneEntry_offsetLabel(TimestampManager.getTimezone()) + ")");
        tzLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JButton tzBtn = new JButton("Change…");
        tzBtn.addActionListener(e2 -> {
            TimestampManager.showTimezoneDialog(dlg instanceof JDialog ? this : this);
            tzLabel.setText(TimestampManager.getTimezone().getId()
                    + "  (" + TimestampManager.ZoneEntry_offsetLabel(TimestampManager.getTimezone()) + ")");
        });
        tzRow.add(tzLabel, BorderLayout.CENTER);
        tzRow.add(tzBtn,   BorderLayout.EAST);
        gbc.gridx = 1;
        panel.add(tzRow, gbc);

        dlg.add(panel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okBtn = new JButton("OK");
        JButton cancelBtn = new JButton("Cancel");
        okBtn.addActionListener(e -> {
            int tabSize = (Integer) tabSizeSpinner.getValue();
            int fontSize = (Integer) fontSizeSpinner.getValue();
            for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                EditorTab tab = tabbedPane.getEditorTabAt(i);
                if (tab != null) {
                    tab.getEditor().setTabSize(tabSize);
                    tab.setFontSize(fontSize);
                }
            }
            String tsFormat = tsFormatField.getText().trim();
            if (!tsFormat.isEmpty()) TimestampManager.setTimestampFormat(tsFormat);
            dlg.dispose();
        });
        cancelBtn.addActionListener(e -> dlg.dispose());
        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);
        dlg.add(btnPanel, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private void showShortcutMapper() {
        JDialog dlg = new JDialog(this, "Shortcut Mapper", true);
        dlg.setLayout(new BorderLayout(8, 8));
        dlg.setSize(500, 450);
        dlg.setLocationRelativeTo(this);

        String[][] data = {
            {"New",                   "Ctrl+N"},
            {"Open",                  "Ctrl+O"},
            {"Save",                  "Ctrl+S"},
            {"Save As",               "Ctrl+Shift+S"},
            {"Close",                 "Ctrl+W"},
            {"Print",                 "Ctrl+P"},
            {"Undo",                  "Ctrl+Z"},
            {"Redo",                  "Ctrl+Y"},
            {"Cut",                   "Ctrl+X"},
            {"Copy",                  "Ctrl+C"},
            {"Paste",                 "Ctrl+V"},
            {"Select All",            "Ctrl+A"},
            {"Copy Line",             "Ctrl+Shift+C"},
            {"Delete Line",           "Ctrl+Shift+L"},
            {"Duplicate Line",        "Ctrl+D"},
            {"Move Line Up",          "Ctrl+Shift+Up"},
            {"Move Line Down",        "Ctrl+Shift+Down"},
            {"To Uppercase",          "Ctrl+Shift+U"},
            {"To Lowercase",          "Ctrl+U"},
            {"Toggle Line Comment",   "Ctrl+/"},
            {"Toggle Block Comment",  "Ctrl+Shift+/"},
            {"Insert Timestamp",      "F5"},
            {"Insert Timestamped Line", "Shift+F5"},
            {"Find",                  "Ctrl+F"},
            {"Find Next",             "F3"},
            {"Find Previous",         "Shift+F3"},
            {"Replace",               "Ctrl+H"},
            {"Find in Files",         "Ctrl+Shift+F"},
            {"Go to Line",            "Ctrl+G"},
            {"Toggle Bookmark",       "Ctrl+F2"},
            {"Next Bookmark",         "F2"},
            {"Previous Bookmark",     "Shift+F2"},
            {"Word Wrap",             "Alt+W"},
            {"Zoom In",               "Ctrl+="},
            {"Zoom Out",              "Ctrl+-"},
            {"Reset Zoom",            "Ctrl+0"},
        };

        String[] columns = {"Action", "Shortcut"};
        JTable table = new JTable(data, columns);
        table.setEnabled(false);

        dlg.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dlg.dispose());
        JPanel btnP = new JPanel();
        btnP.add(closeBtn);
        dlg.add(btnP, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ---- Tools operations ----
    private void computeHash(String algorithm) {
        EditorTab tab = tabbedPane.getActiveTab();
        if (tab == null || tab.getFile() == null) {
            JOptionPane.showMessageDialog(this, "Save the file first.",
                    algorithm, JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            byte[] bytes = java.nio.file.Files.readAllBytes(tab.getFile().toPath());
            byte[] digest = md.digest(bytes);
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format("%02x", b));

            JTextArea area = new JTextArea(hex.toString());
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    algorithm + " of " + tab.getFile().getName(), JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    algorithm + " Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showWordCount() {
        RSyntaxTextArea ed = getActiveEditor();
        if (ed == null) return;
        String text = ed.getText();
        long lines = text.isEmpty() ? 0 : text.split("\n", -1).length;
        long words = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
        long chars = text.length();
        long charsNoSpace = text.replaceAll("\\s", "").length();

        JOptionPane.showMessageDialog(this,
                String.format("Lines:              %d%nWords:              %d%nCharacters:         %d%nChars (no spaces):  %d",
                        lines, words, chars, charsNoSpace),
                "Word Count", JOptionPane.INFORMATION_MESSAGE);
    }

    // ---- About ----
    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "JavaNotepad v1.0\n\n" +
                "A feature-rich text editor inspired by Notepad++.\n" +
                "Built with Java Swing + RSyntaxTextArea.\n\n" +
                "Features:\n" +
                "  - Syntax highlighting for 50+ languages\n" +
                "  - Tabbed editing\n" +
                "  - Find/Replace with regex support\n" +
                "  - Bookmarks, code folding\n" +
                "  - Timestamp insertion (F5)\n" +
                "  - Multiple themes\n" +
                "  - Cross-platform: Windows, Linux, macOS\n\n" +
                "Powered by RSyntaxTextArea by Robert Futrell.",
                "About JavaNotepad",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ---- Window close ----
    private void onExit() {
        for (int i = tabbedPane.getTabCount() - 1; i >= 0; i--) {
            EditorTab tab = tabbedPane.getEditorTabAt(i);
            if (tab != null && tab.isModified()) {
                tabbedPane.setSelectedIndex(i);
                if (!tabbedPane.closeTab(i)) {
                    return; // User cancelled
                }
            }
        }
        dispose();
        System.exit(0);
    }
}
