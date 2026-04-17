package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.awt.event.*;
import java.io.File;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class EditorTabbedPane extends JTabbedPane {

    private final MainFrame mainFrame;
    private int tabCounter = 1;

    public EditorTabbedPane(MainFrame mainFrame) {
        super(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        this.mainFrame = mainFrame;
        setupDragAndDrop();
        setupMouseListeners();
    }

    private void setupMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int tabIndex = indexAtLocation(e.getX(), e.getY());
                if (tabIndex < 0) return;

                if (SwingUtilities.isMiddleMouseButton(e)) {
                    closeTab(tabIndex);
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    showTabContextMenu(e, tabIndex);
                }
            }
        });
    }

    private void showTabContextMenu(MouseEvent e, int tabIndex) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem closeItem = new JMenuItem("Close");
        closeItem.addActionListener(ae -> closeTab(tabIndex));

        JMenuItem closeAllItem = new JMenuItem("Close All");
        closeAllItem.addActionListener(ae -> closeAllTabs());

        JMenuItem closeOthersItem = new JMenuItem("Close Others");
        closeOthersItem.addActionListener(ae -> closeAllButTab(tabIndex));

        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.addActionListener(ae -> saveTab(tabIndex));

        JMenuItem renameItem = new JMenuItem("Rename");
        renameItem.addActionListener(ae -> renameTab(tabIndex));

        menu.add(closeItem);
        menu.add(closeAllItem);
        menu.add(closeOthersItem);
        menu.addSeparator();
        menu.add(saveItem);
        menu.add(renameItem);

        menu.show(this, e.getX(), e.getY());
    }

    private void setupDragAndDrop() {
        new DropTarget(this, new DropTargetAdapter() {
            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    List<File> files = (List<File>) dtde.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    for (File f : files) {
                        if (f.isFile()) {
                            openFile(f);
                        }
                    }
                    dtde.dropComplete(true);
                } catch (Exception ex) {
                    dtde.dropComplete(false);
                }
            }
        });
    }

    public EditorTab newTab() {
        EditorTab tab = new EditorTab();
        String title = "Untitled " + tabCounter++;
        addTabWithComponent(title, tab);
        setSelectedIndex(getTabCount() - 1);
        tab.addPropertyChangeListener("modified", evt -> {
            int idx = indexOfComponent(tab);
            if (idx >= 0) {
                updateTabTitle(idx);
                mainFrame.updateTitle();
            }
        });
        tab.getEditor().requestFocusInWindow();
        return tab;
    }

    private void addTabWithComponent(String title, EditorTab tab) {
        add(title, tab);
        int idx = getTabCount() - 1;
        setTabComponentAt(idx, new TabComponent(this, title, tab));
    }

    public EditorTab openFile(File file) {
        return openFile(file, StandardCharsets.UTF_8);
    }

    public EditorTab openFile(File file, Charset charset) {
        if (file == null || !file.exists()) return null;

        // Check if already open
        for (int i = 0; i < getTabCount(); i++) {
            EditorTab t = getEditorTabAt(i);
            if (t != null && file.equals(t.getFile())) {
                setSelectedIndex(i);
                return t;
            }
        }

        EditorTab tab = new EditorTab();
        try {
            tab.loadFromFile(file, charset);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + e.getMessage(),
                    "Open Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        addTabWithComponent(file.getName(), tab);
        int idx = getTabCount() - 1;
        setSelectedIndex(idx);

        tab.addPropertyChangeListener("modified", evt -> {
            int i = indexOfComponent(tab);
            if (i >= 0) {
                updateTabTitle(i);
                mainFrame.updateTitle();
            }
        });
        tab.getEditor().requestFocusInWindow();
        mainFrame.updateTitle();
        return tab;
    }

    public boolean saveTab(int index) {
        EditorTab tab = getEditorTabAt(index);
        if (tab == null) return false;
        if (tab.getFile() == null) {
            return saveTabAs(index);
        }
        try {
            tab.saveToFile(tab.getFile(), tab.getCharset(), tab.hasBOM());
            updateTabTitle(index);
            mainFrame.updateTitle();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean saveTabAs(int index) {
        EditorTab tab = getEditorTabAt(index);
        if (tab == null) return false;

        JFileChooser fc = new JFileChooser();
        if (tab.getFile() != null) {
            fc.setSelectedFile(tab.getFile());
        }
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;

        File selectedFile = fc.getSelectedFile();
        try {
            tab.saveToFile(selectedFile, tab.getCharset(), tab.hasBOM());
            tab.detectAndSetLanguage(selectedFile.getName());
            updateTabTitle(index);
            mainFrame.updateTitle();
            mainFrame.getRecentFilesManager().addFile(selectedFile);
            mainFrame.rebuildRecentMenu();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void saveAll() {
        for (int i = 0; i < getTabCount(); i++) {
            saveTab(i);
        }
    }

    public boolean closeTab(int index) {
        EditorTab tab = getEditorTabAt(index);
        if (tab == null) return false;

        if (tab.isModified()) {
            String name = tab.getDisplayName();
            int choice = JOptionPane.showConfirmDialog(this,
                    "Save changes to \"" + name + "\"?",
                    "Unsaved Changes",
                    JOptionPane.YES_NO_CANCEL_OPTION);
            if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
                return false;
            }
            if (choice == JOptionPane.YES_OPTION) {
                if (!saveTab(index)) return false;
            }
        }

        remove(index);
        if (getTabCount() == 0) {
            newTab();
        }
        mainFrame.updateTitle();
        return true;
    }

    public void closeAllTabs() {
        for (int i = getTabCount() - 1; i >= 0; i--) {
            if (!closeTab(i)) break;
        }
    }

    public void closeAllButActive() {
        int active = getSelectedIndex();
        for (int i = getTabCount() - 1; i >= 0; i--) {
            if (i != active) {
                if (!closeTab(i)) break;
                if (i < active) active--;
            }
        }
    }

    private void closeAllButTab(int keepIndex) {
        int active = keepIndex;
        for (int i = getTabCount() - 1; i >= 0; i--) {
            if (i != active) {
                if (!closeTab(i)) break;
                if (i < active) active--;
            }
        }
    }

    public void reloadFromDisk(int index) {
        EditorTab tab = getEditorTabAt(index);
        if (tab == null || tab.getFile() == null) return;

        if (tab.isModified()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Discard unsaved changes and reload from disk?",
                    "Reload", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }

        try {
            tab.loadFromFile(tab.getFile(), tab.getCharset());
            tab.setModified(false);
            updateTabTitle(index);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error reloading file: " + e.getMessage(),
                    "Reload Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void renameTab(int index) {
        EditorTab tab = getEditorTabAt(index);
        if (tab == null || tab.getFile() == null) {
            JOptionPane.showMessageDialog(this, "Save the file first before renaming.",
                    "Rename", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String newName = JOptionPane.showInputDialog(this, "New filename:", tab.getFile().getName());
        if (newName == null || newName.trim().isEmpty()) return;

        File oldFile = tab.getFile();
        File newFile = new File(oldFile.getParent(), newName.trim());
        if (oldFile.renameTo(newFile)) {
            tab.setFile(newFile);
            tab.detectAndSetLanguage(newFile.getName());
            updateTabTitle(index);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to rename file.",
                    "Rename Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void updateTabTitle(int index) {
        EditorTab tab = getEditorTabAt(index);
        if (tab == null) return;
        String title = tab.getDisplayName();
        if (tab.isModified()) title = "* " + title;
        Component tabComp = getTabComponentAt(index);
        if (tabComp instanceof TabComponent) {
            ((TabComponent) tabComp).setTitle(title);
        } else {
            setTitleAt(index, title);
        }
    }

    public EditorTab getActiveTab() {
        int idx = getSelectedIndex();
        if (idx < 0) return null;
        return getEditorTabAt(idx);
    }

    public EditorTab getEditorTabAt(int index) {
        Component c = getComponentAt(index);
        if (c instanceof EditorTab) return (EditorTab) c;
        return null;
    }

    public int getTabCount() {
        return super.getTabCount();
    }

    // ── Custom Tab Component ──────────────────────────────────────────────
    static class TabComponent extends JPanel {
        private final JLabel      titleLabel;
        private final JLabel      closeLabel;
        private final EditorTabbedPane tabbedPane;

        TabComponent(EditorTabbedPane tabbedPane, String title, EditorTab tab) {
            super(new FlowLayout(FlowLayout.LEFT, 0, 0));
            this.tabbedPane = tabbedPane;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(1, 2, 1, 0));

            titleLabel = new JLabel(title);
            titleLabel.setFont(titleLabel.getFont().deriveFont(12f));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 6));

            // Close button as a label with icon swap on hover
            closeLabel = new JLabel(Icons.tabClose());
            closeLabel.setToolTipText("Close");
            closeLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            closeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 2));
            closeLabel.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    closeLabel.setIcon(Icons.tabCloseHover());
                }
                @Override public void mouseExited(MouseEvent e) {
                    closeLabel.setIcon(Icons.tabClose());
                }
                @Override public void mouseClicked(MouseEvent e) {
                    int idx = tabbedPane.indexOfTabComponent(TabComponent.this);
                    if (idx >= 0) tabbedPane.closeTab(idx);
                }
            });

            add(titleLabel);
            add(closeLabel);
        }

        public void setTitle(String title) {
            titleLabel.setText(title);
        }
    }
}
