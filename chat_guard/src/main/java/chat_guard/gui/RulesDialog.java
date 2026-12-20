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
 * Zeigt die kindgerechte Spielanleitung und die Bedeutung der vier
 * Moderations-Buttons sowie des Internet-Sheriffs an.
 */
public class RulesDialog extends JDialog {

    /**
     * Erstellt den modalen Dialog mit den Spielregeln von Chat-Guard.
     *
     * @param parentComponent Uebergeordnete Komponente zur Zentrierung
     */
    public RulesDialog(Component parentComponent) {
        super(resolveOwner(parentComponent), "Spielregeln - Chat-Guard", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("So funktioniert Chat-Guard");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(31, 78, 121));

        String rulesText = """
                Du bist Moderator in einem Schueler-Chat! Beurteile eingehende Nachrichten schnell und sicher:

                1. [Nett antworten] (Taste 1): Fuer freundliche, harmlose Nachrichten von Freunden.
                2. [Aufhoeren!] (Taste 2): Wenn jemand unhoeflich wird oder laestert.
                3. [Blockieren] (Taste 3): Bei fremden Kontakten, Fake-Links oder Passwort-Abfragen.
                4. [Melden] (Taste 4): Bei schwerem Cybermobbing, Betrug oder Drohungen.

                Sicherheitsbarometer:
                - Richtige Entscheidungen erhoehen das Barometer und geben Punkte.
                - Falsche Antworten senken das Barometer und zeigen dir einen Lerntipp.
                - Faellt das Barometer auf 0 %, ist das Spiel vorbei (Game Over)!

                Rettungsanker "Internet-Sheriff" (Taste S):
                - Erreichst du einmalig 100 % Barometer, wird der goldene Sheriff-Knopf aktiv.
                - Du kannst ihn einmal pro Level ausloesen, um alle offenen Gefahren sofort zu stoppen!

                Tipp fuer Level 2 & 3:
                - Achte auf die Chat-Raeume links! Rote Zahlen zeigen ungelesene Nachrichten an.
                """;

        JTextArea textArea = new JTextArea(rulesText);
        textArea.setFont(new Font("SansSerif", Font.PLAIN, 15));
        textArea.setForeground(new Color(40, 40, 40));
        textArea.setBackground(new Color(245, 248, 252));
        textArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setFocusable(false);
        textArea.setPreferredSize(new Dimension(560, 360));

        JButton btnClose = new JButton("Alles klar!");
        btnClose.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnClose.setBackground(new Color(31, 78, 121));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setPreferredSize(new Dimension(160, 40));
        btnClose.addActionListener(e -> dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.add(btnClose);

        root.add(title, BorderLayout.NORTH);
        root.add(textArea, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(parentComponent);
    }

    private static Window resolveOwner(Component component) {
        return component == null ? null : SwingUtilities.getWindowAncestor(component);
    }
}
