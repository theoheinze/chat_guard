package chat_guard.gui;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/**
 * Zeichnet 3 Sterne (0 bis 3 gefüllt) per Graphics2D ohne Emoji-Zeichen.
 */
public class StarRatingPanel extends JPanel {

    private int stars;
    private final int starSize;

    public StarRatingPanel(int starSize) {
        this.starSize = starSize;
        this.stars = 0;
        setOpaque(false);
        int width = starSize * 3 + 24;
        int height = starSize + 8;
        setPreferredSize(new Dimension(width, height));
        setMinimumSize(new Dimension(width, height));
    }

    public void setStars(int stars) {
        this.stars = Math.max(0, Math.min(3, stars));
        repaint();
    }

    public int getStars() {
        return stars;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int gap = 8;
        int totalWidth = starSize * 3 + gap * 2;
        int startX = (getWidth() - totalWidth) / 2;
        double cy = getHeight() / 2.0;
        double outerR = starSize / 2.0;
        double innerR = outerR * 0.44;

        for (int i = 0; i < 3; i++) {
            double cx = startX + i * (starSize + gap) + outerR;
            boolean filled = i < stars;
            Path2D star = createStar(cx, cy, outerR, innerR);

            g2.setColor(filled ? UiTheme.WARNING_ORANGE : UiTheme.NEUTRAL_SURFACE);
            g2.fill(star);
            g2.setStroke(new BasicStroke(1.5f));
            g2.setColor(filled ? UiTheme.WARNING_ORANGE : UiTheme.BORDER_NEUTRAL);
            g2.draw(star);
        }

        g2.dispose();
    }

    private Path2D createStar(double cx, double cy, double outerR, double innerR) {
        Path2D path = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(-90.0 + i * 36.0);
            double r = (i % 2 == 0) ? outerR : innerR;
            double x = cx + Math.cos(angle) * r;
            double y = cy + Math.sin(angle) * r;
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.closePath();
        return path;
    }
}
