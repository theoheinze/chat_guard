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
 * Hauptmenue von Chat-Guard.
 * Zeigt den Spieltitel, den persoenlichen lokalen Highscore vor Spielstart (FA10)
 * sowie die Schaltflaechen fuer Spielstart, Regeln und Rueckkehr zu darkIT.
 */
public class MainMenuPanel extends JPanel {

    private final JLabel lblHighscore;
    private final JButton btnStart;
    private final JButton btnRules;
    private final JButton btnExitToCollection;

    /**
     * Erstellt das Hauptmenue-Panel mit zentriertem GridBagLayout.
     */
    public MainMenuPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(236, 243, 250));

        // Obere Titel-Leiste
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(31, 78, 121));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel titleLabel = new JLabel("Chat-Guard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Sicher chatten, Mobbing stoppen, Phishing abwehren", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitleLabel.setForeground(new Color(220, 234, 247));

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        // Zentrierter Inhalt mit Highscore-Karte und Buttons
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Highscore-Karte
        JPanel highscoreCard = new JPanel(new BorderLayout(6, 6));
        highscoreCard.setBackground(Color.WHITE);
        highscoreCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(31, 78, 121), 2),
                BorderFactory.createEmptyBorder(16, 36, 16, 36)
        ));

        JLabel lblRecordTitle = new JLabel("DEIN PERSOENLICHER HIGHSCORE", SwingConstants.CENTER);
        lblRecordTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblRecordTitle.setForeground(new Color(100, 115, 130));

        lblHighscore = new JLabel("0 Punkte", SwingConstants.CENTER);
        lblHighscore.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblHighscore.setForeground(new Color(230, 126, 34));

        highscoreCard.add(lblRecordTitle, BorderLayout.NORTH);
        highscoreCard.add(lblHighscore, BorderLayout.CENTER);

        gbc.gridy = 0;
        centerPanel.add(highscoreCard, gbc);

        // Grosser gruener Start-Button
        btnStart = new JButton("Spiel Starten");
        btnStart.setFont(new Font("SansSerif", Font.BOLD, 22));
        btnStart.setBackground(new Color(46, 160, 67));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);
        btnStart.setPreferredSize(new Dimension(280, 58));

        gbc.gridy = 1;
        centerPanel.add(btnStart, gbc);

        // Anleitung-Button
        btnRules = new JButton("Regeln & Anleitung");
        btnRules.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnRules.setBackground(new Color(31, 78, 121));
        btnRules.setForeground(Color.WHITE);
        btnRules.setFocusPainted(false);
        btnRules.setPreferredSize(new Dimension(280, 44));

        gbc.gridy = 2;
        centerPanel.add(btnRules, gbc);

        // Zurueck zur Spielesammlung
        btnExitToCollection = new JButton("Zurueck zu darkIT");
        btnExitToCollection.setFont(new Font("SansSerif", Font.PLAIN, 15));
        btnExitToCollection.setBackground(new Color(220, 226, 232));
        btnExitToCollection.setForeground(new Color(40, 40, 40));
        btnExitToCollection.setFocusPainted(false);
        btnExitToCollection.setPreferredSize(new Dimension(280, 40));

        gbc.gridy = 3;
        centerPanel.add(btnExitToCollection, gbc);

        // Fusszeile
        JLabel footerLabel = new JLabel("darkIT Spielesammlung  |  Fuer Kinder & Jugendliche (6-14 Jahre)", SwingConstants.CENTER);
        footerLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(100, 110, 120));
        footerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 12, 10));

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(footerLabel, BorderLayout.SOUTH);
    }

    /**
     * Aktualisiert den im Hauptmenue angezeigten persoenlichen Highscore.
     *
     * @param highscore Aktueller Highscore
     */
    public void setHighscore(int highscore) {
        lblHighscore.setText(highscore + " Punkte");
    }

    public JButton getBtnStart() {
        return btnStart;
    }

    public JButton getBtnRules() {
        return btnRules;
    }

    public JButton getBtnExitToCollection() {
        return btnExitToCollection;
    }
}
