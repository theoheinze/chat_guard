package chat_guard.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

public class StatusBarPanel extends JPanel {

    private final JLabel lblLevel;
    private final JProgressBar barBarometer;
    private final JLabel lblScore;
    private final JButton btnSheriff;
    private final JButton btnPause;
    private final JButton btnMute;
    private final JButton btnBack;

    public StatusBarPanel() {
        setLayout(new BorderLayout(10, 8));
        setBackground(UiTheme.PRIMARY_BLUE);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftPanel.setOpaque(false);

        btnBack = createHeaderButton("Menü");

        lblLevel = new JLabel("Level 1");
        lblLevel.setFont(UiTheme.fontBold(16f));
        lblLevel.setForeground(UiTheme.SURFACE_WHITE);

        leftPanel.add(btnBack);
        leftPanel.add(lblLevel);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        centerPanel.setOpaque(false);

        JLabel lblBarTitle = new JLabel("Chat-Sicherheit:");
        lblBarTitle.setFont(UiTheme.fontBold(14f));
        lblBarTitle.setForeground(UiTheme.SURFACE_WHITE);

        barBarometer = new JProgressBar(0, 100);
        barBarometer.setValue(70);
        barBarometer.setStringPainted(true);
        barBarometer.setPreferredSize(new Dimension(200, 26));
        barBarometer.setFont(UiTheme.fontBold(13f));
        barBarometer.setBackground(UiTheme.SURFACE_WHITE);
        barBarometer.setForeground(UiTheme.SUCCESS_GREEN);

        lblScore = new JLabel("Punkte: 0");
        lblScore.setFont(UiTheme.fontBold(16f));
        lblScore.setForeground(UiTheme.SURFACE_WHITE);

        centerPanel.add(lblBarTitle);
        centerPanel.add(barBarometer);
        centerPanel.add(lblScore);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        btnSheriff = new JButton("Internet-Sheriff");
        btnSheriff.setFont(UiTheme.fontBold(13f));
        btnSheriff.setFocusPainted(false);
        btnSheriff.setToolTipText("Wird freigeschaltet, sobald das Barometer 100 % erreicht.");
        setSheriffStatus(false, false);

        btnPause = createHeaderButton("Pause");
        btnMute = createHeaderButton("Ton: An");

        rightPanel.add(btnSheriff);
        rightPanel.add(btnPause);
        rightPanel.add(btnMute);

        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    private JButton createHeaderButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UiTheme.fontBold(13f));
        button.setBackground(UiTheme.SURFACE_WHITE);
        button.setForeground(UiTheme.TEXT_DARK);
        button.setFocusPainted(false);
        return button;
    }

    public void setLevel(int level) {
        lblLevel.setText("Level " + level);
    }

    public void updateStats(int score, int barometerValue) {
        lblScore.setText("Punkte: " + score);
        barBarometer.setValue(barometerValue);
        barBarometer.setString(barometerValue + " %");

        if (barometerValue >= 70) {
            barBarometer.setForeground(UiTheme.SUCCESS_GREEN);
        } else if (barometerValue >= 35) {
            barBarometer.setForeground(UiTheme.WARNING_ORANGE);
        } else {
            barBarometer.setForeground(UiTheme.DANGER_RED);
        }
    }

    public void setSheriffStatus(boolean unlocked, boolean used) {
        if (unlocked) {
            btnSheriff.setEnabled(true);
            btnSheriff.setText("Internet-Sheriff");
            btnSheriff.setBackground(UiTheme.WARNING_ORANGE);
            btnSheriff.setForeground(UiTheme.SURFACE_WHITE);
        } else {
            btnSheriff.setEnabled(false);
            btnSheriff.setText("Sheriff (ab 100 %)");
            btnSheriff.setBackground(UiTheme.NEUTRAL_SURFACE);
            btnSheriff.setForeground(UiTheme.TEXT_MUTED);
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
