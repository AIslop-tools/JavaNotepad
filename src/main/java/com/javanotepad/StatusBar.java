package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Bottom status bar – VS Code / Notepad++ style.
 * Uses a subtle accent background with pill-shaped indicator labels.
 */
public class StatusBar extends JPanel {

    // ── Colours ──────────────────────────────────────────────────────────
    private static final Color BG_LIGHT  = new Color(235, 236, 240);
    private static final Color BG_DARK   = new Color(37,  37,  38);
    private static final Color SEP_LIGHT = new Color(200, 201, 206);
    private static final Color SEP_DARK  = new Color(60,  60,  62);

    // ── Widgets ───────────────────────────────────────────────────────────
    private final JLabel lineColLabel;
    private final JLabel selectionLabel;
    private final JLabel charCountLabel;
    private final JLabel encodingLabel;
    private final JLabel lineEndingLabel;
    private final JLabel insertModeLabel;

    public StatusBar() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, SEP_LIGHT));
        setPreferredSize(new Dimension(0, 26));

        lineColLabel    = pill("Ln 1, Col 1");
        selectionLabel  = pill("Sel: 0");
        charCountLabel  = pill("0 chars");
        encodingLabel   = pill("UTF-8");
        lineEndingLabel = pill("LF");
        insertModeLabel = pill("INS");

        add(Box.createHorizontalStrut(6));
        add(lineColLabel);
        add(divider());
        add(selectionLabel);
        add(divider());
        add(charCountLabel);
        add(Box.createHorizontalGlue());   // push remaining items to the right
        add(encodingLabel);
        add(divider());
        add(lineEndingLabel);
        add(divider());
        add(insertModeLabel);
        add(Box.createHorizontalStrut(8));
    }

    // ── Factory helpers ───────────────────────────────────────────────────

    private JLabel pill(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        lbl.setOpaque(false);
        return lbl;
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setMaximumSize(new Dimension(1, 16));
        sep.setPreferredSize(new Dimension(1, 16));
        return sep;
    }

    // ── Public API ────────────────────────────────────────────────────────

    public void attachToEditor(RSyntaxTextArea editor) {
        editor.addCaretListener(e -> updateFromEditor(editor));
    }

    public void updateFromEditor(RSyntaxTextArea editor) {
        if (editor == null) { reset(); return; }
        try {
            int caretPos  = editor.getCaretPosition();
            int line      = editor.getLineOfOffset(caretPos) + 1;
            int lineStart = editor.getLineStartOffset(line - 1);
            int col       = caretPos - lineStart + 1;
            lineColLabel.setText("Ln " + line + "  Col " + col);

            String sel = editor.getSelectedText();
            if (sel == null || sel.isEmpty()) {
                selectionLabel.setText("Sel: 0");
            } else {
                long lines = sel.chars().filter(c -> c == '\n').count() + 1;
                selectionLabel.setText("Sel: " + sel.length() + " (" + lines + " lines)");
            }

            int total = editor.getDocument().getLength();
            charCountLabel.setText(total + " chars");
        } catch (Exception ex) {
            // silent
        }
    }

    public void setEncoding(String enc) {
        encodingLabel.setText(enc != null ? enc : "UTF-8");
    }

    public void setLineEnding(EditorTab.LineEnding le) {
        if (le == null) { lineEndingLabel.setText("LF"); return; }
        switch (le) {
            case CRLF: lineEndingLabel.setText("CRLF"); break;
            case CR:   lineEndingLabel.setText("CR");   break;
            default:   lineEndingLabel.setText("LF");   break;
        }
    }

    public void setInsertMode(boolean insert) {
        insertModeLabel.setText(insert ? "INS" : "OVR");
        insertModeLabel.setForeground(insert ? null : new Color(200, 80, 60));
    }

    public void reset() {
        lineColLabel.setText("Ln 1  Col 1");
        selectionLabel.setText("Sel: 0");
        charCountLabel.setText("0 chars");
        encodingLabel.setText("UTF-8");
        lineEndingLabel.setText("LF");
        insertModeLabel.setText("INS");
        insertModeLabel.setForeground(null);
    }
}
