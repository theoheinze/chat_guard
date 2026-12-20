package chat_guard.gui;

import chat_guard.logic.HighscoreManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.IntConsumer;

/**
 * Levelauswahl mit Bestpunktzahl und Sternen je Level sowie dem Gesamt-Highscore.
 */
public class LevelSelectPanel extends JPanel {

    private final JLabel lblTotalHighscore;
    private final JLabel[] scoreLabels = new JLabel[3];
    private final JLabel[] starTextLabels = new JLabel[3];
    private final StarRatingPanel[] starPanels = new StarRatingPanel[3];
    private final JButton btnBackToMenu;

    public LevelSelectPanel(IntConsumer onSelectLevel) {
        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(236, 243, 250));

        // Kopfzeile mit Titel und Gesamt-Highscore
        JPanel headerPanel = new JPanel(new BorderLayout(8, 6));
        headerPanel.setBackground(new Color(31, 78, 121));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("Levelauswahl", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);

        lblTotalHighscore = new JLabel("Gesamt-Highscore: 0 Punkte", SwingConstants.CENTER);
        lblTotalHighscore.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotalHighscore.setForeground(new Color(255, 224, 125));

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(lblTotalHighscore, BorderLayout.SOUTH);

        // Drei Level-Karten nebeneinander
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 18, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));

        cardsPanel.add(createLevelCard(
                1,
                "Level 1: Klassenchat",
                "Kanal: Klassenchat",
                "Dein Einstieg als Chat-Moderator: Halte den Klassenchat freundlich und stoppe erste Störer und Fallen.",
                new Color(46, 160, 67),
                onSelectLevel
        ));
        cardsPanel.add(createLevelCard(
                2,
                "Level 2: Gamer-Klub",
                "Kanäle: Gamer-Klub · Handels-Chat",
                "In der Gaming-Community warten fiese Tricks, falsche Angebote und aufdringliche Fremde auf zwei Kanälen.",
                new Color(230, 126, 34),
                onSelectLevel
        ));
        cardsPanel.add(createLevelCard(
                3,
                "Level 3: Multi-Chat",
                "Kanäle: Klassen-Gruppe · Tausch-Börse · Pausen-Chat",
                "Drei Gruppenchats laufen gleichzeitig: Behalte den Überblick und schütze deine Gruppe vor Gefahren.",
                new Color(192, 57, 43),
                onSelectLevel
        ));

        // Fußbereich mit Zurück-Button
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 22, 16));

        btnBackToMenu = new JButton("Zurück zum Hauptmenü");
        btnBackToMenu.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnBackToMenu.setBackground(new Color(220, 226, 232));
        btnBackToMenu.setForeground(new Color(40, 40, 40));
        btnBackToMenu.setFocusPainted(false);
        btnBackToMenu.setPreferredSize(new Dimension(240, 42));
        footerPanel.add(btnBackToMenu);

        add(headerPanel, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    public void updateProgress(HighscoreManager highscoreManager) {
        lblTotalHighscore.setText("Gesamt-Highscore: " + highscoreManager.getTotalHighscore() + " Punkte");
        for (int level = 1; level <= 3; level++) {
            int bestScore = highscoreManager.getBestScore(level);
            int bestStars = highscoreManager.getBestStars(level);
            scoreLabels[level - 1].setText("Bestpunktzahl: " + bestScore + " Punkte");
            starPanels[level - 1].setStars(bestStars);
            starTextLabels[level - 1].setText(bestStars + " / 3 Sterne");
        }
    }

    public JButton getBtnBackToMenu() {
        return btnBackToMenu;
    }

    private JPanel createLevelCard(int level,
                                   String title,
                                   String meta,
                                   String description,
                                   Color accentColor,
                                   IntConsumer onSelectLevel) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2),
                BorderFactory.createEmptyBorder(20, 18, 20, 18)
        ));

        JPanel topInfo = new JPanel();
        topInfo.setOpaque(false);
        topInfo.setLayout(new BoxLayout(topInfo, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitle.setForeground(new Color(31, 78, 121));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblMeta = new JLabel(meta, SwingConstants.CENTER);
        lblMeta.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMeta.setForeground(accentColor);
        lblMeta.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><div style='text-align:center;'>" + description + "</div></html>", SwingConstants.CENTER);
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblDesc.setForeground(new Color(65, 72, 80));
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        topInfo.add(lblTitle);
        topInfo.add(Box.createVerticalStrut(6));
        topInfo.add(lblMeta);
        topInfo.add(Box.createVerticalStrut(12));
        topInfo.add(lblDesc);

        JPanel statsPanel = new JPanel();
        statsPanel.setOpaque(false);
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));

        StarRatingPanel starPanel = new StarRatingPanel(28);
        starPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        starPanels[level - 1] = starPanel;

        JLabel lblStars = new JLabel("0 / 3 Sterne", SwingConstants.CENTER);
        lblStars.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblStars.setForeground(new Color(175, 110, 12));
        lblStars.setAlignmentX(Component.CENTER_ALIGNMENT);
        starTextLabels[level - 1] = lblStars;

        JLabel lblScore = new JLabel("Bestpunktzahl: 0 Punkte", SwingConstants.CENTER);
        lblScore.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblScore.setForeground(new Color(31, 78, 121));
        lblScore.setAlignmentX(Component.CENTER_ALIGNMENT);
        scoreLabels[level - 1] = lblScore;

        statsPanel.add(Box.createVerticalGlue());
        statsPanel.add(starPanel);
        statsPanel.add(Box.createVerticalStrut(4));
        statsPanel.add(lblStars);
        statsPanel.add(Box.createVerticalStrut(10));
        statsPanel.add(lblScore);
        statsPanel.add(Box.createVerticalGlue());

        JButton btnStart = new JButton("Level " + level + " starten");
        btnStart.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnStart.setBackground(accentColor);
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);
        btnStart.setPreferredSize(new Dimension(180, 46));
        btnStart.addActionListener(e -> onSelectLevel.accept(level));

        card.add(topInfo, BorderLayout.NORTH);
        card.add(statsPanel, BorderLayout.CENTER);
        card.add(btnStart, BorderLayout.SOUTH);
        return card;
    }
}
