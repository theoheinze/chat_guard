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
 * Game-Over-Ansicht bei Erreichen von 0 % Sicherheitsbarometer (FA5 / UC-05).
 * Zeigt den bis dahin erreichten Punktestand und bietet Neustart sowie Rueckkehr ins Hauptmenue.
 */
public class GameOverPanel extends JPanel {

    private final JLabel lblScore;
    private final JButton btnRetry;
    private final JButton btnMainMenu;

    /**
     * Erstellt den Game-Over-Bildschirm.
     */
    public GameOverPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(225, 228, 232));

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(211, 47, 47), 3),
                BorderFactory.createEmptyBorder(28, 40, 28, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Chat-Klima gekippt! Game Over", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitle.setForeground(new Color(198, 40, 40));
        gbc.gridy = 0;
        card.add(lblTitle, gbc);

        JLabel lblReason = new JLabel("Das Sicherheitsbarometer ist auf 0 % gefallen.", SwingConstants.CENTER);
        lblReason.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblReason.setForeground(new Color(70, 70, 70));
        gbc.gridy = 1;
        card.add(lblReason, gbc);

        lblScore = new JLabel("Erreichte Punkte: 0", SwingConstants.CENTER);
        lblScore.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblScore.setForeground(new Color(31, 78, 121));
        gbc.gridy = 2;
        card.add(lblScore, gbc);

        btnRetry = new JButton("Level neu starten");
        btnRetry.setFont(new Font("SansSerif", Font.BOLD, 17));
        btnRetry.setBackground(new Color(211, 47, 47));
        btnRetry.setForeground(Color.WHITE);
        btnRetry.setFocusPainted(false);
        btnRetry.setPreferredSize(new Dimension(250, 46));
        gbc.gridy = 3;
        card.add(btnRetry, gbc);

        btnMainMenu = new JButton("Zurueck zum Hauptmenue");
        btnMainMenu.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnMainMenu.setBackground(new Color(31, 78, 121));
        btnMainMenu.setForeground(Color.WHITE);
        btnMainMenu.setFocusPainted(false);
        btnMainMenu.setPreferredSize(new Dimension(250, 42));
        gbc.gridy = 4;
        card.add(btnMainMenu, gbc);

        centerWrapper.add(card);
        add(centerWrapper, BorderLayout.CENTER);
    }

    /**
     * Aktualisiert die Anzeige des erreichten Punktestands.
     *
     * @param score Erreichte Punkte bis zum Spielende
     */
    public void setScore(int score) {
        lblScore.setText("Erreichte Punkte: " + score);
    }

    public JButton getBtnRetry() {
        return btnRetry;
    }

    public JButton getBtnMainMenu() {
        return btnMainMenu;
    }
}
