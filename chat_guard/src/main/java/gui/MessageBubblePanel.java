package chat_guard.gui;

import chat_guard.logic.ChatMessage;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Stellt eine einzelne Chat-Nachricht als abgerundete Sprechblase dar.
 * Unterscheidet visuell zwischen offenen, bereits geloesten und fehlgeschlagenen Nachrichten
 * sowie zwischen aktiven und inaktiven Nachrichten.
 */
public class MessageBubblePanel extends JPanel {

    private static final Color COLOR_DEFAULT_BG = new Color(242, 242, 242);
    private static final Color COLOR_ACTIVE_BG = new Color(220, 234, 247);
    private static final Color COLOR_ACTIVE_BORDER = new Color(31, 78, 121);
    private static final Color COLOR_RESOLVED_BG = new Color(226, 240, 217);
    private static final Color COLOR_SHERIFF_BG = new Color(255, 242, 204);
    private static final Color COLOR_FAILED_BG = new Color(252, 228, 228);

    private final ChatMessage message;
    private final JLabel statusLabel;
    private final JTextArea textArea;

    private boolean activeSelection;
    private Color bubbleBackground;
    private Color borderColor;

    /**
     * Erstellt eine neue Sprechblase fuer eine eingehende Chat-Nachricht.
     *
     * @param message Die darzustellende {@link ChatMessage}
     */
    public MessageBubblePanel(ChatMessage message) {
        this.message = message;
        this.bubbleBackground = COLOR_DEFAULT_BG;
        this.borderColor = new Color(200, 205, 212);
        this.activeSelection = false;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel senderLabel = new JLabel(message.getSenderName());
        senderLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        senderLabel.setForeground(new Color(31, 78, 121));
        senderLabel.setAlignmentX(LEFT_ALIGNMENT);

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

        this.statusLabel = new JLabel("Offen – bitte moderieren");
        this.statusLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        this.statusLabel.setForeground(new Color(100, 100, 100));
        this.statusLabel.setAlignmentX(LEFT_ALIGNMENT);

        add(senderLabel);
        add(textArea);
        add(statusLabel);

        setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
    }

    /**
     * Erstellt eine reine System-Sprechblase (z. B. fuer den Internet-Sheriff).
     *
     * @param senderName Name des System-Absenders
     * @param text       Hinweistext im Chat
     */
    public MessageBubblePanel(String senderName, String text) {
        this(new ChatMessage("sys-" + System.nanoTime(), "system", senderName, text, null, "", false));
        this.bubbleBackground = COLOR_SHERIFF_BG;
        this.borderColor = new Color(230, 126, 34);
        this.statusLabel.setText("System-Eingriff");
        this.statusLabel.setForeground(new Color(180, 90, 10));
    }

    /**
     * @return Die zugehoerige {@link ChatMessage}
     */
    public ChatMessage getMessage() {
        return message;
    }

    /**
     * Hebt diese Sprechblase als aktuell ausgewaehlte Nachricht hervor.
     *
     * @param selected {@code true}, wenn die Nachricht aktuell im Fokus ist
     */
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

    /**
     * Markiert die Nachricht optisch als abgeschlossen (korrekt, falsch oder vom Sheriff entfernt).
     *
     * @param labelText Kurzer Statustext (z. B. "Abgewehrt")
     * @param success   {@code true} bei positiver Erledigung, {@code false} bei Fehler
     */
    public void markResolved(String labelText, boolean success) {
        this.activeSelection = false;
        this.bubbleBackground = success ? COLOR_RESOLVED_BG : COLOR_FAILED_BG;
        this.borderColor = success ? new Color(76, 175, 80) : new Color(211, 47, 47);
        this.statusLabel.setText(labelText);
        this.statusLabel.setForeground(success ? new Color(46, 125, 50) : new Color(183, 28, 28));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(bubbleBackground);
        g2.fillRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 16, 16);

        g2.setColor(borderColor);
        if (activeSelection) {
            g2.setStroke(new java.awt.BasicStroke(2.2f));
        }
        g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 16, 16);

        g2.dispose();
        super.paintComponent(g);
    }
}
