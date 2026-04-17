package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.*;
import org.fife.ui.rtextarea.*;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.*;
import java.util.HashMap;
import java.util.Map;

public class EditorTab extends JPanel {

    public enum LineEnding {
        LF("\n"),
        CRLF("\r\n"),
        CR("\r");

        private final String sequence;
        LineEnding(String s) { this.sequence = s; }
        public String getSequence() { return sequence; }
    }

    private final RSyntaxTextArea editor;
    private final RTextScrollPane scrollPane;
    private File file;
    private Charset charset = StandardCharsets.UTF_8;
    private boolean hasBOM = false;
    private LineEnding lineEnding = LineEnding.LF;
    private boolean modified = false;
    private boolean readOnly = false;
    private int fontSize = 13;

    // Language detection map: extension -> SyntaxConstants
    private static final Map<String, String> EXT_TO_SYNTAX = new HashMap<>();

    static {
        EXT_TO_SYNTAX.put("java",    SyntaxConstants.SYNTAX_STYLE_JAVA);
        EXT_TO_SYNTAX.put("js",      SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
        EXT_TO_SYNTAX.put("ts",      SyntaxConstants.SYNTAX_STYLE_TYPESCRIPT);
        EXT_TO_SYNTAX.put("py",      SyntaxConstants.SYNTAX_STYLE_PYTHON);
        EXT_TO_SYNTAX.put("rb",      SyntaxConstants.SYNTAX_STYLE_RUBY);
        EXT_TO_SYNTAX.put("c",       SyntaxConstants.SYNTAX_STYLE_C);
        EXT_TO_SYNTAX.put("h",       SyntaxConstants.SYNTAX_STYLE_C);
        EXT_TO_SYNTAX.put("cpp",     SyntaxConstants.SYNTAX_STYLE_CPLUSPLUS);
        EXT_TO_SYNTAX.put("cxx",     SyntaxConstants.SYNTAX_STYLE_CPLUSPLUS);
        EXT_TO_SYNTAX.put("cc",      SyntaxConstants.SYNTAX_STYLE_CPLUSPLUS);
        EXT_TO_SYNTAX.put("hpp",     SyntaxConstants.SYNTAX_STYLE_CPLUSPLUS);
        EXT_TO_SYNTAX.put("cs",      SyntaxConstants.SYNTAX_STYLE_CSHARP);
        EXT_TO_SYNTAX.put("css",     SyntaxConstants.SYNTAX_STYLE_CSS);
        EXT_TO_SYNTAX.put("html",    SyntaxConstants.SYNTAX_STYLE_HTML);
        EXT_TO_SYNTAX.put("htm",     SyntaxConstants.SYNTAX_STYLE_HTML);
        EXT_TO_SYNTAX.put("xml",     SyntaxConstants.SYNTAX_STYLE_XML);
        EXT_TO_SYNTAX.put("xsd",     SyntaxConstants.SYNTAX_STYLE_XML);
        EXT_TO_SYNTAX.put("xsl",     SyntaxConstants.SYNTAX_STYLE_XML);
        EXT_TO_SYNTAX.put("xslt",    SyntaxConstants.SYNTAX_STYLE_XML);
        EXT_TO_SYNTAX.put("svg",     SyntaxConstants.SYNTAX_STYLE_XML);
        EXT_TO_SYNTAX.put("json",    SyntaxConstants.SYNTAX_STYLE_JSON);
        EXT_TO_SYNTAX.put("sh",      SyntaxConstants.SYNTAX_STYLE_UNIX_SHELL);
        EXT_TO_SYNTAX.put("bash",    SyntaxConstants.SYNTAX_STYLE_UNIX_SHELL);
        EXT_TO_SYNTAX.put("zsh",     SyntaxConstants.SYNTAX_STYLE_UNIX_SHELL);
        EXT_TO_SYNTAX.put("bat",     SyntaxConstants.SYNTAX_STYLE_WINDOWS_BATCH);
        EXT_TO_SYNTAX.put("cmd",     SyntaxConstants.SYNTAX_STYLE_WINDOWS_BATCH);
        EXT_TO_SYNTAX.put("php",     SyntaxConstants.SYNTAX_STYLE_PHP);
        EXT_TO_SYNTAX.put("sql",     SyntaxConstants.SYNTAX_STYLE_SQL);
        EXT_TO_SYNTAX.put("groovy",  SyntaxConstants.SYNTAX_STYLE_GROOVY);
        EXT_TO_SYNTAX.put("gradle",  SyntaxConstants.SYNTAX_STYLE_GROOVY);
        EXT_TO_SYNTAX.put("scala",   SyntaxConstants.SYNTAX_STYLE_SCALA);
        EXT_TO_SYNTAX.put("kt",      SyntaxConstants.SYNTAX_STYLE_KOTLIN);
        EXT_TO_SYNTAX.put("kts",     SyntaxConstants.SYNTAX_STYLE_KOTLIN);
        EXT_TO_SYNTAX.put("lua",     SyntaxConstants.SYNTAX_STYLE_LUA);
        EXT_TO_SYNTAX.put("perl",    SyntaxConstants.SYNTAX_STYLE_PERL);
        EXT_TO_SYNTAX.put("pl",      SyntaxConstants.SYNTAX_STYLE_PERL);
        EXT_TO_SYNTAX.put("pm",      SyntaxConstants.SYNTAX_STYLE_PERL);
        EXT_TO_SYNTAX.put("r",       SyntaxConstants.SYNTAX_STYLE_NONE);
        EXT_TO_SYNTAX.put("tcl",     SyntaxConstants.SYNTAX_STYLE_TCL);
        EXT_TO_SYNTAX.put("vb",      SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC);
        EXT_TO_SYNTAX.put("vbs",     SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC);
        EXT_TO_SYNTAX.put("properties", SyntaxConstants.SYNTAX_STYLE_PROPERTIES_FILE);
        EXT_TO_SYNTAX.put("ini",     SyntaxConstants.SYNTAX_STYLE_INI);
        EXT_TO_SYNTAX.put("yaml",    SyntaxConstants.SYNTAX_STYLE_YAML);
        EXT_TO_SYNTAX.put("yml",     SyntaxConstants.SYNTAX_STYLE_YAML);
        EXT_TO_SYNTAX.put("makefile",SyntaxConstants.SYNTAX_STYLE_MAKEFILE);
        EXT_TO_SYNTAX.put("mk",      SyntaxConstants.SYNTAX_STYLE_MAKEFILE);
        EXT_TO_SYNTAX.put("tex",     SyntaxConstants.SYNTAX_STYLE_LATEX);
        EXT_TO_SYNTAX.put("as",      SyntaxConstants.SYNTAX_STYLE_ACTIONSCRIPT);
        EXT_TO_SYNTAX.put("asm",     SyntaxConstants.SYNTAX_STYLE_ASSEMBLER_X86);
        EXT_TO_SYNTAX.put("s",       SyntaxConstants.SYNTAX_STYLE_ASSEMBLER_X86);
        EXT_TO_SYNTAX.put("d",       SyntaxConstants.SYNTAX_STYLE_D);
        EXT_TO_SYNTAX.put("erl",     SyntaxConstants.SYNTAX_STYLE_NONE);
        EXT_TO_SYNTAX.put("hrl",     SyntaxConstants.SYNTAX_STYLE_NONE);
        EXT_TO_SYNTAX.put("go",      SyntaxConstants.SYNTAX_STYLE_GO);
        EXT_TO_SYNTAX.put("lisp",    SyntaxConstants.SYNTAX_STYLE_LISP);
        EXT_TO_SYNTAX.put("lsp",     SyntaxConstants.SYNTAX_STYLE_LISP);
        EXT_TO_SYNTAX.put("clj",     SyntaxConstants.SYNTAX_STYLE_CLOJURE);
        EXT_TO_SYNTAX.put("cljs",    SyntaxConstants.SYNTAX_STYLE_CLOJURE);
        EXT_TO_SYNTAX.put("mxml",    SyntaxConstants.SYNTAX_STYLE_MXML);
        EXT_TO_SYNTAX.put("nsi",     SyntaxConstants.SYNTAX_STYLE_NSIS);
        EXT_TO_SYNTAX.put("nsh",     SyntaxConstants.SYNTAX_STYLE_NSIS);
        EXT_TO_SYNTAX.put("m",       SyntaxConstants.SYNTAX_STYLE_JAVA); // Obj-C fallback
        EXT_TO_SYNTAX.put("pas",     SyntaxConstants.SYNTAX_STYLE_DELPHI);
        EXT_TO_SYNTAX.put("pp",      SyntaxConstants.SYNTAX_STYLE_DELPHI);
        EXT_TO_SYNTAX.put("jsp",     SyntaxConstants.SYNTAX_STYLE_JSP);
        EXT_TO_SYNTAX.put("rs",      SyntaxConstants.SYNTAX_STYLE_NONE);
        EXT_TO_SYNTAX.put("swift",   SyntaxConstants.SYNTAX_STYLE_JAVA); // Swift fallback
        EXT_TO_SYNTAX.put("f",       SyntaxConstants.SYNTAX_STYLE_FORTRAN);
        EXT_TO_SYNTAX.put("f90",     SyntaxConstants.SYNTAX_STYLE_FORTRAN);
        EXT_TO_SYNTAX.put("for",     SyntaxConstants.SYNTAX_STYLE_FORTRAN);
        EXT_TO_SYNTAX.put("dockerfile", SyntaxConstants.SYNTAX_STYLE_DOCKERFILE);
        EXT_TO_SYNTAX.put("reg",     SyntaxConstants.SYNTAX_STYLE_NONE);
        EXT_TO_SYNTAX.put("hosts",   SyntaxConstants.SYNTAX_STYLE_HOSTS);
        EXT_TO_SYNTAX.put("md",      SyntaxConstants.SYNTAX_STYLE_MARKDOWN);
        EXT_TO_SYNTAX.put("markdown",SyntaxConstants.SYNTAX_STYLE_MARKDOWN);
        EXT_TO_SYNTAX.put("ps1",     SyntaxConstants.SYNTAX_STYLE_UNIX_SHELL);
        EXT_TO_SYNTAX.put("au3",     SyntaxConstants.SYNTAX_STYLE_VISUAL_BASIC);
    }

    public EditorTab() {
        setLayout(new BorderLayout());
        editor = new RSyntaxTextArea();
        configureEditor();
        scrollPane = new RTextScrollPane(editor, true);
        scrollPane.setLineNumbersEnabled(true);
        add(scrollPane, BorderLayout.CENTER);
        attachDocumentListener();
    }

    private void configureEditor() {
        editor.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontSize));
        editor.setBracketMatchingEnabled(true);
        editor.setAutoIndentEnabled(true);
        editor.setTabSize(4);
        editor.setTabsEmulated(false);
        editor.setCodeFoldingEnabled(true);
        editor.setAntiAliasingEnabled(true);
        editor.setHighlightCurrentLine(true);
        editor.setPaintMatchedBracketPair(true);
        editor.setShowMatchedBracketPopup(true);
        editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
        editor.setLineWrap(false);
        editor.setWrapStyleWord(true);
        editor.setWhitespaceVisible(false);
        editor.setPaintTabLines(false);
    }

    private void attachDocumentListener() {
        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { setModified(true); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { setModified(true); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
    }

    public void loadFromFile(File f, Charset cs) throws IOException {
        this.file = f;
        this.charset = cs;
        byte[] rawBytes = java.nio.file.Files.readAllBytes(f.toPath());

        // BOM detection
        hasBOM = false;
        byte[] content = rawBytes;
        if (rawBytes.length >= 3 && rawBytes[0] == (byte) 0xEF && rawBytes[1] == (byte) 0xBB && rawBytes[2] == (byte) 0xBF) {
            hasBOM = true;
            content = new byte[rawBytes.length - 3];
            System.arraycopy(rawBytes, 3, content, 0, content.length);
            this.charset = StandardCharsets.UTF_8;
        } else if (rawBytes.length >= 2 && rawBytes[0] == (byte) 0xFF && rawBytes[1] == (byte) 0xFE) {
            hasBOM = true;
            content = new byte[rawBytes.length - 2];
            System.arraycopy(rawBytes, 2, content, 0, content.length);
            this.charset = StandardCharsets.UTF_16LE;
        } else if (rawBytes.length >= 2 && rawBytes[0] == (byte) 0xFE && rawBytes[1] == (byte) 0xFF) {
            hasBOM = true;
            content = new byte[rawBytes.length - 2];
            System.arraycopy(rawBytes, 2, content, 0, content.length);
            this.charset = StandardCharsets.UTF_16BE;
        }

        String text = new String(content, this.charset);

        // Detect line endings
        if (text.contains("\r\n")) {
            lineEnding = LineEnding.CRLF;
        } else if (text.contains("\r")) {
            lineEnding = LineEnding.CR;
        } else {
            lineEnding = LineEnding.LF;
        }

        // Normalize to LF for editing
        text = text.replace("\r\n", "\n").replace("\r", "\n");

        // Temporarily suppress modification tracking while loading
        editor.setText(text);
        editor.setCaretPosition(0);
        modified = false;

        detectAndSetLanguage(f.getName());
    }

    public void saveToFile(File f, Charset cs, boolean withBOM) throws IOException {
        this.file = f;
        this.charset = cs;
        this.hasBOM = withBOM;

        String text = editor.getText();

        // Convert line endings
        text = text.replace("\r\n", "\n").replace("\r", "\n");
        if (lineEnding == LineEnding.CRLF) {
            text = text.replace("\n", "\r\n");
        } else if (lineEnding == LineEnding.CR) {
            text = text.replace("\n", "\r");
        }

        byte[] bytes = text.getBytes(cs);

        try (FileOutputStream fos = new FileOutputStream(f)) {
            if (withBOM) {
                if (cs.equals(StandardCharsets.UTF_8)) {
                    fos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
                } else if (cs.equals(StandardCharsets.UTF_16LE)) {
                    fos.write(new byte[]{(byte) 0xFF, (byte) 0xFE});
                } else if (cs.equals(StandardCharsets.UTF_16BE)) {
                    fos.write(new byte[]{(byte) 0xFE, (byte) 0xFF});
                }
            }
            fos.write(bytes);
        }

        modified = false;
    }

    public void detectAndSetLanguage(String filename) {
        if (filename == null) return;
        int dot = filename.lastIndexOf('.');
        if (dot >= 0) {
            String ext = filename.substring(dot + 1).toLowerCase();
            String syntax = EXT_TO_SYNTAX.get(ext);
            if (syntax != null) {
                editor.setSyntaxEditingStyle(syntax);
                return;
            }
        }
        // Check for special filenames without extensions
        String lower = filename.toLowerCase();
        if (lower.equals("makefile") || lower.equals("gnumakefile")) {
            editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_MAKEFILE);
        } else if (lower.equals("dockerfile")) {
            editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_DOCKERFILE);
        } else if (lower.equals("hosts")) {
            editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_HOSTS);
        } else {
            editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
        }
    }

    public void setSyntaxStyle(String style) {
        editor.setSyntaxEditingStyle(style);
    }

    public void zoomIn() {
        fontSize = Math.min(fontSize + 2, 72);
        editor.setFont(editor.getFont().deriveFont((float) fontSize));
    }

    public void zoomOut() {
        fontSize = Math.max(fontSize - 2, 6);
        editor.setFont(editor.getFont().deriveFont((float) fontSize));
    }

    public void resetZoom() {
        fontSize = 13;
        editor.setFont(new Font(Font.MONOSPACED, Font.PLAIN, fontSize));
    }

    public void setFontSize(int size) {
        fontSize = size;
        editor.setFont(editor.getFont().deriveFont((float) fontSize));
    }

    public RSyntaxTextArea getEditor() { return editor; }
    public RTextScrollPane getScrollPane() { return scrollPane; }
    public File getFile() { return file; }
    public void setFile(File f) { this.file = f; }
    public Charset getCharset() { return charset; }
    public void setCharset(Charset c) { this.charset = c; }
    public boolean hasBOM() { return hasBOM; }
    public void setHasBOM(boolean b) { this.hasBOM = b; }
    public LineEnding getLineEnding() { return lineEnding; }
    public void setLineEnding(LineEnding le) { this.lineEnding = le; }
    public boolean isModified() { return modified; }

    public void setModified(boolean m) {
        this.modified = m;
        // Fire property change so tabbedpane can update tab title
        firePropertyChange("modified", !m, m);
    }

    public boolean isReadOnly() { return readOnly; }
    public void setReadOnly(boolean ro) {
        this.readOnly = ro;
        editor.setEditable(!ro);
    }

    public String getDisplayName() {
        if (file != null) return file.getName();
        return "Untitled";
    }

    public void setWordWrap(boolean wrap) {
        editor.setLineWrap(wrap);
        editor.setWrapStyleWord(wrap);
    }

    public void setShowWhitespace(boolean show) {
        editor.setWhitespaceVisible(show);
    }

    public void setShowIndentGuides(boolean show) {
        editor.setPaintTabLines(show);
    }

    public String getTextForSearch() {
        return editor.getText();
    }

    public int getFontSize() { return fontSize; }
}
