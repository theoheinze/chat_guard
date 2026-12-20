package chat_guard.gui;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * Kurzzeitiges gold-blaues Effekt-Overlay mit gezeichnetem Sheriff-Stern (ca. 1,2 s).
 */
public class SheriffOverlayPanel extends JPanel {

    private static final int DURATION_MS = 1200;
    private static final int FRAME_MS = 30;

    private Timer animationTimer;
    private int elapsedMs;
    private float alpha;

    public SheriffOverlayPanel() {
        setOpaque(false);
        setVisible(false);
    }

    public void triggerEffect() {
        stopEffect();
        elapsedMs = 0;
        alpha = 0.0f;
        setVisible(true);

        animationTimer = new Timer(FRAME_MS, e -> {
            elapsedMs += FRAME_MS;
            if (elapsedMs >= DURATION_MS) {
                stopEffect();
                return;
            }
            alpha = computeAlpha(elapsedMs);
            repaint();
        });
        animationTimer.start();
        repaint();
    }

    public void stopEffect() {
        if (animationTimer != null) {
            animationTimer.stop();
            animationTimer = null;
        }
        alpha = 0.0f;
        setVisible(false);
    }

    private float computeAlpha(int ms) {
        if (ms < 180) {
            return ms / 180.0f;
        }
        if (ms <= 850) {
            return 1.0f;
        }
        return Math.max(0.0f, 1.0f - (ms - 850) / (float) (DURATION_MS - 850));
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (!isVisible() || alpha <= 0.01f) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Halbtransparenter gold-blauer Hintergrundschimmer
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.55f));
        GradientPaint backdrop = new GradientPaint(
                0, 0, new Color(24, 64, 112),
                w, h, new Color(214, 148, 22)
        );
        g2.setPaint(backdrop);
        g2.fillRect(0, 0, w, h);

        // Zentrierte Abzeichen-Karte
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.96f));
        int cardW = Math.min(480, w - 60);
        int cardH = 240;
        int cardX = (w - cardW) / 2;
        int cardY = (h - cardH) / 2;

        g2.setColor(new Color(21, 52, 92, 235));
        g2.fillRoundRect(cardX, cardY, cardW, cardH, 26, 26);

        g2.setStroke(new BasicStroke(4f));
        g2.setColor(new Color(245, 194, 66));
        g2.drawRoundRect(cardX, cardY, cardW, cardH, 26, 26);

        // 6-zackiger Sheriff-Stern
        drawSheriffStar(g2, w / 2.0, cardY + 86.0, 48.0, 22.0);

        // Haupttext & Unterzeile
        g2.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2.setColor(new Color(255, 224, 125));
        String title = "INTERNET-SHERIFF AKTIVIERT!";
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.drawString(title, (w - fmTitle.stringWidth(title)) / 2, cardY + 178);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g2.setColor(Color.WHITE);
        String subtitle = "Alle offenen Nachrichten werden sofort sicher moderiert.";
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(subtitle, (w - fmSub.stringWidth(subtitle)) / 2, cardY + 208);

        g2.dispose();
    }

    private void drawSheriffStar(Graphics2D g2, double cx, double cy, double outerR, double innerR) {
        int points = 6;
        Path2D star = new Path2D.Double();

        for (int i = 0; i < points * 2; i++) {
            double angle = Math.toRadians(-90.0 + i * (180.0 / points));
            double r = (i % 2 == 0) ? outerR : innerR;
            double x = cx + Math.cos(angle) * r;
            double y = cy + Math.sin(angle) * r;
            if (i == 0) {
                star.moveTo(x, y);
            } else {
                star.lineTo(x, y);
            }
        }
        star.closePath();

        GradientPaint goldFill = new GradientPaint(
                (float) (cx - outerR), (float) (cy - outerR), new Color(255, 225, 115),
                (float) (cx + outerR), (float) (cy + outerR), new Color(214, 140, 18)
        );
        g2.setPaint(goldFill);
        g2.fill(star);

        g2.setStroke(new BasicStroke(2.2f));
        g2.setColor(new Color(140, 86, 8));
        g2.draw(star);

        // Kleine Kugeln an den sechs Sternspitzen
        for (int i = 0; i < points; i++) {
            double angle = Math.toRadians(-90.0 + i * (360.0 / points));
            double px = cx + Math.cos(angle) * outerR;
            double py = cy + Math.sin(angle) * outerR;
            Ellipse2D tip = new Ellipse2D.Double(px - 4.5, py - 4.5, 9, 9);
            g2.setColor(new Color(255, 232, 140));
            g2.fill(tip);
            g2.setColor(new Color(140, 86, 8));
            g2.draw(tip);
        }

        // Inneres Medaillon
        double medR = innerR * 0.72;
        Ellipse2D innerCircle = new Ellipse2D.Double(cx - medR, cy - medR, medR * 2, medR * 2);
        g2.setColor(new Color(31, 78, 121));
        g2.fill(innerCircle);
        g2.setColor(new Color(255, 224, 125));
        g2.draw(innerCircle);
    }
}
