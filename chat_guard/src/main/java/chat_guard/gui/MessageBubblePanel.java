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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseListener;

/**
 * Sprechblase für eine Chat-Nachricht mit farbigem Ablaufbalken für offene Nachrichten.
 */
public class MessageBubblePanel extends JPanel {

    private final ChatMessage message;
    private final JTextArea textArea;
    private final JTextArea statusArea;
    private final JProgressBar timerBar;

    private boolean activeSelection;
    private Color bubbleBackground;
    private Color borderColor;

    public MessageBubblePanel(ChatMessage message) {
        this.message = message;
        this.bubbleBackground = UiTheme.BACKGROUND_LIGHT;
        this.borderColor = UiTheme.BORDER_NEUTRAL;
        this.activeSelection = false;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel headerPanel = new JPanel(new BorderLayout(8, 0));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(LEFT_ALIGNMENT);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel senderLabel = new JLabel(message.getSenderName());
        senderLabel.setFont(UiTheme.fontBold(14f));
        senderLabel.setForeground(UiTheme.PRIMARY_BLUE);

        headerPanel.add(senderLabel, BorderLayout.WEST);

        this.textArea = new JTextArea(message.getText());
        this.textArea.setFont(UiTheme.fontRegular(15f));
        this.textArea.setForeground(UiTheme.TEXT_DARK);
        this.textArea.setLineWrap(true);
        this.textArea.setWrapStyleWord(true);
        this.textArea.setEditable(false);
        this.textArea.setFocusable(false);
        this.textArea.setOpaque(false);
        this.textArea.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        this.textArea.setAlignmentX(LEFT_ALIGNMENT);

        this.statusArea = new JTextArea("Offen – bitte moderieren");
        this.statusArea.setFont(UiTheme.fontItalic(12f));
        this.statusArea.setForeground(UiTheme.TEXT_MUTED);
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
        this.timerBar.setBackground(UiTheme.NEUTRAL_SURFACE);
        this.timerBar.setForeground(UiTheme.SUCCESS_GREEN);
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

        setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
    }

    public MessageBubblePanel(String senderName, String text) {
        this(new ChatMessage("sys-" + System.nanoTime(), "system", senderName, text, null, "", "", false, 0));
        this.bubbleBackground = UiTheme.TINT_ORANGE;
        this.borderColor = UiTheme.WARNING_ORANGE;
        this.statusArea.setText("System-Eingriff");
        this.statusArea.setForeground(UiTheme.WARNING_ORANGE);
        hideTimer();
    }

    public ChatMessage getMessage() {
        return message;
    }

    public void setActiveSelection(boolean selected) {
        this.activeSelection = selected;
        if (selected && bubbleBackground.equals(UiTheme.BACKGROUND_LIGHT)) {
            this.bubbleBackground = UiTheme.TINT_BLUE;
            this.borderColor = UiTheme.PRIMARY_BLUE;
        } else if (!selected && bubbleBackground.equals(UiTheme.TINT_BLUE)) {
            this.bubbleBackground = UiTheme.BACKGROUND_LIGHT;
            this.borderColor = UiTheme.BORDER_NEUTRAL;
        }
        repaint();
    }

    public void updateRemainingTime(int remainingMs, int totalMs) {
        if (totalMs <= 0) {
            hideTimer();
            return;
        }

        int clampedRemaining = Math.max(0, Math.min(remainingMs, totalMs));
        timerBar.setMaximum(totalMs);
        timerBar.setValue(clampedRemaining);
        timerBar.setVisible(true);

        double ratio = (double) clampedRemaining / totalMs;
        if (ratio > 0.5) {
            timerBar.setForeground(UiTheme.SUCCESS_GREEN);
        } else if (ratio > 0.25) {
            timerBar.setForeground(UiTheme.WARNING_ORANGE);
        } else {
            timerBar.setForeground(UiTheme.DANGER_RED);
        }
    }

    public void markResolved(String statusText, boolean success) {
        this.activeSelection = false;
        this.bubbleBackground = success ? UiTheme.TINT_GREEN : UiTheme.TINT_RED;
        this.borderColor = success ? UiTheme.SUCCESS_GREEN : UiTheme.DANGER_RED;
        this.statusArea.setFont(success ? UiTheme.fontBold(13f) : UiTheme.fontItalic(13f));
        this.statusArea.setText(statusText);
        this.statusArea.setForeground(success ? UiTheme.SUCCESS_GREEN : UiTheme.DANGER_RED);
        hideTimer();
        revalidate();
        repaint();
    }

    public void markExpired() {
        markResolved("Zu spät reagiert – Nachricht verpasst", false);
    }

    private void hideTimer() {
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
