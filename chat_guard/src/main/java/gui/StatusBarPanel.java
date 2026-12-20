package chat_guard.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Obere Statusleiste im Spielfeld.
 * Zeigt das aktuelle Level, das Sicherheitsbarometer ({@link JProgressBar}),
 * den Punktestand, die Pause-/Ton-Buttons sowie den erarbeitbaren
 * "Internet-Sheriff"-Rettungsanker.
 */
public class StatusBarPanel extends JPanel {

    private final JLabel lblLevel;
    private final JProgressBar barBarometer;
    private final JLabel lblScore;
    private final JButton btnSheriff;
    private final JButton btnPause;
    private final JButton btnMute;
    private final JButton btnBack;

    /**
     * Erstellt die obere Statusleiste mit allen Steuerelementen.
     */
    public StatusBarPanel() {
        setLayout(new BorderLayout(12, 8));
        setBackground(new Color(31, 78, 121));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        // Linker Bereich: Level & Zurueck
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftPanel.setOpaque(false);

        btnBack = new JButton("Menue");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnBack.setFocusPainted(false);

        lblLevel = new JLabel("Level 1");
        lblLevel.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblLevel.setForeground(Color.WHITE);

        leftPanel.add(btnBack);
        leftPanel.add(lblLevel);

        // Mittlerer Bereich: Sicherheitsbarometer + Score
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        centerPanel.setOpaque(false);

        JLabel lblBarTitle = new JLabel("Chat-Sicherheit:");
        lblBarTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblBarTitle.setForeground(Color.WHITE);

        barBarometer = new JProgressBar(0, 100);
        barBarometer.setValue(50);
        barBarometer.setStringPainted(true);
        barBarometer.setPreferredSize(new Dimension(220, 26));
        barBarometer.setFont(new Font("SansSerif", Font.BOLD, 13));
        barBarometer.setForeground(new Color(230, 126, 34));

        lblScore = new JLabel("Punkte: 0");
        lblScore.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblScore.setForeground(Color.WHITE);

        centerPanel.add(lblBarTitle);
        centerPanel.add(barBarometer);
        centerPanel.add(lblScore);

        // Rechter Bereich: Internet-Sheriff + Pause + Ton
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        btnSheriff = new JButton("Internet-Sheriff");
        btnSheriff.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSheriff.setFocusPainted(false);
        btnSheriff.setToolTipText("Wird freigeschaltet, sobald das Barometer 100 % erreicht.");
        setSheriffStatus(false, false);

        btnPause = new JButton("Pause");
        btnPause.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnPause.setFocusPainted(false);

        btnMute = new JButton("Ton: An");
        btnMute.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnMute.setFocusPainted(false);

        rightPanel.add(btnSheriff);
        rightPanel.add(btnPause);
        rightPanel.add(btnMute);

        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    /**
     * Aktualisiert das angezeigte Level.
     *
     * @param level Aktuelle Spielstufe (1 bis 3)
     */
    public void setLevel(int level) {
        lblLevel.setText("Level " + level);
    }

    /**
     * Aktualisiert Sicherheitsbarometer und Punktestand.
     *
     * @param score          Aktueller Punktestand
     * @param barometerValue Aktueller Wert zwischen 0 und 100
     */
    public void updateStats(int score, int barometerValue) {
        lblScore.setText("Punkte: " + score);
        barBarometer.setValue(barometerValue);
        barBarometer.setString(barometerValue + " %");

        if (barometerValue >= 70) {
            barBarometer.setForeground(new Color(46, 160, 67));
        } else if (barometerValue >= 35) {
            barBarometer.setForeground(new Color(230, 126, 34));
        } else {
            barBarometer.setForeground(new Color(211, 47, 47));
        }
    }

    /**
     * Aktualisiert Zustand und Aussehen des Internet-Sheriff-Buttons.
     *
     * @param unlocked {@code true}, sobald 100 % Barometer erreicht wurden
     * @param used     {@code true}, nachdem der Sheriff im Level eingesetzt wurde
     */
    public void setSheriffStatus(boolean unlocked, boolean used) {
        if (used) {
            btnSheriff.setEnabled(false);
            btnSheriff.setText("Sheriff genutzt");
            btnSheriff.setBackground(new Color(180, 180, 180));
            btnSheriff.setForeground(Color.DARK_GRAY);
        } else if (unlocked) {
            btnSheriff.setEnabled(true);
            btnSheriff.setText("Internet-Sheriff [S]");
            btnSheriff.setBackground(new Color(243, 156, 18));
            btnSheriff.setForeground(Color.BLACK);
        } else {
            btnSheriff.setEnabled(false);
            btnSheriff.setText("Sheriff (ab 100 %)");
            btnSheriff.setBackground(new Color(160, 170, 180));
            btnSheriff.setForeground(Color.DARK_GRAY);
        }
    }

    public JButton getBtnSheriff() {
        return btnSheriff;
    }

    public JButton getBtnPause() {
        return btnPause;
    }

    public JButton getBtnMute() {
        return btnMute;
    }

    public JButton getBtnBack() {
        return btnBack;
    }
}
