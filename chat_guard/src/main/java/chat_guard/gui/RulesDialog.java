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
                Du moderierst einen Schüler-Chat. Klicke mit der Maus auf eine offene Nachricht und wähle unten die passende Reaktion:

                1. Nett antworten:
                   Für freundliche, harmlose Nachrichten von Mitschülerinnen, Mitschülern und Mitspielern.
                2. Aufhören!:
                   Wenn jemand unhöflich ist, lästert, jemanden ausgrenzt oder dich mit gemeinen Sprüchen nervt.
                3. Blockieren:
                   Bei nervigen oder unerwünschten Nachrichten, die nur dich selbst betreffen und andere nicht gefährden – z. B. aufdringliche Fremde, persönliches Betteln oder lästiges Generve.
                4. Melden:
                   Bei allem, was auch andere gefährdet oder schwerwiegend ist – z. B. Phishing-Links, Betrugsseiten, Gewinnspiel-Fallen im Gruppenchat, verdächtige Downloads, Erpressung, Drohungen, peinliche oder intime Fotos, schweres Cybermobbing oder gefährliche Treffen mit Fremden.

                Mehrere sinnvolle Antworten:
                - Bei manchen Nachrichten gibt es mehr als eine gute Reaktion (z. B. Aufhören! oder Blockieren, oder im Grenzfall Blockieren neben Melden).
                - Alle passenden Optionen zählen als richtig – manchmal bekommst du dazu einen kurzen Hinweis auf eine weitere gute Möglichkeit.

                Zeitlimit pro Nachricht:
                - Jede offene Nachricht hat ein Zeitlimit, das als farbiger Ablaufbalken unter der Nachricht herunterläuft.
                - Läuft der Balken ab, gilt die Nachricht als verpasst und die Chat-Sicherheit sinkt.
                - Während der Pause und bei geöffneten Hinweisen bleiben alle Timer stehen.

                Rettungsanker "Internet-Sheriff":
                - Erreichst du 100 % Chat-Sicherheit, wird oben rechts der Button "Internet-Sheriff" aktiv.
                - Ein Klick darauf moderiert sofort alle aktuell offenen Nachrichten in allen Chat-Kanälen korrekt und schreibt dir die Punkte gut.
                - Danach startet die laufende Sicherheitsleiste wieder bei 50 %, bis du erneut 100 % erreichst.
                - Für dein Endergebnis und deine Sterne zählt nach dem Einsatz fair deine maximal erreichte Chat-Sicherheit.

                Bestehen, Sterne & Gesamt-Highscore:
                - Fällt die laufende Chat-Sicherheit auf 0 %, ist die Runde sofort verloren.
                - Zum Bestehen eines Levels brauchst du mindestens 75 % richtig moderierte Nachrichten und mindestens 50 % Chat-Sicherheit (nach Sheriff-Einsatz zählt dein Höchstwert).
                - Sterne: 1 Stern fürs Bestehen, 2 Sterne ab 85 % korrekt und 70 % Sicherheit, 3 Sterne bei 100 % korrekt oder höchstens 1 Fehler ab 85 % Sicherheit.
                - Dein Gesamt-Highscore ist die Summe deiner Bestpunktzahlen aus allen drei Leveln.

                Tipp für Level 2 und 3:
                - Behalte links alle Chat-Kanäle im Blick – Zahlen hinter dem Kanalnamen zeigen offene Nachrichten an.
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
        scrollPane.setPreferredSize(new Dimension(620, 440));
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
