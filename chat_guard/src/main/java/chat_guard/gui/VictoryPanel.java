package chat_guard.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Erfolgs- und Auswertungsbildschirm nach Abschluss eines Levels (FA8 / UC-05).
 * Zeigt Sterne-Bewertung, Punktestand sowie eine Hervorhebung bei neuem
 * persoenlichem Highscore (FA10).
 */
public class VictoryPanel extends JPanel {

    private final JLabel lblTitle;
    private final JLabel lblStars;
    private final JLabel lblScore;
    private final JLabel lblHighscoreNotice;
    private final JButton btnNextLevel;
    private final JButton btnReplay;
    private final JButton btnMainMenu;

    /**
     * Erstellt den Sieges- und Auswertungsscreen.
     */
    public VictoryPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(235, 245, 238));

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 160, 67), 3),
                BorderFactory.createEmptyBorder(26, 40, 26, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTitle = new JLabel("Level erfolgreich abgeschlossen!", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitle.setForeground(new Color(46, 125, 50));
        gbc.gridy = 0;
        card.add(lblTitle, gbc);

        lblStars = new JLabel("***", SwingConstants.CENTER);
        lblStars.setFont(new Font("SansSerif", Font.BOLD, 30));
        lblStars.setForeground(new Color(243, 156, 18));
        gbc.gridy = 1;
        card.add(lblStars, gbc);

        lblScore = new JLabel("Punktestand: 0", SwingConstants.CENTER);
        lblScore.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblScore.setForeground(new Color(31, 78, 121));
        gbc.gridy = 2;
        card.add(lblScore, gbc);

        lblHighscoreNotice = new JLabel("", SwingConstants.CENTER);
        lblHighscoreNotice.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblHighscoreNotice.setForeground(new Color(230, 126, 34));
        gbc.gridy = 3;
        card.add(lblHighscoreNotice, gbc);

        btnNextLevel = new JButton("Naechstes Level");
        btnNextLevel.setFont(new Font("SansSerif", Font.BOLD, 17));
        btnNextLevel.setBackground(new Color(46, 160, 67));
        btnNextLevel.setForeground(Color.WHITE);
        btnNextLevel.setFocusPainted(false);
        btnNextLevel.setPreferredSize(new Dimension(260, 46));
        gbc.gridy = 4;
        card.add(btnNextLevel, gbc);

        btnReplay = new JButton("Level nochmal spielen");
        btnReplay.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnReplay.setBackground(new Color(31, 78, 121));
        btnReplay.setForeground(Color.WHITE);
        btnReplay.setFocusPainted(false);
        btnReplay.setPreferredSize(new Dimension(260, 42));
        gbc.gridy = 5;
        card.add(btnReplay, gbc);

        btnMainMenu = new JButton("Zurueck zum Hauptmenue");
        btnMainMenu.setFont(new Font("SansSerif", Font.PLAIN, 15));
        btnMainMenu.setBackground(new Color(220, 226, 232));
        btnMainMenu.setForeground(new Color(40, 40, 40));
        btnMainMenu.setFocusPainted(false);
        btnMainMenu.setPreferredSize(new Dimension(260, 40));
        gbc.gridy = 6;
        card.add(btnMainMenu, gbc);

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);
    }

    /**
     * Aktualisiert die Auswertungsdaten fuer das abgeschlossene Level.
     *
     * @param level          Abgeschlossene Spielstufe (1 bis 3)
     * @param score          Erreichter Punktestand
     * @param barometer      Restlicher Barometerwert
     * @param isNewHighscore {@code true}, wenn ein neuer persoenlicher Rekord erzielt wurde
     */
    public void updateResult(int level, int score, int barometer, boolean isNewHighscore) {
        lblTitle.setText("Level " + level + " erfolgreich gemeistert!");
        lblScore.setText("Punktestand: " + score + " Punkte");

        if (barometer >= 80) {
            lblStars.setText("3 / 3 Sterne");
        } else if (barometer >= 45) {
            lblStars.setText("2 / 3 Sterne");
        } else {
            lblStars.setText("1 / 3 Sterne");
        }

        if (isNewHighscore) {
            lblHighscoreNotice.setText("NEUER PERSOENLICHER HIGHSCORE!");
        } else {
            lblHighscoreNotice.setText("Starke Moderation! Alle Gefahren abgewehrt.");
        }

        btnNextLevel.setVisible(level < 3);
    }

    public JButton getBtnNextLevel() {
        return btnNextLevel;
    }

    public JButton getBtnReplay() {
        return btnReplay;
    }

    public JButton getBtnMainMenu() {
        return btnMainMenu;
    }
}
