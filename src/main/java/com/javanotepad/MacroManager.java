package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

import javax.swing.*;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import javax.swing.text.*;
import java.util.ArrayList;
import java.util.List;

public class MacroManager {

    private boolean recording = false;
    private final List<MacroAction> recordedActions = new ArrayList<>();
    private RSyntaxTextArea recordingTarget = null;
    private DocumentListener macroDocListener = null;

    public boolean isRecording() {
        return recording;
    }

    public void startRecording(RSyntaxTextArea editor) {
        if (recording) return;
        recording = true;
        recordedActions.clear();
        recordingTarget = editor;

        macroDocListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                try {
                    String text = e.getDocument().getText(e.getOffset(), e.getLength());
                    recordedActions.add(new InsertAction(e.getOffset(), text));
                } catch (BadLocationException ex) {
                    // ignore
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recordedActions.add(new RemoveAction(e.getOffset(), e.getLength()));
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // attribute changes, ignored
            }
        };
        editor.getDocument().addDocumentListener(macroDocListener);
        JOptionPane.showMessageDialog(null, "Macro recording started. Perform your actions, then stop recording.",
                "Recording", JOptionPane.INFORMATION_MESSAGE);
    }

    public void stopRecording() {
        if (!recording) return;
        recording = false;
        if (recordingTarget != null && macroDocListener != null) {
            recordingTarget.getDocument().removeDocumentListener(macroDocListener);
            macroDocListener = null;
        }
        JOptionPane.showMessageDialog(null,
                "Macro recording stopped. " + recordedActions.size() + " action(s) recorded.",
                "Recording Stopped", JOptionPane.INFORMATION_MESSAGE);
    }

    public void playBack(RSyntaxTextArea editor) {
        if (recording) {
            JOptionPane.showMessageDialog(null, "Stop recording before playing back.",
                    "Playback Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (recordedActions.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No macro recorded.",
                    "Playback", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Document doc = editor.getDocument();
        // We replay in a simple manner: apply each action in sequence
        // Offsets may shift, so we apply them relative to current doc state
        try {
            for (MacroAction action : recordedActions) {
                action.apply(doc);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error during macro playback: " + e.getMessage(),
                    "Playback Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Inner action types ---

    interface MacroAction {
        void apply(Document doc) throws BadLocationException;
    }

    static class InsertAction implements MacroAction {
        final int offset;
        final String text;

        InsertAction(int offset, String text) {
            this.offset = offset;
            this.text = text;
        }

        @Override
        public void apply(Document doc) throws BadLocationException {
            int safeOffset = Math.min(offset, doc.getLength());
            doc.insertString(safeOffset, text, null);
        }
    }

    static class RemoveAction implements MacroAction {
        final int offset;
        final int length;

        RemoveAction(int offset, int length) {
            this.offset = offset;
            this.length = length;
        }

        @Override
        public void apply(Document doc) throws BadLocationException {
            int safeOffset = Math.min(offset, doc.getLength());
            int safeLength = Math.min(length, doc.getLength() - safeOffset);
            if (safeLength > 0) {
                doc.remove(safeOffset, safeLength);
            }
        }
    }

}
