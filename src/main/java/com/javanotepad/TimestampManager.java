package com.javanotepad;

import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class TimestampManager {

    private static String timestampFormat = "[yyyy-MM-dd HH:mm:ss]";
    private static ZoneId  timezone       = ZoneId.systemDefault();

    // ── Getters / Setters ─────────────────────────────────────────────────

    public static String getTimestampFormat()          { return timestampFormat; }
    public static void   setTimestampFormat(String f)  { timestampFormat = f; }
    public static ZoneId getTimezone()                 { return timezone; }
    public static void   setTimezone(ZoneId tz)        { timezone = tz; }

    // ── Core stamp logic ──────────────────────────────────────────────────

    public static String getCurrentTimestamp() {
        return ZonedDateTime.now(timezone)
                .format(DateTimeFormatter.ofPattern(timestampFormat));
    }

    public static void insertTimestamp(RSyntaxTextArea editor) {
        if (editor == null) return;
        editor.insert(getCurrentTimestamp(), editor.getCaretPosition());
    }

    public static void insertTimestampedLine(RSyntaxTextArea editor) {
        if (editor == null) return;
        try {
            int caretPos = editor.getCaretPosition();
            int lineNum  = editor.getLineOfOffset(caretPos);
            int lineEnd  = editor.getLineEndOffset(lineNum);
            String newLine = "\n" + getCurrentTimestamp() + " ";
            editor.insert(newLine, lineEnd);
            editor.setCaretPosition(lineEnd + newLine.length());
        } catch (Exception e) {
            editor.insert("\n" + getCurrentTimestamp() + " ", editor.getCaretPosition());
        }
    }

    // ── Format dialog ─────────────────────────────────────────────────────

    public static void showFormatDialog(JFrame parent) {
        String input = JOptionPane.showInputDialog(
                parent,
                "Enter timestamp format (Java DateTimeFormatter pattern):\n" +
                "  yyyy  = year   MM = month  dd = day\n" +
                "  HH   = hour   mm = minute  ss = second\n" +
                "  z    = zone name   ZZZ = offset\n\n" +
                "Example: [yyyy-MM-dd HH:mm:ss]",
                "Timestamp Format",
                JOptionPane.PLAIN_MESSAGE);

        if (input != null && !input.trim().isEmpty()) {
            try {
                DateTimeFormatter.ofPattern(input.trim()); // validate
                timestampFormat = input.trim();
                JOptionPane.showMessageDialog(parent,
                        "Format updated.\nExample: " + getCurrentTimestamp(),
                        "Format Updated", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent,
                        "Invalid format pattern:\n" + e.getMessage(),
                        "Format Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── Timezone dialog ───────────────────────────────────────────────────

    public static void showTimezoneDialog(JFrame parent) {
        new TimezoneDialog(parent).setVisible(true);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  ZoneEntry  – one row in the list
    // ═════════════════════════════════════════════════════════════════════

    static final class ZoneEntry implements Comparable<ZoneEntry> {

        final String     id;
        final ZoneOffset offset;
        final String     region;   // e.g. "America", "Europe", "Etc"
        final String     city;     // e.g. "New_York", "London"
        final String     display;  // "(UTC+05:30)  Asia/Kolkata"

        ZoneEntry(String id) {
            this.id     = id;
            this.offset = ZoneId.of(id).getRules().getOffset(Instant.now());

            // Split region / city
            int slash = id.indexOf('/');
            if (slash >= 0) {
                this.region = id.substring(0, slash);
                this.city   = id.substring(slash + 1).replace('_', ' ');
            } else {
                this.region = id;
                this.city   = "";
            }

            int   total   = offset.getTotalSeconds();
            int   h       = Math.abs(total / 3600);
            int   m       = Math.abs((total % 3600) / 60);
            String sign   = total >= 0 ? "+" : "-";
            this.display  = String.format("(UTC%s%02d:%02d)  %s", sign, h, m, id);
        }

        /** Offset-first, then alphabetical. */
        @Override public int compareTo(ZoneEntry o) {
            int c = Integer.compare(offset.getTotalSeconds(), o.offset.getTotalSeconds());
            return c != 0 ? c : id.compareTo(o.id);
        }

        @Override public String toString() { return display; }

        String offsetLabel() {
            int total = offset.getTotalSeconds();
            int h = Math.abs(total / 3600);
            int m = Math.abs((total % 3600) / 60);
            return String.format("UTC%s%02d:%02d", total >= 0 ? "+" : "-", h, m);
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    //  TimezoneDialog
    // ═════════════════════════════════════════════════════════════════════

    static final class TimezoneDialog extends JDialog {

        private final List<ZoneEntry>          allZones;
        private final DefaultListModel<ZoneEntry> model    = new DefaultListModel<>();
        private final JList<ZoneEntry>         list       = new JList<>(model);
        private final JTextField               searchBox  = new JTextField();
        private final JLabel                   previewLbl = new JLabel(" ");
        private final JLabel                   countLbl   = new JLabel();
        private final javax.swing.Timer        clock;
        private       ZoneEntry                chosen;

        TimezoneDialog(JFrame parent) {
            super(parent, "Timestamp Timezone", true);
            setSize(560, 600);
            setMinimumSize(new Dimension(440, 420));
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout(0, 0));

            // ── Collect and sort all zones ────────────────────────────────
            allZones = ZoneId.getAvailableZoneIds().stream()
                    .map(ZoneEntry::new)
                    .sorted()
                    .collect(Collectors.toList());

            populate("");

            // Pre-select the currently active timezone
            for (int i = 0; i < model.getSize(); i++) {
                if (model.getElementAt(i).id.equals(timezone.getId())) {
                    list.setSelectedIndex(i);
                    list.ensureIndexIsVisible(i);
                    chosen = model.getElementAt(i);
                    break;
                }
            }

            // ── TOP: title + search bar ───────────────────────────────────
            JPanel top = new JPanel(new BorderLayout(6, 6));
            top.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));

            JLabel title = new JLabel("Select a timezone for timestamps");
            title.setFont(title.getFont().deriveFont(Font.BOLD, 13f));
            top.add(title, BorderLayout.NORTH);

            JPanel searchRow = new JPanel(new BorderLayout(6, 0));
            JLabel searchIco = new JLabel("  Search: ");
            searchIco.setFont(searchIco.getFont().deriveFont(12f));
            searchBox.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            searchBox.putClientProperty("JTextField.placeholderText",
                    "filter by name, region or UTC offset…");
            countLbl.setFont(countLbl.getFont().deriveFont(11f));
            countLbl.setForeground(UIManager.getColor("Label.disabledForeground"));
            updateCount();
            searchRow.add(searchIco,  BorderLayout.WEST);
            searchRow.add(searchBox,  BorderLayout.CENTER);
            searchRow.add(countLbl,   BorderLayout.EAST);
            top.add(searchRow, BorderLayout.CENTER);

            // Active timezone badge
            JLabel activeLbl = new JLabel("  Active timezone:  " + timezone.getId()
                    + "  (" + ZoneEntry_offsetLabel(timezone) + ")");
            activeLbl.setFont(activeLbl.getFont().deriveFont(11f));
            activeLbl.setForeground(UIManager.getColor("Label.disabledForeground"));
            top.add(activeLbl, BorderLayout.SOUTH);

            add(top, BorderLayout.NORTH);

            // ── CENTER: timezone list ─────────────────────────────────────
            list.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setCellRenderer(new ZoneRenderer());
            list.setFixedCellHeight(24);

            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            add(scroll, BorderLayout.CENTER);

            // ── BOTTOM: preview + buttons ─────────────────────────────────
            JPanel bottom = new JPanel(new BorderLayout(0, 6));
            bottom.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));

            // Preview box
            JPanel previewBox = new JPanel(new BorderLayout());
            previewBox.setBorder(BorderFactory.createTitledBorder("Live preview (updates every second)"));
            previewLbl.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
            previewLbl.setHorizontalAlignment(SwingConstants.CENTER);
            previewLbl.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            refreshPreview();
            previewBox.add(previewLbl, BorderLayout.CENTER);
            bottom.add(previewBox, BorderLayout.CENTER);

            // Button row
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            JButton sysDef = new JButton("Use System Default");
            JButton cancel = new JButton("Cancel");
            JButton apply  = new JButton("Apply");
            apply.putClientProperty("JButton.buttonType", "default");
            getRootPane().setDefaultButton(apply);

            sysDef.setToolTipText("Reset to: " + ZoneId.systemDefault().getId());
            sysDef.addActionListener(e -> { timezone = ZoneId.systemDefault(); dispose(); });
            cancel.addActionListener(e -> dispose());
            apply.addActionListener(e -> {
                if (chosen != null) timezone = ZoneId.of(chosen.id);
                dispose();
            });

            btnRow.add(sysDef);
            btnRow.add(Box.createHorizontalStrut(20));
            btnRow.add(cancel);
            btnRow.add(apply);
            bottom.add(btnRow, BorderLayout.SOUTH);
            add(bottom, BorderLayout.SOUTH);

            // ── Live clock ────────────────────────────────────────────────
            clock = new javax.swing.Timer(1000, e -> refreshPreview());
            clock.start();
            addWindowListener(new WindowAdapter() {
                @Override public void windowClosed(WindowEvent e) { clock.stop(); }
            });

            // ── Event wiring ──────────────────────────────────────────────
            list.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    chosen = list.getSelectedValue();
                    refreshPreview();
                }
            });

            // Double-click → instant apply
            list.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && chosen != null) {
                        timezone = ZoneId.of(chosen.id);
                        dispose();
                    }
                }
            });

            // Real-time search filter
            searchBox.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e)  { filter(); }
                public void removeUpdate(DocumentEvent e)  { filter(); }
                public void changedUpdate(DocumentEvent e) { filter(); }
            });

            // Escape = cancel
            KeyStroke esc = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
            getRootPane().registerKeyboardAction(e -> dispose(),
                    esc, JComponent.WHEN_IN_FOCUSED_WINDOW);
        }

        // ── Helpers ───────────────────────────────────────────────────────

        private void filter() {
            String q = searchBox.getText().trim().toLowerCase();
            populate(q);
            if (model.getSize() > 0) {
                list.setSelectedIndex(0);
                list.ensureIndexIsVisible(0);
                chosen = model.getElementAt(0);
            } else {
                chosen = null;
            }
            refreshPreview();
        }

        private void populate(String query) {
            model.clear();
            for (ZoneEntry z : allZones) {
                if (query.isEmpty()
                        || z.display.toLowerCase().contains(query)
                        || z.id.toLowerCase().contains(query)
                        || z.city.toLowerCase().contains(query)
                        || z.region.toLowerCase().contains(query)) {
                    model.addElement(z);
                }
            }
            updateCount();
        }

        private void updateCount() {
            countLbl.setText("  " + model.getSize() + " / " + allZones.size() + "  ");
        }

        private void refreshPreview() {
            ZoneId zone = (chosen != null) ? ZoneId.of(chosen.id) : timezone;
            try {
                String ts     = ZonedDateTime.now(zone)
                        .format(DateTimeFormatter.ofPattern(timestampFormat));
                String offset = ZoneEntry_offsetLabel(zone);
                previewLabel_setText(ts + "   (" + zone.getId() + ",  " + offset + ")");
            } catch (Exception ex) {
                previewLabel_setText("(preview unavailable)");
            }
        }

        private void previewLabel_setText(String t) { previewLbl.setText(t); }
    }

    // ── Static helper (cannot put instance methods on ZoneEntry easily) ───
    static String ZoneEntry_offsetLabel(ZoneId zoneId) {
        ZoneOffset off = zoneId.getRules().getOffset(Instant.now());
        int total = off.getTotalSeconds();
        int h = Math.abs(total / 3600);
        int m = Math.abs((total % 3600) / 60);
        return String.format("UTC%s%02d:%02d", total >= 0 ? "+" : "-", h, m);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  ZoneRenderer – colour-codes by region, highlights active TZ
    // ═════════════════════════════════════════════════════════════════════

    static final class ZoneRenderer extends DefaultListCellRenderer {

        // Pastel tints per region (used as very light row background)
        private static final java.util.Map<String, Color> REGION_TINT = new java.util.HashMap<>();
        static {
            REGION_TINT.put("Africa",     new Color(255, 235, 190));
            REGION_TINT.put("America",    new Color(190, 225, 255));
            REGION_TINT.put("Antarctica", new Color(210, 245, 255));
            REGION_TINT.put("Arctic",     new Color(210, 245, 255));
            REGION_TINT.put("Asia",       new Color(255, 220, 220));
            REGION_TINT.put("Atlantic",   new Color(190, 225, 255));
            REGION_TINT.put("Australia",  new Color(230, 255, 210));
            REGION_TINT.put("Europe",     new Color(220, 210, 255));
            REGION_TINT.put("Indian",     new Color(255, 235, 190));
            REGION_TINT.put("Pacific",    new Color(190, 255, 235));
        }

        @Override
        public Component getListCellRendererComponent(
                JList<?> list, Object value, int index,
                boolean isSelected, boolean hasFocus) {

            super.getListCellRendererComponent(list, value, index, isSelected, hasFocus);
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

            if (!(value instanceof ZoneEntry)) return this;
            ZoneEntry z = (ZoneEntry) value;
            setText(z.display);

            if (!isSelected) {
                // Active timezone → green tint + bold
                if (z.id.equals(timezone.getId())) {
                    setBackground(new Color(40, 180, 80, 40));
                    setForeground(new Color(20, 130, 50));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    // Region tint
                    Color tint = REGION_TINT.get(z.region);
                    if (tint != null) {
                        // Blend tint with default background (30% tint)
                        Color base = UIManager.getColor("List.background");
                        if (base == null) base = Color.WHITE;
                        setBackground(blend(base, tint, 0.18f));
                    }
                    setForeground(UIManager.getColor("List.foreground"));
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
            }
            return this;
        }

        private static Color blend(Color base, Color tint, float ratio) {
            int r = (int) (base.getRed()   * (1 - ratio) + tint.getRed()   * ratio);
            int g = (int) (base.getGreen() * (1 - ratio) + tint.getGreen() * ratio);
            int b = (int) (base.getBlue()  * (1 - ratio) + tint.getBlue()  * ratio);
            return new Color(Math.min(r,255), Math.min(g,255), Math.min(b,255));
        }
    }
}
