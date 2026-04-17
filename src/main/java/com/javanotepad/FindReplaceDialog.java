package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.SearchContext;
import org.fife.ui.rtextarea.SearchEngine;
import org.fife.ui.rtextarea.SearchResult;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class FindReplaceDialog extends JDialog {

    private final EditorTabbedPane tabbedPane;

    // Shared search options
    private final JTextField findField = new JTextField(25);
    private final JTextField replaceField = new JTextField(25);
    private final JCheckBox matchCaseBox = new JCheckBox("Match Case");
    private final JCheckBox wholeWordBox = new JCheckBox("Whole Word");
    private final JCheckBox regexBox = new JCheckBox("Regular Expression");
    private final JCheckBox wrapAroundBox = new JCheckBox("Wrap Around", true);
    private final JRadioButton dirForward = new JRadioButton("Forward", true);
    private final JRadioButton dirBackward = new JRadioButton("Backward");

    // Find in Files
    private final JTextField fifDirField = new JTextField(20);
    private final JTextField fifFilterField = new JTextField("*.*", 10);
    private final JTextArea fifResultsArea = new JTextArea(10, 50);

    private final JTabbedPane tabs = new JTabbedPane();

    public FindReplaceDialog(Frame parent, EditorTabbedPane tabbedPane) {
        super(parent, "Find / Replace", false);
        this.tabbedPane = tabbedPane;
        setDefaultCloseOperation(HIDE_ON_CLOSE);

        tabs.addTab("Find", buildFindPanel());
        tabs.addTab("Replace", buildReplacePanel());
        tabs.addTab("Find in Files", buildFindInFilesPanel());

        add(tabs);
        pack();
        setResizable(true);
        setLocationRelativeTo(parent);

        // Keyboard shortcut to close
        getRootPane().registerKeyboardAction(e -> setVisible(false),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JPanel buildOptionsPanel() {
        JPanel options = new JPanel(new GridLayout(0, 2, 4, 2));
        options.setBorder(new TitledBorder("Options"));
        options.add(matchCaseBox);
        options.add(wholeWordBox);
        options.add(regexBox);
        options.add(wrapAroundBox);

        ButtonGroup dirGroup = new ButtonGroup();
        dirGroup.add(dirForward);
        dirGroup.add(dirBackward);

        JPanel dirPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        dirPanel.add(new JLabel("Direction: "));
        dirPanel.add(dirForward);
        dirPanel.add(dirBackward);
        dirPanel.setBorder(new TitledBorder("Direction"));

        JPanel combined = new JPanel(new BorderLayout(4, 4));
        combined.add(options, BorderLayout.CENTER);
        combined.add(dirPanel, BorderLayout.SOUTH);
        return combined;
    }

    private JPanel buildFindPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        topPanel.add(new JLabel("Find:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        topPanel.add(findField, gbc);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(buildOptionsPanel(), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton findNextBtn = new JButton("Find Next");
        JButton findPrevBtn = new JButton("Find Previous");
        JButton countBtn = new JButton("Count");
        JButton markAllBtn = new JButton("Mark All");
        JButton closeBtn = new JButton("Close");

        findNextBtn.addActionListener(e -> findNext());
        findPrevBtn.addActionListener(e -> findPrev());
        countBtn.addActionListener(e -> countMatches());
        markAllBtn.addActionListener(e -> markAll());
        closeBtn.addActionListener(e -> setVisible(false));

        btnPanel.add(findNextBtn);
        btnPanel.add(findPrevBtn);
        btnPanel.add(countBtn);
        btnPanel.add(markAllBtn);
        btnPanel.add(closeBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        findField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) findNext();
            }
        });

        return panel;
    }

    private JPanel buildReplacePanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        topPanel.add(new JLabel("Find:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        topPanel.add(findField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        topPanel.add(new JLabel("Replace:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        topPanel.add(replaceField, gbc);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(buildOptionsPanel(), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton replaceBtn = new JButton("Replace");
        JButton replaceAllBtn = new JButton("Replace All");
        JButton findNextBtn = new JButton("Find Next");
        JButton closeBtn = new JButton("Close");

        replaceBtn.addActionListener(e -> replace());
        replaceAllBtn.addActionListener(e -> replaceAll());
        findNextBtn.addActionListener(e -> findNext());
        closeBtn.addActionListener(e -> setVisible(false));

        btnPanel.add(findNextBtn);
        btnPanel.add(replaceBtn);
        btnPanel.add(replaceAllBtn);
        btnPanel.add(closeBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildFindInFilesPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        topPanel.add(new JLabel("Search for:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField fifFindField = new JTextField(20);
        topPanel.add(fifFindField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        topPanel.add(new JLabel("Directory:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        topPanel.add(fifDirField, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        JButton browseBtn = new JButton("...");
        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(fifDirField.getText().isEmpty() ?
                    System.getProperty("user.home") : fifDirField.getText());
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                fifDirField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });
        topPanel.add(browseBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        topPanel.add(new JLabel("File filter:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        topPanel.add(fifFilterField, gbc);

        panel.add(topPanel, BorderLayout.NORTH);

        fifResultsArea.setEditable(false);
        fifResultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane resultsScroll = new JScrollPane(fifResultsArea);
        resultsScroll.setBorder(new TitledBorder("Results"));
        panel.add(resultsScroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        searchBtn.addActionListener(e -> findInFiles(fifFindField.getText()));
        clearBtn.addActionListener(e -> fifResultsArea.setText(""));
        btnPanel.add(searchBtn);
        btnPanel.add(clearBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private SearchContext buildContext(boolean forward) {
        SearchContext ctx = new SearchContext();
        ctx.setSearchFor(findField.getText());
        ctx.setMatchCase(matchCaseBox.isSelected());
        ctx.setWholeWord(wholeWordBox.isSelected());
        ctx.setRegularExpression(regexBox.isSelected());
        ctx.setSearchWrap(wrapAroundBox.isSelected());
        ctx.setSearchForward(forward ? dirForward.isSelected() : !dirForward.isSelected());
        return ctx;
    }

    public void setSearchText(String text) {
        findField.setText(text);
    }

    public void showFindTab() {
        tabs.setSelectedIndex(0);
        setVisible(true);
        findField.requestFocusInWindow();
        findField.selectAll();
    }

    public void showReplaceTab() {
        tabs.setSelectedIndex(1);
        setVisible(true);
        findField.requestFocusInWindow();
    }

    private RSyntaxTextArea getCurrentEditor() {
        EditorTab tab = tabbedPane.getActiveTab();
        return tab != null ? tab.getEditor() : null;
    }

    public void findNext() {
        RSyntaxTextArea editor = getCurrentEditor();
        if (editor == null || findField.getText().isEmpty()) return;
        SearchContext ctx = buildContext(true);
        ctx.setSearchForward(true);
        SearchResult result = SearchEngine.find(editor, ctx);
        if (!result.wasFound()) {
            JOptionPane.showMessageDialog(this, "Text not found: " + findField.getText(),
                    "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void findPrev() {
        RSyntaxTextArea editor = getCurrentEditor();
        if (editor == null || findField.getText().isEmpty()) return;
        SearchContext ctx = buildContext(false);
        ctx.setSearchForward(false);
        SearchResult result = SearchEngine.find(editor, ctx);
        if (!result.wasFound()) {
            JOptionPane.showMessageDialog(this, "Text not found: " + findField.getText(),
                    "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void countMatches() {
        RSyntaxTextArea editor = getCurrentEditor();
        if (editor == null || findField.getText().isEmpty()) return;
        SearchContext ctx = buildContext(true);
        ctx.setMarkAll(true);
        SearchResult result = SearchEngine.markAll(editor, ctx);
        JOptionPane.showMessageDialog(this,
                result.getMarkedCount() + " match(es) found.",
                "Count", JOptionPane.INFORMATION_MESSAGE);
    }

    private void markAll() {
        RSyntaxTextArea editor = getCurrentEditor();
        if (editor == null || findField.getText().isEmpty()) return;
        SearchContext ctx = buildContext(true);
        ctx.setMarkAll(true);
        SearchEngine.markAll(editor, ctx);
    }

    private void replace() {
        RSyntaxTextArea editor = getCurrentEditor();
        if (editor == null || findField.getText().isEmpty()) return;
        SearchContext ctx = buildContext(true);
        ctx.setReplaceWith(replaceField.getText());
        SearchResult result = SearchEngine.replace(editor, ctx);
        if (!result.wasFound()) {
            JOptionPane.showMessageDialog(this, "Text not found: " + findField.getText(),
                    "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void replaceAll() {
        RSyntaxTextArea editor = getCurrentEditor();
        if (editor == null || findField.getText().isEmpty()) return;
        SearchContext ctx = buildContext(true);
        ctx.setReplaceWith(replaceField.getText());
        SearchResult result = SearchEngine.replaceAll(editor, ctx);
        JOptionPane.showMessageDialog(this,
                result.getCount() + " replacement(s) made.",
                "Replace All", JOptionPane.INFORMATION_MESSAGE);
    }

    private void findInFiles(String searchTerm) {
        if (searchTerm == null || searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search term.",
                    "Find in Files", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String dirPath = fifDirField.getText().trim();
        if (dirPath.isEmpty()) {
            dirPath = System.getProperty("user.home");
        }
        File dir = new File(dirPath);
        if (!dir.isDirectory()) {
            JOptionPane.showMessageDialog(this, "Not a valid directory: " + dirPath,
                    "Find in Files", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String filter = fifFilterField.getText().trim();
        if (filter.isEmpty()) filter = "*.*";

        fifResultsArea.setText("Searching...\n");

        final String finalDir = dirPath;
        final String finalFilter = filter;
        final String finalTerm = searchTerm;

        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            try {
                searchInDirectory(new File(finalDir), finalTerm, finalFilter, sb);
            } catch (Exception e) {
                sb.append("Error: ").append(e.getMessage()).append("\n");
            }
            String result = sb.length() == 0 ? "No matches found.\n" : sb.toString();
            SwingUtilities.invokeLater(() -> fifResultsArea.setText(result));
        }).start();
    }

    private void searchInDirectory(File dir, String term, String filter, StringBuilder sb) {
        File[] files = dir.listFiles();
        if (files == null) return;
        String regexFilter = filter.replace(".", "\\.").replace("*", ".*").replace("?", ".");
        Pattern filterPattern = Pattern.compile(regexFilter, Pattern.CASE_INSENSITIVE);

        for (File f : files) {
            if (f.isDirectory()) {
                searchInDirectory(f, term, filter, sb);
            } else if (filterPattern.matcher(f.getName()).matches()) {
                try {
                    List<String> lines = Files.readAllLines(f.toPath());
                    for (int i = 0; i < lines.size(); i++) {
                        if (lines.get(i).contains(term)) {
                            sb.append(f.getAbsolutePath())
                              .append(":").append(i + 1)
                              .append(": ").append(lines.get(i).trim())
                              .append("\n");
                        }
                    }
                } catch (Exception e) {
                    // Skip unreadable files
                }
            }
        }
    }
}
