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
import java.awt.GridLayout;
import java.util.function.IntConsumer;

/**
 * Levelauswahl mit Level-Titel, Bestpunktzahl, Sternen und Start-Button je Level.
 */
public class LevelSelectPanel extends JPanel {

    private final JLabel lblTotalHighscore;
    private final JLabel[] scoreLabels = new JLabel[3];
    private final JLabel[] starTextLabels = new JLabel[3];
    private final StarRatingPanel[] starPanels = new StarRatingPanel[3];
    private final JButton btnBackToMenu;

    public LevelSelectPanel(IntConsumer onSelectLevel) {
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND_LIGHT);

        JPanel headerPanel = new JPanel(new BorderLayout(8, 6));
        headerPanel.setBackground(UiTheme.PRIMARY_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("Levelauswahl", SwingConstants.CENTER);
        titleLabel.setFont(UiTheme.fontBold(30f));
        titleLabel.setForeground(UiTheme.SURFACE_WHITE);

        lblTotalHighscore = new JLabel("Gesamt-Highscore: 0 Punkte", SwingConstants.CENTER);
        lblTotalHighscore.setFont(UiTheme.fontBold(16f));
        lblTotalHighscore.setForeground(UiTheme.HEADER_ACCENT);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(lblTotalHighscore, BorderLayout.SOUTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(32, 36, 20, 36));

        cardsPanel.add(createLevelCard(1, "Level 1: Klassenchat", UiTheme.SUCCESS_GREEN, onSelectLevel));
        cardsPanel.add(createLevelCard(2, "Level 2: Gamer-Klub", UiTheme.WARNING_ORANGE, onSelectLevel));
        cardsPanel.add(createLevelCard(3, "Level 3: Multi-Chat", UiTheme.DANGER_RED, onSelectLevel));

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(0, 16, 24, 16));

        btnBackToMenu = new JButton("Zurück zum Hauptmenü");
        btnBackToMenu.setFont(UiTheme.fontBold(15f));
        btnBackToMenu.setBackground(UiTheme.NEUTRAL_SURFACE);
        btnBackToMenu.setForeground(UiTheme.TEXT_DARK);
        btnBackToMenu.setFocusPainted(false);
        btnBackToMenu.setPreferredSize(new Dimension(260, 44));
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
                                   Color accentColor,
                                   IntConsumer onSelectLevel) {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(UiTheme.SURFACE_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2),
                BorderFactory.createEmptyBorder(26, 20, 22, 20)
        ));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(UiTheme.fontBold(20f));
        lblTitle.setForeground(UiTheme.PRIMARY_BLUE);

        JPanel statsPanel = new JPanel();
        statsPanel.setOpaque(false);
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));

        StarRatingPanel starPanel = new StarRatingPanel(30);
        starPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        starPanels[level - 1] = starPanel;

        JLabel lblStars = new JLabel("0 / 3 Sterne", SwingConstants.CENTER);
        lblStars.setFont(UiTheme.fontBold(15f));
        lblStars.setForeground(UiTheme.WARNING_ORANGE);
        lblStars.setAlignmentX(Component.CENTER_ALIGNMENT);
        starTextLabels[level - 1] = lblStars;

        JLabel lblScore = new JLabel("Bestpunktzahl: 0 Punkte", SwingConstants.CENTER);
        lblScore.setFont(UiTheme.fontBold(15f));
        lblScore.setForeground(UiTheme.TEXT_DARK);
        lblScore.setAlignmentX(Component.CENTER_ALIGNMENT);
        scoreLabels[level - 1] = lblScore;

        statsPanel.add(Box.createVerticalGlue());
        statsPanel.add(starPanel);
        statsPanel.add(Box.createVerticalStrut(8));
        statsPanel.add(lblStars);
        statsPanel.add(Box.createVerticalStrut(14));
        statsPanel.add(lblScore);
        statsPanel.add(Box.createVerticalGlue());

        JButton btnStart = new JButton("Level " + level + " starten");
        btnStart.setFont(UiTheme.fontBold(16f));
        btnStart.setBackground(accentColor);
        btnStart.setForeground(UiTheme.SURFACE_WHITE);
        btnStart.setFocusPainted(false);
        btnStart.setPreferredSize(new Dimension(200, 48));
        btnStart.addActionListener(e -> onSelectLevel.accept(level));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(statsPanel, BorderLayout.CENTER);
        card.add(btnStart, BorderLayout.SOUTH);
        return card;
    }
}
