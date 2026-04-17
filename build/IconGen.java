import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Generates JavaNotepad.png at a given pixel size. Usage: java IconGen <size> <output.png> */
public class IconGen {
    public static void main(String[] args) throws Exception {
        int size = Integer.parseInt(args[0]);
        String out = args[1];

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,   RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        double s = size / 1024.0;   // scale factor

        // ── Shadow ────────────────────────────────────────────────────────
        int pad    = (int)(60  * s);
        int radius = (int)(180 * s);
        int w      = size - pad * 2;
        int sh     = (int)(18  * s);

        // soft shadow (3 passes)
        for (int i = 3; i >= 1; i--) {
            int blur = (int)(i * 12 * s);
            g.setColor(new Color(0, 0, 0, 18));
            g.fillRoundRect(pad - blur, pad - blur + sh,
                            w + blur * 2, w + blur * 2, radius + blur, radius + blur);
        }

        // ── Background gradient ───────────────────────────────────────────
        GradientPaint bg = new GradientPaint(
                pad, pad,             new Color(28, 125, 212),
                pad + w, pad + w,     new Color(10,  68, 160));
        g.setPaint(bg);
        g.fillRoundRect(pad, pad, w, w, radius, radius);

        // ── Inner highlight (top gloss) ───────────────────────────────────
        GradientPaint gloss = new GradientPaint(
                pad, pad,         new Color(255, 255, 255, 55),
                pad, pad + w / 2, new Color(255, 255, 255, 0));
        g.setPaint(gloss);
        g.fillRoundRect(pad, pad, w, w / 2, radius, radius);

        // ── Border stroke ─────────────────────────────────────────────────
        g.setColor(new Color(8, 50, 130, 120));
        g.setStroke(new BasicStroke((float)(3 * s)));
        g.drawRoundRect(pad, pad, w, w, radius, radius);

        // ── Letter "N" ────────────────────────────────────────────────────
        int fontSize = (int)(560 * s);
        g.setFont(new Font("Helvetica Neue", Font.BOLD, fontSize));
        if (g.getFont().getFamily().equals("Dialog")) {
            g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        }
        FontMetrics fm = g.getFontMetrics();
        String letter = "N";
        int tx = pad + (w - fm.stringWidth(letter)) / 2;
        int ty = pad + (w - fm.getHeight()) / 2 + fm.getAscent();

        // subtle drop shadow on letter
        g.setColor(new Color(0, 0, 0, 50));
        g.drawString(letter, tx + (int)(6*s), ty + (int)(6*s));

        // white letter
        g.setColor(Color.WHITE);
        g.drawString(letter, tx, ty);

        // ── Small "clock" badge (bottom-right corner) ─────────────────────
        int badgeR  = (int)(135 * s);
        int bx      = pad + w - badgeR - (int)(30 * s);
        int by      = pad + w - badgeR - (int)(30 * s);

        // badge circle
        g.setColor(new Color(255, 180, 30));
        g.fillOval(bx, by, badgeR, badgeR);
        g.setColor(new Color(200, 130, 10));
        g.setStroke(new BasicStroke((float)(3 * s)));
        g.drawOval(bx, by, badgeR, badgeR);

        // clock hands
        int cx = bx + badgeR / 2;
        int cy = by + badgeR / 2;
        int cr = badgeR / 2 - (int)(12 * s);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke((float)(9 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(cx, cy, cx, cy - (int)(cr * 0.65));          // hour (12 o'clock)
        g.drawLine(cx, cy, cx + (int)(cr * 0.75), cy);          // minute (3 o'clock)
        g.setColor(new Color(255, 220, 100));
        g.fillOval(cx - (int)(8*s), cy - (int)(8*s), (int)(16*s), (int)(16*s));

        g.dispose();
        ImageIO.write(img, "PNG", new File(out));
        System.out.println("Written: " + out + "  (" + size + "x" + size + ")");
    }
}
