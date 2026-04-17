package com.javanotepad;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // macOS-specific (must be set before AWT/Swing loads)
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "JavaNotepad");
        System.setProperty("com.apple.mrj.application.apple.menu.about.name", "JavaNotepad");

        // ── FlatLaf – modern flat look & feel ──────────────────────────────
        FlatLightLaf.setup();

        // Global UI tweaks
        UIManager.put("TabbedPane.tabHeight",            34);
        UIManager.put("TabbedPane.showTabSeparators",    true);
        UIManager.put("TabbedPane.selectedBackground",   UIManager.getColor("Panel.background"));
        UIManager.put("Button.arc",                      6);
        UIManager.put("Component.arc",                   6);
        UIManager.put("TextComponent.arc",               0);
        UIManager.put("ScrollBar.width",                 10);
        UIManager.put("ScrollBar.thumbArc",              999);
        UIManager.put("ScrollBar.trackArc",              999);
        UIManager.put("ToolBar.separator.width",         12);
        UIManager.put("ToolTip.border",                  BorderFactory.createEmptyBorder(4, 8, 4, 8));
        UIManager.put("Table.showHorizontalLines",       true);
        UIManager.put("Table.showVerticalLines",         false);
        UIManager.put("MenuItem.selectionType",          "underline");
        UIManager.put("RootPane.activeBorderColor",      UIManager.getColor("Component.focusColor"));

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
