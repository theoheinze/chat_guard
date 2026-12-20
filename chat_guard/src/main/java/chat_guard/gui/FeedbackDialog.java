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

public class FeedbackDialog extends JDialog {

    public FeedbackDialog(Component parentComponent, String explanation) {
        super(resolveOwner(parentComponent), "Achtung! Sicherheits-Tipp", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(new Color(255, 248, 225));
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 126, 34), 3),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel titleLabel = new JLabel("Das war leider nicht die richtige Reaktion!");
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
        explanationArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(
                explanationArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setBorder(null);
        scrollPane.setPreferredSize(new Dimension(470, 115));
        scrollPane.getViewport().setBackground(new Color(255, 248, 225));

        JLabel ruleHint = new JLabel("<html><div style='width:450px;'>"
                + "<b>Merke:</b> <b>Melden</b> schützt auch andere (z. B. Phishing-Links, Betrug, Drohungen, Fotos). "
                + "<b>Blockieren</b> stoppt Störer, die nur dich selbst nerven.</div></html>");
        ruleHint.setFont(new Font("SansSerif", Font.PLAIN, 13));
        ruleHint.setForeground(new Color(95, 70, 20));
        ruleHint.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(235, 205, 140)),
                BorderFactory.createEmptyBorder(8, 0, 2, 0)
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(ruleHint, BorderLayout.SOUTH);

        JButton btnContinue = new JButton("Verstanden & weiter");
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
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setLocationRelativeTo(parentComponent);
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private static Window resolveOwner(Component component) {
        return component == null ? null : SwingUtilities.getWindowAncestor(component);
    }
}
