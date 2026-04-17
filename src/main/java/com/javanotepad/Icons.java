package com.javanotepad;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.function.Consumer;

/**
 * Factory for toolbar and gutter icons drawn with Java2D.
 * All icons are 20×20, anti-aliased, and theme-aware (light / dark).
 */
public final class Icons {

    public static final int SIZE = 20;

    private Icons() {}

    // ── Infrastructure ────────────────────────────────────────────────────

    private static Icon make(Consumer<Graphics2D> painter) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING,     RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                painter.accept(g2);
                g2.dispose();
            }
            public int getIconWidth()  { return SIZE; }
            public int getIconHeight() { return SIZE; }
        };
    }

    /** Foreground colour that works on both light and dark themes. */
    private static Color fg() {
        Color c = UIManager.getColor("Label.foreground");
        return c != null ? c : new Color(50, 50, 50);
    }

    private static boolean dark() {
        Color bg = UIManager.getColor("Panel.background");
        if (bg == null) return false;
        double lum = 0.299 * bg.getRed() + 0.587 * bg.getGreen() + 0.114 * bg.getBlue();
        return lum < 128;
    }

    /** Draw a page outline with a dog-ear at the top-right. */
    private static void page(Graphics2D g, int l, int t, int r, int b, int fold,
                             Color fill, Color foldFill, Color border) {
        int fx = r - fold, fy = t + fold;
        int[] px = {l, fx, r, r, l};
        int[] py = {t, t, fy, b, b};
        g.setColor(fill);
        g.fillPolygon(px, py, 5);
        g.setColor(foldFill);
        g.fillPolygon(new int[]{fx, r, fx}, new int[]{t, fy, fy}, 3);
        g.setColor(border);
        g.setStroke(new BasicStroke(1.1f));
        g.drawPolygon(px, py, 5);
        g.drawLine(fx, t, fx, fy);
        g.drawLine(fx, fy, r, fy);
    }

    // ── Icons ─────────────────────────────────────────────────────────────

    public static Icon newFile() {
        return make(g -> {
            Color fill   = dark() ? new Color(80, 150, 220)  : new Color(74, 144, 226);
            Color fold   = dark() ? new Color(55, 110, 180)  : new Color(170, 210, 255);
            Color border = dark() ? new Color(40,  90, 160)  : new Color(40,  100, 185);
            page(g, 2, 1, 14, 18, 5, fill, fold, border);
            // white "+" in body
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(5, 10, 10, 10);
            g.drawLine(7,  8,  7, 12);
        });
    }

    public static Icon openFolder() {
        return make(g -> {
            Color body   = dark() ? new Color(215, 170, 50) : new Color(240, 195, 55);
            Color tab    = dark() ? new Color(190, 145, 30) : new Color(210, 165, 30);
            Color shadow = dark() ? new Color(160, 115, 15) : new Color(180, 130, 15);
            // tab
            g.setColor(tab);
            g.fillRoundRect(1, 5, 6, 4, 3, 3);
            // body
            g.setColor(body);
            g.fillRoundRect(1, 7, 18, 10, 2, 2);
            // highlight
            g.setColor(new Color(255, 240, 150, 80));
            g.fillRoundRect(1, 7, 18, 4, 2, 2);
            // border
            g.setColor(shadow);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(1, 7, 17, 9, 2, 2);
            g.drawRoundRect(1, 5, 5, 3, 2, 2);
        });
    }

    public static Icon save() {
        return make(g -> {
            Color body   = dark() ? new Color(70, 180, 110) : new Color(52, 168, 96);
            Color label  = dark() ? new Color(45, 140,  80) : new Color(35, 130, 72);
            Color win    = dark() ? new Color(190, 230, 205) : new Color(210, 245, 225);
            Color border = dark() ? new Color(25,  90,  50) : new Color(25,  90,  50);
            // floppy body
            g.setColor(body);
            g.fillRoundRect(1, 1, 18, 18, 2, 2);
            // label area
            g.setColor(label);
            g.fillRect(3, 9, 14, 8);
            // window (write-protect notch area)
            g.setColor(win);
            g.fillRect(5, 2, 8, 5);
            // shutter slot
            g.setColor(label);
            g.fillRect(9, 2, 2, 5);
            // ruling lines on label
            g.setColor(new Color(255, 255, 255, 70));
            g.setStroke(new BasicStroke(0.9f));
            g.drawLine(5, 12, 14, 12);
            g.drawLine(5, 14, 14, 14);
            // border
            g.setColor(border);
            g.setStroke(new BasicStroke(1.1f));
            g.drawRoundRect(1, 1, 17, 17, 2, 2);
        });
    }

    public static Icon saveAll() {
        return make(g -> {
            Color bodyB  = dark() ? new Color(50, 145, 85)  : new Color(35, 140, 75);
            Color bodyF  = dark() ? new Color(70, 180, 110) : new Color(52, 168, 96);
            Color label  = dark() ? new Color(40, 120, 70)  : new Color(30, 115, 65);
            Color win    = dark() ? new Color(190, 230, 205) : new Color(210, 245, 225);
            Color border = dark() ? new Color(20,  80,  45) : new Color(20,  80,  45);
            // back floppy (offset +2,+2)
            g.setColor(bodyB);
            g.fillRoundRect(3, 3, 16, 16, 2, 2);
            g.setColor(border);
            g.setStroke(new BasicStroke(0.9f));
            g.drawRoundRect(3, 3, 15, 15, 2, 2);
            // front floppy
            g.setColor(bodyF);
            g.fillRoundRect(1, 1, 16, 16, 2, 2);
            g.setColor(label);
            g.fillRect(3, 8, 12, 7);
            g.setColor(win);
            g.fillRect(4, 2, 7, 4);
            g.setColor(label);
            g.fillRect(8, 2, 2, 4);
            g.setColor(border);
            g.setStroke(new BasicStroke(1.1f));
            g.drawRoundRect(1, 1, 15, 15, 2, 2);
        });
    }

    public static Icon cut() {
        return make(g -> {
            Color c = fg();
            g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // blades
            g.setColor(c);
            g.drawLine(5, 16, 10, 9);
            g.drawLine(15, 16, 10, 9);
            // pivot dot
            g.fillOval(9, 8, 3, 3);
            // handle rings
            g.drawOval(2, 12, 6, 6);
            g.drawOval(12, 12, 6, 6);
        });
    }

    public static Icon copy() {
        return make(g -> {
            Color fill   = dark() ? new Color(80, 150, 220)  : new Color(74, 144, 226);
            Color border = dark() ? new Color(40,  90, 160)  : new Color(40, 100, 185);
            // back page
            g.setColor(fill.darker());
            g.fillRect(5, 4, 13, 15);
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.drawRect(5, 4, 12, 14);
            // front page with dog-ear
            page(g, 2, 1, 14, 15, 4, fill, fill.brighter(), border);
            // content lines
            g.setColor(new Color(255, 255, 255, 120));
            g.setStroke(new BasicStroke(0.9f));
            g.drawLine(4, 7, 11, 7);
            g.drawLine(4, 9, 11, 9);
            g.drawLine(4, 11, 9, 11);
        });
    }

    public static Icon paste() {
        return make(g -> {
            Color clip   = dark() ? new Color(140, 140, 155) : new Color(120, 120, 135);
            Color paper  = dark() ? new Color(80, 150, 220)  : new Color(74, 144, 226);
            Color border = dark() ? new Color(85,  85,  95)  : new Color(85,  85,  95);
            // clipboard body
            g.setColor(clip);
            g.fillRoundRect(2, 4, 14, 15, 2, 2);
            // clip tab
            g.setColor(clip.darker());
            g.fillRoundRect(6, 1, 8, 5, 3, 3);
            g.setColor(clip.brighter());
            g.fillRoundRect(7, 0, 6, 3, 2, 2);
            // paper on clipboard
            g.setColor(paper);
            g.fillRect(4, 9, 10, 8);
            // lines on paper
            g.setColor(new Color(255, 255, 255, 130));
            g.setStroke(new BasicStroke(0.9f));
            g.drawLine(6, 11, 12, 11);
            g.drawLine(6, 13, 12, 13);
            g.drawLine(6, 15, 10, 15);
            // border
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(2, 4, 13, 14, 2, 2);
        });
    }

    public static Icon undo() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Arc2D arc = new Arc2D.Float(2, 4, 14, 11, 20, 200, Arc2D.OPEN);
            g.draw(arc);
            // arrowhead pointing left-down
            g.fillPolygon(new int[]{2, 7, 6}, new int[]{9, 5, 12}, 3);
        });
    }

    public static Icon redo() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Arc2D arc = new Arc2D.Float(4, 4, 14, 11, 160, -200, Arc2D.OPEN);
            g.draw(arc);
            // arrowhead pointing right-down
            g.fillPolygon(new int[]{18, 13, 14}, new int[]{9, 5, 12}, 3);
        });
    }

    public static Icon find() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawOval(1, 1, 12, 12);
            g.drawLine(11, 11, 18, 18);
        });
    }

    public static Icon timestamp() {
        return make(g -> {
            Color face   = dark() ? new Color(70, 160, 210)  : new Color(45, 140, 200);
            Color border = dark() ? new Color(40, 110, 165)  : new Color(30, 100, 155);
            // clock face
            g.setColor(face);
            g.fillOval(1, 1, 18, 18);
            g.setColor(border);
            g.setStroke(new BasicStroke(1.2f));
            g.drawOval(1, 1, 17, 17);
            // tick marks
            g.setColor(new Color(255, 255, 255, 100));
            g.setStroke(new BasicStroke(1f));
            for (int i = 0; i < 12; i++) {
                double angle = Math.toRadians(i * 30);
                int r1 = 7, r2 = 8;
                if (i % 3 == 0) { r1 = 6; r2 = 8; }
                g.drawLine(
                    (int)(10 + r1 * Math.sin(angle)), (int)(10 - r1 * Math.cos(angle)),
                    (int)(10 + r2 * Math.sin(angle)), (int)(10 - r2 * Math.cos(angle))
                );
            }
            // hands
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(10, 10, 10, 4);   // hour
            g.drawLine(10, 10, 15, 10);  // minute
            // centre dot
            g.fillOval(9, 9, 3, 3);
        });
    }

    public static Icon zoomIn() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawOval(1, 1, 12, 12);
            g.drawLine(11, 11, 18, 18);
            g.drawLine(4, 7, 10, 7);
            g.drawLine(7, 4,  7, 10);
        });
    }

    public static Icon zoomOut() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawOval(1, 1, 12, 12);
            g.drawLine(11, 11, 18, 18);
            g.drawLine(4, 7, 10, 7);
        });
    }

    public static Icon bookmark() {
        return make(g -> {
            Color fill   = dark() ? new Color(80, 160, 240) : new Color(50, 120, 215);
            Color border = dark() ? new Color(50, 110, 190) : new Color(30,  80, 165);
            int[] xs = {4, 4, 10, 16, 16};
            int[] ys = {1, 18, 13, 18,  1};
            g.setColor(fill);
            g.fillPolygon(xs, ys, 5);
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.drawPolygon(xs, ys, 5);
        });
    }

    /** Small × used in tab close buttons (14×14). */
    public static Icon tabClose() {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                Color col = UIManager.getColor("Label.foreground");
                g2.setColor(col != null ? col : Color.GRAY);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(3, 3, 11, 11);
                g2.drawLine(11, 3, 3, 11);
                g2.dispose();
            }
            public int getIconWidth()  { return 14; }
            public int getIconHeight() { return 14; }
        };
    }

    // ── NEW icons ─────────────────────────────────────────────────────────

    public static Icon reload() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // circular arrow (270°)
            Arc2D arc = new Arc2D.Float(2, 2, 14, 14, 90, -270, Arc2D.OPEN);
            g.draw(arc);
            // arrowhead at end (at 90° position, bottom-right → top)
            g.fillPolygon(new int[]{16, 11, 13}, new int[]{2, 2, 7}, 3);
        });
    }

    public static Icon print() {
        return make(g -> {
            Color body   = fg();
            Color paper  = dark() ? new Color(60, 65, 75) : new Color(240, 240, 245);
            Color border = dark() ? new Color(90, 95,105) : new Color(150, 150, 160);
            // top paper sheet going in
            g.setColor(paper);
            g.fillRect(5, 1, 10, 5);
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.drawRect(5, 1, 9, 4);
            // printer body
            g.setColor(body);
            g.fillRoundRect(1, 6, 18, 9, 3, 3);
            // paper tray / exit slot
            g.setColor(paper);
            g.fillRect(4, 10, 12, 6);
            g.setColor(border);
            g.drawRect(4, 10, 11, 5);
            // LED dot
            g.setColor(new Color(80, 200, 80));
            g.fillOval(14, 8, 3, 3);
        });
    }

    public static Icon selectAll() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            // dashed selection rectangle
            float[] dash = {2.5f, 2f};
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    1f, dash, 0f));
            g.drawRect(2, 2, 16, 16);
            // content lines inside
            g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(5, 7,  15, 7);
            g.drawLine(5, 10, 15, 10);
            g.drawLine(5, 13, 11, 13);
        });
    }

    public static Icon duplicateLine() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // original line
            g.drawLine(2, 7, 18, 7);
            // duplicate below
            g.drawLine(2, 12, 18, 12);
            // small "copy" arrow between them
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(16, 8, 16, 11);
            g.fillPolygon(new int[]{13, 16, 19}, new int[]{11, 14, 11}, 3);
        });
    }

    public static Icon deleteLine() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // line
            g.drawLine(2, 10, 14, 10);
            // red X on the right
            g.setColor(new Color(210, 60, 60));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(15, 6, 19, 10);
            g.drawLine(19, 6, 15, 10);
        });
    }

    public static Icon moveUp() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(2, 13, 15, 13);
            // up arrow
            g.drawLine(10, 11, 10, 3);
            g.fillPolygon(new int[]{6, 10, 14}, new int[]{7, 2, 7}, 3);
        });
    }

    public static Icon moveDown() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(2, 7, 15, 7);
            // down arrow
            g.drawLine(10, 9, 10, 17);
            g.fillPolygon(new int[]{6, 10, 14}, new int[]{13, 18, 13}, 3);
        });
    }

    public static Icon lineComment() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
            // draw "//" in the icon
            FontMetrics fm = g.getFontMetrics();
            g.drawString("//", (SIZE - fm.stringWidth("//")) / 2 - 1, 11);
            // small line below
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(3, 14, 17, 14);
            g.drawLine(3, 17, 13, 17);
        });
    }

    public static Icon uppercase() {
        return make(g -> {
            Color c = fg();
            Color accent = dark() ? new Color(100, 170, 240) : new Color(50, 120, 210);
            g.setColor(c);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("A", (SIZE - fm.stringWidth("A")) / 2, 14);
            g.setColor(accent);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(3, 18, 17, 18);
        });
    }

    public static Icon lowercase() {
        return make(g -> {
            Color c = fg();
            Color accent = dark() ? new Color(100, 200, 130) : new Color(40, 155, 80);
            g.setColor(c);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("a", (SIZE - fm.stringWidth("a")) / 2, 15);
            g.setColor(accent);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(3, 18, 17, 18);
        });
    }

    public static Icon trimWhitespace() {
        return make(g -> {
            Color c = fg();
            Color dot = dark() ? new Color(160, 100, 220) : new Color(130, 70, 200);
            g.setColor(c);
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // main text line
            g.drawLine(2, 8, 13, 8);
            // trailing dots (whitespace)
            g.setColor(dot);
            g.fillOval(14, 6, 3, 3);
            g.fillOval(17, 6, 3, 3); // will be "cut"
            // scissors cutting the trail
            g.setColor(c);
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(12, 13, 18, 17);
            g.drawLine(18, 13, 12, 17);
            g.drawOval(9,  11, 4, 4);
            g.drawOval(14, 15, 4, 4);
        });
    }

    public static Icon goToLine() {
        return make(g -> {
            Color c = fg();
            Color accent = dark() ? new Color(100, 170, 240) : new Color(50, 120, 210);
            g.setColor(accent);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 10));
            g.drawString("#", 2, 11);
            g.setColor(c);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // horizontal line
            g.drawLine(2, 14, 16, 14);
            // right arrow
            g.drawLine(13, 11, 18, 14);
            g.drawLine(13, 17, 18, 14);
        });
    }

    public static Icon wordWrap() {
        return make(g -> {
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // top line
            g.drawLine(2, 6, 18, 6);
            // wrapped second line with return arrow
            g.drawLine(2, 10, 14, 10);
            // wrap arc at right edge
            Arc2D arc = new Arc2D.Float(13, 6, 6, 8, 90, -180, Arc2D.OPEN);
            g.draw(arc);
            // arrowhead at end of wrapped line (pointing left)
            g.fillPolygon(new int[]{2, 6, 6}, new int[]{10, 7, 13}, 3);
            // short bottom line
            g.drawLine(2, 14, 10, 14);
        });
    }

    public static Icon foldAll() {
        return make(g -> {
            Color c = fg();
            Color tri = dark() ? new Color(120, 180, 240) : new Color(60, 130, 210);
            g.setColor(c);
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // two folded sections shown as ▶ boxes
            g.drawRect(2, 2, 16, 7);
            g.drawRect(2, 11, 16, 7);
            // collapse triangles (▶) inside each box
            g.setColor(tri);
            g.fillPolygon(new int[]{6, 10, 6}, new int[]{4,  5,  7}, 3);  // top box arrow
            g.fillPolygon(new int[]{6, 10, 6}, new int[]{13, 14, 16}, 3); // bottom box arrow
        });
    }

    public static Icon wordCount() {
        return make(g -> {
            Color c = fg();
            Color accent = dark() ? new Color(240, 180, 60) : new Color(200, 140, 30);
            g.setColor(accent);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9));
            g.drawString("123", 1, 9);
            g.setColor(c);
            g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(2, 12, 12, 12);
            g.drawLine(2, 15, 16, 15);
            g.drawLine(2, 18, 9,  18);
        });
    }

    public static Icon darkMode() {
        return make(g -> {
            Color moon = dark() ? new Color(240, 210, 80) : new Color(70, 110, 180);
            // crescent moon shape
            g.setColor(moon);
            // full circle
            g.fillOval(2, 2, 16, 16);
            // cut out to make crescent
            Color bg = UIManager.getColor("ToolBar.background");
            if (bg == null) bg = UIManager.getColor("Panel.background");
            if (bg == null) bg = Color.WHITE;
            g.setColor(bg);
            g.fillOval(7, 0, 13, 14);
        });
    }

    public static Icon timestampLine() {
        return make(g -> {
            Color face   = dark() ? new Color(70, 160, 210)  : new Color(45, 140, 200);
            Color border = dark() ? new Color(40, 110, 165)  : new Color(30, 100, 155);
            // small clock (12×12) in top half
            g.setColor(face);
            g.fillOval(1, 1, 12, 12);
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.drawOval(1, 1, 11, 11);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(7, 7, 7, 3);
            g.drawLine(7, 7, 10, 7);
            // new-line arrow below
            Color c = fg();
            g.setColor(c);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(14, 4, 18, 4);
            Arc2D arc = new Arc2D.Float(14, 4, 6, 8, 90, -180, Arc2D.OPEN);
            g.draw(arc);
            g.drawLine(4, 14, 18, 14);
            g.fillPolygon(new int[]{4, 8, 8}, new int[]{14, 11, 17}, 3);
        });
    }

    /** Hover × for tab close (red). */
    public static Icon tabCloseHover() {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(new Color(220, 60, 60));
                g2.fillRoundRect(0, 0, 14, 14, 4, 4);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(3, 3, 11, 11);
                g2.drawLine(11, 3, 3, 11);
                g2.dispose();
            }
            public int getIconWidth()  { return 14; }
            public int getIconHeight() { return 14; }
        };
    }
}
