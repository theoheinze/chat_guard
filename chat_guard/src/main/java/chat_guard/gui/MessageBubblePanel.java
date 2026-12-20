package chat_guard.gui;

import chat_guard.logic.ChatMessage;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseListener;

/**
 * Sprechblase für eine Chat-Nachricht inkl. Restzeit-Anzeige für offene Nachrichten.
 */
public class MessageBubblePanel extends JPanel {

    private static final Color COLOR_DEFAULT_BG = new Color(242, 242, 242);
    private static final Color COLOR_ACTIVE_BG = new Color(220, 234, 247);
    private static final Color COLOR_ACTIVE_BORDER = new Color(31, 78, 121);
    private static final Color COLOR_RESOLVED_BG = new Color(226, 240, 217);
    private static final Color COLOR_SHERIFF_BG = new Color(255, 242, 204);
    private static final Color COLOR_FAILED_BG = new Color(252, 228, 228);

    private final ChatMessage message;
    private final JLabel timerLabel;
    private final JTextArea textArea;
    private final JTextArea statusArea;
    private final JProgressBar timerBar;

    private boolean activeSelection;
    private Color bubbleBackground;
    private Color borderColor;

    public MessageBubblePanel(ChatMessage message) {
        this.message = message;
        this.bubbleBackground = COLOR_DEFAULT_BG;
        this.borderColor = new Color(200, 205, 212);
        this.activeSelection = false;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel headerPanel = new JPanel(new BorderLayout(8, 0));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(LEFT_ALIGNMENT);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel senderLabel = new JLabel(message.getSenderName());
        senderLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        senderLabel.setForeground(new Color(31, 78, 121));

        this.timerLabel = new JLabel();
        this.timerLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        this.timerLabel.setForeground(new Color(90, 100, 110));

        headerPanel.add(senderLabel, BorderLayout.WEST);
        headerPanel.add(timerLabel, BorderLayout.EAST);

        this.textArea = new JTextArea(message.getText());
        this.textArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        this.textArea.setForeground(new Color(30, 30, 30));
        this.textArea.setLineWrap(true);
        this.textArea.setWrapStyleWord(true);
        this.textArea.setEditable(false);
        this.textArea.setFocusable(false);
        this.textArea.setOpaque(false);
        this.textArea.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        this.textArea.setAlignmentX(LEFT_ALIGNMENT);

        this.statusArea = new JTextArea("Offen – bitte moderieren");
        this.statusArea.setFont(new Font("SansSerif", Font.ITALIC, 12));
        this.statusArea.setForeground(new Color(100, 100, 100));
        this.statusArea.setLineWrap(true);
        this.statusArea.setWrapStyleWord(true);
        this.statusArea.setEditable(false);
        this.statusArea.setFocusable(false);
        this.statusArea.setOpaque(false);
        this.statusArea.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        this.statusArea.setAlignmentX(LEFT_ALIGNMENT);

        int initialLimit = Math.max(0, message.getTimeLimitMs());
        this.timerBar = new JProgressBar(0, Math.max(1, initialLimit));
        this.timerBar.setValue(initialLimit);
        this.timerBar.setBorderPainted(false);
        this.timerBar.setOpaque(true);
        this.timerBar.setBackground(new Color(220, 224, 230));
        this.timerBar.setForeground(new Color(46, 160, 67));
        this.timerBar.setPreferredSize(new Dimension(100, 5));
        this.timerBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
        this.timerBar.setAlignmentX(LEFT_ALIGNMENT);

        add(headerPanel);
        add(textArea);
        add(statusArea);
        add(Box.createVerticalStrut(4));
        add(timerBar);

        if (initialLimit > 0) {
            updateRemainingTime(initialLimit, initialLimit);
        } else {
            hideTimer();
        }

        setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
    }

    public MessageBubblePanel(String senderName, String text) {
        this(new ChatMessage("sys-" + System.nanoTime(), "system", senderName, text, null, "", "", false, 0));
        this.bubbleBackground = COLOR_SHERIFF_BG;
        this.borderColor = new Color(230, 126, 34);
        this.statusArea.setText("System-Eingriff");
        this.statusArea.setForeground(new Color(180, 90, 10));
        hideTimer();
    }

    public ChatMessage getMessage() {
        return message;
    }

    public void setActiveSelection(boolean selected) {
        this.activeSelection = selected;
        if (selected && bubbleBackground.equals(COLOR_DEFAULT_BG)) {
            this.bubbleBackground = COLOR_ACTIVE_BG;
            this.borderColor = COLOR_ACTIVE_BORDER;
        } else if (!selected && bubbleBackground.equals(COLOR_ACTIVE_BG)) {
            this.bubbleBackground = COLOR_DEFAULT_BG;
            this.borderColor = new Color(200, 205, 212);
        }
        repaint();
    }

    public void updateRemainingTime(int remainingMs, int totalMs) {
        if (totalMs <= 0) {
            hideTimer();
            return;
        }

        int clampedRemaining = Math.max(0, Math.min(remainingMs, totalMs));
        int secondsLeft = (int) Math.ceil(clampedRemaining / 1000.0);
        timerLabel.setText(secondsLeft + " s");
        timerLabel.setVisible(true);

        timerBar.setMaximum(totalMs);
        timerBar.setValue(clampedRemaining);
        timerBar.setVisible(true);

        double ratio = (double) clampedRemaining / totalMs;
        if (ratio > 0.5) {
            timerBar.setForeground(new Color(46, 160, 67));
            timerLabel.setForeground(new Color(90, 100, 110));
        } else if (ratio > 0.25) {
            timerBar.setForeground(new Color(230, 126, 34));
            timerLabel.setForeground(new Color(183, 95, 10));
        } else {
            timerBar.setForeground(new Color(211, 47, 47));
            timerLabel.setForeground(new Color(183, 28, 28));
        }
    }

    public void markResolved(String statusText, boolean success) {
        this.activeSelection = false;
        this.bubbleBackground = success ? COLOR_RESOLVED_BG : COLOR_FAILED_BG;
        this.borderColor = success ? new Color(76, 175, 80) : new Color(211, 47, 47);
        this.statusArea.setFont(new Font("SansSerif", success ? Font.BOLD : Font.ITALIC, 13));
        this.statusArea.setText(statusText);
        this.statusArea.setForeground(success ? new Color(46, 125, 50) : new Color(183, 28, 28));
        hideTimer();
        revalidate();
        repaint();
    }

    public void markExpired() {
        markResolved("Zu spät reagiert – Nachricht verpasst", false);
    }

    private void hideTimer() {
        timerLabel.setVisible(false);
        timerBar.setVisible(false);
    }

    @Override
    public synchronized void addMouseListener(MouseListener l) {
        super.addMouseListener(l);
        if (textArea != null) {
            textArea.addMouseListener(l);
        }
        if (statusArea != null) {
            statusArea.addMouseListener(l);
        }
        if (timerBar != null) {
            timerBar.addMouseListener(l);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(bubbleBackground);
        g2.fillRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 16, 16);

        g2.setColor(borderColor);
        if (activeSelection) {
            g2.setStroke(new BasicStroke(2.2f));
        }
        g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 16, 16);

        g2.dispose();
        super.paintComponent(g);
    }
}
