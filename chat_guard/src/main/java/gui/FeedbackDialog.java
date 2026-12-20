package chat_guard.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

/**
 * Modales Erklaerungs-Pop-up bei Fehlentscheidungen (UC-04 / FA4).
 * Zeigt dem Kind oder Jugendlichen in einfacher Sprache, warum die gewaehlte
 * Antwort gefaehrlich oder unpassend war.
 */
public class FeedbackDialog extends JDialog {

    /**
     * Erstellt und konfiguriert das modale Feedback-Fenster.
     *
     * @param parentComponent Uebergeordnete Swing-Komponente zur Zentrierung
     * @param explanation     Kindgerechter Erklaerungstext aus der Logikschicht
     */
    public FeedbackDialog(Component parentComponent, String explanation) {
        super(resolveOwner(parentComponent), "Achtung! Security-Tipp", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(new Color(255, 248, 225));
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 126, 34), 3),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel titleLabel = new JLabel("Das war leider nicht sicher!");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(183, 65, 14));

        JTextArea explanationArea = new JTextArea(explanation);
        explanationArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        explanationArea.setForeground(new Color(40, 40, 40));
        explanationArea.setBackground(new Color(255, 248, 225));
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setEditable(false);
        explanationArea.setFocusable(false);
        explanationArea.setPreferredSize(new Dimension(420, 110));

        JButton btnContinue = new JButton("Verstanden & Weiter");
        btnContinue.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnContinue.setBackground(new Color(31, 78, 121));
        btnContinue.setForeground(Color.WHITE);
        btnContinue.setFocusPainted(false);
        btnContinue.setPreferredSize(new Dimension(220, 42));
        btnContinue.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnContinue);

        root.add(titleLabel, BorderLayout.NORTH);
        root.add(explanationArea, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(parentComponent);
    }

    private static Window resolveOwner(Component component) {
        return component == null ? null : SwingUtilities.getWindowAncestor(component);
    }
}
