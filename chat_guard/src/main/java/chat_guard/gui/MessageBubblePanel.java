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

public class MessageBubblePanel extends JPanel {

    private final ChatMessage message;
    private final JTextArea textArea;
    private final JTextArea statusArea;
    private final JProgressBar timerBar;

    private boolean activeSelection;
    private Color bubbleBackground = UiTheme.BACKGROUND_LIGHT;
    private Color borderColor = UiTheme.BORDER_NEUTRAL;

    public MessageBubblePanel(ChatMessage message) {
        this.message = message;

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

        textArea = createReadOnlyArea(message.getText(), UiTheme.fontRegular(15f), UiTheme.TEXT_DARK, 4);
        statusArea = createReadOnlyArea("Offen – bitte moderieren", UiTheme.fontItalic(12f), UiTheme.TEXT_MUTED, 2);

        int initialLimit = Math.max(0, message.getTimeLimitMs());
        timerBar = new JProgressBar(0, Math.max(1, initialLimit));
        timerBar.setValue(initialLimit);
        timerBar.setBorderPainted(false);
        timerBar.setOpaque(true);
        timerBar.setBackground(UiTheme.NEUTRAL_SURFACE);
        timerBar.setForeground(UiTheme.SUCCESS_GREEN);
        timerBar.setPreferredSize(new Dimension(100, 5));
        timerBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
        timerBar.setAlignmentX(LEFT_ALIGNMENT);

        add(headerPanel);
        add(textArea);
        add(statusArea);
        add(Box.createVerticalStrut(4));
        add(timerBar);

        if (initialLimit > 0) {
            updateRemainingTime(initialLimit, initialLimit);
        } else {
            timerBar.setVisible(false);
        }

        setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
    }

    public MessageBubblePanel(String senderName, String text) {
        this(new ChatMessage("sys-" + System.nanoTime(), "system", senderName, text, null, "", "", 0));
        bubbleBackground = UiTheme.TINT_ORANGE;
        borderColor = UiTheme.WARNING_ORANGE;
        statusArea.setText("System-Eingriff");
        statusArea.setForeground(UiTheme.WARNING_ORANGE);
        timerBar.setVisible(false);
    }

    private static JTextArea createReadOnlyArea(String text, Font font, Color color, int verticalPad) {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(color);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(verticalPad, 0, verticalPad, 0));
        area.setAlignmentX(LEFT_ALIGNMENT);
        return area;
    }

    public ChatMessage getMessage() {
        return message;
    }

    public void setActiveSelection(boolean selected) {
        activeSelection = selected;
        if (selected && bubbleBackground.equals(UiTheme.BACKGROUND_LIGHT)) {
            bubbleBackground = UiTheme.TINT_BLUE;
            borderColor = UiTheme.PRIMARY_BLUE;
        } else if (!selected && bubbleBackground.equals(UiTheme.TINT_BLUE)) {
            bubbleBackground = UiTheme.BACKGROUND_LIGHT;
            borderColor = UiTheme.BORDER_NEUTRAL;
        }
        repaint();
    }

    public void updateRemainingTime(int remainingMs, int totalMs) {
        if (totalMs <= 0) {
            timerBar.setVisible(false);
            return;
        }

        int clamped = Math.max(0, Math.min(remainingMs, totalMs));
        timerBar.setMaximum(totalMs);
        timerBar.setValue(clamped);
        timerBar.setVisible(true);

        double ratio = (double) clamped / totalMs;
        if (ratio > 0.5) {
            timerBar.setForeground(UiTheme.SUCCESS_GREEN);
        } else if (ratio > 0.25) {
            timerBar.setForeground(UiTheme.WARNING_ORANGE);
        } else {
            timerBar.setForeground(UiTheme.DANGER_RED);
        }
    }

    public void markResolved(String statusText, boolean success) {
        activeSelection = false;
        bubbleBackground = success ? UiTheme.TINT_GREEN : UiTheme.TINT_RED;
        borderColor = success ? UiTheme.SUCCESS_GREEN : UiTheme.DANGER_RED;
        statusArea.setFont(success ? UiTheme.fontBold(13f) : UiTheme.fontItalic(13f));
        statusArea.setText(statusText);
        statusArea.setForeground(success ? UiTheme.SUCCESS_GREEN : UiTheme.DANGER_RED);
        timerBar.setVisible(false);
        revalidate();
        repaint();
    }

    public void markExpired() {
        markResolved("Zu spät reagiert – Nachricht verpasst", false);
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
