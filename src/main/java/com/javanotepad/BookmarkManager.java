package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.Gutter;
import org.fife.ui.rtextarea.RTextScrollPane;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class BookmarkManager {

    // Map from EditorTab identity to set of bookmarked line numbers (0-based)
    private final Map<EditorTab, Set<Integer>> bookmarks = new HashMap<>();

    public void toggleBookmark(EditorTab tab) {
        if (tab == null) return;
        RSyntaxTextArea editor = tab.getEditor();
        try {
            int caretPos = editor.getCaretPosition();
            int line = editor.getLineOfOffset(caretPos); // 0-based
            Set<Integer> lines = bookmarks.computeIfAbsent(tab, k -> new HashSet<>());
            if (lines.contains(line)) {
                lines.remove(line);
            } else {
                lines.add(line);
            }
            refreshGutter(tab);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void goToNextBookmark(EditorTab tab) {
        if (tab == null) return;
        Set<Integer> lines = bookmarks.get(tab);
        if (lines == null || lines.isEmpty()) return;
        RSyntaxTextArea editor = tab.getEditor();
        try {
            int currentLine = editor.getLineOfOffset(editor.getCaretPosition());
            List<Integer> sorted = new ArrayList<>(lines);
            Collections.sort(sorted);
            for (int line : sorted) {
                if (line > currentLine) {
                    goToLine(editor, line);
                    return;
                }
            }
            // Wrap around
            goToLine(editor, sorted.get(0));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void goToPreviousBookmark(EditorTab tab) {
        if (tab == null) return;
        Set<Integer> lines = bookmarks.get(tab);
        if (lines == null || lines.isEmpty()) return;
        RSyntaxTextArea editor = tab.getEditor();
        try {
            int currentLine = editor.getLineOfOffset(editor.getCaretPosition());
            List<Integer> sorted = new ArrayList<>(lines);
            Collections.sort(sorted);
            Collections.reverse(sorted);
            for (int line : sorted) {
                if (line < currentLine) {
                    goToLine(editor, line);
                    return;
                }
            }
            // Wrap around
            goToLine(editor, sorted.get(0));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void clearAllBookmarks(EditorTab tab) {
        if (tab == null) return;
        bookmarks.remove(tab);
        refreshGutter(tab);
    }

    public boolean hasBookmark(EditorTab tab, int line) {
        Set<Integer> lines = bookmarks.get(tab);
        return lines != null && lines.contains(line);
    }

    public Set<Integer> getBookmarks(EditorTab tab) {
        Set<Integer> lines = bookmarks.get(tab);
        return lines != null ? Collections.unmodifiableSet(lines) : Collections.emptySet();
    }

    private void goToLine(RSyntaxTextArea editor, int line) {
        try {
            int offset = editor.getLineStartOffset(line);
            editor.setCaretPosition(offset);
            editor.requestFocusInWindow();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshGutter(EditorTab tab) {
        RTextScrollPane scrollPane = tab.getScrollPane();
        Gutter gutter = scrollPane.getGutter();

        // Remove all existing bookmark icons
        gutter.removeAllTrackingIcons();

        // Re-add current bookmarks
        Set<Integer> lines = bookmarks.getOrDefault(tab, Collections.emptySet());
        Icon bookmarkIcon = createBookmarkIcon();
        for (int line : lines) {
            try {
                gutter.addLineTrackingIcon(line, bookmarkIcon, "Bookmark");
            } catch (Exception e) {
                // Line may be out of range
            }
        }
    }

    private Icon createBookmarkIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 120, 215));
                int[] xPoints = {x, x + 12, x + 12, x + 6, x};
                int[] yPoints = {y, y, y + 10, y + 14, y + 10};
                g2.fillPolygon(xPoints, yPoints, 5);
                g2.setColor(new Color(0, 80, 160));
                g2.drawPolygon(xPoints, yPoints, 5);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 12; }

            @Override
            public int getIconHeight() { return 14; }
        };
    }
}
