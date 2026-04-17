package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.Theme;

import java.io.IOException;
import java.io.InputStream;

public class ThemeManager {

    public enum EditorTheme {
        DEFAULT_LIGHT("Default Light", "/org/fife/ui/rsyntaxtextarea/themes/default.xml"),
        MONOKAI_DARK("Monokai Dark", "/org/fife/ui/rsyntaxtextarea/themes/monokai.xml"),
        ECLIPSE("Eclipse", "/org/fife/ui/rsyntaxtextarea/themes/eclipse.xml"),
        INTELLIJ_IDEA("IntelliJ IDEA", "/org/fife/ui/rsyntaxtextarea/themes/idea.xml"),
        VISUAL_STUDIO("Visual Studio", "/org/fife/ui/rsyntaxtextarea/themes/vs.xml"),
        DRACULA("Dracula", "/org/fife/ui/rsyntaxtextarea/themes/dark.xml");

        private final String displayName;
        private final String resourcePath;

        EditorTheme(String displayName, String resourcePath) {
            this.displayName = displayName;
            this.resourcePath = resourcePath;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getResourcePath() {
            return resourcePath;
        }
    }

    private EditorTheme currentTheme = EditorTheme.DEFAULT_LIGHT;

    public EditorTheme getCurrentTheme() {
        return currentTheme;
    }

    public void applyTheme(RSyntaxTextArea textArea, EditorTheme theme) {
        try {
            InputStream in = ThemeManager.class.getResourceAsStream(theme.getResourcePath());
            if (in != null) {
                Theme t = Theme.load(in);
                t.apply(textArea);
                currentTheme = theme;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void applyCurrentTheme(RSyntaxTextArea textArea) {
        applyTheme(textArea, currentTheme);
    }

    public void setCurrentTheme(EditorTheme theme) {
        this.currentTheme = theme;
    }
}
