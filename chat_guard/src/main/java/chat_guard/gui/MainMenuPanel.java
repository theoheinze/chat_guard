package chat_guard.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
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

        gbc.gridy = 0;
        centerPanel.add(highscoreCard, gbc);

        btnStart = new JButton("Spiel starten");
        btnStart.setFont(UiTheme.fontBold(21f));
        btnStart.setBackground(UiTheme.SUCCESS_GREEN);
        btnStart.setForeground(UiTheme.SURFACE_WHITE);
        btnStart.setFocusPainted(false);
        btnStart.setPreferredSize(new Dimension(300, 58));

        gbc.gridy = 1;
        centerPanel.add(btnStart, gbc);

        btnRules = new JButton("Regeln & Anleitung");
        btnRules.setFont(UiTheme.fontBold(16f));
        btnRules.setBackground(UiTheme.PRIMARY_BLUE);
        btnRules.setForeground(UiTheme.SURFACE_WHITE);
        btnRules.setFocusPainted(false);
        btnRules.setPreferredSize(new Dimension(300, 46));

        gbc.gridy = 2;
        centerPanel.add(btnRules, gbc);

        btnExitToCollection = new JButton("Zurück zu darkIT");
        btnExitToCollection.setFont(UiTheme.fontRegular(15f));
        btnExitToCollection.setBackground(UiTheme.NEUTRAL_SURFACE);
        btnExitToCollection.setForeground(UiTheme.TEXT_DARK);
        btnExitToCollection.setFocusPainted(false);
        btnExitToCollection.setPreferredSize(new Dimension(300, 42));

        gbc.gridy = 3;
        centerPanel.add(btnExitToCollection, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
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
