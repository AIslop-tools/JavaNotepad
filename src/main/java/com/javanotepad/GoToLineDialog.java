package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GoToLineDialog extends JDialog {

    private final JTextField lineNumberField;
    private final JLabel infoLabel;
    private final RSyntaxTextArea editor;

    public GoToLineDialog(Frame parent, RSyntaxTextArea editor) {
        super(parent, "Go to Line", true);
        this.editor = editor;

        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        int totalLines = editor.getLineCount();
        int currentLine;
        try {
            currentLine = editor.getLineOfOffset(editor.getCaretPosition()) + 1;
        } catch (Exception e) {
            currentLine = 1;
        }

        infoLabel = new JLabel("Line number (1 - " + totalLines + "), current: " + currentLine);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(infoLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        lineNumberField = new JTextField(String.valueOf(currentLine), 10);
        lineNumberField.selectAll();
        centerPanel.add(new JLabel("Line:"));
        centerPanel.add(lineNumberField);
        add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton goButton = new JButton("Go");
        JButton cancelButton = new JButton("Cancel");
        buttonPanel.add(goButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        goButton.addActionListener(e -> goToLine());
        cancelButton.addActionListener(e -> dispose());

        lineNumberField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) goToLine();
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) dispose();
            }
        });

        getRootPane().setDefaultButton(goButton);

        pack();
        setLocationRelativeTo(parent);
    }

    private void goToLine() {
        try {
            int lineNum = Integer.parseInt(lineNumberField.getText().trim());
            int totalLines = editor.getLineCount();
            if (lineNum < 1 || lineNum > totalLines) {
                JOptionPane.showMessageDialog(this,
                        "Line number must be between 1 and " + totalLines,
                        "Invalid Line", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int offset = editor.getLineStartOffset(lineNum - 1);
            editor.setCaretPosition(offset);
            editor.requestFocusInWindow();
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.",
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
