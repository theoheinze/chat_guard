package chat_guard.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

public class RulesDialog extends JDialog {

    public RulesDialog(Component parentComponent) {
        super(resolveOwner(parentComponent), "Spielregeln – Chat-Guard", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(500, 380));

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel title = new JLabel("So funktioniert Chat-Guard");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(31, 78, 121));

        String rulesText = """
                Du moderierst einen Schüler-Chat. Klicke auf eine offene Nachricht und wähle per Mausklick die passende Reaktion aus:

                1. Nett antworten: Für freundliche, harmlose Nachrichten von Mitschülerinnen und Mitschülern.
                2. Aufhören!: Wenn jemand unhöflich ist, andere beleidigt oder jemanden ausgrenzt.
                3. Blockieren: Bei fremden Kontakten, verdächtigen Dateien, Passwort-Fragen oder Anfragen nach privaten Daten.
                4. Melden: Bei schwerem Cybermobbing, Erpressung, Betrugsversuchen oder angstmachenden Kettenbriefen.

                Zeitlimit pro Nachricht:
                - Jede neue Nachricht hat ein festes Zeitlimit (Level 1: 15 Sekunden, Level 2: 12 Sekunden, Level 3: 9 Sekunden).
                - Die verbleibende Zeit wird direkt an jeder offenen Nachricht angezeigt.
                - Reagierst du nicht rechtzeitig, verfällt die Nachricht und das Sicherheitsbarometer sinkt.
                - Solange das Spiel pausiert ist oder ein Hinweis-Fenster geöffnet ist, bleibt die Zeit stehen.

                Sicherheitsbarometer & Wertung:
                - Richtige Entscheidungen erhöhen das Barometer, bringen Punkte und senden automatisch eine passende Antwort.
                - Falsche Antworten senken das Barometer und zeigen dir einen kurzen Sicherheits-Tipp.
                - Fällt das Barometer auf 0 %, ist die Runde verloren (Game Over).

                Rettungsanker "Internet-Sheriff":
                - Erreichst du einmalig 100 % Chat-Sicherheit, wird der Button "Internet-Sheriff" oben rechts freigeschaltet.
                - Du kannst ihn einmal pro Level anklicken, um alle offenen Gefahren sofort zu stoppen.

                Tipp für Level 2 und 3:
                - Achte links auf die Chat-Kanäle. Eine Zahl neben dem Raumnamen zeigt dir an, wie viele offene Nachrichten dort warten.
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
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(
                textArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setPreferredSize(new Dimension(600, 420));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(210, 218, 226)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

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
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(parentComponent);
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private static Window resolveOwner(Component component) {
        return component == null ? null : SwingUtilities.getWindowAncestor(component);
    }
}
