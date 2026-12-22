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

public class MainMenuPanel extends JPanel {

    private final JLabel lblHighscore;
    private final JButton btnStart;
    private final JButton btnRules;
    private final JButton btnExitToCollection;

    public MainMenuPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND_LIGHT);

        JPanel headerPanel = new JPanel(new BorderLayout(0, 6));
        headerPanel.setBackground(UiTheme.PRIMARY_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Chat-Guard", SwingConstants.CENTER);
        titleLabel.setFont(UiTheme.fontBold(34f));
        titleLabel.setForeground(UiTheme.SURFACE_WHITE);

        JLabel subtitleLabel = new JLabel("Sicher chatten, Mobbing stoppen, Phishing abwehren", SwingConstants.CENTER);
        subtitleLabel.setFont(UiTheme.fontRegular(15f));
        subtitleLabel.setForeground(UiTheme.HEADER_SUBTITLE);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel highscoreCard = new JPanel(new BorderLayout(6, 6));
        highscoreCard.setBackground(UiTheme.SURFACE_WHITE);
        highscoreCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.PRIMARY_BLUE, 2),
                BorderFactory.createEmptyBorder(16, 36, 16, 36)
        ));

        JLabel lblRecordTitle = new JLabel("GESAMT-HIGHSCORE (LEVEL 1–3)", SwingConstants.CENTER);
        lblRecordTitle.setFont(UiTheme.fontBold(13f));
        lblRecordTitle.setForeground(UiTheme.TEXT_MUTED);

        lblHighscore = new JLabel("0 Punkte", SwingConstants.CENTER);
        lblHighscore.setFont(UiTheme.fontBold(28f));
        lblHighscore.setForeground(UiTheme.WARNING_ORANGE);

        highscoreCard.add(lblRecordTitle, BorderLayout.NORTH);
        highscoreCard.add(lblHighscore, BorderLayout.CENTER);

        btnStart = createMenuButton("Spiel starten", UiTheme.fontBold(21f), UiTheme.SUCCESS_GREEN, UiTheme.SURFACE_WHITE, 58);
        btnRules = createMenuButton("Regeln & Anleitung", UiTheme.fontBold(16f), UiTheme.PRIMARY_BLUE, UiTheme.SURFACE_WHITE, 46);
        btnExitToCollection = createMenuButton("Zurück zu darkIT", UiTheme.fontRegular(15f), UiTheme.NEUTRAL_SURFACE, UiTheme.TEXT_DARK, 42);

        gbc.gridy = 0;
        centerPanel.add(highscoreCard, gbc);
        gbc.gridy = 1;
        centerPanel.add(btnStart, gbc);
        gbc.gridy = 2;
        centerPanel.add(btnRules, gbc);
        gbc.gridy = 3;
        centerPanel.add(btnExitToCollection, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private static JButton createMenuButton(String text, Font font, Color bg, Color fg, int height) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(300, height));
        return btn;
    }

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
